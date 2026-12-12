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
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun SolicitudResponsableCard(viewModel: SolicitudResponsableViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var motivo by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
        Text("¿Tienes un negocio turístico?", style = MaterialTheme.typography.titleMedium)
        when (val actual = estado) {
            EstadoSolicitudResponsable.Inicial, EstadoSolicitudResponsable.Cargando -> Text("Consultando el estado de tu solicitud…")
            EstadoSolicitudResponsable.Enviando -> Text("Enviando solicitud…")
            is EstadoSolicitudResponsable.Error -> {
                Text(actual.mensaje, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::cargar) { Text("Volver a consultar") }
            }
            is EstadoSolicitudResponsable.Lista -> {
                val pendiente = actual.solicitudes.firstOrNull { it.estado == "PENDIENTE" }
                if (pendiente != null) {
                    Text("Tu solicitud está pendiente de revisión por el administrador.")
                } else {
                    actual.solicitudes.firstOrNull()?.let { ultima ->
                        Text(if (ultima.estado == "APROBADA") "Tu solicitud fue aprobada. Cierra sesión y vuelve a ingresar para actualizar tu acceso."
                        else if (ultima.estado == "RECHAZADA") "Tu última solicitud fue rechazada. Puedes enviar una nueva solicitud."
                        else "Aún no tienes solicitudes.")
                    } ?: Text("Solicita que el administrador habilite el modo negocio para tu cuenta.")
                    OutlinedTextField(
                        value = motivo,
                        onValueChange = { if (it.length <= 600) motivo = it },
                        label = { Text("Cuéntanos sobre tu negocio") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ViajandoOutlinedFieldColors(),
                    )
                    actual.aviso?.let { Text(it) }
                    ViajandoButton(
                        texto = "Solicitar modo negocio",
                        onClick = { viewModel.solicitar(motivo) },
                        enabled = motivo.trim().length >= 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
