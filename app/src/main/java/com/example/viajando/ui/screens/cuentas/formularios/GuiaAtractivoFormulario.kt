package com.example.viajando.ui.screens.cuentas.formularios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.viajando.ui.components.ViajandoBotonTexto
import com.example.viajando.ui.components.ViajandoDesplegable
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.screens.cuentas.negocios.SeccionFicha

@Composable
internal fun GuiaAtractivoFormulario(
    guia: DatosGuiaAtractivo,
    onCambiar: (DatosGuiaAtractivo) -> Unit,
    habilitado: Boolean,
) {
    var expandida by rememberSaveable { mutableStateOf(guia != DatosGuiaAtractivo()) }
    SeccionFicha("Guía del visitante", Icons.Outlined.Explore, turquesa = true) {
        ViajandoDesplegable(
            texto = if (expandida) "Ocultar campos de la guía" else "Completar guía (opcional)",
            expandido = expandida,
            onClick = { expandida = !expandida },
            habilitado = habilitado,
            acento = MaterialTheme.colorScheme.tertiary,
        )
        if (expandida) {
            Text("Condiciones de visita", style = MaterialTheme.typography.titleSmall)
            CampoGuia(
                "Altitud (m s. n. m.)", guia.altitudMetros, { onCambiar(guia.copy(altitudMetros = it)) },
                habilitado, teclado = KeyboardType.Number,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
                CampoGuia(
                    "Mínima (°C)", guia.temperaturaMinC, { onCambiar(guia.copy(temperaturaMinC = it)) },
                    habilitado, modifier = Modifier.weight(1f),
                )
                CampoGuia(
                    "Máxima (°C)", guia.temperaturaMaxC, { onCambiar(guia.copy(temperaturaMaxC = it)) },
                    habilitado, modifier = Modifier.weight(1f),
                )
            }
            CampoGuia(
                "Referencia de temperatura", guia.referenciaTemperatura,
                { onCambiar(guia.copy(referenciaTemperatura = it)) },
                habilitado, ayuda = "Ej. Temperatura habitual durante la temporada seca",
            )
            CampoGuia("Mejor época para visitar", guia.mejorEpoca, { onCambiar(guia.copy(mejorEpoca = it)) }, habilitado)
            CampoGuia(
                "Duración sugerida de la visita (min)", guia.duracionVisitaMinutos,
                { onCambiar(guia.copy(duracionVisitaMinutos = it)) },
                habilitado, teclado = KeyboardType.Number,
            )

            Text("Acceso y planificación", style = MaterialTheme.typography.titleSmall)
            CampoGuia("Cómo llegar", guia.comoLlegar, { onCambiar(guia.copy(comoLlegar = it)) }, habilitado, multilinea = true)
            CampoGuia("Accesibilidad", guia.accesibilidad, { onCambiar(guia.copy(accesibilidad = it)) }, habilitado, multilinea = true)
            CampoGuia(
                "Reservas o permisos", guia.reservasOPermisos, { onCambiar(guia.copy(reservasOPermisos = it)) },
                habilitado, multilinea = true,
            )
            CampoGuia(
                "Enlace de la fuente (HTTPS)", guia.fuenteUrl, { onCambiar(guia.copy(fuenteUrl = it)) },
                habilitado, teclado = KeyboardType.Uri,
            )

            Text("Actividades recomendadas", style = MaterialTheme.typography.titleSmall)
            guia.actividades.forEachIndexed { indice, actividad ->
                fun cambiar(nueva: DatosActividadGuia) {
                    val actividades = guia.actividades.toMutableList().apply { this[indice] = nueva }
                    onCambiar(guia.copy(actividades = actividades))
                }
                CampoGuia("Actividad ${indice + 1}", actividad.titulo, { cambiar(actividad.copy(titulo = it)) }, habilitado)
                CampoGuia(
                    "Descripción de la actividad", actividad.descripcion, { cambiar(actividad.copy(descripcion = it)) },
                    habilitado, multilinea = true,
                )
                CampoGuia(
                    "Duración de la actividad (min)", actividad.duracionMinutos, { cambiar(actividad.copy(duracionMinutos = it)) },
                    habilitado, teclado = KeyboardType.Number,
                )
                ViajandoBotonTexto(
                    onClick = {
                        onCambiar(guia.copy(actividades = guia.actividades.toMutableList().apply { removeAt(indice) }))
                    },
                    enabled = habilitado,
                    icono = Icons.Outlined.Close,
                ) { Text("Quitar actividad ${indice + 1}") }
            }
            ViajandoBotonTexto(
                onClick = { onCambiar(guia.copy(actividades = guia.actividades + DatosActividadGuia())) },
                enabled = habilitado && guia.actividades.size < MAX_ELEMENTOS_GUIA,
                icono = Icons.Outlined.Add,
            ) { Text("Agregar actividad") }

            Text("Antes de viajar", style = MaterialTheme.typography.titleSmall)
            guia.recomendaciones.forEachIndexed { indice, recomendacion ->
                CampoGuia(
                    "Recomendación ${indice + 1}", recomendacion,
                    { texto ->
                        val recomendaciones = guia.recomendaciones.toMutableList().apply { this[indice] = texto }
                        onCambiar(guia.copy(recomendaciones = recomendaciones))
                    },
                    habilitado, multilinea = true,
                )
                ViajandoBotonTexto(
                    onClick = {
                        onCambiar(guia.copy(recomendaciones = guia.recomendaciones.toMutableList().apply { removeAt(indice) }))
                    },
                    enabled = habilitado,
                    icono = Icons.Outlined.Close,
                ) { Text("Quitar recomendación ${indice + 1}") }
            }
            ViajandoBotonTexto(
                onClick = { onCambiar(guia.copy(recomendaciones = guia.recomendaciones + "")) },
                enabled = habilitado && guia.recomendaciones.size < MAX_ELEMENTOS_GUIA,
                icono = Icons.Outlined.Add,
            ) { Text("Agregar recomendación") }
        }
    }
}

@Composable
private fun CampoGuia(
    etiqueta: String,
    valor: String,
    onCambiar: (String) -> Unit,
    habilitado: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth(),
    teclado: KeyboardType = KeyboardType.Text,
    multilinea: Boolean = false,
    ayuda: String? = null,
) {
    ViajandoField(
        value = valor,
        onValueChange = onCambiar,
        label = etiqueta,
        supportingText = ayuda,
        singleLine = !multilinea,
        minLines = if (multilinea) 2 else 1,
        maxLines = if (multilinea) 5 else 1,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        enabled = habilitado,
        acentoBorde = MaterialTheme.colorScheme.tertiary,
        modifier = modifier,
    )
}
