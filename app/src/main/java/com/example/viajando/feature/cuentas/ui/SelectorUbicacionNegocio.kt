package com.example.viajando.feature.cuentas.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentCallbacks
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.theme.ViajandoEspacios
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView

private const val ESTILO_MAPA = "https://tiles.openfreemap.org/styles/liberty"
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
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            ContenidoSelectorUbicacion(puntoInicial, usarUbicacionAlAbrir, entidad, onCerrar, onConfirmar)
        }
    }
}

@Composable
private fun ContenidoSelectorUbicacion(
    puntoInicial: CoordenadasNegocio?,
    usarUbicacionAlAbrir: Boolean,
    entidad: String,
    onCerrar: () -> Unit,
    onConfirmar: (CoordenadasNegocio) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val centroInicial = puntoInicial ?: centroPuno
    var latitud by rememberSaveable { mutableDoubleStateOf(centroInicial.latitud) }
    var longitud by rememberSaveable { mutableDoubleStateOf(centroInicial.longitud) }
    var zoom by rememberSaveable { mutableDoubleStateOf(if (puntoInicial == null) 14.0 else 17.0) }
    var eligioPunto by rememberSaveable { mutableStateOf(puntoInicial != null) }
    var solicitarAlAbrir by rememberSaveable { mutableStateOf(usarUbicacionAlAbrir) }
    var esperandoUbicacion by remember { mutableStateOf(false) }
    var avisoUbicacion by rememberSaveable { mutableStateOf<String?>(null) }
    var mapa by remember { mutableStateOf<MapLibreMap?>(null) }
    var estadoMapa by remember { mutableStateOf(EstadoMapa.CARGANDO) }
    var moviendoMapa by remember { mutableStateOf(false) }
    var reintentos by remember { mutableIntStateOf(0) }

    fun moverPin(punto: LatLng, acercamiento: Double) {
        latitud = punto.latitude
        longitud = punto.longitude
        zoom = acercamiento
        eligioPunto = true
        mapa?.moveCamera(CameraUpdateFactory.newLatLngZoom(punto, acercamiento))
    }

    fun buscarUbicacion() {
        if (esperandoUbicacion) return
        esperandoUbicacion = true
        avisoUbicacion = null
        scope.launch {
            try {
                val ubicacion = obtenerUbicacionActual(context)
                if (ubicacion == null) {
                    avisoUbicacion = "No pudimos encontrar tu ubicación. Puedes mover el pin o volver a intentarlo."
                } else {
                    moverPin(LatLng(ubicacion.latitude, ubicacion.longitude), 17.0)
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

    LaunchedEffect(mapa, reintentos) {
        mapa?.setStyle(ESTILO_MAPA)
        delay(20_000)
        if (estadoMapa == EstadoMapa.CARGANDO) estadoMapa = EstadoMapa.ERROR
    }

    val vistaMapa = rememberVistaMapa { vista ->
        vista.addOnDidFinishLoadingMapListener { estadoMapa = EstadoMapa.LISTO }
        vista.addOnDidFailLoadingMapListener { estadoMapa = EstadoMapa.ERROR }
        vista.getMapAsync { disponible ->
            disponible.uiSettings.isRotateGesturesEnabled = false
            disponible.uiSettings.isTiltGesturesEnabled = false
            disponible.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitud, longitud), zoom))
            disponible.addOnMapClickListener { punto ->
                if (estadoMapa == EstadoMapa.LISTO) moverPin(punto.wrap(), disponible.cameraPosition.zoom)
                true
            }
            disponible.addOnCameraMoveStartedListener { motivo ->
                moviendoMapa = true
                if (motivo == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE &&
                    estadoMapa == EstadoMapa.LISTO
                ) eligioPunto = true
            }
            disponible.addOnCameraIdleListener {
                val posicion = disponible.cameraPosition
                posicion.target?.wrap()?.let {
                    latitud = it.latitude
                    longitud = it.longitude
                }
                zoom = posicion.zoom
                moviendoMapa = false
            }
            mapa = disponible
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
    ) {
        Text("Ubicación del $entidad", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Toca un punto o mueve el mapa hasta alinear el pin con la ubicación exacta.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            AndroidView(
                factory = { vistaMapa },
                modifier = Modifier.fillMaxSize().semantics { contentDescription = "Mapa del $entidad" },
            )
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
        }
        if (estadoMapa == EstadoMapa.LISTO) {
            Text(creditosMapa, style = MaterialTheme.typography.labelSmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            ViajandoBotonTexto(onClick = { usarMiUbicacion() }, enabled = !esperandoUbicacion) {
                Icon(Icons.Outlined.MyLocation, contentDescription = null)
                Text(
                    if (esperandoUbicacion) "Buscando ubicación…" else "Usar mi ubicación",
                    modifier = Modifier.padding(start = ViajandoEspacios.pequeno),
                )
            }
            if (esperandoUbicacion) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        }
        avisoUbicacion?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        ViajandoButton(
            texto = "Confirmar pin",
            onClick = {
                mapa?.cameraPosition?.target?.wrap()?.let {
                    onConfirmar(CoordenadasNegocio(it.latitude, it.longitude))
                }
            },
            enabled = estadoMapa == EstadoMapa.LISTO && eligioPunto && !moviendoMapa && !esperandoUbicacion,
            modifier = Modifier.fillMaxWidth(),
        )
        ViajandoBotonTexto(onClick = onCerrar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}

private val creditosMapa = buildAnnotatedString {
    withLink(LinkAnnotation.Url("https://openfreemap.org/")) { append("OpenFreeMap") }
    append(" · ")
    withLink(LinkAnnotation.Url("https://openmaptiles.org/")) { append("© OpenMapTiles") }
    append(" · ")
    withLink(LinkAnnotation.Url("https://www.openstreetmap.org/copyright")) { append("© OpenStreetMap") }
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

@Composable
private fun rememberVistaMapa(configurar: (MapView) -> Unit): MapView {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val vista = remember(context, lifecycle) {
        MapLibre.getInstance(context.applicationContext)
        MapView(context, MapLibreMapOptions.createFromAttributes(context).textureMode(true)).apply {
            onCreate(null)
            configurar(this)
        }
    }
    DisposableEffect(vista, lifecycle) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_START -> vista.onStart()
                Lifecycle.Event.ON_RESUME -> vista.onResume()
                Lifecycle.Event.ON_PAUSE -> vista.onPause()
                Lifecycle.Event.ON_STOP -> vista.onStop()
                else -> Unit
            }
        }
        val memoria = object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit
            override fun onLowMemory() = vista.onLowMemory()
        }
        context.registerComponentCallbacks(memoria)
        lifecycle.addObserver(observador)
        onDispose {
            lifecycle.removeObserver(observador)
            context.unregisterComponentCallbacks(memoria)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) vista.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) vista.onStop()
            vista.onDestroy()
        }
    }
    return vista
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
