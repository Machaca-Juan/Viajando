package com.example.viajando.feature.cuentas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.viajando.ui.theme.ModoApariencia

@Composable
fun CuentasScreen(
    login: LoginViewModel,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    modoNegocio: Boolean = false,
    modoApariencia: ModoApariencia,
    onCambiarApariencia: (ModoApariencia) -> Unit
) {
    val registro = hiltViewModel<RegistroViewModel>()
    val solicitudResponsable = hiltViewModel<SolicitudResponsableViewModel>()
    val recuperarCuenta = hiltViewModel<RecuperarCuentaViewModel>()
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
            RegistroScreen(
                viewModel = registro,
                onContinuar = { usuario ->
                    if (usuario != null) login.establecerSesionTrasRegistro(usuario)
                    mostrarRegistro = false
                }
            )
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
            solicitudResponsable = solicitudResponsable,
            recuperarCuenta = recuperarCuenta,
            modoNegocio = modoNegocio,
            modoApariencia = modoApariencia,
            onCambiarApariencia = onCambiarApariencia
        )
    }
}
