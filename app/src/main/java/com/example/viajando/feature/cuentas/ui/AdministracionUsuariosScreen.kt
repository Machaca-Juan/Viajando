package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.tipoTarjetaServicio

@Composable
fun AdministracionUsuariosScreen(
    estado: EstadoAdministracionUsuarios,
    onCambiarRol: (com.example.viajando.feature.cuentas.model.Usuario) -> Unit,
    onResolverSolicitud: (Long, Boolean) -> Unit,
    onResolverFicha: (Long, Boolean) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        ViajandoPageTitle("Administrar usuarios")
        Column(
            modifier = Modifier.fillMaxSize().padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
        ) {
        TextButton(onClick = onVolver) {
            Text("Volver al perfil")
        }

        when (estado) {
            EstadoAdministracionUsuarios.Cargando -> {
                Text("Cargando usuarios…")
            }

            EstadoAdministracionUsuarios.SinPermiso -> {
                Text("Tu cuenta no tiene permiso para ver esta lista.")
            }

            is EstadoAdministracionUsuarios.Error -> {
                Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
            }

            is EstadoAdministracionUsuarios.Lista -> {
                estado.aviso?.let { Text(it) }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)
                ) {
                    item { Text("Solicitudes de modo negocio", style = MaterialTheme.typography.titleLarge) }
                    if (estado.solicitudes.none { it.estado == "PENDIENTE" }) {
                        item { Text("No hay solicitudes pendientes.") }
                    }
                    items(estado.solicitudes.filter { it.estado == "PENDIENTE" }, key = { "solicitud-${it.id}" }) { solicitud ->
                        ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                            Text(solicitud.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(solicitud.correo)
                            Text(solicitud.motivo)
                            TextButton(
                                onClick = { onResolverSolicitud(solicitud.id, true) },
                                enabled = estado.procesandoSolicitudId == null && estado.procesandoId == null
                            ) { Text("Aprobar") }
                            TextButton(
                                onClick = { onResolverSolicitud(solicitud.id, false) },
                                enabled = estado.procesandoSolicitudId == null && estado.procesandoId == null && estado.procesandoFichaId == null
                            ) { Text("Rechazar") }
                        }
                    }
                    item { Text("Fichas pendientes de revisión", style = MaterialTheme.typography.titleLarge) }
                    if (estado.fichasPendientes.isEmpty()) {
                        item { Text("No hay fichas pendientes.") }
                    }
                    items(estado.fichasPendientes, key = { "ficha-${it.id}" }) { ficha ->
                        ViajandoCard(
                            modifier = Modifier.fillMaxWidth(),
                            tipo = tipoTarjetaServicio(ficha.categoria),
                        ) {
                            Text(ficha.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("${ficha.categoria ?: "Lugar"} · ${ficha.zona}")
                            Text(ficha.direccion)
                            Text(ficha.descripcion)
                            ficha.horario?.let { Text("Horario: $it") }
                            ficha.contacto?.let { Text("Contacto: $it") }
                            Row(horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                                    ViajandoButton(
                                        texto = if (estado.procesandoFichaId == ficha.id) "Publicando…" else "Publicar",
                                        onClick = { onResolverFicha(ficha.id, true) },
                                        enabled = estado.procesandoFichaId == null && estado.procesandoSolicitudId == null && estado.procesandoId == null
                                    )
                                    TextButton(
                                        onClick = { onResolverFicha(ficha.id, false) },
                                        enabled = estado.procesandoFichaId == null && estado.procesandoSolicitudId == null && estado.procesandoId == null
                                    ) {
                                        Text(if (estado.procesandoFichaId == ficha.id) "Procesando…" else "Rechazar")
                                    }
                            }
                        }
                    }
                    item { Text("Usuarios", style = MaterialTheme.typography.titleLarge) }
                    items(estado.usuarios, key = { it.id }) { usuario ->
                        ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = usuario.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(usuario.correo)
                            Text("Rol: ${usuario.rol.name.lowercase().replace('_', ' ')}")
                            if (usuario.rol != com.example.viajando.feature.cuentas.model.Rol.ADMINISTRADOR) {
                                TextButton(
                                    onClick = { onCambiarRol(usuario) },
                                    enabled = estado.procesandoId == null && estado.procesandoSolicitudId == null && estado.procesandoFichaId == null
                                ) {
                                    Text(
                                        if (usuario.rol == com.example.viajando.feature.cuentas.model.Rol.RESPONSABLE_NEGOCIO)
                                            "Quitar rol de responsable"
                                        else "Hacer responsable"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
