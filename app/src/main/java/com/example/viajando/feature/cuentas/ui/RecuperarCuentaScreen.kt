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
import androidx.compose.material3.TextButton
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
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun RecuperarCuentaScreen(viewModel: RecuperarCuentaViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var correo by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    val guardando = estado == EstadoRecuperarCuenta.Guardando

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        Text("Recuperar cuenta", style = MaterialTheme.typography.headlineSmall)
        if (estado is EstadoRecuperarCuenta.Hecha) {
            val resultado = estado as EstadoRecuperarCuenta.Hecha
            Text("Contraseña actualizada. Tus otras sesiones se cerraron.")
            Text("Guarda este nuevo código de recuperación; el anterior dejó de funcionar:")
            Text(resultado.nuevoCodigo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            TextButton(onClick = onVolver) { Text("Volver al inicio de sesión") }
        } else {
            OutlinedTextField(correo, { correo = it }, label = { Text("Correo electrónico") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, enabled = !guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
            OutlinedTextField(codigo, { codigo = it }, label = { Text("Código de recuperación") }, singleLine = true, enabled = !guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
            OutlinedTextField(nueva, { nueva = it }, label = { Text("Nueva contraseña") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true, enabled = !guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
            OutlinedTextField(confirmar, { confirmar = it }, label = { Text("Confirmar contraseña") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true, enabled = !guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
            (estado as? EstadoRecuperarCuenta.Error)?.let {
                Text(it.mensaje, color = MaterialTheme.colorScheme.error)
            }
            ViajandoButton(
                texto = if (guardando) "Actualizando…" else "Restablecer contraseña",
                onClick = { viewModel.recuperar(correo, codigo, nueva, confirmar) },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = onVolver, enabled = !guardando) { Text("Volver") }
        }
    }
}
