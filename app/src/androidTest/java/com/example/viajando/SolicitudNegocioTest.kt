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
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudResponse
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.cuentas.data.remote.dto.DatosSolicitudNegocio
import com.example.viajando.ui.screens.cuentas.acceso.EstadoLogin
import com.example.viajando.ui.screens.cuentas.negocios.EstadoSolicitudResponsable
import com.example.viajando.ui.screens.cuentas.acceso.FormularioAcceso
import com.example.viajando.ui.screens.cuentas.negocios.SolicitudNegocioScreen
import com.example.viajando.feature.ubicacion.DistritoUbigeo
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SolicitudNegocioTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun inicioDeSesionDistingueElRegistroPersonalDelRegistroParaNegocio() {
        var destino: String? = null
        compose.setContent {
            ViajandoTheme {
                FormularioAcceso(
                    estado = EstadoLogin.Inicial,
                    correoCuentaCreada = null,
                    onIngresar = { _, _ -> },
                    onCrearCuenta = { destino = "personal" },
                    onCrearCuentaNegocio = { destino = "negocio" },
                )
            }
        }

        compose.onNodeWithText("Crear una cuenta").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("personal", destino) }
        compose.onNodeWithText("Crear cuenta para mi negocio").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("negocio", destino) }
    }

    @Test
    fun solicitaConLosCuatroDatosYQuedaPendienteDeAprobacion() {
        var estado by mutableStateOf(
            EstadoSolicitudResponsable.Lista(
                emptyList(), categorias = listOf(CategoriaResponse(2, "Tours y guías", admiteServicio = 1)),
            ),
        )
        var enviada: DatosSolicitudNegocio? = null
        compose.setContent {
            ViajandoTheme {
                SolicitudNegocioScreen(
                    estado = estado,
                    onEnviar = { datos ->
                        enviada = datos
                        estado = EstadoSolicitudResponsable.Lista(
                            listOf(SolicitudResponse(1, datos.nombre, "PENDIENTE", null)),
                            "Solicitud enviada al administrador.",
                        )
                    },
                    onActualizar = {},
                    onVolver = {},
                    ubigeos = EstadoUbigeos(provincias = listOf(
                        ProvinciaUbigeo("2101", "Provincia de Puno", listOf(DistritoUbigeo("210101", "Puno"))),
                    )),
                    onRecargarUbigeos = {},
                )
            }
        }

        compose.onNodeWithText("Enviar solicitud").performScrollTo().assertIsNotEnabled()
        escribir("Nombre del negocio", "Paseos en Puno")
        compose.onNodeWithText("Seleccionar categoría").performScrollTo().performClick()
        compose.onNodeWithText("Tours y guías").performClick()
        compose.onNodeWithText("Seleccionar provincia").performScrollTo().performClick()
        compose.onNodeWithText("Provincia de Puno").performClick()
        compose.onNodeWithText("Seleccionar distrito").performScrollTo().performClick()
        compose.onNodeWithText("Puno").performClick()
        escribir("Teléfono o correo de contacto", "negocio@example.com")
        compose.onNodeWithText("Enviar solicitud").performScrollTo().performClick()

        compose.runOnIdle {
            assertEquals(
                DatosSolicitudNegocio("Paseos en Puno", "SERVICIO", 2, "210101", "negocio@example.com"),
                enviada,
            )
        }
        compose.onNodeWithText("Pendiente").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Solicitud enviada al administrador.").assertIsDisplayed()
        compose.onNodeWithText("Enviar solicitud").assertDoesNotExist()
    }

    private fun escribir(etiqueta: String, valor: String) {
        compose.onNode(hasSetTextAction() and hasText(etiqueta)).performScrollTo().performTextReplacement(valor)
    }
}
