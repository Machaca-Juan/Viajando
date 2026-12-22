package com.example.viajando

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.viajando.ui.screens.cuentas.guardados.ContenidoItinerarios
import com.example.viajando.ui.screens.cuentas.guardados.EstadoFavoritos
import com.example.viajando.ui.screens.cuentas.guardados.EstadoItinerariosGuardados
import com.example.viajando.ui.screens.cuentas.acceso.EstadoLogin
import com.example.viajando.ui.screens.cuentas.acceso.EstadoRegistro
import com.example.viajando.ui.screens.cuentas.acceso.FormularioAcceso
import com.example.viajando.ui.screens.cuentas.guardados.ListaFavoritos
import com.example.viajando.ui.screens.cuentas.acceso.RegistroScreen
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.feature.viaje.data.remote.dto.DetalleItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.ItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.ParadaGuardadaDto
import com.example.viajando.ui.theme.ViajandoTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CuentaGuardadosTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun filtraAbreYRetiraFavoritos() {
        val mirador = lugar(1, "Mirador", TipoLugar.ATRACTIVO)
        val cafeteria = lugar(2, "Cafetería", TipoLugar.NEGOCIO)
        var estado by mutableStateOf(EstadoFavoritos(lugares = listOf(mirador, cafeteria), cargando = false))
        var abierto: Long? = null
        compose.setContent {
            ViajandoTheme {
                ListaFavoritos(
                    estado = estado,
                    onReintentar = {},
                    onCambiar = { lugar -> estado = estado.copy(lugares = estado.lugares - lugar) },
                    onAbrirLugar = { abierto = it },
                    onVolver = {},
                )
            }
        }
        compose.onNodeWithText("Bienes y servicios").performClick()
        compose.onNodeWithText("Mirador").assertDoesNotExist()
        compose.onNodeWithText("Cafetería").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(2L, abierto) }
        compose.onNodeWithContentDescription("Quitar Cafetería de favoritos").performClick()
        compose.onNodeWithText("No tienes favoritos de este tipo.").assertIsDisplayed()
    }

    @Test
    fun unItinerarioAnteriorAbreSuAgenda() {
        var detalle by mutableStateOf<DetalleItinerarioGuardadoDto?>(null)
        var paradaAbierta: Long? = null
        val anterior = ItinerarioGuardadoDto(1, "Paseo por Puno", "2026-12-17", 2, 8000)
        compose.setContent {
            ViajandoTheme {
                ContenidoItinerarios(
                    estado = EstadoItinerariosGuardados(itinerarios = listOf(anterior), detalle = detalle, cargando = false),
                    esDetalle = detalle != null,
                    onReintentar = {},
                    onAbrir = { id ->
                        detalle = DetalleItinerarioGuardadoDto(id, anterior.nombre, anterior.fechaInicio, 2, 8000,
                            listOf(ParadaGuardadaDto(2, 1, 3, "Mirador", null)), 0, 1)
                    },
                    onVolver = {},
                    hoy = LocalDate.of(2026, 12, 19),
                    onAbrirLugar = { paradaAbierta = it },
                )
            }
        }
        compose.onNodeWithText("Anteriores").assertIsDisplayed()
        compose.onNodeWithText("Paseo por Puno").performClick()
        compose.onNodeWithText("Día 2").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Mirador").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(3L, paradaAbierta) }
        compose.onNodeWithText("Precio por confirmar").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun elAccesoOmiteElCodigoYConservaElCorreoDeUnaCuentaCreada() {
        var enRegistro by mutableStateOf(true)
        compose.setContent {
            ViajandoTheme {
                if (enRegistro) {
                    RegistroScreen(EstadoRegistro.CuentaCreada("viajera@example.com", null)) { _, _, _, _ -> }
                } else {
                    FormularioAcceso(EstadoLogin.Inicial, "viajera@example.com", { _, _ -> }, {}, {})
                }
            }
        }
        compose.onNodeWithText("Código de recuperación").assertDoesNotExist()
        compose.onNodeWithText("Continuar a Explorar").assertDoesNotExist()
        compose.runOnIdle { enRegistro = false }
        compose.onNodeWithText("viajera@example.com").assertIsDisplayed()
        compose.onNodeWithText("Olvidé mi contraseña").assertDoesNotExist()
        compose.onNodeWithText("Iniciar sesión").assertIsNotEnabled()
    }

    private fun lugar(id: Long, nombre: String, tipo: TipoLugar) = Lugar(
        id = id, tipo = tipo, nombre = nombre, descripcion = "", categoriaId = 1,
        categoria = "Turismo", direccion = "", zona = "Puno", latitud = -15.84, longitud = -70.02,
        precioCentimos = null, unidadPrecio = null, horario = null, contacto = null, fotoUrl = null,
        promedio = null, totalResenas = 0,
    )
}
