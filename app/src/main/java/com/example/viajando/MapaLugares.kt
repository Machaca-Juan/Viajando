package com.example.viajando.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

/** Contrato con Viaje: numeroParada solo lo usa el mapa de una agenda. */
data class MarcadorMapa(
    val lugarId: Long,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val numeroParada: Int? = null,
)

private val PUNO = LatLng(-15.8402, -70.0219)

@Composable
fun MapaLugares(
    marcadores: List<MarcadorMapa>,
    onMarcadorClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    miUbicacion: LatLng? = null,
) {
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(PUNO, 13f)
    }
    var cargado by remember { mutableStateOf(false) }

    LaunchedEffect(marcadores, cargado) {
        if (!cargado || marcadores.isEmpty()) return@LaunchedEffect
        val puntos = marcadores.map { LatLng(it.latitud, it.longitud) }
        val cambio = if (puntos.size == 1) {
            CameraUpdateFactory.newLatLngZoom(puntos[0], 15f)
        } else {
            val limites = LatLngBounds.Builder().apply { puntos.forEach { include(it) } }.build()
            CameraUpdateFactory.newLatLngBounds(limites, 120)
        }
        camara.animate(cambio)
    }

    LaunchedEffect(miUbicacion) {
        miUbicacion?.let { camara.animate(CameraUpdateFactory.newLatLngZoom(it, 15f)) }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camara,
            onMapLoaded = { cargado = true },
        ) {
            marcadores.forEach { m ->
                Marker(
                    state = rememberMarkerState(key = "lugar-${m.lugarId}", position = LatLng(m.latitud, m.longitud)),
                    title = m.numeroParada?.let { "$it. ${m.nombre}" } ?: m.nombre,
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ROSE),
                    onClick = {
                        onMarcadorClick(m.lugarId)
                        true
                    },
                )
            }
            miUbicacion?.let {
                Marker(
                    state = rememberMarkerState(key = "yo", position = it),
                    title = "Mi ubicación",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE),
                )
            }
        }
    }
}