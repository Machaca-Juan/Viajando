package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onCrearCuenta: () -> Unit,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    modoNegocio: Boolean = false
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        if (estado == EstadoLogin.Restaurando || estado == EstadoLogin.Cerrando) {
            Text(
                if (estado == EstadoLogin.Restaurando) {
                    "Recuperando sesión…"
                } else {
                    "Cerrando sesión…"
                }
            )
            return@Column
        }

        val sesion = estado as? EstadoLogin.Autenticado

        if (sesion != null) {
            PerfilScreen(
                sesion = sesion,
                onGuardarNombre = viewModel::guardarNombre,
                onCerrarSesion = viewModel::cerrarSesion,
                onAdministrarUsuarios = onAdministrarUsuarios,
                onCambiarModoNegocio = onCambiarModoNegocio,
                modoNegocio = modoNegocio
            )
        } else {
            var correo by rememberSaveable { mutableStateOf("") }
            var contrasena by remember { mutableStateOf("") }
            val verificando = estado == EstadoLogin.Verificando

            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth()
            )

            val error = estado as? EstadoLogin.Error
            if (error != null) {
                Text(error.mensaje, color = MaterialTheme.colorScheme.error)
            }

            ViajandoButton(
                texto = if (verificando) "Verificando…" else "Iniciar sesión",
                onClick = { viewModel.ingresar(correo, contrasena) },
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(onClick = onCrearCuenta, enabled = !verificando) {
                Text("Crear una cuenta")
            }
        }
    }
}