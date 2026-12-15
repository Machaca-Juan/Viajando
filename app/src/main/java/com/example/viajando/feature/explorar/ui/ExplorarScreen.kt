package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.R
import com.example.viajando.feature.explorar.model.EstadoPrecio
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoColor
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal

@Composable
fun ExplorarScreen(
    onPlanificarViaje: () -> Unit,
    viewModel: ExplorarViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Viajando", icono = Icons.Outlined.Explore)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            item { PortadaPuno() }

            item {
                ViajandoField(
                    value = estado.busqueda,
                    onValueChange = viewModel::onBusqueda,
                    label = "Buscar por nombre, categoría o zona",
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                FilaDeFiltros {
                    FiltroChip("Todos", estado.tipo == null) { viewModel.onTipo(null) }
                    FiltroChip("Atractivos", estado.tipo == TipoLugar.ATRACTIVO) {
                        viewModel.onTipo(TipoLugar.ATRACTIVO)
                    }
                    FiltroChip("Negocios", estado.tipo == TipoLugar.NEGOCIO) {
                        viewModel.onTipo(TipoLugar.NEGOCIO)
                    }
                }
            }

            if (estado.categorias.isNotEmpty()) {
                item {
                    FilaDeFiltros {
                        FiltroChip("Todas", estado.categoria == null) { viewModel.onCategoria(null) }
                        estado.categorias.forEach { categoria ->
                            FiltroChip(categoria, estado.categoria == categoria) {
                                viewModel.onCategoria(categoria)
                            }
                        }
                    }
                }
            }

            when {
                estado.cargando -> item {
                    Box(Modifier.fillMaxWidth().padding(ViajandoEspacios.seccion), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                estado.error != null -> item {
                    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            estado.error.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                        )
                        ViajandoButton(
                            texto = "Reintentar",
                            onClick = viewModel::cargar,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                estado.visibles.isEmpty() -> item {
                    Text(
                        "No encontramos lugares con esa búsqueda o esos filtros.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                else -> items(estado.visibles, key = { it.id }) { lugar ->
                    TarjetaLugar(lugar)
                }
            }

            item { TarjetaProximoViaje(onPlanificarViaje) }
        }
    }
}

@Composable
private fun FilaDeFiltros(contenido: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
    ) { contenido() }
}

@Composable
private fun FiltroChip(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    )
}

@Composable
private fun TarjetaLugar(lugar: Lugar) {
    ViajandoCard(
        modifier = Modifier.fillMaxWidth(),
        tipo = tipoTarjetaServicio(lugar.categoria),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
        ) {
            Text(
                lugar.nombre,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            ViajandoStatusChip(if (lugar.tipo == TipoLugar.NEGOCIO) "Negocio" else "Atractivo")
        }
        Text(
            listOf(lugar.categoria, lugar.zona).filter { it.isNotBlank() }.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (lugar.descripcion.isNotBlank()) {
            Text(
                lugar.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(textoPrecio(lugar), style = MaterialTheme.typography.labelLarge)
        lugar.promedio?.let { promedio ->
            Text("★ $promedio (${lugar.totalResenas} reseñas)", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun textoPrecio(lugar: Lugar): String = when (lugar.estadoPrecio) {
    EstadoPrecio.GRATIS -> "Gratis"
    EstadoPrecio.PENDIENTE -> "Precio por confirmar"
    EstadoPrecio.ESTIMADO -> {
        val importe = BigDecimal.valueOf(lugar.precioCentimos ?: 0L, 2).toPlainString()
        val unidad = lugar.unidadPrecio?.lowercase()?.let { " por $it" }.orEmpty()
        "Desde S/ $importe$unidad"
    }
}

@Composable
private fun TarjetaProximoViaje(onPlanificarViaje: () -> Unit) {
    ViajandoCard(
        tipo = ViajandoCardTipo.DESTACADA,
        contentPadding = PaddingValues(ViajandoEspacios.pantalla),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            ViajandoIcono(Icons.Outlined.Map)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
            ) {
                Text("Tu próximo viaje", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Consulta tus itinerarios en un solo lugar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        ViajandoButton(
            texto = "Ir a Mis viajes",
            onClick = onPlanificarViaje,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PortadaPuno() {
    Box(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 228.dp)
            .clip(MaterialTheme.shapes.large)
            .background(ViajandoColor.FondoOscuro),
        contentAlignment = Alignment.BottomStart,
    ) {
        Image(
            painter = painterResource(R.drawable.portada_titicaca),
            contentDescription = "Vista del lago Titicaca desde Puno",
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.36f to Color.Transparent,
                    1f to ViajandoColor.FondoOscuro.copy(alpha = 0.96f),
                )
            )
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
        ) {
            Text(
                "Explora Puno",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                "Lago Titicaca, Perú",
                style = MaterialTheme.typography.bodyMedium,
                color = ViajandoColor.TurquesaSuave,
            )
        }
    }
}