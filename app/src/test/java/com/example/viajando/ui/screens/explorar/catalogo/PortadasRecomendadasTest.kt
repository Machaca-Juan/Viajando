package com.example.viajando.ui.screens.explorar.catalogo

import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import org.junit.Assert.assertEquals
import org.junit.Test

class PortadasRecomendadasTest {
    @Test
    fun priorizaLosRecomendadosYExcluyeNegociosYLugaresSinFoto() {
        val lugares = listOf(
            lugar(1, "Plaza Mayor de Puno"),
            lugar(2, "Arco Deustua"),
            lugar(3, "Catedral de Puno"),
            lugar(4, "Complejo Arqueologico de Sillustani"),
            lugar(5, "Isla Taquile"),
            lugar(6, "Festividad de la Virgen de la Candelaria"),
            lugar(7, "Islas flotantes de los Uros"),
            lugar(7, "Islas flotantes de los Uros"),
            lugar(8, "Hotel Qelqatani").copy(tipo = TipoLugar.NEGOCIO),
            lugar(9, "Paseo sin foto").copy(fotoUrl = null),
        )

        assertEquals(listOf(7L, 4L, 5L, 3L, 6L), elegirPortadas(lugares).map { it.id })
        assertEquals(listOf(1L), elegirPortadas(listOf(lugares.first(), lugares.last())).map { it.id })
    }

    private fun lugar(id: Long, nombre: String) = Lugar(
        id = id,
        tipo = TipoLugar.ATRACTIVO,
        nombre = nombre,
        descripcion = "",
        categoriaId = 1,
        categoria = "Naturaleza y miradores",
        direccion = "",
        zona = "Puno",
        latitud = -15.84,
        longitud = -70.03,
        precioCentimos = null,
        unidadPrecio = null,
        horario = null,
        contacto = null,
        fotoUrl = "https://example.com/imagen.jpg",
        promedio = null,
        totalResenas = 0,
    )
}
