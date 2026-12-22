package com.example.viajando

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.screens.explorar.filtros.FiltrosAvanzados
import com.example.viajando.ui.screens.explorar.filtros.FiltrosAvanzadosDialog
import com.example.viajando.feature.ubicacion.DistritoUbigeo
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.ProvinciaUbigeo
import com.example.viajando.ui.theme.ViajandoTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BusquedaAvanzadaTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun distinguePrecioDeOfertasYFechasDeFiestasYCapturaLaUbicacion() {
        var captura: Pair<TipoLugar?, FiltrosAvanzados>? = null
        compose.setContent {
            ViajandoTheme {
                FiltrosAvanzadosDialog(
                    tipoInicial = TipoLugar.NEGOCIO,
                    iniciales = FiltrosAvanzados(),
                    ubigeos = EstadoUbigeos(provincias = listOf(
                        ProvinciaUbigeo("2111", "San Román", listOf(DistritoUbigeo("211101", "Juliaca"))),
                    )),
                    onRecargarUbigeos = {},
                    onCerrar = {},
                    onAplicar = { tipo, filtros -> captura = tipo to filtros },
                )
            }
        }
        compose.onNodeWithText("Fiestas en los próximos 30 días").assertDoesNotExist()
        compose.onNode(hasSetTextAction() and hasText("Desde S/"))
            .performScrollTo().performTextReplacement("25,50")
        compose.onNodeWithText("Todas las provincias").performScrollTo().performClick()
        compose.onNodeWithText("San Román").performClick()
        compose.onNodeWithText("Todos los distritos").performScrollTo().performClick()
        compose.onNodeWithText("Juliaca").performClick()
        compose.onNodeWithText("Aplicar filtros").performClick()
        compose.runOnIdle {
            val (tipo, filtros) = checkNotNull(captura)
            assertEquals(TipoLugar.NEGOCIO, tipo)
            assertEquals("211101", filtros.distritoUbigeo)
            assertEquals(2550, filtros.precioMinCentimos)
        }

        compose.onNodeWithText("Bienes y servicios").performScrollTo().performClick()
        compose.onNodeWithText("Lugares turísticos").performClick()
        compose.onNodeWithText("Desde S/").assertDoesNotExist()
        compose.onNodeWithText("Fiestas en los próximos 30 días").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Aplicar filtros").performClick()
        compose.runOnIdle {
            val (tipo, filtros) = checkNotNull(captura)
            assertEquals(TipoLugar.ATRACTIVO, tipo)
            val params = filtros.parametros(tipo, LocalDate.of(2026, 12, 19))
            assertEquals("2026-12-19", params["fechaDesde"])
            assertEquals("2027-01-17", params["fechaHasta"])
            assertEquals(null, params["precioMinCentimos"])
        }
    }
}
