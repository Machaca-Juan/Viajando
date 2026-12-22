package com.example.viajando

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.pressBack
import com.example.viajando.ui.components.MapaExpandible
import com.example.viajando.ui.theme.ViajandoTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MapaExpandibleTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun conservaLaCamaraAlCambiarDeTamanoYCerrarConAtras() {
        val inicial = CameraPosition.fromLatLngZoom(LatLng(-15.84, -70.02), 13f)
        val ajustada = CameraPosition.fromLatLngZoom(LatLng(-15.83, -70.01), 16f)
        compose.setContent {
            ViajandoTheme {
                MapaExpandible(
                    "Mapa del recorrido",
                    inicial,
                    Modifier.fillMaxWidth().height(230.dp).testTag("Vista previa"),
                ) { camara, ampliado, _ ->
                    if (ampliado) {
                        Button(onClick = { camara.position = ajustada }) { Text("Mover cámara") }
                    }
                    Text(
                        "Centro ${camara.position.target.latitude} · Zoom ${camara.position.zoom}",
                        modifier = Modifier.padding(top = 60.dp),
                    )
                }
            }
        }

        val botonAmpliar = compose.onNodeWithText("Ampliar mapa")
        val limitesBoton = botonAmpliar.fetchSemanticsNode().boundsInRoot
        val limitesMapa = compose.onNodeWithTag("Vista previa").fetchSemanticsNode().boundsInRoot
        assertTrue(limitesBoton.width < limitesMapa.width)
        assertTrue(limitesBoton.bottom < limitesMapa.center.y)
        botonAmpliar.performClick()
        compose.onNodeWithText("Mapa del recorrido").assertIsDisplayed()
        compose.onNodeWithText("Centro -15.84 · Zoom 13.0").assertIsDisplayed()
        compose.onNodeWithText("Mover cámara").performClick()
        compose.onNodeWithContentDescription("Cerrar mapa").performClick()
        compose.onNodeWithText("Centro -15.83 · Zoom 16.0").assertIsDisplayed()

        compose.onNodeWithText("Ampliar mapa").performClick()
        compose.onNodeWithText("Centro -15.83 · Zoom 16.0").assertIsDisplayed()
        pressBack()
        compose.onNodeWithText("Ampliar mapa").assertIsDisplayed()
        compose.onNodeWithText("Centro -15.83 · Zoom 16.0").assertIsDisplayed()
    }
}
