package com.example.viajando.ui.screens.cuentas.acceso

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.viajando.feature.cuentas.model.Rol
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoGradientPanel
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.components.ViajandoPageTitle
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.negocios.SolicitudResponsableViewModel
import com.example.viajando.ui.screens.cuentas.perfil.PerfilScreen
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onCrearCuenta: () -> Unit,
    onCrearCuentaNegocio: () -> Unit,
    onCambiarModoAdministracion: () -> Unit,
    onCambiarModoNegocio: () -> Unit,
    onAbrirSolicitudNegocio: () -> Unit,
    onAbrirPropuestas: (Boolean) -> Unit,
    onFavoritos: () -> Unit,
    onItinerarios: () -> Unit,
    correoCuentaCreada: String?,
    onCuentaCreadaAtendida: () -> Unit,
    modoNegocio: Boolean = false,
    modoAdministracion: Boolean = false,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val sesion = estado as? EstadoLogin.Autenticado
    if (sesion != null) {
        val solicitudResponsable = hiltViewModel<SolicitudResponsableViewModel>(
            key = "solicitud-responsable-${sesion.usuario.id}",
        )
        LaunchedEffect(sesion.usuario.id) {
            onCuentaCreadaAtendida()
        }
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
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
            onCambiarModoAdministracion = onCambiarModoAdministracion,
            onCambiarModoNegocio = onCambiarModoNegocio,
            onAbrirSolicitudNegocio = onAbrirSolicitudNegocio,
            onAbrirPropuestas = onAbrirPropuestas,
            onFavoritos = onFavoritos,
            onItinerarios = onItinerarios,
            solicitudResponsable = solicitudResponsable,
            modoNegocio = modoNegocio,
            modoAdministracion = modoAdministracion,
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
        ViajandoPageTitle("Viajando", icono = Icons.Outlined.Explore)
        if (estado == EstadoLogin.Restaurando || estado == EstadoLogin.Cerrando) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(
                if (estado == EstadoLogin.Restaurando) "Recuperando sesión…" else "Cerrando sesión…",
                modifier = Modifier.padding(ViajandoEspacios.pantalla),
            )
        } else {
            FormularioAcceso(estado, correoCuentaCreada, viewModel::ingresar, onCrearCuenta, onCrearCuentaNegocio)
        }
    }
}

@Composable
internal fun FormularioAcceso(
    estado: EstadoLogin,
    correoCuentaCreada: String?,
    onIngresar: (String, String) -> Unit,
    onCrearCuenta: () -> Unit,
    onCrearCuentaNegocio: () -> Unit,
) {
    var correo by rememberSaveable(correoCuentaCreada) { mutableStateOf(correoCuentaCreada.orEmpty()) }
    var contrasena by remember { mutableStateOf("") }
    val verificando = estado == EstadoLogin.Verificando
    val listo = correo.isNotBlank() && contrasena.isNotBlank() && !verificando
    val foco = LocalFocusManager.current
    val ingresar = {
        if (listo) {
            foco.clearFocus()
            onIngresar(correo, contrasena)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(ViajandoEspacios.pantalla),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        ViajandoGradientPanel(Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
            Text(
                "Inicia sesión",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                if (correoCuentaCreada != null) "Tu cuenta ya está creada. Ingresa para continuar."
                else "Accede a tus favoritos e itinerarios guardados.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ViajandoCard(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            contentPadding = PaddingValues(ViajandoEspacios.pantalla),
        ) {
            ViajandoField(
                value = correo,
                onValueChange = { correo = it },
                label = "Correo electrónico",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.Username + ContentType.EmailAddress },
            )
            CampoClaveAcceso("Contraseña", contrasena, { contrasena = it }, !verificando, onEnviar = ingresar)
            (estado as? EstadoLogin.Error)?.let {
                Text(
                    it.mensaje, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            ViajandoButton(
                texto = if (verificando) "Iniciando sesión…" else "Iniciar sesión",
                onClick = ingresar,
                enabled = listo,
                modifier = Modifier.fillMaxWidth(),
                acento = ViajandoButtonAcento.TURQUESA,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ViajandoButton(
                texto = "Crear una cuenta",
                onClick = onCrearCuenta,
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth(),
                icono = Icons.Outlined.PersonAdd,
            )
            ViajandoButton(
                texto = "Crear cuenta para mi negocio",
                onClick = onCrearCuentaNegocio,
                enabled = !verificando,
                modifier = Modifier.fillMaxWidth(),
                icono = Icons.Outlined.Storefront,
            )
        }
    }
}

@Composable
internal fun CampoClaveAcceso(
    etiqueta: String,
    valor: String,
    onCambiar: (String) -> Unit,
    habilitado: Boolean,
    tipoAutocompletado: ContentType = ContentType.Password,
    ayuda: String? = null,
    onEnviar: (() -> Unit)? = null,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambiar,
        label = { Text(etiqueta) },
        supportingText = ayuda?.let { { Text(it) } },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }, enabled = habilitado) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Ocultar ${etiqueta.lowercase()}" else "Mostrar ${etiqueta.lowercase()}",
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (onEnviar == null) ImeAction.Next else ImeAction.Done,
        ),
        keyboardActions = onEnviar?.let { KeyboardActions(onDone = { it() }) } ?: KeyboardActions.Default,
        singleLine = true,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().semantics { contentType = tipoAutocompletado },
        shape = MaterialTheme.shapes.medium,
        colors = ViajandoOutlinedFieldColors(),
    )
}
