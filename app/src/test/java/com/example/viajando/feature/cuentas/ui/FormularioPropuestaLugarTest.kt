package com.example.viajando.feature.cuentas.ui

import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class FormularioPropuestaLugarTest {
    private val categorias = listOf(CategoriaResponse(2, "Cultura"))
    private val formulario = FormularioPropuestaLugar(
        nombre = "Festividad de prueba",
        categoriaId = 2,
        descripcion = "Celebración en la plaza.",
        direccion = "Plaza principal",
        provinciaUbigeo = "2101",
        distritoUbigeo = "210104",
        latitud = "-15,84",
        longitud = "-70,02",
        subtipo = SubtipoPropuesta.FESTIVIDAD,
    )

    @Test
    fun conservaCoordenadasFechasYCreditoElegidos() {
        val propuesta = formulario.copy(
            fechaInicio = "2027-02-02", fechaFin = "2027-02-10", mostrarCredito = true,
        ).solicitud(categorias)

        assertEquals("210104", propuesta.distritoUbigeo)
        assertNull(propuesta.zona)
        assertEquals(-15.84, propuesta.latitud, 0.0)
        assertEquals(-70.02, propuesta.longitud, 0.0)
        assertEquals("2027-02-02", propuesta.fechaInicio)
        assertEquals("2027-02-10", propuesta.fechaFin)
        assertEquals(true, propuesta.mostrarCredito)
    }

    @Test
    fun rechazaFechaFinalAnteriorYOmiteFechasEnAtractivos() {
        val conFechas = formulario.copy(fechaInicio = "2027-02-10", fechaFin = "2027-02-02")
        assertThrows(IllegalArgumentException::class.java) { conFechas.solicitud(categorias) }

        val atractivo = conFechas.copy(subtipo = SubtipoPropuesta.ATRACTIVO_TURISTICO).solicitud(categorias)
        assertNull(atractivo.fechaInicio)
        assertNull(atractivo.fechaFin)
        assertEquals(false, atractivo.mostrarCredito)
    }
}
