package com.example.viajando.feature.explorar.data

import com.example.viajando.feature.explorar.data.remote.CatalogoApi
import com.example.viajando.feature.explorar.data.remote.dto.aLugar
import com.example.viajando.feature.explorar.model.Lugar
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

class CatalogoException(mensaje: String) : Exception(mensaje)

private const val VIGENCIA_CACHE_MS = 5 * 60 * 1000L

@Singleton
class CatalogoRepository @Inject constructor(
    private val api: CatalogoApi,
) {
    // Guarda el catálogo unos minutos: volver a Explorar o abrir una ficha no repite la consulta.
    private var cache: List<Lugar>? = null
    private var cacheDesde = 0L

    private fun cacheVigente(): List<Lugar>? =
        cache?.takeIf { System.currentTimeMillis() - cacheDesde < VIGENCIA_CACHE_MS }

    suspend fun listarLugares(): Result<List<Lugar>> {
        cacheVigente()?.let { return Result.success(it) }
        return llamar {
            val respuesta = api.listarLugares()
            val cuerpo = respuesta.body()
            if (!respuesta.isSuccessful || cuerpo == null) {
                throw CatalogoException("No se pudo cargar el catálogo (código ${respuesta.code()}).")
            }
            cuerpo.mapNotNull { it.aLugar() }.also {
                cache = it
                cacheDesde = System.currentTimeMillis()
            }
        }
    }

    suspend fun obtenerLugar(id: Long): Result<Lugar> {
        cacheVigente()?.firstOrNull { it.id == id }?.let { return Result.success(it) }
        return llamar {
            val respuesta = api.obtenerLugar(id)
            if (respuesta.code() == 404) throw CatalogoException("Este lugar ya no está disponible.")
            val lugar = respuesta.body()?.aLugar()
            if (!respuesta.isSuccessful || lugar == null) {
                throw CatalogoException("No se pudo cargar el lugar (código ${respuesta.code()}).")
            }
            lugar
        }
    }

    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> = try {
        Result.success(bloque())
    } catch (e: CatalogoException) {
        Result.failure(e)
    } catch (e: IOException) {
        Result.failure(CatalogoException("Sin conexión. Revisa tu red e inténtalo de nuevo."))
    } catch (e: Exception) {
        if (e is kotlin.coroutines.cancellation.CancellationException) throw e
        Result.failure(CatalogoException("Ocurrió un error inesperado."))
    }
}