package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoCardTipo
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.components.ViajandoStatusChip
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun PerfilScreen(
    sesion: EstadoLogin.Autenticado,
    onGuardarNombre: (String) -> Unit,
    onActualizarPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    onAbrirPropuestas: (Boolean) -> Unit,
    solicitudResponsable: SolicitudResponsableViewModel,
    modoNegocio: Boolean = false,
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
                    TextButton(
                        onClick = {
                            nombreEditado = usuario.nombre
                            editandoNombre = false
                        },
                        enabled = !sesion.guardandoNombre,
                    ) { Text("Cancelar") }
                } else {
                    TextButton(onClick = { editandoNombre = true }, enabled = !ocupado) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(ViajandoEspacios.pequeno))
                        Text("Editar nombre")
                    }
                }
                sesion.aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                ViajandoButton(
                    texto = "Proponer lugar",
                    onClick = { onAbrirPropuestas(true) },
                    icono = Icons.Outlined.AddLocationAlt,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { onAbrirPropuestas(false) }) { Text("Mis propuestas") }
            }

            when (usuario.rol) {
                Rol.USUARIO -> ViajandoCard(tipo = ViajandoCardTipo.DESTACADA) {
                    SolicitudResponsableCard(
                        viewModel = solicitudResponsable,
                        actualizandoPerfil = ocupado,
                        onActualizarPerfil = onActualizarPerfil,
                    )
                }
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
                    )
                }
                Rol.ADMINISTRADOR -> ViajandoButton(
                    texto = "Administrar usuarios y negocios",
                    onClick = onAdministrarUsuarios,
                    enabled = !sesion.guardandoNombre,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            TextButton(
                onClick = onCerrarSesion,
                enabled = !ocupado,
                modifier = Modifier.align(Alignment.Start),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(ViajandoEspacios.pequeno))
                Text("Cerrar sesión")
            }
        }
    }
}
