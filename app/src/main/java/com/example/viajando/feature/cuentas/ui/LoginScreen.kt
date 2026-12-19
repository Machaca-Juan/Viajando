package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onCrearCuenta: () -> Unit,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    onAbrirPropuestas: (Boolean) -> Unit,
    recuperarCuenta: RecuperarCuentaViewModel,
    modoNegocio: Boolean = false,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var mostrandoRecuperacion by rememberSaveable { mutableStateOf(false) }

    val sesion = estado as? EstadoLogin.Autenticado
    if (sesion != null) {
        val solicitudResponsable = hiltViewModel<SolicitudResponsableViewModel>(
            key = "solicitud-responsable-${sesion.usuario.id}",
        )
        LaunchedEffect(sesion.usuario.id) {
            if (sesion.usuario.rol == Rol.USUARIO) {
                viewModel.actualizarPerfil()
                solicitudResponsable.cargar()
            }
        }
        PerfilScreen(
            sesion = sesion,
            onGuardarNombre = viewModel::guardarNombre,
            onActualizarPerfil = viewModel::actualizarPerfil,
            onCerrarSesion = viewModel::cerrarSesion,
            onAdministrarUsuarios = onAdministrarUsuarios,
            onCambiarModoNegocio = onCambiarModoNegocio,
            onAbrirPropuestas = onAbrirPropuestas,
            solicitudResponsable = solicitudResponsable,
            modoNegocio = modoNegocio,
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (mostrandoRecuperacion) {
            ViajandoPageTitle("Recuperar cuenta")
        } else {
            ViajandoPageTitle("Viajando", icono = Icons.Outlined.Explore)
        }

        when {
            estado == EstadoLogin.Restaurando || estado == EstadoLogin.Cerrando -> Text(
                text = if (estado == EstadoLogin.Restaurando) "Recuperando sesión…" else "Cerrando sesión…",
                modifier = Modifier.padding(ViajandoEspacios.pantalla),
            )
            mostrandoRecuperacion -> RecuperarCuentaScreen(
                viewModel = recuperarCuenta,
                onVolver = {
                    mostrandoRecuperacion = false
                    recuperarCuenta.reiniciar()
                },
            )
            else -> FormularioAcceso(
                estado = estado,
                onIngresar = viewModel::ingresar,
                onCrearCuenta = onCrearCuenta,
                onRecuperar = {
                    recuperarCuenta.reiniciar()
                    mostrandoRecuperacion = true
                },
            )
        }
    }
}

@Composable
private fun FormularioAcceso(
    estado: EstadoLogin,
    onIngresar: (String, String) -> Unit,
    onCrearCuenta: () -> Unit,
    onRecuperar: () -> Unit,
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    val verificando = estado == EstadoLogin.Verificando

    Column(
        modifier = Modifier.fillMaxWidth().imePadding()
            .verticalScroll(rememberScrollState()).padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        ViajandoCard(contentPadding = PaddingValues(ViajandoEspacios.seccion)) {
            Text(
                "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            ViajandoField(
                value = correo,
                onValueChange = { correo = it },
                label = "Correo electrónico",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { mostrarContrasena = !mostrarContrasena }, enabled = !verificando) {
                        Icon(
                            imageVector = if (mostrarContrasena) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (mostrarContrasena) "Ocultar contraseña" else "Mostrar contraseña",
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (!verificando) onIngresar(correo, contrasena)
                }),
                singleLine = true,
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = ViajandoOutlinedFieldColors(),
            )

            (estado as? EstadoLogin.Error)?.let {
                Text(it.mensaje, color = MaterialTheme.colorScheme.error)
            }

            ViajandoButton(
                texto = if (verificando) "Conectando…" else "Iniciar sesión",
                onClick = { onIngresar(correo, contrasena) },
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = onRecuperar, enabled = !verificando, modifier = Modifier.fillMaxWidth()) {
                Text("Olvidé mi contraseña")
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TextButton(onClick = onCrearCuenta, enabled = !verificando, modifier = Modifier.fillMaxWidth()) {
                Text("Crear una cuenta")
            }
        }
    }
}
