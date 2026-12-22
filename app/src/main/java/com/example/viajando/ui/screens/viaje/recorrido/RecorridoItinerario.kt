package com.example.viajando.ui.screens.viaje.recorrido

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.viajando.feature.viaje.data.remote.dto.PuntoRutaDto
import com.example.viajando.feature.viaje.data.remote.dto.TramoRutaDto
import com.example.viajando.feature.viaje.data.remote.dto.TrazoRutaDto
import com.example.viajando.feature.viaje.model.ParadaViaje
import com.example.viajando.ui.components.MapaLugares
import com.example.viajando.ui.components.MarcadorMapa
import com.example.viajando.ui.components.TramoMapa
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoDialogo
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.esPuntoVisibleEnGoogleMaps
import com.example.viajando.ui.theme.ViajandoColor
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.MapUiSettings
import java.io.IOException
import kotlinx.coroutines.CancellationException

private const val TRAMOS_POR_CONSULTA = 10
private const val PUERTO_PUNO = "Puerto de Puno, Puno, Perú"

private data class SolicitudTramo(
    val origen: ParadaViaje,
    val destino: ParadaViaje,
    val puntos: TramoRutaDto,
)

@Composable
internal fun EncabezadoDia(dia: Int) {
    val color = colorDelDia(dia)
    Surface(
        shape = MaterialTheme.shapes.small,
        color = lerp(MaterialTheme.colorScheme.surface, color, 0.19f),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(modifier = Modifier.size(8.dp), shape = MaterialTheme.shapes.small, color = color) {}
            Text("Día $dia", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun TarjetaParada(
    parada: ParadaViaje,
    numero: Int,
    onAbrirLugar: ((Long) -> Unit)?,
    detalle: String? = null,
    acciones: (@Composable () -> Unit)? = null,
) {
    val esquema = MaterialTheme.colorScheme
    val acento = colorDelDia(parada.dia)
    ViajandoCard(
        modifier = Modifier.fillMaxWidth(),
        bordePersonalizado = lerp(esquema.outlineVariant, acento, 0.58f),
    ) {
        val abrir = if (onAbrirLugar != null) {
            Modifier.clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button, onClickLabel = "Abrir ficha de ${parada.nombre}") {
                    onAbrirLugar(parada.lugarId)
                }
        } else Modifier
        Row(
            modifier = Modifier.fillMaxWidth().then(abrir).heightIn(min = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = MaterialTheme.shapes.small,
                color = lerp(esquema.surface, acento, 0.23f),
                contentColor = esquema.onSurface,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(numero.toString(), style = MaterialTheme.typography.labelLarge)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(parada.nombre, style = MaterialTheme.typography.titleSmall)
                detalle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = esquema.onSurfaceVariant) }
            }
            if (onAbrirLugar != null) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = acento)
            }
        }
        acciones?.invoke()
    }
}

@Composable
internal fun MapaItinerario(
    paradas: List<ParadaViaje>,
    onAbrirLugar: (Long) -> Unit,
    trazar: (suspend (List<TramoRutaDto>) -> List<TrazoRutaDto>)?,
) {
    if (paradas.isEmpty()) return
    val ciclo by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val colores = paradas.map { it.dia }.distinct().associateWith { colorDelDia(it) }
    val puntos = remember(paradas) { paradas.map { it.posicionMapa() } }
    val marcadores = remember(paradas, puntos, colores) {
        paradas.mapIndexedNotNull { indice, parada ->
            val punto = puntos[indice] ?: return@mapIndexedNotNull null
            MarcadorMapa(parada.lugarId, parada.nombre, punto.latitude, punto.longitude, indice + 1, colores[parada.dia])
        }
    }
    val solicitudes = remember(paradas) {
        paradas.zipWithNext().mapNotNull { (origen, destino) ->
            val desde = origen.puntoRuta() ?: return@mapNotNull null
            val hasta = destino.puntoRuta() ?: return@mapNotNull null
            if (desde == hasta || (desde.muellePuno && hasta.muellePuno)) return@mapNotNull null
            SolicitudTramo(origen, destino, TramoRutaDto(desde, hasta))
        }
    }
    var resultados by remember(solicitudes) { mutableStateOf<List<TrazoRutaDto>>(emptyList()) }
    var consultando by remember(solicitudes) { mutableStateOf(false) }
    var peticion by remember(solicitudes) { mutableIntStateOf(0) }
    var error by remember(solicitudes) { mutableStateOf<String?>(null) }
    var mostrarEnlaces by remember(solicitudes) { mutableStateOf(false) }
    LaunchedEffect(solicitudes, peticion) {
        if (peticion == 0 || trazar == null) return@LaunchedEffect
        try {
            val lote = solicitudes.drop(resultados.size).take(TRAMOS_POR_CONSULTA)
            resultados += trazar(lote.map { it.puntos })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = (e as? IOException)?.message ?: "No se pudo trazar el recorrido."
        } finally {
            consultando = false
        }
    }
    val tramos = remember(resultados, solicitudes, colores) {
        resultados.mapIndexedNotNull { indice, resultado ->
            val linea = resultado.puntos.mapNotNull { punto ->
                val (latitud, longitud) = punto.takeIf { it.size == 2 } ?: return@mapNotNull null
                if (esPuntoVisibleEnGoogleMaps(latitud, longitud)) LatLng(latitud, longitud) else null
            }
            if (linea.size < 2 || linea.size != resultado.puntos.size) null
            else TramoMapa(linea, colores.getValue(solicitudes[indice].destino.dia))
        }
    }
    val controles = remember {
        MapUiSettings(
            scrollGesturesEnabled = false,
            rotationGesturesEnabled = false,
            tiltGesturesEnabled = false,
            mapToolbarEnabled = false,
        )
    }
    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            ViajandoIcono(Icons.Outlined.Map, tamano = 36.dp)
            Text("Mapa del recorrido", style = MaterialTheme.typography.titleMedium)
        }
        if (marcadores.isEmpty()) {
            Text("Las paradas de este itinerario no tienen una ubicación disponible en el mapa.")
        } else {
            Box(Modifier.fillMaxWidth().height(246.dp).clip(MaterialTheme.shapes.medium)) {
                // El mapa nativo se desmonta al salir, incluso si la transición aún dibuja el itinerario.
                if (ciclo.isAtLeast(Lifecycle.State.RESUMED)) {
                    MapaLugares(
                        marcadores = marcadores,
                        onMarcadorClick = onAbrirLugar,
                        modifier = Modifier.matchParentSize(),
                        tramos = tramos,
                        controles = controles,
                        tituloMapa = "Mapa del recorrido",
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                paradas.filterIndexed { index, _ -> puntos[index] != null }.map { it.dia }.distinct()
                    .forEach { dia -> EncabezadoDia(dia) }
            }
            if (paradas.any { it.requiereLancha() }) {
                Text(
                    "Para los Uros y Taquile, el tramo por carretera llega al puerto de Puno. Desde allí el viaje sigue en lancha.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (solicitudes.isNotEmpty()) {
                if (trazar != null && resultados.size < solicitudes.size) {
                    ViajandoButton(
                        texto = if (resultados.isEmpty()) "Trazar por carretera" else "Trazar los siguientes tramos",
                        onClick = {
                            error = null
                            consultando = true
                            peticion++
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !consultando,
                        acento = ViajandoButtonAcento.TURQUESA,
                        icono = Icons.Outlined.Map,
                    )
                }
                if (consultando) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                if (resultados.any { it.noDisponible }) {
                    Text("Algunos tramos no pudieron consultarse.", style = MaterialTheme.typography.bodySmall)
                }
                if (resultados.any { !it.noDisponible && it.puntos.isEmpty() }) {
                    Text("El trazado se interrumpe donde Google Maps no encuentra una conexión vial.", style = MaterialTheme.typography.bodySmall)
                }
                ViajandoButton(
                    "Abrir tramos en Google Maps", onClick = { mostrarEnlaces = true },
                    modifier = Modifier.fillMaxWidth(), estilo = ViajandoButtonEstilo.BORDE,
                    acento = ViajandoButtonAcento.TURQUESA,
                )
            }
            val omitidas = paradas.size - marcadores.size
            if (omitidas > 0) {
                Text(
                    if (omitidas == 1) "Una parada queda fuera del mapa por falta de coordenadas válidas."
                    else "$omitidas paradas quedan fuera del mapa por falta de coordenadas válidas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    if (mostrarEnlaces) EnlacesDeRecorrido(solicitudes, onCerrar = { mostrarEnlaces = false })
}

@Composable
private fun EnlacesDeRecorrido(tramos: List<SolicitudTramo>, onCerrar: () -> Unit) {
    val navegador = LocalUriHandler.current
    var error by remember { mutableStateOf(false) }
    ViajandoDialogo(
        titulo = "Tramos en Google Maps", icono = Icons.Outlined.Map, onCerrar = onCerrar,
        confirmar = { ViajandoButton("Cerrar", onClick = onCerrar) },
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (error) item { Text("No se pudo abrir Google Maps.", color = MaterialTheme.colorScheme.error) }
            items(tramos) { tramo ->
                val origen = if (tramo.puntos.origen.muellePuno) "Puerto de Puno" else tramo.origen.nombre
                val destino = if (tramo.puntos.destino.muellePuno) "Puerto de Puno" else tramo.destino.nombre
                ViajandoButton(
                    "$origen → $destino",
                    onClick = {
                        val enlace = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
                            .appendQueryParameter("api", "1")
                            .appendQueryParameter("origin", tramo.puntos.origen.paraGoogleMaps())
                            .appendQueryParameter("destination", tramo.puntos.destino.paraGoogleMaps())
                            .appendQueryParameter("travelmode", "driving")
                            .build()
                        error = runCatching { navegador.openUri(enlace.toString()) }.isFailure
                    },
                    modifier = Modifier.fillMaxWidth(),
                    estilo = ViajandoButtonEstilo.BORDE,
                )
            }
        }
    }
}

private fun ParadaViaje.requiereLancha(): Boolean =
    nombre.trim().equals("Islas flotantes de los Uros", ignoreCase = true) ||
        nombre.trim().equals("Isla Taquile", ignoreCase = true)

private fun ParadaViaje.puntoRuta(): PuntoRutaDto? =
    posicionMapa()?.let { PuntoRutaDto(it.latitude, it.longitude, requiereLancha()) }

private fun PuntoRutaDto.paraGoogleMaps(): String =
    if (muellePuno) PUERTO_PUNO else "$latitud,$longitud"

private fun ParadaViaje.posicionMapa(): LatLng? {
    val lat = latitud ?: return null
    val lon = longitud ?: return null
    return if (esPuntoVisibleEnGoogleMaps(lat, lon)) LatLng(lat, lon) else null
}

@Composable
private fun colorDelDia(dia: Int): Color {
    val oscuro = MaterialTheme.colorScheme.background == ViajandoColor.FondoOscuro
    return when ((dia.coerceAtLeast(1) - 1) % 5) {
        0 -> if (oscuro) ViajandoColor.TurquesaNoche else ViajandoColor.TurquesaProfundo
        1 -> if (oscuro) ViajandoColor.RosaNoche else ViajandoColor.RosaProfundo
        2 -> if (oscuro) ViajandoColor.DoradoNoche else ViajandoColor.BordeCompras
        3 -> if (oscuro) ViajandoColor.BordeAlojamientoNoche else ViajandoColor.BordeAlojamiento
        else -> if (oscuro) ViajandoColor.BordeMovilidadNoche else ViajandoColor.BordeMovilidad
    }
}
