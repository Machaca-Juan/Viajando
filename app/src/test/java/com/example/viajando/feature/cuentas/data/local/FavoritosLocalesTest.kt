package com.example.viajando.feature.cuentas.data.local

import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritosLocalesTest {
    private val lugar = Lugar(
        id = 4, tipo = TipoLugar.ATRACTIVO, nombre = "Mirador de prueba", descripcion = "",
        categoriaId = 1, categoria = "Miradores", direccion = "", zona = "Puno",
        latitud = -15.84, longitud = -70.02, precioCentimos = null, unidadPrecio = null,
        horario = null, contacto = null, fotoUrl = null, promedio = null, totalResenas = 0,
    )

    @Test
    fun soloSeEnviaElUltimoCambioDelMismoLugar() {
        val quitar = CambioFavorito(lugar, guardar = false)
        val local = FavoritosLocales(listOf(lugar))
            .encolar(CambioFavorito(lugar, guardar = true))
            .encolar(quitar)

        assertEquals(listOf(quitar), local.pendientes)
        assertEquals(emptyList<Lugar>(), local.visibles())
        assertEquals(FavoritosLocales(), local.resolver(quitar, aceptado = true))
    }

    @Test
    fun unRechazoRecuperaLoGuardadoYDejaLosDemasCambiosPendientes() {
        val primero = CambioFavorito(lugar, guardar = true)
        val segundo = CambioFavorito(lugar.copy(id = 5), guardar = true)
        val local = FavoritosLocales().encolar(primero).encolar(segundo)
        val revisado = local.resolver(primero, aceptado = false)

        assertEquals(listOf(segundo), revisado.pendientes)
        assertEquals(listOf(segundo.lugar), revisado.visibles())
    }
}
