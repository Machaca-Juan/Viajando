package com.example.viajando.ui.screens.cuentas.guardados

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.viaje.data.remote.dto.ItinerarioGuardadoDto
import com.example.viajando.feature.viaje.data.remote.dto.TramoRutaDto
import com.example.viajando.feature.viaje.data.remote.dto.TrazoRutaDto
import com.example.viajando.feature.viaje.model.aParadaViaje
import com.example.viajando.ui.screens.viaje.recorrido.EncabezadoDia
import com.example.viajando.ui.screens.viaje.recorrido.MapaItinerario
import com.example.viajando.ui.screens.viaje.recorrido.TarjetaParada
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun ItinerariosGuardadosScreen(
    viewModel: ItinerariosGuardadosViewModel,
    esDetalle: Boolean,
    onAbrir: (Long) -> Unit,
    onVolver: () -> Unit,
    onSesionVencida: () -> Unit,
    onAbrirLugar: (Long) -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }
    LaunchedEffect(estado.sesionVencida) { if (estado.sesionVencida) onSesionVencida() }
    ContenidoItinerarios(
        estado, esDetalle, viewModel::cargar, onAbrir, onVolver,
        onAbrirLugar = onAbrirLugar, trazar = viewModel::trazarRecorrido,
    )
}

@Composable
internal fun ContenidoItinerarios(
    estado: EstadoItinerariosGuardados,
    esDetalle: Boolean,
    onReintentar: () -> Unit,
    onAbrir: (Long) -> Unit,
    onVolver: () -> Unit,
    hoy: LocalDate = LocalDate.now(ZoneId.of("America/Lima")),
    onAbrirLugar: ((Long) -> Unit)? = null,
    trazar: (suspend (List<TramoRutaDto>) -> List<TrazoRutaDto>)? = null,
) {
    val detalle = estado.detalle
    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle(if (esDetalle) "Itinerario" else "Mis itinerarios", icono = Icons.Outlined.CalendarMonth)
        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(
            contentPadding = PaddingValues(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            item { ViajandoBackButton(if (esDetalle) "Volver a mis itinerarios" else "Volver al perfil", onVolver) }
            estado.error?.let { mensaje -> item { ErrorGuardados(mensaje, onReintentar) } }
            if (!esDetalle && !estado.cargando && estado.error == null && estado.itinerarios.isEmpty()) {
                item { Text("Todavía no tienes itinerarios guardados.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            if (!esDetalle && estado.itinerarios.isNotEmpty()) {
                val (anteriores, otros) = estado.itinerarios.partition { it.yaTermino(hoy) }
                if (otros.isNotEmpty()) {
                    item { TituloHistorial("Próximos y en curso") }
                    items(otros, key = { it.id }) { FilaItinerario(it, onAbrir) }
                }
                if (anteriores.isNotEmpty()) {
                    item { TituloHistorial("Anteriores") }
                    items(anteriores, key = { it.id }) { FilaItinerario(it, onAbrir) }
                }
            }
            if (detalle != null) {
                item {
                    ViajandoCard(Modifier.fillMaxWidth(), tipo = ViajandoCardTipo.DESTACADA) {
                        TituloHistorial(detalle.nombre)
                        Text("${fechaItinerario(detalle.fechaInicio)} · ${diasItinerario(detalle.dias)}")
                        Text("Presupuesto ${soles(detalle.presupuestoCentimos)}")
                        Text("Costo conocido ${soles(detalle.totalConocidoCentimos)}")
                        if (detalle.preciosPendientes > 0) {
                            Text(if (detalle.preciosPendientes == 1) "1 parada sin precio"
                                else "${detalle.preciosPendientes} paradas sin precio")
                        }
                    }
                }
                if (detalle.paradas.isEmpty()) item { Text("Este itinerario no tiene paradas.") }
                val paradas = detalle.paradas.sortedWith(compareBy({ it.dia }, { it.orden }))
                if (onAbrirLugar != null) item { MapaItinerario(paradas.map { it.aParadaViaje() }, onAbrirLugar, trazar) }
                paradas.forEachIndexed { indice, parada ->
                    if (paradas.getOrNull(indice - 1)?.dia != parada.dia) {
                        item(key = "dia-${parada.dia}") { EncabezadoDia(parada.dia) }
                    }
                    item(key = "parada-$indice") {
                        TarjetaParada(parada.aParadaViaje(), indice + 1, onAbrirLugar,
                            detalle = parada.costoCentimos?.let(::soles) ?: "Precio por confirmar")
                    }
                }
            }
        }
    }
}

@Composable
private fun TituloHistorial(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
}

@Composable
private fun FilaItinerario(itinerario: ItinerarioGuardadoDto, onAbrir: (Long) -> Unit) {
    ViajandoCard(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .clickable(onClickLabel = "Ver ${itinerario.nombre}") { onAbrir(itinerario.id) },
        bordePersonalizado = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
    ) {
        Text(itinerario.nombre, style = MaterialTheme.typography.titleMedium)
        Text(
            "${fechaItinerario(itinerario.fechaInicio)} · ${diasItinerario(itinerario.dias)}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun ItinerarioGuardadoDto.yaTermino(hoy: LocalDate): Boolean {
    val inicio = fechaLocal(fechaInicio) ?: return false
    return inicio.plusDays((dias - 1).coerceAtLeast(0).toLong()).isBefore(hoy)
}

private val idiomaViaje = Locale.forLanguageTag("es-PE")
private val formatoFecha = DateTimeFormatter.ofPattern("d MMM yyyy", idiomaViaje)
private fun fechaLocal(valor: String): LocalDate? = runCatching { LocalDate.parse(valor) }.getOrNull()
private fun fechaItinerario(valor: String) = fechaLocal(valor)?.format(formatoFecha) ?: valor
private fun diasItinerario(cantidad: Int) = if (cantidad == 1) "1 día" else "$cantidad días"
private fun soles(centimos: Long): String =
    NumberFormat.getCurrencyInstance(idiomaViaje).format(BigDecimal.valueOf(centimos, 2))
