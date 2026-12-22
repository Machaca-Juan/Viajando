
package com.example.viajando.feature.explorar.data

import com.example.viajando.data.local.AlmacenSinConexion
import com.example.viajando.data.remote.ApiNoDisponibleException
import com.example.viajando.data.remote.ConexionApi
import com.example.viajando.feature.explorar.data.remote.CatalogoApi
import com.example.viajando.feature.explorar.data.remote.dto.aLugar
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import java.io.IOException
import java.text.Normalizer
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CatalogoException(mensaje: String, val sinConexion: Boolean = false) : Exception(mensaje)

private const val VIGENCIA_CACHE_MS = 5 * 60 * 1000L
private const val CATALOGO_GUARDADO = "catalogo"

@Singleton
class CatalogoRepository @Inject constructor(
    private val api: CatalogoApi,
    private val almacen: AlmacenSinConexion? = null,
    private val conexion: ConexionApi? = null,
) {
    private data class Cache(val lugares: List<Lugar>, val desde: Long)

    private val bloqueoCache = Any()
    private var cache: Cache? = null
    private val bloqueoProvincias = Mutex()
    private var provincias: List<ProvinciaUbigeo>? = null
    private val _revision = MutableStateFlow(0L)
    val revision = _revision.asStateFlow()

    fun invalidarCatalogo() {
        synchronized(bloqueoCache) {
            cache = null
            _revision.update { it + 1 }
        }
    }

    private fun cacheVigente(): List<Lugar>? = synchronized(bloqueoCache) {
        cache?.takeIf {
            System.currentTimeMillis() - it.desde < VIGENCIA_CACHE_MS
        }?.lugares
    }

    suspend fun listarLugares(): Result<List<Lugar>> {
        val revisionConsulta = revision.value
        cacheVigente()?.let { return Result.success(it) }

        val resultado = llamar {
            conexion?.exigirConexion()
            val respuesta = api.listarLugares()
            if (respuesta.code() in 500..599) throw ApiNoDisponibleException()
            val cuerpo = respuesta.body()

            if (!respuesta.isSuccessful || cuerpo == null) {
                throw CatalogoException(
                    "No se pudo cargar el catálogo (código ${respuesta.code()})."
                )
            }

            cuerpo.mapNotNull { it.aLugar() }.also {
                val aceptado = synchronized(bloqueoCache) {
                    // Una consulta anterior a la publicación puede terminar después de ella.
                    if (revisionConsulta == revision.value) {
                        cache = Cache(it, System.currentTimeMillis())
                        true
                    } else {
                        false
                    }
                }
                if (aceptado) guardarCopia(CATALOGO_GUARDADO, it)
            }
        }
        return if (resultado.esSinConexion()) {
            almacen?.leer<List<Lugar>>(CATALOGO_GUARDADO)?.let { Result.success(it) } ?: resultado
        } else resultado
    }

    suspend fun buscarLugares(
        filtros: Map<String, String>
    ): Result<List<Lugar>> {
        val resultado = buscarEnApi(filtros)
        if (!resultado.esSinConexion()) return resultado
        if (filtros.keys.any { it != "q" }) {
            return Result.failure(CatalogoException("Los filtros avanzados requieren conexión. Puedes buscar por nombre, categoría o zona."))
        }
        val consulta = filtros["q"].orEmpty().normalizarBusqueda()
        val copia = almacen?.leer<List<Lugar>>(CATALOGO_GUARDADO) ?: return resultado
        return Result.success(copia.filter { lugar ->
            listOf(lugar.nombre, lugar.categoria, lugar.zona, lugar.distrito.orEmpty(), lugar.provincia.orEmpty())
                .any { it.normalizarBusqueda().contains(consulta) }
        })
    }

    private suspend fun buscarEnApi(filtros: Map<String, String>): Result<List<Lugar>> = llamar {
        conexion?.exigirConexion()
        val limite = 100
        val lugares = mutableListOf<Lugar>()
        var offset = 0

        do {
            val respuesta = api.buscarLugares(
                filtros + mapOf(
                    "limite" to limite.toString(),
                    "offset" to offset.toString()
                )
            )
            if (respuesta.code() in 500..599) throw ApiNoDisponibleException()

            val pagina = respuesta.body()

            if (!respuesta.isSuccessful || pagina == null) {
                throw CatalogoException(
                    "No se pudo aplicar la búsqueda avanzada (código ${respuesta.code()})."
                )
            }

            lugares += pagina.mapNotNull { it.aLugar() }
            offset += pagina.size

        } while (pagina.size == limite)

        lugares.distinctBy { it.id }
    }

    suspend fun listarProvincias(): Result<List<ProvinciaUbigeo>> =
        bloqueoProvincias.withLock {
            provincias?.let { return@withLock Result.success(it) }

            llamar {
                conexion?.exigirConexion()
                val respuesta = api.listarProvincias()
                if (respuesta.code() in 500..599) throw ApiNoDisponibleException()
                val catalogo = respuesta.body()

                if (!respuesta.isSuccessful || catalogo.isNullOrEmpty()) {
                    throw CatalogoException(
                        "No se pudieron cargar las provincias y los distritos."
                    )
                }

                catalogo.also {
                    provincias = it
                }
            }
        }

    suspend fun obtenerLugar(id: Long, actualizar: Boolean = false): Result<Lugar> {
        // La lista no trae la guía del atractivo: en ese caso se pide la ficha completa.
        val enCache = if (actualizar) null else cacheVigente()?.firstOrNull { it.id == id }

        if (enCache != null && (enCache.guia != null || enCache.tipo == TipoLugar.NEGOCIO)) {
            return Result.success(enCache)
        }

        val consulta = llamar {
            conexion?.exigirConexion()
            val respuesta = api.obtenerLugar(id)
            if (respuesta.code() in 500..599) throw ApiNoDisponibleException()

            if (respuesta.code() == 404) {
                try { almacen?.eliminar("ficha_$id") } catch (_: IOException) { }
                throw CatalogoException("Este lugar ya no está disponible.")
            }

            val lugar = respuesta.body()?.aLugar()

            if (!respuesta.isSuccessful || lugar == null) {
                throw CatalogoException(
                    "No se pudo cargar el lugar (código ${respuesta.code()})."
                )
            }

            lugar.also { guardarCopia("ficha_$id", it) }
        }

        return if (consulta.esSinConexion()) {
            val guardado = almacen?.leer<Lugar>("ficha_$id")
                ?: enCache
                ?: almacen?.leer<List<Lugar>>(CATALOGO_GUARDADO)?.firstOrNull { it.id == id }
            guardado?.let { Result.success(it) } ?: consulta
        } else {
            consulta
        }
    }

    private suspend fun guardarCopia(clave: String, datos: Any) {
        try { almacen?.guardar(clave, datos) } catch (_: IOException) { }
    }

    private suspend fun <T> llamar(
        bloque: suspend () -> T
    ): Result<T> = try {
        Result.success(bloque())
    } catch (e: CatalogoException) {
        Result.failure(e)
    } catch (e: IOException) {
        conexion?.marcarSinConexion()
        Result.failure(
            CatalogoException("Sin conexión con Viajando. Inténtalo de nuevo.", sinConexion = true)
        )
    } catch (e: Exception) {
        if (e is kotlin.coroutines.cancellation.CancellationException) throw e
        Result.failure(CatalogoException("Ocurrió un error inesperado."))
    }
}

private fun Result<*>.esSinConexion(): Boolean =
    (exceptionOrNull() as? CatalogoException)?.sinConexion == true

private val marcasBusqueda = "\\p{Mn}+".toRegex()

private fun String.normalizarBusqueda(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD).replace(marcasBusqueda, "")
