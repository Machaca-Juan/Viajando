
package com.example.viajando.feature.explorar.data

import com.example.viajando.feature.explorar.data.remote.CatalogoApi
import com.example.viajando.feature.explorar.data.remote.dto.aLugar
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CatalogoException(mensaje: String) : Exception(mensaje)

private const val VIGENCIA_CACHE_MS = 5 * 60 * 1000L

@Singleton
class CatalogoRepository @Inject constructor(
    private val api: CatalogoApi,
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

        return llamar {
            val respuesta = api.listarLugares()
            val cuerpo = respuesta.body()

            if (!respuesta.isSuccessful || cuerpo == null) {
                throw CatalogoException(
                    "No se pudo cargar el catálogo (código ${respuesta.code()})."
                )
            }

            cuerpo.mapNotNull { it.aLugar() }.also {
                synchronized(bloqueoCache) {
                    // Una consulta anterior a la publicación puede terminar después de ella.
                    if (revisionConsulta == revision.value) {
                        cache = Cache(it, System.currentTimeMillis())
                    }
                }
            }
        }
    }

    suspend fun buscarLugares(
        filtros: Map<String, String>
    ): Result<List<Lugar>> = llamar {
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
                val respuesta = api.listarProvincias()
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

    suspend fun obtenerLugar(id: Long): Result<Lugar> {
        // La lista no trae la guía del atractivo: en ese caso se pide la ficha completa.
        val enCache = cacheVigente()?.firstOrNull { it.id == id }

        if (enCache != null && (enCache.guia != null || enCache.tipo == TipoLugar.NEGOCIO)) {
            return Result.success(enCache)
        }

        val consulta = llamar {
            val respuesta = api.obtenerLugar(id)

            if (respuesta.code() == 404) {
                throw CatalogoException("Este lugar ya no está disponible.")
            }

            val lugar = respuesta.body()?.aLugar()

            if (!respuesta.isSuccessful || lugar == null) {
                throw CatalogoException(
                    "No se pudo cargar el lugar (código ${respuesta.code()})."
                )
            }

            lugar
        }

        return if (consulta.isFailure && enCache != null) {
            Result.success(enCache)
        } else {
            consulta
        }
    }

    private suspend fun <T> llamar(
        bloque: suspend () -> T
    ): Result<T> = try {
        Result.success(bloque())
    } catch (e: CatalogoException) {
        Result.failure(e)
    } catch (e: IOException) {
        Result.failure(
            CatalogoException("Sin conexión. Revisa tu red e inténtalo de nuevo.")
        )
    } catch (e: Exception) {
        if (e is kotlin.coroutines.cancellation.CancellationException) throw e
        Result.failure(CatalogoException("Ocurrió un error inesperado."))
    }
}
