package com.example.viajando

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ModoApariencia
import com.example.viajando.ui.theme.ViajandoClaro
import com.example.viajando.ui.theme.ViajandoOscuro
import com.example.viajando.ui.theme.ViajandoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EstiloControlesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun respetaLaJerarquiaEnModoClaro() = verificarControles(ModoApariencia.CLARO)

    @Test
    fun respetaLaJerarquiaEnModoOscuro() = verificarControles(ModoApariencia.OSCURO)

    @Test
    fun reconoceLosNombresDeCategoriasDelCatalogo() {
        val categorias = mapOf(
            "Naturaleza y miradores" to ViajandoCardTipo.NATURALEZA,
            "Historia y cultura" to ViajandoCardTipo.CULTURA,
            "Comida y bebidas" to ViajandoCardTipo.GASTRONOMIA,
            "Hospedaje" to ViajandoCardTipo.ALOJAMIENTO,
            "Transporte y alquiler" to ViajandoCardTipo.MOVILIDAD,
            "Compras y artesanías" to ViajandoCardTipo.COMPRAS,
            "Salud y bienestar" to ViajandoCardTipo.BIENESTAR,
        )
        categorias.forEach { (nombre, tipo) ->
            assertEquals(nombre, tipo, tipoTarjetaServicio(nombre))
        }
    }

    private fun verificarControles(modo: ModoApariencia) {
        val esquema = if (modo == ModoApariencia.CLARO) ViajandoClaro else ViajandoOscuro
        val fondoRosaActivo = lerp(esquema.surface, esquema.secondary, 0.12f)
        val fondoTurquesaActivo = lerp(esquema.surface, esquema.tertiary, 0.12f)
        compose.setContent {
            ViajandoTheme(modo) {
                val foco = LocalFocusManager.current
                var nombre by remember { mutableStateOf("") }
                var distrito by remember { mutableStateOf<String?>(null) }
                Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                    ViajandoButton("Guardar", {}, Modifier.fillMaxWidth().testTag("principal"))
                    ViajandoButton(
                        "Volver", { foco.clearFocus() }, Modifier.fillMaxWidth().testTag("secundario"),
                        estilo = ViajandoButtonEstilo.BORDE,
                    )
                    ViajandoCard(Modifier.fillMaxWidth().testTag("tarjeta")) {
                        ViajandoField(nombre, { nombre = it }, "Nombre", Modifier.fillMaxWidth().testTag("campo"))
                    }
                    ViajandoSelector(
                        etiqueta = "Distrito",
                        indicacion = "Elige",
                        opciones = listOf("Puno", "Acora"),
                        seleccion = distrito,
                        textoOpcion = { it },
                        onSeleccionar = { distrito = it },
                        icono = Icons.Outlined.Place,
                        modifier = Modifier.testTag("selector"),
                        acento = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }

        verificarFondo("principal", esquema.secondaryContainer, arriba = true)
        verificarFondo("secundario", esquema.background, arriba = true)
        verificarFondo("tarjeta", esquema.surfaceContainerLow)
        verificarFondo("campo", esquema.surfaceContainerLow)
        verificarFondo("selector", esquema.background)
        verificarBorde("campo", esquema.secondary)
        verificarBorde("selector", esquema.tertiary)

        compose.onNodeWithTag("campo").performClick()
        verificarFondo("campo", fondoRosaActivo)
        compose.onNodeWithTag("secundario").performClick()
        verificarFondo("campo", esquema.surfaceContainerLow)

        compose.onNodeWithText("Elige").performClick()
        compose.onNodeWithText("Acora").assertIsDisplayed()
        verificarFondo("selector", fondoTurquesaActivo, arriba = true)
        compose.onNodeWithText("Acora").performClick()
        compose.onNodeWithText("Acora").assertIsDisplayed()
        verificarFondo("selector", esquema.background)
        verificarBorde("selector", esquema.tertiary)
    }

    private fun verificarFondo(etiqueta: String, esperado: Color, arriba: Boolean = false) {
        val pixeles = compose.onNodeWithTag(etiqueta).captureToImage().toPixelMap()
        val actual = pixeles[pixeles.width * 4 / 5, if (arriba) pixeles.height / 3 else pixeles.height / 2]
        verificarColor(etiqueta, esperado, actual)
    }

    private fun verificarBorde(etiqueta: String, esperado: Color) {
        val pixeles = compose.onNodeWithTag(etiqueta).captureToImage().toPixelMap()
        verificarColor("borde de $etiqueta", esperado, pixeles[0, pixeles.height / 2])
    }

    private fun verificarColor(etiqueta: String, esperado: Color, actual: Color) {
        assertEquals("$etiqueta, rojo", esperado.red, actual.red, 0.02f)
        assertEquals("$etiqueta, verde", esperado.green, actual.green, 0.02f)
        assertEquals("$etiqueta, azul", esperado.blue, actual.blue, 0.02f)
    }
}
