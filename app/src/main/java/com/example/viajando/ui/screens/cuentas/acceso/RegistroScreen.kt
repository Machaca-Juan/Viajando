package com.example.viajando.ui.screens.cuentas.acceso

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
internal fun RegistroScreen(
    estado: EstadoRegistro,
    paraNegocio: Boolean = false,
    onRegistrar: (String, String, String, String) -> Unit,
) {
    if (estado is EstadoRegistro.CuentaCreada) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }

    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    val guardando = estado == EstadoRegistro.Guardando
    val listo = !guardando && nombre.isNotBlank() && correo.isNotBlank() &&
        contrasena.isNotBlank() && confirmacion.isNotBlank()
    val foco = LocalFocusManager.current
    val registrar = {
        if (listo) {
            foco.clearFocus()
            onRegistrar(nombre, correo, contrasena, confirmacion)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(ViajandoEspacios.pantalla),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
    ) {
        ViajandoCard(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
            if (paraNegocio) {
                Text(
                    "Crea tu cuenta para enviar los datos básicos de tu negocio a revisión.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ViajandoField(
                value = nombre, onValueChange = { nombre = it }, label = "Nombre",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                enabled = !guardando, modifier = Modifier.fillMaxWidth(),
            )
            ViajandoField(
                value = correo, onValueChange = { correo = it }, label = "Correo electrónico",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.NewUsername + ContentType.EmailAddress },
            )
            CampoClaveAcceso(
                "Contraseña", contrasena, { contrasena = it }, !guardando,
                tipoAutocompletado = ContentType.NewPassword, ayuda = "Usa al menos 10 caracteres.",
            )
            CampoClaveAcceso(
                "Confirmar contraseña", confirmacion, { confirmacion = it }, !guardando,
                tipoAutocompletado = ContentType.NewPassword, onEnviar = registrar,
            )
            (estado as? EstadoRegistro.Error)?.let {
                Text(
                    it.mensaje, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            ViajandoButton(
                texto = if (guardando) "Creando cuenta…" else "Crear cuenta",
                onClick = registrar,
                enabled = listo,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
