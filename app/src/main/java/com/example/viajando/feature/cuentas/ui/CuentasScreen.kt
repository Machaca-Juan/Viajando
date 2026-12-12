package com.example.viajando.feature.cuentas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viajando.feature.cuentas.data.UsuarioRepository
import com.example.viajando.feature.cuentas.data.local.CuentasDatabase
import com.example.viajando.feature.cuentas.data.local.SesionLocal

@Composable
fun CuentasScreen(
    login: LoginViewModel,
    repositorio: UsuarioRepository,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    modoNegocio: Boolean = false
) {
        val registro = viewModel<RegistroViewModel> {
            RegistroViewModel(repositorio)
        }
    var mostrarRegistro by rememberSaveable { mutableStateOf(false) }

    if (mostrarRegistro) {
        val estado by registro.estado.collectAsStateWithLifecycle()
        val guardando = estado == EstadoRegistro.Guardando

        BackHandler {
            if (!guardando) mostrarRegistro = false
        }

        Column {
            TextButton(
                onClick = { mostrarRegistro = false },
                enabled = !guardando
            ) {
                Text("Volver al inicio de sesión")
            }
            RegistroScreen(viewModel = registro)
        }
    } else {
        LoginScreen(
            viewModel = login,
            onCrearCuenta = {
                registro.iniciarOtroRegistro()
                mostrarRegistro = true
            },
            onAdministrarUsuarios = onAdministrarUsuarios,
            onCambiarModoNegocio = onCambiarModoNegocio,
            modoNegocio = modoNegocio
        )
    }
}