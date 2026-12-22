package com.example.viajando.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.sinh
import kotlin.math.tan

/** Contrato con Viaje: numeroParada solo lo usa el mapa de una agenda. */
data class MarcadorMapa(
    val lugarId: Long,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val numeroParada: Int? = null,
    val color: Color? = null,
)

data class TramoMapa(val puntos: List<LatLng>, val color: Color)

private val PUNO = LatLng(-15.8402, -70.0219)
private const val ANCHO_MUNDO_DP = 256.0
private const val LIMITE_LATITUD_MAPA = 85.0

internal fun esPuntoVisibleEnGoogleMaps(latitud: Double, longitud: Double): Boolean =
    latitud in -LIMITE_LATITUD_MAPA..LIMITE_LATITUD_MAPA && longitud in -180.0..180.0

@Composable
fun MapaLugares(
    marcadores: List<MarcadorMapa>,
    onMarcadorClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    miUbicacion: LatLng? = null,
    tramos: List<TramoMapa> = emptyList(),
    controles: MapUiSettings = MapUiSettings(),
    tituloMapa: String = "Mapa",
) {
    val posicionInicial = remember { CameraPosition.fromLatLngZoom(PUNO, 13f) }
    val puntosVisibles = remember(marcadores) {
        marcadores.filter { esPuntoVisibleEnGoogleMaps(it.latitud, it.longitud) }
    }
    val puntosEncuadre = remember(puntosVisibles, tramos) {
        puntosVisibles.map { LatLng(it.latitud, it.longitud) } + tramos.flatMap { it.puntos }
    }

    var encuadreAplicado by rememberSaveable(puntosEncuadre, miUbicacion) { mutableStateOf(false) }

    MapaExpandible(tituloMapa, posicionInicial, modifier) { camara, ampliado, alternar ->
        var cargado by remember { mutableStateOf(false) }
        var tamanoMapa by remember { mutableStateOf(IntSize.Zero) }
        val densidad = LocalDensity.current.density
        LaunchedEffect(puntosEncuadre, cargado, tamanoMapa, densidad, miUbicacion) {
            if (encuadreAplicado || !cargado || minOf(tamanoMapa.width, tamanoMapa.height) <= 0) return@LaunchedEffect
            val posicion = when {
                miUbicacion != null -> CameraPosition.fromLatLngZoom(miUbicacion, 15f)
                puntosEncuadre.isEmpty() -> return@LaunchedEffect
                else -> posicionParaPuntos(puntosEncuadre, tamanoMapa, densidad)
            }
            camara.move(CameraUpdateFactory.newCameraPosition(posicion))
            encuadreAplicado = true
        }
        GoogleMap(
            modifier = Modifier.fillMaxSize().onSizeChanged { tamanoMapa = it },
            cameraPositionState = camara,
            uiSettings = if (ampliado) ControlesMapaAmpliado else controles,
            onMapLoaded = { cargado = true },
        ) {
            tramos.forEach { tramo ->
                Polyline(
                    points = tramo.puntos,
                    color = tramo.color,
                    width = 11f,
                    startCap = RoundCap(),
                    endCap = RoundCap(),
                )
            }
            puntosVisibles.forEach { m ->
                key(m.lugarId, m.numeroParada) {
                    val icono = remember(m.color) {
                        val tono = m.color?.let { color ->
                            FloatArray(3).also { android.graphics.Color.colorToHSV(color.toArgb(), it) }[0]
                        } ?: BitmapDescriptorFactory.HUE_ROSE
                        BitmapDescriptorFactory.defaultMarker(tono)
                    }
                    Marker(
                        state = rememberUpdatedMarkerState(position = LatLng(m.latitud, m.longitud)),
                        title = m.numeroParada?.let { "$it. ${m.nombre}" } ?: m.nombre,
                        icon = icono,
                        onClick = {
                            if (ampliado) alternar()
                            onMarcadorClick(m.lugarId)
                            true
                        },
                    )
                }
            }
            miUbicacion?.let {
                Marker(
                    state = rememberUpdatedMarkerState(position = it),
                    title = "Mi ubicación",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE),
                )
            }
        }
    }
}

internal val ControlesMapaAmpliado = MapUiSettings(
    mapToolbarEnabled = false,
    myLocationButtonEnabled = false,
    rotationGesturesEnabled = false,
    tiltGesturesEnabled = false,
    zoomControlsEnabled = true,
)

private fun posicionParaPuntos(
    puntos: List<LatLng>,
    tamano: IntSize,
    densidad: Float,
): CameraPosition {
    val limites = LatLngBounds.Builder().apply {
        puntos.forEach { include(it) }
    }.build()
    val sur = alturaMercator(limites.southwest.latitude)
    val norte = alturaMercator(limites.northeast.latitude)
    val anchoMundo = ((limites.northeast.longitude - limites.southwest.longitude + 360.0) % 360.0) / 360.0
    val altoMundo = norte - sur
    val margen = minOf(120, minOf(tamano.width, tamano.height) / 8)
    val anchoVisible = (tamano.width - 2 * margen) / densidad
    val altoVisible = (tamano.height - 2 * margen) / densidad
    val zoomHorizontal = log2(anchoVisible / (ANCHO_MUNDO_DP * anchoMundo))
    val zoomVertical = log2(altoVisible / (ANCHO_MUNDO_DP * altoMundo))
    val zoom = minOf(zoomHorizontal, zoomVertical).coerceIn(2.0, 15.0).toFloat()
    val centroLatitud = Math.toDegrees(atan(sinh(PI * (sur + norte))))
    return CameraPosition.fromLatLngZoom(LatLng(centroLatitud, limites.center.longitude), zoom)
}

private fun alturaMercator(latitud: Double): Double {
    val angulo = Math.toRadians(latitud)
    return ln(tan(PI / 4 + angulo / 2)) / (2 * PI)
}
