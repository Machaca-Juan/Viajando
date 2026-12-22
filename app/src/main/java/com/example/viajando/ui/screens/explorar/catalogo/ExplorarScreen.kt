package com.example.viajando.ui.screens.explorar.catalogo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.R
import com.example.viajando.ui.screens.cuentas.guardados.ControlFavorito
import com.example.viajando.ui.screens.cuentas.guardados.FavoritosViewModel
import com.example.viajando.feature.explorar.model.Lugar
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.feature.ubicacion.UbigeosViewModel
import com.example.viajando.ui.components.ViajandoBotonConBorde
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoButtonEstilo
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoEtiquetaDorada
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoFiltro
import com.example.viajando.ui.components.ViajandoIcono
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.components.tipoTarjetaServicio
import com.example.viajando.ui.theme.ViajandoColor
import com.example.viajando.ui.theme.ViajandoEspacios
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import com.example.viajando.ui.screens.explorar.componentes.FotoLugarConValoracion
import com.example.viajando.ui.screens.explorar.componentes.datosClave
import com.example.viajando.ui.screens.explorar.componentes.etiquetaTipo
import com.example.viajando.ui.screens.explorar.componentes.separarCreditoFoto
import com.example.viajando.ui.screens.explorar.componentes.textoPrecio
import com.example.viajando.ui.screens.explorar.filtros.FiltrosAvanzadosDialog

@Composable
fun ExplorarScreen(
    onPlanificarViaje: () -> Unit,
    onAbrirLugar: (Long) -> Unit,
    onAbrirGrupos: () -> Unit,
    onAbrirMapa: () -> Unit,
    favoritos: FavoritosViewModel? = null,
    onIniciarSesion: () -> Unit = {},
    viewModel: ExplorarViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val estadoFavoritos = favoritos?.estado?.collectAsStateWithLifecycle()
    val lugaresVisibles = estado.visibles
    val enNegocios = estado.tipo == TipoLugar.NEGOCIO
    val acentoCatalogo = if (enNegocios) ViajandoButtonAcento.TURQUESA else ViajandoButtonAcento.ROSA
    var mostrarFiltros by rememberSaveable { mutableStateOf(false) }
    if (mostrarFiltros) {
        val ubicaciones = hiltViewModel<UbigeosViewModel>()
        val ubigeos by ubicaciones.estado.collectAsStateWithLifecycle()
        FiltrosAvanzadosDialog(
            tipoInicial = estado.tipo,
            iniciales = estado.avanzados,
            ubigeos = ubigeos,
            onRecargarUbigeos = ubicaciones::cargar,
            onCerrar = { mostrarFiltros = false },
            onAplicar = { tipo, filtros ->
                viewModel.aplicarFiltros(tipo, filtros)
                mostrarFiltros = false
            },
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ViajandoPageTitle("Viajando", icono = Icons.Outlined.Explore)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            item(key = "portada-explorar") {
                ViajandoCard(contentPadding = PaddingValues(6.dp)) {
                    if (estado.recomendados.isEmpty()) PortadaPuno()
                    else PortadasRecomendadas(estado.recomendados, onAbrirLugar)
                }
            }
            item(key = "controles-explorar") {
                ViajandoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                    ) {
                        AccesoCatalogo(
                            titulo = "Lugares turísticos", ejemplo = "Paisajes, historia y fiestas",
                            icono = Icons.Outlined.Place, seleccionado = estado.tipo == TipoLugar.ATRACTIVO,
                            onClick = { viewModel.onTipo(TipoLugar.ATRACTIVO) }, modifier = Modifier.weight(1f),
                        )
                        AccesoCatalogo(
                            titulo = "Bienes y servicios", ejemplo = "Hospedaje, comida y compras",
                            icono = Icons.Outlined.Storefront, seleccionado = estado.tipo == TipoLugar.NEGOCIO,
                            onClick = { viewModel.onTipo(TipoLugar.NEGOCIO) }, modifier = Modifier.weight(1f),
                            turquesa = true,
                        )
                    }
                    if (estado.tipo != null) {
                        ViajandoFiltro(
                            selected = false,
                            onClick = { viewModel.onTipo(null) },
                            label = { Text("Ver todos los lugares") },
                            dorado = true,
                        )
                    }
                    ViajandoField(
                        value = estado.busqueda,
                        onValueChange = viewModel::onBusqueda,
                        label = "Buscar por nombre, categoría o ubicación",
                        modifier = Modifier.fillMaxWidth(),
                        acentoBorde = MaterialTheme.colorScheme.outline,
                    )
                    FlowRow(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ViajandoBotonConBorde(
                            onClick = { mostrarFiltros = true },
                            icono = Icons.Outlined.Tune,
                            acento = acentoCatalogo,
                        ) { Text("Búsqueda avanzada") }
                        if (estado.avanzados.activo) {
                            ViajandoBotonTexto(onClick = viewModel::limpiarAvanzados) { Text("Quitar filtros") }
                        }
                    }
                    ViajandoButton(
                        texto = "Ver mapa",
                        onClick = onAbrirMapa,
                        icono = Icons.Outlined.Map,
                        acento = ViajandoButtonAcento.TURQUESA,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Box(Modifier.fillMaxWidth().height(2.dp)) {
                        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxSize())
                    }
                    if (estado.tipo != null && estado.categorias.isNotEmpty()) {
                        FilaDeFiltros {
                            FiltroChip("Todas", estado.categoria == null, acentoCatalogo) { viewModel.onCategoria(null) }
                            estado.categorias.forEach { categoria ->
                                FiltroChip(categoria, estado.categoria == categoria, acentoCatalogo) {
                                    viewModel.onCategoria(categoria)
                                }
                            }
                        }
                    }
                }
            }

            (estadoFavoritos?.value?.errorAlGuardar ?: estadoFavoritos?.value?.error)?.let { mensaje ->
                item(key = "error-favoritos") { Text(mensaje, color = MaterialTheme.colorScheme.error) }
            }
            items(lugaresVisibles, key = { it.id }) { lugar ->
                TarjetaLugar(lugar, onClick = { onAbrirLugar(lugar.id) }) {
                    ControlFavorito(lugar, estadoFavoritos?.value, favoritos, onIniciarSesion)
                }
            }

            when {
                estado.error != null -> item {
                    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            estado.error.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                        )
                        ViajandoButton(
                            texto = "Reintentar",
                            onClick = viewModel::cargar,
                            icono = Icons.Outlined.Refresh,
                            estilo = ViajandoButtonEstilo.BORDE,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                !estado.cargando && lugaresVisibles.isEmpty() -> item {
                    ViajandoCard {
                        Text(
                            "No encontramos lugares con esa búsqueda o esos filtros.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

            }

            item { TarjetaProximoViaje(onPlanificarViaje, onAbrirGrupos) }
        }
    }
}

@Composable
private fun AccesoCatalogo(
    titulo: String,
    ejemplo: String,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    turquesa: Boolean = false,
) {
    val esquema = MaterialTheme.colorScheme
    val forma = MaterialTheme.shapes.medium
    val borde = if (turquesa) esquema.tertiary else esquema.secondary
    val fondo = if (turquesa) esquema.tertiaryContainer else esquema.secondaryContainer
    val texto = if (turquesa) esquema.onTertiaryContainer else esquema.onSecondaryContainer
    Surface(
        modifier = modifier.clip(forma).selectable(
            selected = seleccionado, role = Role.RadioButton, onClick = onClick,
        ),
        shape = forma,
        color = if (seleccionado) fondo else lerp(esquema.surface, fondo, 0.55f),
        contentColor = texto,
        border = BorderStroke(if (seleccionado) 2.dp else 1.dp, borde),
    ) {
        Column(
            modifier = Modifier.heightIn(min = 115.dp).padding(ViajandoEspacios.contenido),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icono, contentDescription = null, modifier = Modifier.size(24.dp))
                if (seleccionado) {
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text(ejemplo, style = MaterialTheme.typography.bodySmall)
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
private fun FiltroChip(
    texto: String,
    seleccionado: Boolean,
    acento: ViajandoButtonAcento,
    onClick: () -> Unit,
) {
    ViajandoFiltro(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto) },
        acento = acento,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TarjetaLugar(lugar: Lugar, onClick: () -> Unit, favorito: @Composable () -> Unit) {
    val esNegocio = lugar.tipo == TipoLugar.NEGOCIO
    ViajandoCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClickLabel = "Ver detalle de ${lugar.nombre}", onClick = onClick),
        tipo = tipoTarjetaServicio(
            lugar.categoria,
            if (esNegocio) ViajandoCardTipo.DESTACADA else ViajandoCardTipo.CULTURA,
        ),
        fondoNeutro = true,
    ) {
        FotoLugarConValoracion(lugar, Modifier.fillMaxWidth().height(156.dp), favorito = favorito)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
        ) {
            Text(
                lugar.nombre,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            ViajandoStatusChip(
                lugar.etiquetaTipo(),
                acento = if (esNegocio) ViajandoButtonAcento.TURQUESA else ViajandoButtonAcento.ROSA,
            )
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            listOfNotNull(lugar.categoria, lugar.distrito ?: lugar.zona, lugar.provincia)
                .filter { it.isNotBlank() }.distinct().joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val descripcion = separarCreditoFoto(lugar.descripcion).descripcion
        if (descripcion.isNotBlank()) {
            Text(
                descripcion,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val datos = lugar.datosClave()
        if (datos.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
            ) { datos.forEach { ViajandoStatusChip(it) } }
        }
        ViajandoEtiquetaDorada(lugar.textoPrecio(), Icons.Outlined.Payments)
    }
}

@Composable
private fun TarjetaProximoViaje(onPlanificarViaje: () -> Unit, onAbrirGrupos: () -> Unit) {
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
            icono = Icons.AutoMirrored.Outlined.ArrowForward,
            estilo = ViajandoButtonEstilo.BORDE,
            acento = ViajandoButtonAcento.TURQUESA,
            modifier = Modifier.fillMaxWidth(),
        )
        ViajandoBotonTexto(onClick = onAbrirGrupos, icono = Icons.AutoMirrored.Outlined.ArrowForward) {
            Text("Lugares y ofertas")
        }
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
