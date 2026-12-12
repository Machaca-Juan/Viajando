package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun PerfilScreen(
    sesion: EstadoLogin.Autenticado,
    onGuardarNombre: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    modoNegocio: Boolean = false
) {
    val usuario = sesion.usuario

    var nombreEditado by rememberSaveable(usuario.id, usuario.nombre) {
        mutableStateOf(usuario.nombre)
    }

    val nombreVacio = nombreEditado.isBlank()
    val hayCambios = nombreEditado.trim() != usuario.nombre

    val textoRol = when (usuario.rol) {
        Rol.USUARIO -> "Usuario"
        Rol.RESPONSABLE_NEGOCIO -> "Responsable de negocio"
        Rol.ADMINISTRADOR -> "Administrador"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Hola, ${usuario.nombre}",
            style = MaterialTheme.typography.titleMedium
        )

        Text("Correo: ${usuario.correo}")
        Text("Rol: $textoRol")

        OutlinedTextField(
            value = nombreEditado,
            onValueChange = { nombreEditado = it },
            label = { Text("Nombre") },
            singleLine = true,
            enabled = !sesion.guardandoNombre,
            isError = nombreVacio,
            modifier = Modifier.fillMaxWidth()
        )

        if (nombreVacio) {
            Text(
                text = "Escribe tu nombre.",
                color = MaterialTheme.colorScheme.error
            )
        }

        sesion.aviso?.let { mensaje ->
            Text(text = mensaje, color = MaterialTheme.colorScheme.error)
        }

        ViajandoButton(
            texto = if (sesion.guardandoNombre) "Guardando…" else "Guardar nombre",
            onClick = { onGuardarNombre(nombreEditado) },
            enabled = hayCambios && !nombreVacio && !sesion.guardandoNombre,
            modifier = Modifier.fillMaxWidth()
        )

        if (usuario.rol == Rol.RESPONSABLE_NEGOCIO) {
            ViajandoButton(
                texto = if (modoNegocio) {
                    "Volver al modo viajero"
                } else {
                    "Gestionar mis negocios"
                },
                onClick = onCambiarModoNegocio,
                enabled = !sesion.guardandoNombre,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (usuario.rol == Rol.ADMINISTRADOR) {
            ViajandoButton(
                texto = "Administrar usuarios",
                onClick = onAdministrarUsuarios,
                enabled = !sesion.guardandoNombre,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ViajandoButton(
            texto = "Cerrar sesión",
            onClick = onCerrarSesion,
            enabled = !sesion.guardandoNombre,
            modifier = Modifier.fillMaxWidth()
        )
    }
}