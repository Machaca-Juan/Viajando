package com.example.viajando.feature.explorar.data

import com.example.viajando.feature.explorar.data.remote.CatalogoApi
import com.example.viajando.feature.explorar.data.remote.dto.LugarDto
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class CatalogoRepositoryTest {
    @Test
    fun publicarInvalidaUnCatalogoTodaviaVigente() = runBlocking {
        var lugares = listOf(lugar(1))
        var consultas = 0
        val repositorio = repositorio {
            consultas++
            lugares
        }

        assertEquals(listOf(1L), repositorio.listarLugares().getOrThrow().map { it.id })
        lugares = listOf(lugar(1), lugar(2))
        assertEquals(listOf(1L), repositorio.listarLugares().getOrThrow().map { it.id })

        repositorio.invalidarCatalogo()

        assertEquals(1L, repositorio.revision.value)
        assertEquals(listOf(1L, 2L), repositorio.listarLugares().getOrThrow().map { it.id })
        assertEquals(2, consultas)
    }

    @Test
    fun unaConsultaAnteriorNoSobrescribeElCatalogoRecargado() = runBlocking {
        val iniciada = CompletableDeferred<Unit>()
        val respuestaAnterior = CompletableDeferred<List<LugarDto>>()
        var consultas = 0
        val repositorio = repositorio {
            consultas++
            if (consultas == 1) {
                iniciada.complete(Unit)
                respuestaAnterior.await()
            } else {
                listOf(lugar(2))
            }
        }
        val anterior = async { repositorio.listarLugares() }
        iniciada.await()
        repositorio.invalidarCatalogo()
        assertEquals(listOf(2L), repositorio.listarLugares().getOrThrow().map { it.id })

        respuestaAnterior.complete(listOf(lugar(1)))
        anterior.await()

        assertEquals(listOf(2L), repositorio.listarLugares().getOrThrow().map { it.id })
        assertEquals(2, consultas)
    }

    private fun repositorio(listar: suspend () -> List<LugarDto>) =
        CatalogoRepository(object : CatalogoApi {
            override suspend fun listarLugares() = Response.success(listar())
            override suspend fun buscarLugares(filtros: Map<String, String>) = Response.success(listar())
            override suspend fun listarProvincias() =
                Response.success(emptyList<com.example.viajando.feature.ubicacion.ProvinciaUbigeo>())
            override suspend fun obtenerLugar(id: Long): Response<LugarDto> =
                error("La prueba solo consulta el catálogo.")
        })

    private fun lugar(id: Long) = LugarDto(
        id = id,
        tipo = "NEGOCIO",
        nombre = "Negocio de prueba",
        categoriaId = null,
        descripcion = null,
        direccion = null,
        zona = null,
        latitud = -15.84,
        longitud = -70.02,
        precioCentimos = null,
        unidadPrecio = null,
        horario = null,
        contacto = null,
        fotoUrl = null,
        responsableId = null,
        estado = "PUBLICADO",
        categoria = null,
        promedio = null,
        totalResenas = null,
    )
}
