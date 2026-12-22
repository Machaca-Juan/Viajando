package com.example.viajando.ui.screens.cuentas.negocios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

@Composable
fun SolicitudResponsableCard(
    viewModel: SolicitudResponsableViewModel,
    actualizandoPerfil: Boolean,
    onActualizarPerfil: () -> Unit,
    onAbrirSolicitud: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
        Text("¿Tienes un negocio turístico?", style = MaterialTheme.typography.titleMedium)
        when (val actual = estado) {
            EstadoSolicitudResponsable.Inicial, EstadoSolicitudResponsable.Cargando -> Text("Consultando el estado de tu solicitud…")
            is EstadoSolicitudResponsable.Enviando -> Text("Enviando solicitud…")
            EstadoSolicitudResponsable.SesionVencida -> Text("Tu sesión caducó. Inicia sesión nuevamente.")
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
                        Text("Puedes corregir los datos de tu negocio y enviar otra solicitud.")
                    }
                    else -> Text("Solicita acceso al modo negocio para administrar tus fichas.")
                }
                actual.aviso?.let { Text(it) }
                if (ultima?.estado != "PENDIENTE") {
                    ViajandoButton(
                        texto = "Solicitar acceso para mi negocio",
                        onClick = onAbrirSolicitud,
                        enabled = !actualizandoPerfil,
                        acento = ViajandoButtonAcento.TURQUESA,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        val consultando = actualizandoPerfil || estado == EstadoSolicitudResponsable.Cargando
        ViajandoBotonTexto(
            onClick = {
                onActualizarPerfil()
                viewModel.cargar()
            },
            enabled = !consultando && estado !is EstadoSolicitudResponsable.Enviando,
        ) { Text(if (consultando) "Actualizando estado…" else "Actualizar estado") }
    }
}
