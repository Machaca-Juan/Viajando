package com.example.viajando.feature.cuentas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
fun CuentasScreen(
    login: LoginViewModel,
    onAdministrarUsuarios: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    onAbrirPropuestas: (Boolean) -> Unit,
    modoNegocio: Boolean = false,
) {
    val registro = hiltViewModel<RegistroViewModel>()
    val recuperarCuenta = hiltViewModel<RecuperarCuentaViewModel>()
    var mostrarRegistro by rememberSaveable { mutableStateOf(false) }

    if (mostrarRegistro) {
        val estado by registro.estado.collectAsStateWithLifecycle()
        val guardando = estado == EstadoRegistro.Guardando

        BackHandler {
            if (!guardando) mostrarRegistro = false
        }

        Column {
            ViajandoPageTitle("Crear cuenta")
            ViajandoBackButton(
                texto = "Volver al inicio de sesión",
                onClick = { mostrarRegistro = false },
                enabled = !guardando,
                modifier = Modifier.padding(
                    horizontal = ViajandoEspacios.pantalla,
                    vertical = ViajandoEspacios.pequeno,
                ),
            )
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
            onAbrirPropuestas = onAbrirPropuestas,
            recuperarCuenta = recuperarCuenta,
            modoNegocio = modoNegocio,
        )
    }
}
