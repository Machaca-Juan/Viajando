package com.example.viajando.ui.screens.explorar.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.ui.screens.cuentas.guardados.ControlFavorito
import com.example.viajando.ui.screens.cuentas.guardados.FavoritosViewModel
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import androidx.compose.ui.unit.dp

internal enum class GrupoExplorar(val titulo: String) {
    LUGARES("Lugares turísticos"),
    OFERTAS("Bienes y servicios"),
}

@Composable
internal fun ExplorarGruposScreen(
    onVolver: () -> Unit,
    // Conecta este contenido a GET /lugares?grupo=<grupo.name> y reutiliza las tarjetas del catálogo.
    contenido: @Composable (GrupoExplorar) -> Unit = {
        Text("Catálogo en preparación.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    },
) {
    var grupo by rememberSaveable { mutableStateOf(GrupoExplorar.LUGARES) }
    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle("Lugares y ofertas")
        Column(
            modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            ViajandoCard(contentPadding = PaddingValues(8.dp)) {
                ViajandoBackButton(texto = "Volver a Explorar", onClick = onVolver)
                PrimaryTabRow(
                    selectedTabIndex = grupo.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    GrupoExplorar.entries.forEach { opcion ->
                        Tab(
                            selected = grupo == opcion,
                            onClick = { grupo = opcion },
                            text = { Text(opcion.titulo) },
                        )
                    }
                }
            }
            contenido(grupo)
        }
    }
}

/** Lista de un grupo: Lugares turísticos = atractivos, Bienes y servicios = negocios. */
@Composable
internal fun ListaGrupo(
    grupo: GrupoExplorar,
    onAbrirLugar: (Long) -> Unit,
    favoritos: FavoritosViewModel?,
    onIniciarSesion: () -> Unit,
    viewModel: ExplorarViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val estadoFavoritos = favoritos?.estado?.collectAsStateWithLifecycle()
    val tipo = if (grupo == GrupoExplorar.LUGARES) TipoLugar.ATRACTIVO else TipoLugar.NEGOCIO
    val lugares = estado.lugares.filter { it.tipo == tipo }
    when {
        estado.cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        estado.error != null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            ViajandoButton(texto = "Reintentar", onClick = viewModel::cargar)
        }
        lugares.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text("Aún no hay lugares en esta sección.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
        ) {
            (estadoFavoritos?.value?.errorAlGuardar ?: estadoFavoritos?.value?.error)?.let { mensaje ->
                item { Text(mensaje, color = MaterialTheme.colorScheme.error) }
            }
            items(lugares, key = { it.id }) { lugar ->
                TarjetaLugar(lugar, onClick = { onAbrirLugar(lugar.id) }) {
                    ControlFavorito(lugar, estadoFavoritos?.value, favoritos, onIniciarSesion)
                }
            }
        }
    }
}
