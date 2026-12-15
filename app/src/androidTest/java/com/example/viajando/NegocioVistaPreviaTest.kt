package com.example.viajando

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.feature.cuentas.ui.EstadoMisNegocios
import com.example.viajando.feature.cuentas.ui.NegocioFormulario
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NegocioVistaPreviaTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun laVistaPreviaConservaElNombreLaCategoriaYLaUnidadDeCobro() {
        val categorias = listOf(CategoriaResponse(1, "Gastronomía"), CategoriaResponse(2, "Alojamiento"))
        val ficha = NegocioRequest(
            nombre = "",
            categoriaId = 1,
            descripcion = "Café de muestra",
            direccion = "Jr. Demo 12",
            zona = "Puno",
            latitud = -15.8,
            longitud = -70.1,
            precioCentimos = 800,
            unidadPrecio = "CONSUMO",
            horario = "09:00–18:00",
            contacto = "contacto@example.com",
        )
        var formulario by mutableStateOf(EstadoMisNegocios.Formulario(null, categorias))
        var envios = 0

        compose.setContent {
            ViajandoTheme {
                NegocioFormulario(
                    form = formulario,
                    onPrepararVistaPrevia = { nombre, categoriaId, _, _, _, _, _, precio, unidad, _, _, _ ->
                        assertEquals(1L, categoriaId)
                        assertEquals("8", precio)
                        assertEquals("CONSUMO", unidad)
                        formulario = formulario.copy(
                            vistaPrevia = ficha.copy(nombre = nombre, categoriaId = checkNotNull(categoriaId), unidadPrecio = unidad)
                        )
                    },
                    onVolverAEditar = { formulario = formulario.copy(vistaPrevia = null) },
                    onConfirmarEnvio = { envios++ },
                    onCancelar = {},
                )
            }
        }

        compose.onNode(hasSetTextAction() and hasText("Nombre del negocio")).performTextReplacement("Mi café")
        compose.onNodeWithText("Seleccionar categoría").performScrollTo().performClick()
        compose.onNodeWithText("Gastronomía").performClick()
        compose.onNodeWithText("Ingresa un precio primero").performScrollTo().assertIsNotEnabled()
        compose.onNode(hasSetTextAction() and hasText("Precio en soles (opcional)"))
            .performScrollTo().performTextReplacement("8")
        compose.onNodeWithText("Seleccionar unidad").performScrollTo().performClick()
        compose.onNodeWithText("Por consumo").performClick()
        compose.onNodeWithText("Ver vista previa").performClick()
        compose.onNodeWithText("Mi café").assertIsDisplayed()
        compose.onNodeWithText("Precio: S/ 8.00 por consumo").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, envios) }

        compose.onNodeWithText("Volver a editar").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasText("Mi café")).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Gastronomía").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Por consumo").performScrollTo().assertIsDisplayed()
    }
}
