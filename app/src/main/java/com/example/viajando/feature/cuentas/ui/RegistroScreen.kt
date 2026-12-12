package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.feature.cuentas.model.Usuario
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onContinuar: (Usuario?) -> Unit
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
        if (estado is EstadoRegistro.CuentaCreada) {
            val creada = estado as EstadoRegistro.CuentaCreada
            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                Text("Cuenta creada", style = MaterialTheme.typography.headlineSmall)
                Text("Tu cuenta ya está registrada en Viajando.")
                Text(
                    if (creada.usuarioAutenticado != null) {
                        "Tu sesión ya está iniciada. Guarda el código y continúa a Explorar."
                    } else {
                        "No se pudo iniciar la sesión automáticamente. Guarda el código y luego inicia sesión."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Código de recuperación",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    creada.codigoRecuperacion,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Guárdalo en un lugar seguro y no lo compartas.")
                ViajandoButton(
                    texto = if (creada.usuarioAutenticado != null) {
                        "Continuar a Explorar"
                    } else {
                        "Ir al inicio de sesión"
                    },
                    onClick = { onContinuar(creada.usuarioAutenticado) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            var nombre by rememberSaveable { mutableStateOf("") }
            var correo by rememberSaveable { mutableStateOf("") }
            var contrasena by remember { mutableStateOf("") }
            var confirmacion by remember { mutableStateOf("") }
            val guardando = estado == EstadoRegistro.Guardando

            ViajandoCard(modifier = Modifier.fillMaxWidth()) {
                Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Crea tu cuenta para guardar tus viajes y administrar tu perfil.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ViajandoOutlinedFieldColors(),
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ViajandoOutlinedFieldColors(),
                )
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it },
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ViajandoOutlinedFieldColors(),
                )
                OutlinedTextField(
                    value = confirmacion,
                    onValueChange = { confirmacion = it },
                    label = { Text("Confirmar contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ViajandoOutlinedFieldColors(),
                )
                val error = estado as? EstadoRegistro.Error
                error?.let {
                    Text(it.mensaje, color = MaterialTheme.colorScheme.error)
                }
                ViajandoButton(
                    texto = if (guardando) "Guardando…" else "Crear cuenta",
                    onClick = { viewModel.registrar(nombre, correo, contrasena, confirmacion) },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
