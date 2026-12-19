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
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarResponse
import com.example.viajando.feature.cuentas.ui.EstadoPropuestasLugar
import com.example.viajando.feature.cuentas.ui.FormularioPropuestaLugar
import com.example.viajando.feature.cuentas.ui.ListaPropuestas
import com.example.viajando.feature.cuentas.ui.PropuestaLugarFormulario
import com.example.viajando.feature.cuentas.ui.SubtipoPropuesta
import com.example.viajando.feature.explorar.ui.ExplorarGruposScreen
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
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
        compose.setContent {
            ViajandoTheme {
                PropuestaLugarFormulario(
                    formulario = formulario,
                    categorias = listOf(CategoriaResponse(2, "Cultura")),
                    onCambiar = { formulario = it(formulario) },
                    onEnviar = { enviada = formulario },
                    onVolver = {},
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
        compose.onNodeWithText("Mostrar mi nombre cuando se publique").performScrollTo().performClick()
        compose.onNodeWithText("Enviar a revisión").performClick()

        compose.runOnIdle {
            val captura = checkNotNull(enviada)
            assertEquals("Fiesta de prueba", captura.nombre)
            assertEquals(SubtipoPropuesta.FESTIVIDAD, captura.subtipo)
            assertEquals(2L, captura.categoriaId)
            assertEquals("2027-02-02", captura.fechaInicio)
            assertTrue(captura.mostrarCredito)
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
