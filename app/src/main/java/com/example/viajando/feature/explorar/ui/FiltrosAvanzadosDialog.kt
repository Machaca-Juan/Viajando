package com.example.viajando.feature.explorar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.viajando.feature.cuentas.ui.unidadesDeOferta
import com.example.viajando.feature.explorar.model.TipoLugar
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.SelectorUbigeo
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
internal fun FiltrosAvanzadosDialog(
    tipoInicial: TipoLugar?,
    iniciales: FiltrosAvanzados,
    ubigeos: EstadoUbigeos,
    onRecargarUbigeos: () -> Unit,
    onCerrar: () -> Unit,
    onAplicar: (TipoLugar?, FiltrosAvanzados) -> Unit,
) {
    var tipo by rememberSaveable { mutableStateOf(tipoInicial) }
    var provincia by rememberSaveable { mutableStateOf(iniciales.provinciaUbigeo) }
    var distrito by rememberSaveable { mutableStateOf(iniciales.distritoUbigeo) }
    var subtipo by rememberSaveable { mutableStateOf(iniciales.subtipo) }
    var precioMin by rememberSaveable { mutableStateOf(iniciales.precioMinCentimos?.enSolesParaFiltro().orEmpty()) }
    var precioMax by rememberSaveable { mutableStateOf(iniciales.precioMaxCentimos?.enSolesParaFiltro().orEmpty()) }
    var unidad by rememberSaveable { mutableStateOf(iniciales.unidadPrecio) }
    var estrellas by rememberSaveable { mutableStateOf(iniciales.puntuacionMinima ?: 0) }
    var fiestas by rememberSaveable { mutableStateOf(iniciales.fiestasProximas) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val tipoLabel = mapOf("" to "Todo el catálogo", "ATRACTIVO" to "Lugares turísticos", "NEGOCIO" to "Bienes y servicios")
    val esquema = MaterialTheme.colorScheme
    val enNegocios = tipo == TipoLugar.NEGOCIO
    val acento = if (enNegocios) esquema.tertiary else esquema.secondary

    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
                .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.88).dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Column(Modifier.imePadding()) {
                Text(
                    "Búsqueda avanzada",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(ViajandoEspacios.pantalla),
                )
                HorizontalDivider(color = esquema.outlineVariant)
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                        .padding(ViajandoEspacios.pantalla),
                    verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
                ) {
                    ViajandoSelector(
                        etiqueta = "Catálogo",
                        indicacion = "Todo el catálogo",
                        opciones = tipoLabel.keys.toList(),
                        seleccion = tipo?.name,
                        textoOpcion = tipoLabel::getValue,
                        onSeleccionar = { opcion ->
                            val nuevo = TipoLugar.entries.firstOrNull { it.name == opcion }
                            if (tipo != nuevo) {
                                tipo = nuevo
                                subtipo = null
                                precioMin = ""
                                precioMax = ""
                                unidad = null
                                fiestas = false
                                error = null
                            }
                        },
                        icono = Icons.Outlined.Category,
                        acento = acento,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SelectorUbigeo(
                        estado = ubigeos, provinciaUbigeo = provincia, distritoUbigeo = distrito,
                        onProvincia = {
                            if (provincia != it) distrito = null
                            provincia = it
                        },
                        onDistrito = { distrito = it },
                        onReintentar = onRecargarUbigeos,
                        esFiltro = true,
                        acento = acento,
                    )
                    ViajandoSelector(
                        etiqueta = "Valoración mínima",
                        indicacion = "Cualquier valoración",
                        opciones = listOf(0, 3, 4, 5),
                        seleccion = estrellas,
                        textoOpcion = { if (it == 0) "Cualquier valoración" else "$it estrellas o más" },
                        onSeleccionar = { estrellas = it },
                        icono = Icons.Outlined.StarOutline,
                        acento = acento,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    tipo?.let { grupo ->
                        val subtipos = if (grupo == TipoLugar.NEGOCIO) {
                            mapOf("" to "Productos y servicios", "BIEN" to "Productos", "SERVICIO" to "Servicios")
                        } else {
                            mapOf("" to "Todos los lugares", "ATRACTIVO_TURISTICO" to "Atractivos", "FESTIVIDAD" to "Fiestas y eventos")
                        }
                        ViajandoSelector(
                            etiqueta = if (grupo == TipoLugar.NEGOCIO) "Tipo de oferta" else "Tipo de lugar",
                            indicacion = subtipos.getValue(""),
                            opciones = subtipos.keys.toList(),
                            seleccion = subtipo,
                            textoOpcion = subtipos::getValue,
                            onSeleccionar = {
                                subtipo = it.ifEmpty { null }
                                unidad = unidad?.takeIf { cobro -> it.isEmpty() || cobro in unidadesDeOferta(it) }
                                if (it == "ATRACTIVO_TURISTICO") fiestas = false
                            },
                            icono = Icons.Outlined.Category,
                            acento = acento,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (grupo == TipoLugar.NEGOCIO) {
                            Row(horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                                ViajandoField(
                                    value = precioMin, onValueChange = { precioMin = it; error = null },
                                    label = "Desde S/", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    acentoBorde = acento,
                                )
                                ViajandoField(
                                    value = precioMax, onValueChange = { precioMax = it; error = null },
                                    label = "Hasta S/", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    acentoBorde = acento,
                                )
                            }
                            val cobros = mapOf("" to "Cualquier unidad") + when (val seleccion = subtipo) {
                                null -> unidadesDeOferta("BIEN") + unidadesDeOferta("SERVICIO")
                                else -> unidadesDeOferta(seleccion)
                            }
                            ViajandoSelector(
                                etiqueta = "Unidad de precio",
                                indicacion = "Cualquier unidad",
                                opciones = cobros.keys.toList(),
                                seleccion = unidad,
                                textoOpcion = cobros::getValue,
                                onSeleccionar = { unidad = it.ifEmpty { null } },
                                icono = Icons.Outlined.Payments,
                                acento = acento,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else if (subtipo != "ATRACTIVO_TURISTICO") {
                            Row(
                                modifier = Modifier.fillMaxWidth().toggleable(fiestas, role = Role.Switch) { fiestas = it },
                                horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Fiestas en los próximos 30 días", Modifier.weight(1f))
                                Switch(checked = fiestas, onCheckedChange = null)
                            }
                        }
                    }
                    error?.let { Text(it, color = esquema.error) }
                }
                HorizontalDivider(color = esquema.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(ViajandoEspacios.pequeno),
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ViajandoBotonTexto(onClick = onCerrar) { Text("Cancelar") }
                    ViajandoButton(
                        texto = "Aplicar filtros",
                        acento = if (enNegocios) ViajandoButtonAcento.TURQUESA else ViajandoButtonAcento.ROSA,
                        onClick = {
                            val min = precioDeFiltro(precioMin)
                            val max = precioDeFiltro(precioMax)
                            error = when {
                                precioMin.isNotBlank() && min == null -> "Revisa el precio mínimo."
                                precioMax.isNotBlank() && max == null -> "Revisa el precio máximo."
                                min != null && max != null && min > max -> "El mínimo debe ser menor o igual al máximo."
                                else -> null
                            }
                            if (error == null) {
                                onAplicar(
                                    tipo,
                                    FiltrosAvanzados(provincia, distrito, subtipo, min, max, unidad, estrellas.takeIf { it > 0 }, fiestas),
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}
