package com.example.viajando

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.ubicacion.DistritoUbigeo
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarResponse
import com.example.viajando.ui.screens.cuentas.propuestas.EstadoPropuestasLugar
import com.example.viajando.ui.screens.cuentas.propuestas.FormularioPropuestaLugar
import com.example.viajando.ui.screens.cuentas.propuestas.ListaPropuestas
import com.example.viajando.ui.screens.cuentas.propuestas.PropuestaLugarFormulario
import com.example.viajando.ui.screens.cuentas.propuestas.SubtipoPropuesta
import com.example.viajando.ui.screens.explorar.catalogo.ExplorarGruposScreen
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProponerLugarTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun formularioSeleccionaFestividadCategoriaYCredito() {
        var formulario by mutableStateOf(FormularioPropuestaLugar())
        var enviada: FormularioPropuestaLugar? = null
        var cancelada = false
        compose.setContent {
            ViajandoTheme {
                PropuestaLugarFormulario(
                    formulario = formulario,
                    categorias = listOf(CategoriaResponse(2, "Cultura")),
                    ubigeos = EstadoUbigeos(provincias = listOf(
                        ProvinciaUbigeo("2101", "Puno", listOf(DistritoUbigeo("210104", "Atuncolla"))),
                        ProvinciaUbigeo("2111", "San Román", listOf(DistritoUbigeo("211101", "Juliaca"))),
                    )),
                    onCambiar = { formulario = it(formulario) },
                    onEnviar = { enviada = formulario },
                    onVolver = { cancelada = true },
                )
            }
        }

        compose.onNode(hasSetTextAction() and hasText("Nombre del lugar"))
            .performScrollTo().performTextReplacement("Fiesta de prueba")
        compose.onNodeWithText("Atractivo turístico").performScrollTo().performClick()
        compose.onNodeWithText("Fiestas y eventos").performClick()
        compose.onNodeWithText("Elegir categoría turística").performScrollTo().performClick()
        compose.onNodeWithText("Cultura").performClick()
        compose.onNode(hasSetTextAction() and hasText("Fecha inicial (AAAA-MM-DD)"))
            .performScrollTo().performTextReplacement("2027-02-02")
        compose.onNodeWithText("Seleccionar provincia").performScrollTo().performClick()
        compose.onNodeWithText("Puno").performClick()
        compose.onNodeWithText("Seleccionar distrito").performScrollTo().performClick()
        compose.onNodeWithText("Atuncolla").performClick()
        compose.onNodeWithText("Puno").performScrollTo().performClick()
        compose.onNodeWithText("San Román").performClick()
        compose.onNodeWithText("Seleccionar distrito").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Juliaca").performClick()
        compose.onNodeWithText("Completar guía (opcional)").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasText("Altitud (m s. n. m.)"))
            .performScrollTo().performTextReplacement("3820")
        compose.onNodeWithText("Agregar actividad").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasText("Actividad 1"))
            .performScrollTo().performTextReplacement("Caminar por la plaza")
        compose.onNodeWithText("Agregar actividad").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasText("Actividad 2"))
            .performScrollTo().performTextReplacement("Visitar la exposición")
        compose.onNodeWithText("Agregar recomendación").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasText("Recomendación 1"))
            .performScrollTo().performTextReplacement("Consultar el horario.")
        compose.onNodeWithText("Mostrar mi nombre cuando se publique").performScrollTo().performClick()
        compose.onNodeWithText("Cancelar").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertTrue(cancelada)
            assertNull(enviada)
        }
        compose.onNodeWithText("Enviar a revisión").performClick()

        compose.runOnIdle {
            val captura = checkNotNull(enviada)
            assertEquals("Fiesta de prueba", captura.nombre)
            assertEquals("2111", captura.provinciaUbigeo)
            assertEquals("211101", captura.distritoUbigeo)
            assertEquals(SubtipoPropuesta.FESTIVIDAD, captura.subtipo)
            assertEquals(2L, captura.categoriaId)
            assertEquals("2027-02-02", captura.fechaInicio)
            assertTrue(captura.mostrarCredito)
            assertEquals("3820", captura.guia.altitudMetros)
            assertEquals(listOf("Caminar por la plaza", "Visitar la exposición"), captura.guia.actividades.map { it.titulo })
            assertEquals(listOf("Consultar el horario."), captura.guia.recomendaciones)
        }
    }

    @Test
    fun ventanaDeExplorarExponeElGrupoDeLaPestanaElegida() {
        compose.setContent {
            ViajandoTheme {
                ExplorarGruposScreen(onVolver = {}) { grupo -> Text("grupo=${grupo.name}") }
            }
        }
        compose.onNodeWithText("grupo=LUGARES").assertIsDisplayed()
        compose.onNodeWithText("Bienes y servicios").performClick()
        compose.onNodeWithText("grupo=OFERTAS").assertIsDisplayed()
    }

    @Test
    fun muestraElEstadoYAbreLaCorreccionDeUnaPropuestaRechazada() {
        val rechazada = PropuestaLugarResponse(
            id = 12, nombre = "Fiesta de prueba", categoriaId = 2, categoria = "Cultura",
            descripcion = "Danzas en la plaza", direccion = "Plaza principal", zona = "Puno",
            latitud = -15.84, longitud = -70.02, subtipo = "FESTIVIDAD",
            fechaInicio = null, fechaFin = null, mostrarCredito = 0, horario = null,
            contacto = null, fotoUrl = null, precioCentimos = null, unidadPrecio = null,
            estado = "RECHAZADO", motivoRechazo = "Aclara la dirección.",
        )
        var idParaEditar: Long? = null
        compose.setContent {
            ViajandoTheme {
                ListaPropuestas(
                    estado = EstadoPropuestasLugar(propuestas = listOf(rechazada)),
                    onVolver = {}, onNueva = {}, onActualizar = {},
                    onEditar = { idParaEditar = it },
                )
            }
        }
        compose.onNodeWithText("Rechazado").assertIsDisplayed()
        compose.onNodeWithText("Aclara la dirección.").assertIsDisplayed()
        compose.onNodeWithText("Corregir propuesta").performClick()
        compose.runOnIdle { assertEquals(12L, idParaEditar) }
    }
}
