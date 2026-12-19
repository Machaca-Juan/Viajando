package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoFiltro
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
internal fun FavoritosScreen(
    viewModel: FavoritosViewModel,
    onAbrirLugar: (Long) -> Unit,
    onVolver: () -> Unit,
    onSesionVencida: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }
    LaunchedEffect(estado.sesionVencida) { if (estado.sesionVencida) onSesionVencida() }
    ListaFavoritos(estado, viewModel::cargar, viewModel::alternar, onAbrirLugar, onVolver)
}

@Composable
internal fun ListaFavoritos(
    estado: EstadoFavoritos,
    onReintentar: () -> Unit,
    onCambiar: (Lugar) -> Unit,
    onAbrirLugar: (Long) -> Unit,
    onVolver: () -> Unit,
) {
    var tipo by rememberSaveable { mutableStateOf<TipoLugar?>(null) }
    val visibles = estado.lugares.filter { tipo == null || it.tipo == tipo }
    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle("Mis favoritos", icono = Icons.Outlined.FavoriteBorder)
        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        LazyColumn(
            contentPadding = PaddingValues(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            item { ViajandoBackButton("Volver al perfil", onVolver) }
            item {
                ViajandoCard(Modifier.fillMaxWidth()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                    ) {
                        ViajandoFiltro(
                            selected = tipo == null,
                            onClick = { tipo = null },
                            label = { Text("Todos") },
                            dorado = true,
                        )
                        ViajandoFiltro(
                            selected = tipo == TipoLugar.ATRACTIVO,
                            onClick = { tipo = TipoLugar.ATRACTIVO },
                            label = { Text("Lugares turísticos") },
                            acento = ViajandoButtonAcento.ROSA,
                            fondoEnReposo = true,
                        )
                        ViajandoFiltro(
                            selected = tipo == TipoLugar.NEGOCIO,
                            onClick = { tipo = TipoLugar.NEGOCIO },
                            label = { Text("Bienes y servicios") },
                            acento = ViajandoButtonAcento.TURQUESA,
                            fondoEnReposo = true,
                        )
                    }
                }
            }
            estado.error?.let { mensaje -> item { ErrorGuardados(mensaje, onReintentar) } }
            estado.errorAlGuardar?.let { mensaje -> item { Text(mensaje, color = MaterialTheme.colorScheme.error) } }
            if (!estado.cargando && estado.error == null && visibles.isEmpty()) {
                item {
                    Text(
                        if (tipo == null) "Guarda lugares y ofertas desde su ficha en Explorar."
                        else "No tienes favoritos de este tipo.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(visibles, key = { it.id }) { lugar ->
                val esNegocio = lugar.tipo == TipoLugar.NEGOCIO
                ViajandoCard(
                    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                        .clickable(onClickLabel = "Ver ${lugar.nombre}") { onAbrirLugar(lugar.id) },
                    tipo = tipoTarjetaServicio(
                        lugar.categoria,
                        if (esNegocio) ViajandoCardTipo.DESTACADA else ViajandoCardTipo.CULTURA,
                    ),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(lugar.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(
                                listOfNotNull(lugar.categoria, lugar.distrito ?: lugar.zona, lugar.provincia)
                                    .filter { it.isNotBlank() }.distinct().joinToString(" · "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        IconButton(
                            onClick = { onCambiar(lugar) },
                            enabled = !estado.cargando && estado.error == null && estado.guardandoId == null,
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = if (esNegocio) MaterialTheme.colorScheme.onTertiaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                        ) {
                            Icon(Icons.Filled.Favorite, "Quitar ${lugar.nombre} de favoritos")
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ControlFavorito(
    lugar: Lugar,
    viewModel: FavoritosViewModel,
    onSesionVencida: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }
    LaunchedEffect(estado.sesionVencida) { if (estado.sesionVencida) onSesionVencida() }
    val marcado = estado.lugares.any { it.id == lugar.id }

    if (estado.error != null) {
        ViajandoBotonTexto(onClick = viewModel::cargar, icono = Icons.Outlined.Refresh) { Text("Reintentar favoritos") }
    } else {
        ViajandoButton(
            texto = when {
                estado.cargando -> "Cargando favorito…"
                estado.guardandoId != null -> "Guardando…"
                marcado -> "Quitar de favoritos"
                else -> "Guardar en favoritos"
            },
            onClick = { viewModel.alternar(lugar) },
            enabled = !estado.cargando && estado.guardandoId == null,
            modifier = Modifier.fillMaxWidth(),
            icono = if (marcado) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            acento = if (lugar.tipo == TipoLugar.NEGOCIO) ViajandoButtonAcento.TURQUESA else ViajandoButtonAcento.ROSA,
            estilo = if (marcado) ViajandoButtonEstilo.BORDE else ViajandoButtonEstilo.PRINCIPAL,
        )
    }
    estado.errorAlGuardar?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
internal fun ErrorGuardados(mensaje: String, onReintentar: () -> Unit) {
    Text(mensaje, color = MaterialTheme.colorScheme.error)
    ViajandoBotonTexto(onClick = onReintentar, modifier = Modifier.padding(top = ViajandoEspacios.minimo)) {
        Text("Reintentar")
    }
}
