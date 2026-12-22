package com.example.viajando.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
internal fun MapaExpandible(
    titulo: String,
    posicionInicial: CameraPosition,
    modifier: Modifier = Modifier,
    mapa: @Composable (CameraPositionState, Boolean, () -> Unit) -> Unit,
) {
    var ampliado by rememberSaveable { mutableStateOf(false) }
    // Maps Compose requiere un estado de cámara distinto para cada vista nativa.
    val camaraPrevia = rememberCameraPositionState { position = posicionInicial }
    val camaraCompleta = rememberCameraPositionState { position = posicionInicial }

    fun abrir() {
        if (ampliado) return
        camaraCompleta.position = camaraPrevia.position
        ampliado = true
    }

    fun cerrar() {
        if (!ampliado) return
        camaraPrevia.position = camaraCompleta.position
        ampliado = false
    }

    // Conserva el espacio de la vista previa debajo del diálogo.
    Box(modifier = modifier) {
        if (!ampliado) {
            mapa(camaraPrevia, false, ::abrir)
            BotonTamanoMapa(
                ampliado = false,
                onClick = ::abrir,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
        }
    }

    if (ampliado) {
        Dialog(
            onDismissRequest = ::cerrar,
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            titulo,
                            modifier = Modifier.weight(1f).semantics { heading() },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(onClick = ::cerrar) {
                            Icon(Icons.Outlined.Close, contentDescription = "Cerrar mapa")
                        }
                    }
                    HorizontalDivider()
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        mapa(camaraCompleta, true, ::cerrar)
                    }
                }
            }
        }
    }
}

@Composable
internal fun BotonTamanoMapa(
    ampliado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ViajandoButton(
        texto = if (ampliado) "Reducir mapa" else "Ampliar mapa",
        onClick = onClick,
        modifier = modifier,
        acento = ViajandoButtonAcento.TURQUESA,
        icono = if (ampliado) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
    )
}
