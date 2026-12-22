package com.example.viajando.ui.screens.cuentas.propuestas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import com.example.viajando.feature.cuentas.data.remote.dto.CategoriaResponse
import com.example.viajando.feature.ubicacion.EstadoUbigeos
import com.example.viajando.feature.ubicacion.SelectorUbigeo
import com.example.viajando.ui.components.ViajandoBackButton
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoCard
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.components.ViajandoSelector
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.formularios.FotoFicha
import com.example.viajando.ui.screens.cuentas.formularios.FotoFichaField
import com.example.viajando.ui.screens.cuentas.formularios.GuiaAtractivoFormulario
import com.example.viajando.ui.screens.cuentas.negocios.AvisoFormulario
import com.example.viajando.ui.screens.cuentas.negocios.SeccionFicha
import com.example.viajando.ui.screens.cuentas.negocios.UbicacionNegocio

@Composable
internal fun PropuestaLugarFormulario(
    formulario: FormularioPropuestaLugar,
    categorias: List<CategoriaResponse>,
    onCambiar: ((FormularioPropuestaLugar) -> FormularioPropuestaLugar) -> Unit,
    onEnviar: () -> Unit,
    onVolver: () -> Unit,
    ubigeos: EstadoUbigeos = EstadoUbigeos(),
    onRecargarUbigeos: () -> Unit = {},
) {
    val esquema = MaterialTheme.colorScheme
    var procesandoFoto by remember { mutableStateOf(false) }
    val habilitado = !formulario.enviando
    val foco = LocalFocusManager.current
    val volver = {
        foco.clearFocus()
        onVolver()
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(ViajandoEspacios.pantalla),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pantalla),
        ) {
            ViajandoBackButton(texto = "Volver a Mis propuestas", onClick = volver, enabled = habilitado)
            formulario.original?.motivoRechazo?.let { AvisoFormulario(mensaje = it, titulo = "Qué corregir") }

            SeccionFicha("Ficha del lugar", Icons.Outlined.Place) {
                CampoPropuesta(
                    "Nombre del lugar", formulario.nombre, { valor -> onCambiar { it.copy(nombre = valor) } },
                    habilitado, esquema.secondary,
                )
                ViajandoSelector(
                    etiqueta = "Tipo de lugar",
                    indicacion = "Seleccionar tipo",
                    opciones = SubtipoPropuesta.entries,
                    seleccion = formulario.subtipo,
                    textoOpcion = { it.etiqueta },
                    onSeleccionar = { subtipo -> onCambiar { it.copy(subtipo = subtipo) } },
                    icono = Icons.Outlined.Place,
                    habilitado = habilitado,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoSelector(
                    etiqueta = "Categoría turística",
                    indicacion = "Elegir categoría turística",
                    opciones = categorias,
                    seleccion = categorias.firstOrNull { it.id == formulario.categoriaId },
                    textoOpcion = { it.nombre },
                    onSeleccionar = { categoria -> onCambiar { it.copy(categoriaId = categoria.id) } },
                    icono = Icons.Outlined.Category,
                    habilitado = habilitado,
                    modifier = Modifier.fillMaxWidth(),
                )
                ViajandoField(
                    value = formulario.descripcion,
                    onValueChange = { valor -> onCambiar { it.copy(descripcion = valor) } },
                    label = "Descripción",
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6,
                    enabled = habilitado,
                    acentoBorde = esquema.secondary,
                    modifier = Modifier.fillMaxWidth(),
                )
                FotoFichaField(
                    foto = FotoFicha(formulario.fotoUrl, formulario.fotoLocal, formulario.quitarFotoAdjunta),
                    tieneAdjunta = formulario.original?.tieneFotoAdjunta == 1,
                    onCambiar = { foto ->
                        onCambiar { it.copy(fotoUrl = foto.enlace, fotoLocal = foto.archivo, quitarFotoAdjunta = foto.quitarAdjunta) }
                    },
                    onProcesando = { procesandoFoto = it },
                    habilitado = habilitado,
                    acento = esquema.secondary,
                )
            }

            SeccionFicha("Ubicación", Icons.Outlined.Place, turquesa = true) {
                SelectorUbigeo(
                    estado = ubigeos,
                    provinciaUbigeo = formulario.provinciaUbigeo,
                    distritoUbigeo = formulario.distritoUbigeo,
                    onProvincia = { provincia ->
                        onCambiar {
                            if (provincia == it.provinciaUbigeo) it
                            else it.copy(provinciaUbigeo = provincia, distritoUbigeo = null)
                        }
                    },
                    onDistrito = { distrito -> onCambiar { it.copy(distritoUbigeo = distrito) } },
                    onReintentar = onRecargarUbigeos,
                    habilitado = habilitado,
                )
                CampoPropuesta(
                    "Dirección", formulario.direccion, { valor -> onCambiar { it.copy(direccion = valor) } },
                    habilitado, esquema.tertiary,
                )
                CampoPropuesta(
                    "Sector o referencia (opcional)", formulario.zona, { valor -> onCambiar { it.copy(zona = valor) } },
                    habilitado, esquema.tertiary,
                )
                UbicacionNegocio(
                    latitud = formulario.latitud,
                    longitud = formulario.longitud,
                    onLatitud = { valor -> onCambiar { it.copy(latitud = valor) } },
                    onLongitud = { valor -> onCambiar { it.copy(longitud = valor) } },
                    habilitado = habilitado,
                    entidad = "lugar",
                )
            }

            SeccionFicha("Datos de visita", Icons.Outlined.Event) {
                if (formulario.subtipo.admiteFechas) {
                    CampoPropuesta(
                        "Fecha inicial (AAAA-MM-DD)", formulario.fechaInicio,
                        { valor -> onCambiar { it.copy(fechaInicio = valor) } },
                        habilitado, esquema.secondary,
                    )
                    CampoPropuesta(
                        "Fecha final (AAAA-MM-DD)", formulario.fechaFin,
                        { valor -> onCambiar { it.copy(fechaFin = valor) } },
                        habilitado, esquema.secondary,
                    )
                }
                CampoPropuesta(
                    "Horario (opcional)", formulario.horario, { valor -> onCambiar { it.copy(horario = valor) } },
                    habilitado, esquema.secondary,
                )
                CampoPropuesta(
                    "Contacto público (opcional)", formulario.contacto,
                    { valor -> onCambiar { it.copy(contacto = valor) } },
                    habilitado, esquema.secondary,
                )
            }

            GuiaAtractivoFormulario(
                guia = formulario.guia,
                onCambiar = { guia -> onCambiar { it.copy(guia = guia) } },
                habilitado = habilitado,
            )

            SeccionFicha("Crédito público", Icons.Outlined.Visibility, turquesa = true) {
                Row(
                    modifier = Modifier.fillMaxWidth().toggleable(
                        value = formulario.mostrarCredito,
                        enabled = habilitado,
                        role = Role.Switch,
                        onValueChange = { valor -> onCambiar { it.copy(mostrarCredito = valor) } },
                    ),
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.contenido),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mostrar mi nombre cuando se publique", modifier = Modifier.weight(1f))
                    Switch(checked = formulario.mostrarCredito, onCheckedChange = null, enabled = habilitado)
                }
            }
        }
        ViajandoCard(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = ViajandoEspacios.pantalla)
                .padding(bottom = ViajandoEspacios.pequeno),
        ) {
            formulario.error?.let { AvisoFormulario(mensaje = it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ViajandoBotonTexto(onClick = volver, enabled = habilitado) { Text("Cancelar") }
                ViajandoButton(
                    texto = if (formulario.enviando) "Enviando…" else "Enviar a revisión",
                    onClick = {
                        foco.clearFocus()
                        onEnviar()
                    },
                    enabled = habilitado && !procesandoFoto,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CampoPropuesta(
    etiqueta: String,
    valor: String,
    onCambiar: (String) -> Unit,
    habilitado: Boolean,
    acento: Color,
) {
    ViajandoField(
        value = valor,
        onValueChange = onCambiar,
        label = etiqueta,
        enabled = habilitado,
        acentoBorde = acento,
        modifier = Modifier.fillMaxWidth(),
    )
}
