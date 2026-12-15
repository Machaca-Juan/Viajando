package com.example.viajando.feature.cuentas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal

private val unidadesPrecio = mapOf(
    "PERSONA" to "Por persona",
    "NOCHE" to "Por noche",
    "CONSUMO" to "Por consumo",
    "ENTRADA" to "Por entrada",
)

@Composable
fun NegocioFormulario(
    form: EstadoMisNegocios.Formulario,
    onPrepararVistaPrevia: (String, Long?, String, String, String, String, String, String, String, String, String, String) -> Unit,
    onVolverAEditar: () -> Unit,
    onConfirmarEnvio: () -> Unit,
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
    val focusManager = LocalFocusManager.current
    val scroll = rememberScrollState()
    val editable = !form.guardando
    val esquema = MaterialTheme.colorScheme

    val vistaPrevia = form.vistaPrevia
    BackHandler {
        if (!form.guardando) {
            if (vistaPrevia != null) onVolverAEditar() else onCancelar()
        }
    }
    if (vistaPrevia != null) {
        VistaPreviaNegocio(
            negocio = vistaPrevia,
            categoria = form.categorias.firstOrNull { it.id == vistaPrevia.categoriaId }?.nombre,
            guardando = form.guardando,
            error = form.error,
            onConfirmar = onConfirmarEnvio,
            onVolver = onVolverAEditar,
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f).widthIn(max = 600.dp).fillMaxWidth()
                .verticalScroll(scroll).padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pantalla),
        ) {
            negocio?.takeIf { it.estado == "RECHAZADO" }?.motivoRechazo?.let { motivo ->
                AvisoFormulario(mensaje = motivo, titulo = "Qué corregir")
            }

            SeccionFormularioNegocio("Ficha del negocio", Icons.Outlined.Storefront) {
                ViajandoField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre del negocio",
                    acentoBorde = esquema.secondary,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoSelector(
                    etiqueta = "Categoría",
                    indicacion = if (form.categorias.isEmpty()) "Sin categorías disponibles" else "Seleccionar categoría",
                    opciones = form.categorias,
                    seleccion = form.categorias.firstOrNull { it.id == categoriaId },
                    textoOpcion = { it.nombre },
                    onSeleccionar = { categoriaId = it.id },
                    icono = Icons.Outlined.Category,
                    habilitado = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = "Descripción",
                    acentoBorde = esquema.secondary,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = fotoUrl,
                    onValueChange = { fotoUrl = it },
                    label = "Enlace a la foto (opcional)",
                    acentoBorde = esquema.secondary,
                    supportingText = "Pega el enlace HTTPS público de una imagen.",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SeccionFormularioNegocio("Ubicación", Icons.Outlined.Place, turquesa = true) {
                ViajandoField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = "Dirección",
                    acentoBorde = esquema.tertiary,
                    singleLine = false,
                    maxLines = 3,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = zona,
                    onValueChange = { zona = it },
                    label = "Zona o distrito",
                    acentoBorde = esquema.tertiary,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                UbicacionNegocio(
                    latitud = latitud,
                    longitud = longitud,
                    onLatitud = { latitud = it },
                    onLongitud = { longitud = it },
                    habilitado = editable,
                )
            }

            SeccionFormularioNegocio("Atención y precio", Icons.Outlined.Schedule) {
                ViajandoField(
                    value = horario,
                    onValueChange = { horario = it },
                    label = "Horario de atención",
                    acentoBorde = esquema.secondary,
                    singleLine = false,
                    maxLines = 3,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = contacto,
                    onValueChange = { contacto = it },
                    label = "Contacto (teléfono, web o redes)",
                    acentoBorde = esquema.secondary,
                    singleLine = false,
                    maxLines = 3,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = "Precio en soles (opcional)",
                    acentoBorde = esquema.secondary,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoSelector(
                    etiqueta = "Unidad de cobro",
                    indicacion = if (precio.isBlank()) "Ingresa un precio primero" else "Seleccionar unidad",
                    opciones = unidadesPrecio.keys.toList(),
                    seleccion = unidadPrecio.takeIf { precio.isNotBlank() && it in unidadesPrecio },
                    textoOpcion = unidadesPrecio::getValue,
                    onSeleccionar = { unidadPrecio = it },
                    icono = Icons.Outlined.Payments,
                    habilitado = editable && precio.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                form.error?.let {
                    Box(
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                            .padding(horizontal = ViajandoEspacios.pantalla).padding(top = ViajandoEspacios.pequeno),
                    ) {
                        AvisoFormulario(mensaje = it)
                    }
                }
                Row(
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                        .padding(horizontal = ViajandoEspacios.pantalla, vertical = ViajandoEspacios.pequeno),
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onCancelar, enabled = editable) { Text("Cancelar") }
                    ViajandoButton(
                        texto = "Ver vista previa",
                        onClick = {
                            focusManager.clearFocus()
                            onPrepararVistaPrevia(
                                nombre, categoriaId, descripcion, direccion, zona, latitud, longitud,
                                precio, unidadPrecio, horario, contacto, fotoUrl,
                            )
                        },
                        enabled = editable,
                        icono = Icons.Outlined.Visibility,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionFormularioNegocio(
    titulo: String,
    icono: ImageVector,
    turquesa: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    ViajandoCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(ViajandoEspacios.pantalla),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = ViajandoEspacios.minimo),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (turquesa) esquema.tertiaryContainer else esquema.secondaryContainer,
                contentColor = if (turquesa) esquema.onTertiaryContainer else esquema.onSecondaryContainer,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icono, contentDescription = null, modifier = Modifier.size(22.dp))
                }
            }
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
        }
        content()
    }
}

@Composable
private fun AvisoFormulario(mensaje: String, titulo: String? = null) {
    val esquema = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        color = esquema.errorContainer,
        contentColor = esquema.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, esquema.error.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(ViajandoEspacios.contenido),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.minimo),
        ) {
            titulo?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
            Text(mensaje, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
