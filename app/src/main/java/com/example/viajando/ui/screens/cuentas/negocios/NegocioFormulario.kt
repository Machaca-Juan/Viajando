package com.example.viajando.ui.screens.cuentas.negocios

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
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
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.SelectorUbigeo
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.theme.ViajandoEspacios
import java.math.BigDecimal
import com.example.viajando.ui.screens.cuentas.formularios.FotoFicha
import com.example.viajando.ui.screens.cuentas.formularios.FotoFichaField
import com.example.viajando.ui.screens.cuentas.propuestas.solicitud

@Composable
fun NegocioFormulario(
    form: EstadoMisNegocios.Formulario,
    onPrepararVistaPrevia: (DatosFormularioNegocio) -> Unit,
    onVolverAEditar: () -> Unit,
    onConfirmarEnvio: () -> Unit,
    onCancelar: () -> Unit,
    ubigeos: EstadoUbigeos = EstadoUbigeos(),
    onRecargarUbigeos: () -> Unit = {},
) {
    val negocio = form.negocio
    val borrador = form.borrador.takeIf { form.completarBorrador }
    var nombre by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf((negocio?.nombre ?: borrador?.nombre).orEmpty())
    }
    var categoriaId by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf(negocio?.categoriaId ?: borrador?.categoriaId)
    }
    var subtipo by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf(negocio?.subtipo ?: borrador?.subtipo ?: "SERVICIO")
    }
    var categoriaPersonalizada by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf((negocio?.categoriaPersonalizada ?: borrador?.categoriaPersonalizada).orEmpty())
    }
    var descripcion by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.descripcion.orEmpty()) }
    var direccion by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.direccion.orEmpty()) }
    var provinciaUbigeo by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf(negocio?.provinciaUbigeo ?: borrador?.provinciaUbigeo)
    }
    var distritoUbigeo by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf(negocio?.distritoUbigeo ?: borrador?.distritoUbigeo)
    }
    var zona by rememberSaveable(negocio?.id) {
        mutableStateOf(negocio?.zona?.takeUnless { it.equals(negocio.distrito, ignoreCase = true) }.orEmpty())
    }
    var latitud by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.latitud?.toString().orEmpty()) }
    var longitud by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.longitud?.toString().orEmpty()) }
    var precio by rememberSaveable(negocio?.id) {
        mutableStateOf(negocio?.precioCentimos?.let { BigDecimal.valueOf(it, 2).toPlainString() }.orEmpty())
    }
    var unidadPrecio by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.unidadPrecio.orEmpty()) }
    var horario by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.horario.orEmpty()) }
    var contacto by rememberSaveable(negocio?.id, borrador?.solicitudId) {
        mutableStateOf((negocio?.contacto ?: borrador?.contacto).orEmpty())
    }
    var fotoUrl by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.fotoUrl.orEmpty()) }
    var archivoFoto by rememberSaveable(negocio?.id) { mutableStateOf<String?>(null) }
    var quitarFoto by rememberSaveable(negocio?.id) { mutableStateOf(false) }
    var procesandoFoto by remember { mutableStateOf(false) }
    var modalidad by rememberSaveable(negocio?.id) { mutableStateOf(negocio?.modalidad.orEmpty()) }
    val esProducto = subtipo == "BIEN"
    val foto = FotoFicha(fotoUrl, archivoFoto, quitarFoto)
    val unidadesPrecio = unidadesDeOferta(subtipo)
    val opcionesModalidad = modalidadesDeOferta(subtipo)
    val focusManager = LocalFocusManager.current
    val scroll = rememberScrollState()
    val editable = !form.guardando
    val esquema = MaterialTheme.colorScheme
    val categorias = form.categorias.filter { it.admiteOferta(subtipo) }
    val categoria = categorias.firstOrNull { it.id == categoriaId }

    val provincia = ubigeos.provincias.firstOrNull { it.ubigeo == provinciaUbigeo }
    val distrito = provincia?.distritos?.firstOrNull { it.ubigeo == distritoUbigeo }
    val vistaPrevia = form.vistaPrevia
    BackHandler {
        if (!form.guardando) {
            if (vistaPrevia != null) onVolverAEditar() else onCancelar()
        }
    }
    if (vistaPrevia != null) {
        VistaPreviaNegocio(
            negocio = vistaPrevia,
            categoria = vistaPrevia.categoriaPersonalizada
                ?: form.categorias.firstOrNull { it.id == vistaPrevia.categoriaId }?.nombre,
            fotoLocal = form.fotoLocal,
            ubicacion = listOfNotNull(distrito?.nombre, provincia?.nombre).distinct().joinToString(" · "),
            fotoGuardada = negocio?.tieneFotoAdjunta == 1 && vistaPrevia.quitarFotoAdjunta != true,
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
            borrador?.tipoAnterior?.let {
                Text("En tu solicitud indicaste $it en ${borrador.distritoAnterior}. Selecciona su categoría y distrito.")
            }

            SeccionFicha("Ficha del negocio", Icons.Outlined.Storefront) {
                ViajandoField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre del negocio",
                    acentoBorde = esquema.secondary,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoSelector(
                    etiqueta = "¿Qué ofreces?",
                    indicacion = "Elegir producto o servicio",
                    opciones = tiposOferta.keys.toList(),
                    seleccion = subtipo.takeIf { it in tiposOferta },
                    textoOpcion = tiposOferta::getValue,
                    onSeleccionar = { tipo ->
                        if (subtipo != tipo) {
                            subtipo = tipo
                            unidadPrecio = ""
                            modalidad = ""
                            if (categoria?.admiteOferta(tipo) != true) {
                                categoriaId = null
                                categoriaPersonalizada = ""
                            }
                        }
                    },
                    icono = Icons.Outlined.Inventory2,
                    habilitado = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoSelector(
                    etiqueta = if (esProducto) "Categoría del producto" else "Categoría del servicio",
                    indicacion = if (categorias.isEmpty()) "Sin categorías disponibles" else "Seleccionar categoría",
                    opciones = categorias,
                    seleccion = categoria,
                    textoOpcion = { it.nombre },
                    onSeleccionar = {
                        if (categoriaId != it.id) categoriaPersonalizada = ""
                        categoriaId = it.id
                    },
                    icono = Icons.Outlined.Category,
                    habilitado = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (categoria?.permitePersonalizada == 1) {
                    ViajandoField(
                        value = categoriaPersonalizada,
                        onValueChange = { categoriaPersonalizada = it },
                        label = if (esProducto) "¿Qué producto ofreces?" else "¿Qué servicio ofreces?",
                        supportingText = if (esProducto) "Ej. Cerámica decorativa" else "Ej. Guarda de equipaje",
                        acentoBorde = esquema.secondary,
                        enabled = editable,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ViajandoField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = "Descripción",
                    supportingText = if (esProducto) "Describe el producto, su presentación o materiales."
                        else "Explica qué incluye el servicio.",
                    acentoBorde = esquema.secondary,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                FotoFichaField(
                    foto = foto,
                    tieneAdjunta = negocio?.tieneFotoAdjunta == 1,
                    onCambiar = {
                        fotoUrl = it.enlace
                        archivoFoto = it.archivo
                        quitarFoto = it.quitarAdjunta
                    },
                    onProcesando = { procesandoFoto = it },
                    habilitado = editable,
                    acento = esquema.secondary,
                )
            }

            SeccionFicha("Ubicación", Icons.Outlined.Place, turquesa = true) {
                SelectorUbigeo(
                    estado = ubigeos,
                    provinciaUbigeo = provinciaUbigeo,
                    distritoUbigeo = distritoUbigeo,
                    onProvincia = {
                        if (provinciaUbigeo != it) distritoUbigeo = null
                        provinciaUbigeo = it
                    },
                    onDistrito = { distritoUbigeo = it },
                    onReintentar = onRecargarUbigeos,
                    habilitado = editable,
                )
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
                    label = "Sector o referencia (opcional)",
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

            SeccionFicha(if (esProducto) "Venta y entrega" else "Atención y precio", Icons.Outlined.Schedule) {
                ViajandoSelector(
                    etiqueta = if (esProducto) "Entrega (opcional)" else "Reserva (opcional)",
                    indicacion = "Sin especificar",
                    opciones = listOf("") + opcionesModalidad.keys,
                    seleccion = modalidad.takeIf { it in opcionesModalidad },
                    textoOpcion = { opcionesModalidad[it] ?: "Sin especificar" },
                    onSeleccionar = { modalidad = it },
                    icono = Icons.Outlined.Schedule,
                    habilitado = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = horario,
                    onValueChange = { horario = it },
                    label = if (esProducto) "Horario de venta (opcional)" else "Horario de atención",
                    acentoBorde = esquema.secondary,
                    singleLine = false,
                    maxLines = 3,
                    enabled = editable,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = contacto,
                    onValueChange = { contacto = it },
                    label = if (esProducto) "Contacto para pedidos" else "Contacto para consultas o reservas",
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
                    etiqueta = if (esProducto) "Precio por" else "Unidad de cobro",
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

        ViajandoCard(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                .padding(horizontal = ViajandoEspacios.pantalla)
                .padding(bottom = ViajandoEspacios.pequeno),
        ) {
            form.error?.let { AvisoFormulario(mensaje = it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ViajandoBotonTexto(onClick = onCancelar, enabled = editable) { Text("Cancelar") }
                ViajandoButton(
                    texto = "Ver vista previa",
                    onClick = {
                        focusManager.clearFocus()
                        onPrepararVistaPrevia(
                            DatosFormularioNegocio(
                                nombre = nombre, categoriaId = categoriaId, descripcion = descripcion,
                                direccion = direccion, zona = zona, latitud = latitud, longitud = longitud,
                                precio = precio, unidadPrecio = unidadPrecio, horario = horario,
                                contacto = contacto, foto = foto, subtipo = subtipo,
                                categoriaPersonalizada = categoriaPersonalizada,
                                modalidad = modalidad.ifBlank { null }, distritoUbigeo = distritoUbigeo,
                            ),
                        )
                    },
                    enabled = editable && !procesandoFoto,
                    icono = Icons.Outlined.Visibility,
                    acento = ViajandoButtonAcento.TURQUESA,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun SeccionFicha(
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
internal fun AvisoFormulario(mensaje: String, titulo: String? = null) {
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
