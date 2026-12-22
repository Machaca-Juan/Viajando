package com.example.viajando.ui.screens.cuentas.propuestas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.cuentas.data.remote.dto.PropuestaLugarResponse
import com.example.viajando.feature.ubicacion.UbigeosViewModel
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.negocios.AvisoFormulario

@Composable
fun PropuestasLugarScreen(viewModel: PropuestasLugarViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val formulario = estado.formulario

    BackHandler(enabled = formulario != null) {
        if (formulario?.enviando == false) viewModel.volverAPropuestas()
    }

    Column(Modifier.fillMaxSize()) {
        if (formulario != null) {
            ViajandoPageTitle(if (formulario.original == null) "Proponer lugar" else "Editar propuesta")
            val ubicaciones = hiltViewModel<UbigeosViewModel>()
            val ubigeos by ubicaciones.estado.collectAsStateWithLifecycle()
            PropuestaLugarFormulario(
                ubigeos = ubigeos,
                onRecargarUbigeos = ubicaciones::cargar,
                formulario = formulario,
                categorias = estado.categorias,
                onCambiar = viewModel::cambiarFormulario,
                onEnviar = viewModel::enviar,
                onVolver = viewModel::volverAPropuestas,
            )
        } else {
            ViajandoPageTitle("Mis propuestas")
            ListaPropuestas(
                estado = estado,
                onVolver = onVolver,
                onNueva = viewModel::nueva,
                onActualizar = viewModel::actualizar,
                onEditar = viewModel::editar,
            )
        }
    }
}

@Composable
internal fun ListaPropuestas(
    estado: EstadoPropuestasLugar,
    onVolver: () -> Unit,
    onNueva: () -> Unit,
    onActualizar: () -> Unit,
    onEditar: (Long) -> Unit,
) {
    if (estado.cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ViajandoBackButton(texto = "Volver al perfil", onClick = onVolver)
                ViajandoBotonTexto(onClick = onActualizar, enabled = !estado.cargando) { Text("Actualizar") }
            }
        }
        estado.aviso?.let { aviso ->
            item { Text(aviso, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        }
        estado.errorLista?.let { error ->
            item { AvisoFormulario(mensaje = error) }
        }
        if (estado.categorias.isNotEmpty()) {
            item {
                ViajandoButton(
                    texto = "Proponer lugar",
                    onClick = onNueva,
                    enabled = !estado.cargando,
                    icono = Icons.Outlined.AddLocationAlt,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (estado.propuestas.isEmpty() && !estado.cargando && estado.errorLista == null) {
            item {
                Text(if (estado.categorias.isEmpty()) "Aún no hay categorías disponibles para proponer lugares."
                    else "Todavía no has propuesto ningún lugar.")
            }
        }
        items(estado.propuestas, key = { it.id }) { propuesta ->
            TarjetaPropuesta(propuesta, habilitada = !estado.cargando, onEditar = { onEditar(propuesta.id) })
        }
    }
}

@Composable
private fun TarjetaPropuesta(propuesta: PropuestaLugarResponse, habilitada: Boolean, onEditar: () -> Unit) {
    ViajandoCard(modifier = Modifier.fillMaxWidth()) {
        Text(propuesta.nombre, style = MaterialTheme.typography.titleMedium)
        Text(
            listOfNotNull(SubtipoPropuesta.deApi(propuesta.subtipo).etiqueta, propuesta.distrito ?: propuesta.zona, propuesta.provincia)
                .distinct().joinToString(" · "),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val estado = when (propuesta.estado) {
            "PUBLICADO" -> "Publicado"
            "RECHAZADO" -> "Rechazado"
            "PENDIENTE" -> "Pendiente de revisión"
            else -> propuesta.estado
        }
        ViajandoStatusChip(estado)
        if (propuesta.estado == "RECHAZADO") {
            propuesta.motivoRechazo?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        if (propuesta.estado == "PENDIENTE" || propuesta.estado == "RECHAZADO") {
            ViajandoBotonTexto(onClick = onEditar, enabled = habilitada) {
                Text(if (propuesta.estado == "RECHAZADO") "Corregir propuesta" else "Editar propuesta")
            }
        }
    }
}
