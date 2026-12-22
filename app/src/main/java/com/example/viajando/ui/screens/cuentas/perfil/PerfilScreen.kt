package com.example.viajando.ui.screens.cuentas.perfil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.acceso.EstadoLogin
import com.example.viajando.ui.screens.cuentas.negocios.SolicitudResponsableCard
import com.example.viajando.ui.screens.cuentas.negocios.SolicitudResponsableViewModel

@Composable
fun PerfilScreen(
    sesion: EstadoLogin.Autenticado,
    onGuardarNombre: (String) -> Unit,
    onActualizarPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    onCambiarModoAdministracion: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    onAbrirSolicitudNegocio: () -> Unit,
    onAbrirPropuestas: (Boolean) -> Unit,
    onFavoritos: () -> Unit,
    onItinerarios: () -> Unit,
    solicitudResponsable: SolicitudResponsableViewModel,
    modoNegocio: Boolean = false,
    modoAdministracion: Boolean = false,
) {
    val usuario = sesion.usuario
    val ocupado = sesion.guardandoNombre || sesion.actualizandoPerfil
    var editandoNombre by rememberSaveable(usuario.id, usuario.nombre) { mutableStateOf(false) }
    var nombreEditado by rememberSaveable(usuario.id, usuario.nombre) { mutableStateOf(usuario.nombre) }
    val iniciales = rememberSaveable(usuario.nombre) {
        usuario.nombre.trim().split(Regex("\\s+")).take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    }
    val textoRol = when (usuario.rol) {
        Rol.USUARIO -> "Viajero"
        Rol.RESPONSABLE_NEGOCIO -> "Responsable de negocio"
        Rol.ADMINISTRADOR -> "Administrador"
    }

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        ViajandoPageTitle("Mi perfil", icono = Icons.Outlined.Person)

        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pantalla),
        ) {
            ViajandoCard(contentPadding = PaddingValues(ViajandoEspacios.pantalla)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(iniciales, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
                    ) {
                        Text(usuario.nombre, style = MaterialTheme.typography.titleLarge)
                        Text(
                            usuario.correo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ViajandoStatusChip(texto = textoRol)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                if (editandoNombre) {
                    ViajandoField(
                        value = nombreEditado,
                        onValueChange = { nombreEditado = it },
                        label = "Nombre",
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ViajandoButton(
                        texto = if (sesion.guardandoNombre) "Guardando…" else "Guardar cambios",
                        onClick = { onGuardarNombre(nombreEditado) },
                        enabled = nombreEditado.isNotBlank() && nombreEditado.trim() != usuario.nombre &&
                            !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ViajandoBotonTexto(
                        onClick = {
                            nombreEditado = usuario.nombre
                            editandoNombre = false
                        },
                        enabled = !sesion.guardandoNombre,
                    ) { Text("Cancelar") }
                } else {
                    ViajandoBotonTexto(onClick = { editandoNombre = true }, enabled = !ocupado, icono = Icons.Outlined.Edit) {
                        Text("Editar nombre")
                    }
                }
                sesion.aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                AccesoGuardado("Mis favoritos", Icons.Outlined.FavoriteBorder, onFavoritos)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                AccesoGuardado("Mis itinerarios", Icons.Outlined.CalendarMonth, onItinerarios)
            }

            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                ViajandoButton(
                    texto = "Proponer lugar",
                    onClick = { onAbrirPropuestas(true) },
                    icono = Icons.Outlined.AddLocationAlt,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoBotonTexto(
                    onClick = { onAbrirPropuestas(false) },
                    icono = Icons.AutoMirrored.Outlined.ListAlt,
                ) { Text("Mis propuestas") }
            }

            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                when (usuario.rol) {
                    Rol.USUARIO -> SolicitudResponsableCard(
                        viewModel = solicitudResponsable,
                        actualizandoPerfil = ocupado,
                        onActualizarPerfil = onActualizarPerfil,
                        onAbrirSolicitud = onAbrirSolicitudNegocio,
                    )
                    Rol.RESPONSABLE_NEGOCIO -> if (modoNegocio) {
                        ViajandoBackButton(
                            texto = "Volver al modo viajero",
                            onClick = onCambiarModoNegocio,
                            enabled = !sesion.guardandoNombre,
                        )
                    } else {
                        ViajandoButton(
                            texto = "Gestionar mis negocios",
                            onClick = onCambiarModoNegocio,
                            enabled = !sesion.guardandoNombre,
                            modifier = Modifier.fillMaxWidth(),
                            icono = Icons.Outlined.Storefront,
                            acento = ViajandoButtonAcento.TURQUESA,
                        )
                    }
                    Rol.ADMINISTRADOR -> if (modoAdministracion) {
                        ViajandoBackButton(
                            texto = "Volver al modo viajero",
                            onClick = onCambiarModoAdministracion,
                            enabled = !sesion.guardandoNombre,
                        )
                    } else {
                        ViajandoButton(
                            texto = "Entrar al modo administración",
                            onClick = onCambiarModoAdministracion,
                            icono = Icons.Outlined.ManageAccounts,
                            enabled = !sesion.guardandoNombre,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ViajandoBotonTexto(
                    onClick = onCerrarSesion,
                    enabled = !ocupado,
                    modifier = Modifier.align(Alignment.Start),
                    icono = Icons.AutoMirrored.Outlined.Logout,
                ) {
                    Text("Cerrar sesión")
                }
            }
        }
    }
}

@Composable
private fun AccesoGuardado(texto: String, icono: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(texto, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
