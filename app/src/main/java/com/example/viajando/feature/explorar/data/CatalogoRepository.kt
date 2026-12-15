package com.example.viajando.feature.explorar.data

import com.example.viajando.feature.explorar.data.remote.CatalogoApi
import com.example.viajando.feature.explorar.data.remote.dto.aLugar
import com.example.viajando.feature.explorar.model.Lugar
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

class CatalogoException(mensaje: String) : Exception(mensaje)

@Singleton
class CatalogoRepository @Inject constructor(
    private val api: CatalogoApi,
) {
    suspend fun listarLugares(): Result<List<Lugar>> = llamar {
        val respuesta = api.listarLugares()
        val cuerpo = respuesta.body()
        if (!respuesta.isSuccessful || cuerpo == null) {
            throw CatalogoException("No se pudo cargar el catálogo (código ${respuesta.code()}).")
        }
        cuerpo.mapNotNull { it.aLugar() }
    }

    suspend fun obtenerLugar(id: Long): Result<Lugar> = llamar {
        val respuesta = api.obtenerLugar(id)
        if (respuesta.code() == 404) throw CatalogoException("Este lugar ya no está disponible.")
        val lugar = respuesta.body()?.aLugar()
        if (!respuesta.isSuccessful || lugar == null) {
            throw CatalogoException("No se pudo cargar el lugar (código ${respuesta.code()}).")
        }
        lugar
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