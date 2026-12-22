package com.example.viajando

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.BorradorNegocioResponse
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioRequest
import com.example.viajando.ui.screens.cuentas.negocios.EstadoMisNegocios
import com.example.viajando.ui.screens.cuentas.negocios.NegocioFormulario
import com.example.viajando.feature.ubicacion.DistritoUbigeo
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NegocioVistaPreviaTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun reutilizaLosDatosAprobadosYDejaLosCamposRestantesVacios() {
        val borrador = BorradorNegocioResponse(
            solicitudId = 8, nombre = "Café de la solicitud", contacto = "cafe@example.com",
            subtipo = "SERVICIO", categoriaId = 2, distritoUbigeo = "211101", provinciaUbigeo = "2111",
        )
        compose.setContent {
            ViajandoTheme {
                NegocioFormulario(
                    form = EstadoMisNegocios.Formulario(
                        negocio = null, categorias = listOf(CategoriaResponse(2, "Comida y bebidas", admiteServicio = 1)),
                        borrador = borrador, completarBorrador = true,
                    ),
                    onPrepararVistaPrevia = {},
                    onVolverAEditar = {},
                    onConfirmarEnvio = {},
                    onCancelar = {},
                    ubigeos = EstadoUbigeos(provincias = listOf(
                        ProvinciaUbigeo("2111", "San Román", listOf(DistritoUbigeo("211101", "Juliaca"))),
                    )),
                )
            }
        }
        compose.onNodeWithText("Café de la solicitud").assertIsDisplayed()
        compose.onNodeWithText("Comida y bebidas").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Juliaca").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("cafe@example.com").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Horario de atención").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun laVistaPreviaConservaElNombreLaCategoriaYLaUnidadDeCobro() {
        val categorias = listOf(
            CategoriaResponse(1, "Hospedaje", admiteServicio = 1),
            CategoriaResponse(2, "Otro", permitePersonalizada = 1, admiteBien = 1, admiteServicio = 1),
            CategoriaResponse(3, "Productos envasados", admiteBien = 1),
        )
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
                    onPrepararVistaPrevia = { datos ->
                        assertEquals(2L, datos.categoriaId)
                        assertEquals("8", datos.precio)
                        assertEquals("UNIDAD", datos.unidadPrecio)
                        assertEquals("BIEN", datos.subtipo)
                        assertEquals("Accesorios de viaje", datos.categoriaPersonalizada)
                        formulario = formulario.copy(
                            vistaPrevia = ficha.copy(
                                nombre = datos.nombre, categoriaId = checkNotNull(datos.categoriaId),
                                unidadPrecio = datos.unidadPrecio, subtipo = datos.subtipo,
                                categoriaPersonalizada = datos.categoriaPersonalizada,
                            )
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
        compose.onAllNodesWithText("Productos envasados").assertCountEquals(0)
        compose.onNodeWithText("Hospedaje").performClick()
        compose.onNodeWithText("Servicio").performScrollTo().performClick()
        compose.onNodeWithText("Producto").performClick()
        compose.onNodeWithText("Seleccionar categoría").performScrollTo().performClick()
        compose.onAllNodesWithText("Hospedaje").assertCountEquals(0)
        compose.onNodeWithText("Productos envasados").assertIsDisplayed()
        compose.onNodeWithText("Otro").performClick()
        compose.onNode(hasSetTextAction() and hasText("¿Qué producto ofreces?"))
            .performScrollTo().performTextReplacement("Accesorios de viaje")
        compose.onNodeWithText("Ingresa un precio primero").performScrollTo().assertIsNotEnabled()
        compose.onNode(hasSetTextAction() and hasText("Precio en soles (opcional)"))
            .performScrollTo().performTextReplacement("8")
        compose.onNodeWithText("Seleccionar unidad").performScrollTo().performClick()
        compose.onNodeWithText("Por unidad").performClick()
        compose.onNodeWithText("Ver vista previa").performClick()
        compose.onNodeWithText("Mi café").assertIsDisplayed()
        compose.onNodeWithText("Precio: S/ 8.00 por unidad").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, envios) }

        compose.onNodeWithText("Volver a editar").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasText("Mi café")).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Otro").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Por unidad").performScrollTo().assertIsDisplayed()
    }
}
