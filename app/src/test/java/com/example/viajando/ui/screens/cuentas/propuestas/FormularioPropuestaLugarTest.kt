package com.example.viajando.ui.screens.cuentas.propuestas

import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.GuiaAtractivoDto
import com.example.viajando.feature.cuentas.data.serializarPropuesta
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import com.example.viajando.ui.screens.cuentas.formularios.DatosActividadGuia
import com.example.viajando.ui.screens.cuentas.formularios.DatosGuiaAtractivo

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
    @Test
    fun guardaLaGuiaEnOrdenYOmiteAdjuntosSinCambios() {
        val guia = DatosGuiaAtractivo(
            altitudMetros = "3820",
            temperaturaMinC = "-5",
            temperaturaMaxC = "16",
            actividades = listOf(
                DatosActividadGuia(titulo = " Visitar la plaza "),
                DatosActividadGuia(titulo = "Recorrido", duracionMinutos = "40"),
            ),
            recomendaciones = listOf("Consultar horario.", "Revisar el acceso."),
        )
        val payload = JsonParser.parseString(serializarPropuesta(formulario.copy(guia = guia).solicitud(categorias))).asJsonObject
        val guardada = payload.getAsJsonObject("guia")
        assertEquals(3820, guardada.get("altitudMetros").asInt)
        assertEquals(-5, guardada.get("temperaturaMinC").asInt)
        assertEquals("Visitar la plaza", guardada.getAsJsonArray("actividades")[0].asJsonObject.get("titulo").asString)
        assertEquals("Recorrido", guardada.getAsJsonArray("actividades")[1].asJsonObject.get("titulo").asString)
        assertEquals("Revisar el acceso.", guardada.getAsJsonArray("recomendaciones")[1].asString)
        assertFalse(payload.has("fotoAdjunta"))
        assertFalse(payload.has("quitarFotoAdjunta"))
        assertTrue(payload.get("fechaInicio").isJsonNull)
    }

    @Test
    fun permiteLimpiarUnaGuiaYValidaElRangoYLasActividades() {
        assertFalse(JsonParser.parseString(serializarPropuesta(formulario.solicitud(categorias))).asJsonObject.has("guia"))
        assertEquals(GuiaAtractivoDto(), DatosGuiaAtractivo().solicitud(conservarVacia = true))
        assertThrows(IllegalArgumentException::class.java) {
            DatosGuiaAtractivo(temperaturaMinC = "20", temperaturaMaxC = "10").solicitud(conservarVacia = false)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DatosGuiaAtractivo(actividades = listOf(DatosActividadGuia(descripcion = "Sala principal")))
                .solicitud(conservarVacia = false)
        }
    }

}
