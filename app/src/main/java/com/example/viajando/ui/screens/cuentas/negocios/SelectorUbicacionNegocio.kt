package com.example.viajando.ui.screens.cuentas.negocios

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import com.example.viajando.ui.components.BotonTamanoMapa
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.esPuntoVisibleEnGoogleMaps
import com.example.viajando.ui.theme.ViajandoEspacios
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val PRECISION_PIN_METROS = 50f
private val centroPuno = CoordenadasNegocio(-15.8402, -70.0219)
internal val permisosUbicacion = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

private enum class EstadoMapa { CARGANDO, LISTO, ERROR }

@Composable
internal fun SelectorUbicacionNegocio(
    puntoInicial: CoordenadasNegocio?,
    usarUbicacionAlAbrir: Boolean,
    entidad: String,
    onCerrar: () -> Unit,
    onConfirmar: (CoordenadasNegocio) -> Unit,
) {
    var mapaAmpliado by rememberSaveable { mutableStateOf(false) }
    Dialog(
        onDismissRequest = { if (mapaAmpliado) mapaAmpliado = false else onCerrar() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            ContenidoSelectorUbicacion(
                puntoInicial = puntoInicial,
                usarUbicacionAlAbrir = usarUbicacionAlAbrir,
                entidad = entidad,
                mapaAmpliado = mapaAmpliado,
                onAlternarMapa = { mapaAmpliado = !mapaAmpliado },
                onCerrar = onCerrar,
                onConfirmar = onConfirmar,
            )
        }
    }
}

@Composable
private fun ContenidoSelectorUbicacion(
    puntoInicial: CoordenadasNegocio?,
    usarUbicacionAlAbrir: Boolean,
    entidad: String,
    mapaAmpliado: Boolean,
    onAlternarMapa: () -> Unit,
    onCerrar: () -> Unit,
    onConfirmar: (CoordenadasNegocio) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val puntoGuardado = puntoInicial?.takeIf { esPuntoVisibleEnGoogleMaps(it.latitud, it.longitud) }
    val centroInicial = puntoGuardado ?: centroPuno
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(centroInicial.latitud, centroInicial.longitud),
            if (puntoGuardado == null) 14f else 17f,
        )
    }
    var eligioPunto by rememberSaveable { mutableStateOf(puntoGuardado != null) }
    var solicitarAlAbrir by rememberSaveable { mutableStateOf(usarUbicacionAlAbrir) }
    var esperandoUbicacion by remember { mutableStateOf(false) }
    var avisoUbicacion by rememberSaveable { mutableStateOf<String?>(null) }
    var estadoMapa by remember { mutableStateOf(EstadoMapa.CARGANDO) }
    var reintentos by remember { mutableIntStateOf(0) }
    val controlesMapa = remember(mapaAmpliado) {
        MapUiSettings(
            mapToolbarEnabled = false,
            myLocationButtonEnabled = false,
            rotationGesturesEnabled = false,
            tiltGesturesEnabled = false,
            zoomControlsEnabled = mapaAmpliado,
        )
    }

    fun moverPin(punto: LatLng, acercamiento: Float) {
        eligioPunto = true
        camara.position = CameraPosition.fromLatLngZoom(punto, acercamiento)
    }

    fun buscarUbicacion() {
        if (esperandoUbicacion) return
        esperandoUbicacion = true
        avisoUbicacion = null
        scope.launch {
            try {
                val ubicacion = obtenerUbicacionActual(context)
                if (ubicacion == null || !esPuntoVisibleEnGoogleMaps(ubicacion.latitude, ubicacion.longitude)) {
                    avisoUbicacion = "No pudimos encontrar tu ubicación. Puedes mover el pin o volver a intentarlo."
                } else {
                    moverPin(LatLng(ubicacion.latitude, ubicacion.longitude), 17f)
                    if (!context.tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION) ||
                        ubicacion.precision() > PRECISION_PIN_METROS
                    ) {
                        avisoUbicacion = "Ubicación aproximada. Ajusta el pin al punto exacto."
                    }
                }
            } catch (_: SecurityException) {
                avisoUbicacion = "Activa el permiso de ubicación o selecciona el punto en el mapa."
            } catch (_: IllegalArgumentException) {
                avisoUbicacion = "La ubicación del dispositivo no está disponible. Puedes mover el pin."
            } finally {
                esperandoUbicacion = false
            }
        }
    }

    val solicitarPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permisos ->
        if (permisos.values.any { it }) buscarUbicacion()
        else avisoUbicacion = "Puedes elegir el punto en el mapa sin dar permiso de ubicación."
    }

    fun usarMiUbicacion() {
        avisoUbicacion = null
        if (permisosUbicacion.any { context.tienePermiso(it) }) buscarUbicacion()
        else solicitarPermiso.launch(permisosUbicacion)
    }

    LaunchedEffect(solicitarAlAbrir) {
        if (solicitarAlAbrir) {
            solicitarAlAbrir = false
            usarMiUbicacion()
        }
    }

    LaunchedEffect(reintentos) {
        delay(20_000)
        if (estadoMapa == EstadoMapa.CARGANDO) estadoMapa = EstadoMapa.ERROR
    }
    LaunchedEffect(camara) {
        snapshotFlow {
            estadoMapa == EstadoMapa.LISTO && camara.isMoving &&
                camara.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE
        }.collect { gesto -> if (gesto) eligioPunto = true }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Ubicación del $entidad",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (mapaAmpliado) {
                IconButton(onClick = ::usarMiUbicacion, enabled = !esperandoUbicacion) {
                    if (esperandoUbicacion) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.MyLocation, contentDescription = "Usar mi ubicación")
                    }
                }
            }
        }
        if (!mapaAmpliado) {
            Text(
                "Toca un punto o mueve el mapa hasta alinear el pin con la ubicación exacta.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.fillMaxSize().semantics { contentDescription = "Mapa del $entidad" }) {
                key(reintentos) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = camara,
                        uiSettings = controlesMapa,
                        onMapLoaded = { estadoMapa = EstadoMapa.LISTO },
                        onMapClick = { punto ->
                            if (estadoMapa == EstadoMapa.LISTO) moverPin(punto, camara.position.zoom)
                        },
                    )
                }
            }
            when (estadoMapa) {
                EstadoMapa.CARGANDO -> CircularProgressIndicator()
                EstadoMapa.ERROR -> Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column(
                        modifier = Modifier.padding(ViajandoEspacios.pantalla),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "No se pudo cargar el mapa. Revisa tu conexión o usa Ubicación avanzada en el formulario.",
                            textAlign = TextAlign.Center,
                        )
                        ViajandoBotonTexto(onClick = {
                            estadoMapa = EstadoMapa.CARGANDO
                            reintentos++
                        }) {
                            Text("Reintentar mapa")
                        }
                    }
                }
                EstadoMapa.LISTO -> PinCentrado(entidad)
            }
            BotonTamanoMapa(
                ampliado = mapaAmpliado,
                onClick = onAlternarMapa,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
        }
        if (!mapaAmpliado) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ViajandoBotonTexto(onClick = ::usarMiUbicacion, enabled = !esperandoUbicacion) {
                    Icon(Icons.Outlined.MyLocation, contentDescription = null)
                    Text(
                        if (esperandoUbicacion) "Buscando ubicación…" else "Usar mi ubicación",
                        modifier = Modifier.padding(start = ViajandoEspacios.pequeno),
                    )
                }
                if (esperandoUbicacion) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            }
        }
        avisoUbicacion?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        ViajandoButton(
            texto = "Confirmar pin",
            onClick = {
                val punto = camara.position.target
                onConfirmar(CoordenadasNegocio(punto.latitude, punto.longitude))
            },
            enabled = estadoMapa == EstadoMapa.LISTO && eligioPunto && !camara.isMoving && !esperandoUbicacion,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!mapaAmpliado) {
            ViajandoBotonTexto(onClick = onCerrar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
        }
    }
}

@Composable
private fun PinCentrado(entidad: String) {
    val colorPin = MaterialTheme.colorScheme.secondary
    val colorCentro = MaterialTheme.colorScheme.onSecondaryContainer
    Canvas(
        Modifier.size(32.dp).offset(y = (-16).dp)
            .semantics { contentDescription = "Pin del $entidad" }
    ) {
        val figura = Path().apply {
            moveTo(center.x, size.height)
            cubicTo(size.width * 0.09f, size.height * 0.57f, 0f, size.height * 0.32f, size.width * 0.22f, size.height * 0.13f)
            cubicTo(size.width * 0.36f, 0f, size.width * 0.64f, 0f, size.width * 0.78f, size.height * 0.13f)
            cubicTo(size.width, size.height * 0.32f, size.width * 0.91f, size.height * 0.57f, center.x, size.height)
            close()
        }
        drawPath(figura, colorPin)
        drawPath(figura, Color.White, style = Stroke(2.dp.toPx()))
        drawCircle(colorCentro, radius = 4.dp.toPx(), center = center.copy(y = size.height * 0.35f))
    }
}

internal fun Context.tienePermiso(permiso: String): Boolean =
    ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
internal suspend fun obtenerUbicacionActual(context: Context): Location? {
    if (permisosUbicacion.none { context.tienePermiso(it) }) throw SecurityException()
    val sistema = context.getSystemService(LocationManager::class.java) ?: return null
    val puedeUsarGps = context.tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)
    val proveedores = buildList {
        if (puedeUsarGps) add(LocationManager.GPS_PROVIDER)
        add(LocationManager.FUSED_PROVIDER)
        add(LocationManager.NETWORK_PROVIDER)
    }.filter(sistema::isProviderEnabled)
    if (proveedores.isEmpty()) return null

    // Un proveedor habilitado puede no entregar ubicaciones, como el combinado en algunos emuladores.
    var mejor: Location? = null
    withTimeoutOrNull(12_000) {
        coroutineScope {
            val respuestas = Channel<Location?>(proveedores.size)
            val solicitudes = proveedores.map { proveedor ->
                launch {
                    val lectura = try {
                        sistema.leerUbicacion(proveedor, context.mainExecutor)
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                    respuestas.send(lectura)
                }
            }
            try {
                repeat(proveedores.size) {
                    val candidata = respuestas.receive() ?: return@repeat
                    val anterior = mejor
                    if (anterior == null || candidata.precision() < anterior.precision()) mejor = candidata
                    if (!puedeUsarGps || candidata.precision() <= PRECISION_PIN_METROS) return@coroutineScope
                }
            } finally {
                solicitudes.forEach { it.cancel() }
            }
        }
    }
    return mejor
}

private fun Location.precision(): Float = if (hasAccuracy()) accuracy else Float.POSITIVE_INFINITY

@SuppressLint("MissingPermission")
private suspend fun LocationManager.leerUbicacion(proveedor: String, executor: Executor): Location? =
    suspendCancellableCoroutine { continuacion ->
        val cancelar = CancellationSignal()
        continuacion.invokeOnCancellation { cancelar.cancel() }
        getCurrentLocation(proveedor, cancelar, executor) { continuacion.resume(it) }
    }
