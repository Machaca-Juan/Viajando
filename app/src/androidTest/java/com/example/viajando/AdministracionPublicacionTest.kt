package com.example.viajando

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.viajando.feature.cuentas.data.remote.dto.NegocioResponse
import com.example.viajando.feature.cuentas.data.remote.dto.SolicitudAdminResponse
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.ui.screens.cuentas.administracion.AdministracionUsuariosScreen
import com.example.viajando.ui.screens.cuentas.administracion.EstadoAdministracionUsuarios
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AdministracionPublicacionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun muestraElAvanceYPermiteReintentarSiFallaLaPublicacion() {
        val ficha = NegocioResponse(
            id = 1,
            nombre = "Negocio de prueba",
            categoriaId = 1,
            descripcion = "Descripción de prueba",
            direccion = "Jr. Demostración 15",
            zona = "Puno",
            latitud = -15.8,
            longitud = -70.1,
            precioCentimos = null,
            unidadPrecio = null,
            horario = null,
            contacto = null,
            fotoUrl = null,
            estado = "PENDIENTE",
            categoria = null,
            tipo = "NEGOCIO",
            responsableId = null,
        )
        var estado by mutableStateOf(
            EstadoAdministracionUsuarios.Lista(usuarios = emptyList(), fichas = listOf(ficha))
        )
        var salioDelModo = false

        compose.setContent {
            ViajandoTheme {
                AdministracionUsuariosScreen(
                    estado = estado,
                    onCambiarRol = {},
                    onResolverSolicitud = { _, _ -> },
                    onResolverFicha = { id, _, _ ->
                        estado = estado.copy(procesandoFichaId = id, aviso = null)
                    },
                    onReintentar = {},
                    onVolver = { salioDelModo = true },
                )
            }
        }

        val lista = compose.onNode(hasScrollToIndexAction())
        lista.performScrollToNode(hasText("Publicar"))
        compose.onNodeWithText("Publicar").performClick()
        compose.onNodeWithText("Actualizando ficha…").assertIsDisplayed()
        lista.performScrollToNode(hasText("Publicar"))
        compose.onNodeWithText("Publicar").assertIsNotEnabled()
        compose.onNodeWithText("Volver al modo viajero").assertIsEnabled()

        compose.runOnIdle {
            estado = estado.copy(procesandoFichaId = null, aviso = "No se pudo actualizar la ficha.")
        }
        compose.onNodeWithText("No se pudo actualizar la ficha.").assertIsDisplayed()
        lista.performScrollToNode(hasText("Publicar"))
        compose.onNodeWithText("Publicar").assertIsEnabled().performClick()

        compose.runOnIdle {
            estado = estado.copy(
                fichas = listOf(ficha.copy(estado = "PUBLICADO")),
                procesandoFichaId = null,
                aviso = "Ficha publicada.",
            )
        }
        compose.onNodeWithText("Ficha publicada.").assertIsDisplayed()
        lista.performScrollToNode(hasText("Publicado"))
        compose.onNodeWithText("Publicado").assertIsDisplayed()
        compose.onNodeWithText("Volver al modo viajero").performClick()
        compose.runOnIdle { assertTrue(salioDelModo) }
    }

    @Test
    fun elAltaDeUnResponsableSeApruebaDesdeLaSolicitud() {
        val viajera = Usuario(2, "Viajera de prueba", "viajera@example.com", Rol.USUARIO)
        val datos = "Negocio: Paseos en Puno\nTipo: Turismo\nDistrito: Puno\nContacto: negocio@example.com"
        var solicitudAprobada: Long? = null
        compose.setContent {
            ViajandoTheme {
                AdministracionUsuariosScreen(
                    estado = EstadoAdministracionUsuarios.Lista(
                        usuarios = listOf(viajera),
                        solicitudes = listOf(
                            SolicitudAdminResponse(8, viajera.id, datos, "PENDIENTE", null, viajera.nombre, viajera.correo),
                        ),
                    ),
                    onCambiarRol = { error("El alta debe pasar por la solicitud") },
                    onResolverSolicitud = { id, aprobada -> if (aprobada) solicitudAprobada = id },
                    onResolverFicha = { _, _, _ -> },
                    onReintentar = {},
                    onVolver = {},
                )
            }
        }

        val lista = compose.onNode(hasScrollToIndexAction())
        lista.performScrollToNode(hasText(datos))
        compose.onNodeWithText(datos).assertIsDisplayed()
        lista.performScrollToNode(hasText("Aprobar"))
        compose.onNodeWithText("Aprobar").performClick()
        compose.runOnIdle { assertEquals(8L, solicitudAprobada) }
        lista.performScrollToNode(hasText("Usuarios"))
        compose.onNodeWithText("Hacer responsable").assertDoesNotExist()
    }
}
