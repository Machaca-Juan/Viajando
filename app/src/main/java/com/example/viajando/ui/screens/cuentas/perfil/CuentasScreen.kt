package com.example.viajando.ui.screens.cuentas.perfil

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.acceso.EstadoRegistro
import com.example.viajando.ui.screens.cuentas.acceso.LoginScreen
import com.example.viajando.ui.screens.cuentas.acceso.LoginViewModel
import com.example.viajando.ui.screens.cuentas.acceso.RegistroScreen
import com.example.viajando.ui.screens.cuentas.acceso.RegistroViewModel

@Composable
fun CuentasScreen(
    login: LoginViewModel,
    onCambiarModoAdministracion: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    onAbrirSolicitudNegocio: () -> Unit,
    onPrepararSolicitudTrasRegistro: (String?) -> Unit,
    onAbrirPropuestas: (Boolean) -> Unit,
    onFavoritos: () -> Unit,
    onItinerarios: () -> Unit,
    modoNegocio: Boolean = false,
    modoAdministracion: Boolean = false,
) {
    val registro = hiltViewModel<RegistroViewModel>()
    var registroParaNegocio by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var correoCuentaCreada by rememberSaveable { mutableStateOf<String?>(null) }
    fun abrirRegistro(paraNegocio: Boolean) {
        registro.iniciarOtroRegistro()
        correoCuentaCreada = null
        registroParaNegocio = paraNegocio
    }

    val paraNegocio = registroParaNegocio
    if (paraNegocio != null) {
        val estado by registro.estado.collectAsStateWithLifecycle()
        val guardando = estado == EstadoRegistro.Guardando
        val creada = estado as? EstadoRegistro.CuentaCreada
        LaunchedEffect(creada) {
            if (creada != null) {
                onPrepararSolicitudTrasRegistro(creada.correo.takeIf { paraNegocio })
                val usuario = creada.usuarioAutenticado
                if (usuario != null) {
                    correoCuentaCreada = null
                    login.establecerSesionTrasRegistro(usuario)
                } else {
                    correoCuentaCreada = creada.correo
                    login.descartarError()
                }
                registroParaNegocio = null
                registro.iniciarOtroRegistro()
            }
        }
        BackHandler {
            if (!guardando && creada == null) registroParaNegocio = null
        }
        Column {
            ViajandoPageTitle(if (paraNegocio) "Crear cuenta para mi negocio" else "Crear cuenta")
            ViajandoBackButton(
                texto = "Volver al inicio de sesión",
                onClick = { registroParaNegocio = null },
                enabled = !guardando && creada == null,
                modifier = Modifier.padding(
                    horizontal = ViajandoEspacios.pantalla,
                    vertical = ViajandoEspacios.pequeno,
                ),
            )
            RegistroScreen(estado = estado, onRegistrar = registro::registrar, paraNegocio = paraNegocio)
        }
    } else {
        LoginScreen(
            viewModel = login,
            onCrearCuenta = { abrirRegistro(paraNegocio = false) },
            onCrearCuentaNegocio = { abrirRegistro(paraNegocio = true) },
            onCambiarModoAdministracion = onCambiarModoAdministracion,
            onCambiarModoNegocio = onCambiarModoNegocio,
            onAbrirSolicitudNegocio = onAbrirSolicitudNegocio,
            onAbrirPropuestas = onAbrirPropuestas,
            onFavoritos = onFavoritos,
            onItinerarios = onItinerarios,
            correoCuentaCreada = correoCuentaCreada,
            onCuentaCreadaAtendida = { correoCuentaCreada = null },
            modoNegocio = modoNegocio,
            modoAdministracion = modoAdministracion,
        )
    }
}
