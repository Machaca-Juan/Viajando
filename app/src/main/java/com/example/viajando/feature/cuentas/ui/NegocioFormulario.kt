package com.example.viajando.feature.cuentas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal

@Composable
fun NegocioFormulario(
    form: EstadoMisNegocios.Formulario,
    onGuardar: (String, String, String, String) -> Unit,
    onCancelar: () -> Unit
) {
    val negocio = form.negocio
    var nombre by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.nombre.orEmpty()) }
    var lugar by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.ubicacion.orEmpty()) }
    var descripcion by rememberSaveable(negocio?.id) {
        mutableStateOf(negocio?.descripcion.orEmpty())
    }
    var precio by rememberSaveable(negocio?.id) {
        mutableStateOf(
            negocio?.precioCentimos?.let { BigDecimal.valueOf(it, 2).toPlainString() }.orEmpty()
        )
    }

    BackHandler { if (!form.guardando) onCancelar() }

    Column(
        modifier = Modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        Text(
            if (negocio == null) "Nuevo negocio" else "Editar negocio",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre del negocio") }, singleLine = true,
            enabled = !form.guardando, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lugar, onValueChange = { lugar = it },
            label = { Text("Ubicación o dirección") }, singleLine = true,
            enabled = !form.guardando, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = descripcion, onValueChange = { descripcion = it },
            label = { Text("Descripción") }, minLines = 2,
            enabled = !form.guardando, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = precio, onValueChange = { precio = it },
            label = { Text("Precio desde (S/, opcional)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            enabled = !form.guardando, modifier = Modifier.fillMaxWidth()
        )

        form.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        ViajandoButton(
            texto = if (form.guardando) "Guardando…" else "Guardar negocio",
            onClick = { onGuardar(nombre, lugar, descripcion, precio) },
            enabled = !form.guardando,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = onCancelar, enabled = !form.guardando) {
            Text("Cancelar")
        }
    }
}