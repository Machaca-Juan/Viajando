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
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoOutlinedFieldColors
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal

@Composable
fun NegocioFormulario(
    form: EstadoMisNegocios.Formulario,
    onGuardar: (String, Long?, String, String, String, String, String, String, String, String, String, String) -> Unit,
    onCancelar: () -> Unit
) {
    val negocio = form.negocio
    var nombre by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.nombre.orEmpty()) }
    var categoriaId by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.categoriaId) }
    var descripcion by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.descripcion.orEmpty()) }
    var direccion by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.direccion.orEmpty()) }
    var zona by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.zona.orEmpty()) }
    var latitud by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.latitud?.toString().orEmpty()) }
    var longitud by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.longitud?.toString().orEmpty()) }
    var precio by rememberSaveable(negocio?.id) {
        mutableStateOf(negocio?.precioCentimos?.let { BigDecimal.valueOf(it, 2).toPlainString() }.orEmpty())
    }
    var unidadPrecio by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.unidadPrecio.orEmpty()) }
    var horario by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.horario.orEmpty()) }
    var contacto by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.contacto.orEmpty()) }
    var fotoUrl by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.fotoUrl.orEmpty()) }
    var menuCategorias by remember { mutableStateOf(false) }
    var menuUnidades by remember { mutableStateOf(false) }

    BackHandler { if (!form.guardando) onCancelar() }
    fun campoCategoria(): CategoriaResponse? = form.categorias.firstOrNull { it.id == categoriaId }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(ViajandoEspacios.pantalla),
        verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido)
    ) {
        Text(if (negocio == null) "Nuevo negocio" else "Editar negocio", style = MaterialTheme.typography.headlineSmall)
        Text("Completa los datos para enviar la ficha a revisión.")

        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre del negocio") }, singleLine = true, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())

        Box {
            TextButton(onClick = { menuCategorias = true }, enabled = !form.guardando) {
                Text(campoCategoria()?.nombre ?: "Seleccionar categoría")
            }
            DropdownMenu(expanded = menuCategorias, onDismissRequest = { menuCategorias = false }) {
                form.categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(categoria.nombre) },
                        onClick = { categoriaId = categoria.id; menuCategorias = false }
                    )
                }
            }
        }

        OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, minLines = 3, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(direccion, { direccion = it }, label = { Text("Dirección") }, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(zona, { zona = it }, label = { Text("Zona o distrito") }, singleLine = true, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(latitud, { latitud = it }, label = { Text("Latitud (ej. -15.8402)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(longitud, { longitud = it }, label = { Text("Longitud (ej. -70.0219)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(precio, { precio = it }, label = { Text("Precio (opcional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())

        Box {
            TextButton(onClick = { menuUnidades = true }, enabled = precio.isNotBlank() && !form.guardando) {
                Text(unidadPrecio.ifBlank { "Unidad del precio" })
            }
            DropdownMenu(expanded = menuUnidades, onDismissRequest = { menuUnidades = false }) {
                listOf("PERSONA", "NOCHE", "CONSUMO", "ENTRADA").forEach { unidad ->
                    DropdownMenuItem(text = { Text(unidad.lowercase().replaceFirstChar { it.uppercase() }) }, onClick = { unidadPrecio = unidad; menuUnidades = false })
                }
            }
        }

        OutlinedTextField(horario, { horario = it }, label = { Text("Horario de atención") }, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(contacto, { contacto = it }, label = { Text("Contacto (teléfono, web o redes)") }, enabled = !form.guardando, modifier = Modifier.fillMaxWidth(), colors = ViajandoOutlinedFieldColors())
        OutlinedTextField(
            value = fotoUrl,
            onValueChange = { fotoUrl = it },
            label = { Text("Enlace a la foto (opcional)") },
            supportingText = { Text("Pega una URL pública de una imagen del negocio.") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            singleLine = true,
            enabled = !form.guardando,
            modifier = Modifier.fillMaxWidth(),
            colors = ViajandoOutlinedFieldColors(),
        )

        form.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        ViajandoButton(
            texto = if (form.guardando) "Guardando…" else "Guardar y enviar a revisión",
            onClick = { onGuardar(nombre, categoriaId, descripcion, direccion, zona, latitud, longitud, precio, unidadPrecio, horario, contacto, fotoUrl) },
            enabled = !form.guardando,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = onCancelar, enabled = !form.guardando) { Text("Cancelar") }
    }
}
