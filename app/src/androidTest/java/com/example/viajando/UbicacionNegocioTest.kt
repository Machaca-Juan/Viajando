package com.example.viajando

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.platform.app.InstrumentationRegistry
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import com.example.viajando.ui.screens.cuentas.negocios.UbicacionNegocio
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class UbicacionNegocioTest {
    @get:Rule
    val compose = createComposeRule()

    private var latitud by mutableStateOf("")
    private var longitud by mutableStateOf("")

    @Test
    fun usaElGpsSimuladoAlConfirmarElPin() {
        val argumentos = InstrumentationRegistry.getArguments()
        val latitudSimulada = argumentos.getString("latitudSimulada")?.toDoubleOrNull()
        val longitudSimulada = argumentos.getString("longitudSimulada")?.toDoubleOrNull()
        // Esta prueba requiere que el emulador reciba el punto indicado durante la consulta.
        assumeTrue(latitudSimulada != null && longitudSimulada != null)

        mostrarFormulario()
        compose.onNodeWithText("Usar mi ubicación").performClick()
        compose.waitUntil(25_000) {
            compose.onAllNodes(hasText("Confirmar pin") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Confirmar pin").performClick()

        compose.runOnIdle {
            val punto = checkNotNull(CoordenadasNegocio.desdeTexto(latitud, longitud))
            assertEquals(latitudSimulada!!, punto.latitud, 0.0005)
            assertEquals(longitudSimulada!!, punto.longitud, 0.0005)
        }
    }

    @Test
    fun guardaElPuntoSoloAlConfirmarElPin() {
        mostrarFormulario()
        compose.onNodeWithText("Elegir en el mapa").performClick()
        compose.waitUntil(25_000) {
            compose.onAllNodes(hasContentDescription("Pin del negocio")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Confirmar pin").assertIsNotEnabled()
        compose.onNodeWithText("Ampliar mapa").performClick()
        compose.onNodeWithText("Reducir mapa").assertIsDisplayed()
        moverPin()
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("Confirmar pin") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Reducir mapa").performClick()
        compose.onNodeWithText("Confirmar pin").performClick()
        compose.onNodeWithText("Ubicación seleccionada.").assertIsDisplayed()
        var guardado: CoordenadasNegocio? = null
        compose.runOnIdle {
            guardado = CoordenadasNegocio.desdeTexto(latitud, longitud)
            assertNotNull(guardado)
        }

        compose.onNodeWithText("Cambiar punto en el mapa").performClick()
        compose.waitUntil(25_000) {
            compose.onAllNodes(hasContentDescription("Pin del negocio")).fetchSemanticsNodes().isNotEmpty()
        }
        moverPin()
        compose.onNodeWithText("Cancelar").performClick()
        compose.runOnIdle { assertEquals(guardado, CoordenadasNegocio.desdeTexto(latitud, longitud)) }
    }

    @Test
    fun permiteEscribirCoordenadasNegativasConComaEnUbicacionAvanzada() {
        mostrarFormulario()
        val campoLatitud = compose.onNode(hasSetTextAction() and hasText("Latitud (ej. -15.8402)"))
        campoLatitud.assertDoesNotExist()
        compose.onNodeWithText("Ubicación avanzada").performClick()
        campoLatitud.performTextReplacement("-15,84")
        compose.onNode(hasSetTextAction() and hasText("Longitud (ej. -70.0219)"))
            .performTextReplacement("-70,02")
        compose.onNodeWithText("Ubicación seleccionada.").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(CoordenadasNegocio(-15.84, -70.02), CoordenadasNegocio.desdeTexto(latitud, longitud))
        }
    }

    private fun mostrarFormulario() {
        compose.setContent {
            ViajandoTheme {
                UbicacionNegocio(
                    latitud = latitud,
                    longitud = longitud,
                    onLatitud = { latitud = it },
                    onLongitud = { longitud = it },
                    habilitado = true,
                )
            }
        }
    }

    private fun moverPin() {
        compose.onNodeWithContentDescription("Mapa del negocio").performTouchInput {
            click(Offset(width * 0.7f, height * 0.4f))
        }
    }
}
