package com.example.viajando.ui.screens.explorar.detalle

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.ui.components.ControlesMapaAmpliado
import com.example.viajando.ui.components.MapaExpandible
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.esPuntoVisibleEnGoogleMaps
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.delay

@Composable
internal fun UbicacionLugar(lugar: Lugar) {
    var mostrarMapa by rememberSaveable(lugar.id) { mutableStateOf(false) }
    ViajandoCard(modifier = Modifier.fillMaxWidth(), tipo = ViajandoCardTipo.DESTACADA, fondoNeutro = true) {
        TituloFicha("Ubicación", Icons.Outlined.Place)
        lugar.direccion.takeIf { it.isNotBlank() }?.let { Text(it) }
        val zonas = listOf(lugar.zona, lugar.distrito, lugar.provincia)
            .filterNotNull().filter(String::isNotBlank).distinctBy { it.lowercase() }
        if (zonas.isNotEmpty()) {
            Text(zonas.joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (esPuntoVisibleEnGoogleMaps(lugar.latitud, lugar.longitud)) {
            ViajandoButton(
                texto = if (mostrarMapa) "Ocultar mapa" else "Ver ubicación en el mapa",
                onClick = { mostrarMapa = !mostrarMapa },
                modifier = Modifier.fillMaxWidth(),
                estilo = ViajandoButtonEstilo.BORDE,
                acento = ViajandoButtonAcento.TURQUESA,
                icono = Icons.Outlined.Map,
            )
            if (mostrarMapa) VistaUbicacionLugar(lugar)
        } else {
            Text("La ubicación en el mapa está pendiente de revisión.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun VistaUbicacionLugar(lugar: Lugar) {
    val uriHandler = LocalUriHandler.current
    val punto = remember(lugar.latitud, lugar.longitud) { LatLng(lugar.latitud, lugar.longitud) }
    val posicionInicial = remember(punto) { CameraPosition.fromLatLngZoom(punto, 15f) }
    var errorEnlace by remember(punto) { mutableStateOf(false) }
    val controles = remember {
        MapUiSettings(
            compassEnabled = false,
            mapToolbarEnabled = false,
            myLocationButtonEnabled = false,
            rotationGesturesEnabled = false,
            scrollGesturesEnabled = false,
            tiltGesturesEnabled = false,
            zoomControlsEnabled = false,
            zoomGesturesEnabled = false,
        )
    }

    key(punto) {
        MapaExpandible(
            titulo = lugar.nombre,
            posicionInicial = posicionInicial,
            modifier = Modifier.fillMaxWidth().height(232.dp).clip(MaterialTheme.shapes.medium),
        ) { camara, ampliado, alternar ->
            var listo by remember { mutableStateOf(false) }
            var agotoEspera by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(20_000)
                if (!listo) agotoEspera = true
            }
            Box(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = camara,
                    uiSettings = if (ampliado) ControlesMapaAmpliado else controles,
                    onMapClick = { if (!ampliado) alternar() },
                    onMapLoaded = { listo = true },
                ) {
                    Marker(
                        state = rememberUpdatedMarkerState(position = punto),
                        title = lugar.nombre,
                        onClick = {
                            if (!ampliado) alternar()
                            !ampliado
                        },
                    )
                }
                if (!listo && agotoEspera) {
                    Text(
                        "No se pudo cargar el mapa. Puedes abrir la ubicación en Google Maps.",
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
                    )
                } else if (!listo) {
                    CircularProgressIndicator()
                }
            }
        }
    }
    ViajandoButton(
        texto = "Abrir en Google Maps",
        onClick = {
            val enlace = Uri.parse("https://www.google.com/maps/search/").buildUpon()
                .appendQueryParameter("api", "1")
                .appendQueryParameter("query", "${punto.latitude},${punto.longitude}")
                .build()
            errorEnlace = runCatching { uriHandler.openUri(enlace.toString()) }.isFailure
        },
        estilo = ViajandoButtonEstilo.BORDE,
        acento = ViajandoButtonAcento.TURQUESA,
        modifier = Modifier.fillMaxWidth(),
    )
    if (errorEnlace) Text("No se pudo abrir Google Maps.", color = MaterialTheme.colorScheme.error)
}
