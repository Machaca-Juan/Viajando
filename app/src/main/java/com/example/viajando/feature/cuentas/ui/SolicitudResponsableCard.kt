package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun SolicitudResponsableCard(
    viewModel: SolicitudResponsableViewModel,
    actualizandoPerfil: Boolean,
    onActualizarPerfil: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var motivo by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
        Text("¿Tienes un negocio turístico?", style = MaterialTheme.typography.titleMedium)
        when (val actual = estado) {
            EstadoSolicitudResponsable.Inicial, EstadoSolicitudResponsable.Cargando -> Text("Consultando el estado de tu solicitud…")
            EstadoSolicitudResponsable.Enviando -> Text("Enviando solicitud…")
            is EstadoSolicitudResponsable.Error -> {
                Text(actual.mensaje, color = MaterialTheme.colorScheme.error)
            }
            is EstadoSolicitudResponsable.Lista -> {
                val ultima = actual.solicitudes.maxByOrNull { it.id }
                when (ultima?.estado) {
                    "PENDIENTE" -> {
                        ViajandoStatusChip("Pendiente")
                        Text("El administrador aún está revisando tu solicitud. Puedes volver a consultar su estado aquí.")
                    }
                    "APROBADA" -> {
                        ViajandoStatusChip("Aprobada")
                        Text("Actualiza el estado para comprobar si ya tienes acceso a Mis negocios. Si el acceso fue retirado, puedes enviar otra solicitud.")
                    }
                    "RECHAZADA" -> {
                        ViajandoStatusChip("Rechazada")
                        Text("Puedes explicar mejor tu negocio y enviar una nueva solicitud.")
                    }
                    else -> Text("Solicita acceso al modo negocio para administrar tus fichas.")
                }
                actual.aviso?.let { Text(it) }
                if (ultima?.estado != "PENDIENTE") {
                    OutlinedTextField(
                        value = motivo,
                        onValueChange = { if (it.length <= 600) motivo = it },
                        label = { Text("Cuéntanos sobre tu negocio") },
                        minLines = 2,
                        enabled = !actualizandoPerfil,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ViajandoOutlinedFieldColors(),
                    )
                    ViajandoButton(
                        texto = "Solicitar modo negocio",
                        onClick = { viewModel.solicitar(motivo) },
                        enabled = !actualizandoPerfil && motivo.trim().length >= 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        val consultando = actualizandoPerfil || estado == EstadoSolicitudResponsable.Cargando
        TextButton(
            onClick = {
                onActualizarPerfil()
                viewModel.cargar()
            },
            enabled = !consultando && estado != EstadoSolicitudResponsable.Enviando,
        ) { Text(if (consultando) "Actualizando estado…" else "Actualizar estado") }
    }
}
