package com.example.viajando.feature.cuentas.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import com.example.viajando.ui.components.ViajandoButton
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoField
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
internal fun UbicacionNegocio(
    latitud: String,
    longitud: String,
    onLatitud: (String) -> Unit,
    onLongitud: (String) -> Unit,
    habilitado: Boolean,
    entidad: String = "negocio",
) {
    var mostrarMapa by rememberSaveable { mutableStateOf(false) }
    var usarUbicacionAlAbrir by rememberSaveable { mutableStateOf(false) }
    var mostrarAvanzada by rememberSaveable { mutableStateOf(false) }
    val punto = CoordenadasNegocio.desdeTexto(latitud, longitud)
    val hayCoordenadas = latitud.isNotBlank() || longitud.isNotBlank()
    val focusManager = LocalFocusManager.current
    val esquema = MaterialTheme.colorScheme

    fun abrirMapa(usarUbicacion: Boolean) {
        focusManager.clearFocus()
        usarUbicacionAlAbrir = usarUbicacion
        mostrarMapa = true
    }

    Column(verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno)) {
        val mensaje = when {
            punto != null -> "Ubicación seleccionada."
            hayCoordenadas -> "Revisa las coordenadas en Ubicación avanzada."
            else -> "Marca la ubicación del $entidad."
        }
        if (punto != null) {
            Surface(
                color = esquema.tertiaryContainer,
                contentColor = esquema.onTertiaryContainer,
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = ViajandoEspacios.contenido, vertical = ViajandoEspacios.pequeno),
                    horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(mensaje, style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            Text(
                mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = if (hayCoordenadas) esquema.error else esquema.onSurfaceVariant,
            )
        }
        ViajandoButton(
            texto = if (punto == null) "Elegir en el mapa" else "Cambiar punto en el mapa",
            onClick = { abrirMapa(usarUbicacion = false) },
            enabled = habilitado,
            acento = ViajandoButtonAcento.TURQUESA,
            icono = Icons.Outlined.Map,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
            onClick = { abrirMapa(usarUbicacion = true) },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, if (habilitado) esquema.tertiary else esquema.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = esquema.onTertiaryContainer),
        ) {
            Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Usar mi ubicación", modifier = Modifier.padding(start = ViajandoEspacios.pequeno))
        }
        Surface(
            onClick = { mostrarAvanzada = !mostrarAvanzada },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth().semantics {
                stateDescription = if (mostrarAvanzada) "Expandida" else "Contraída"
            },
            color = esquema.surfaceContainer,
            contentColor = esquema.onSurface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, esquema.outlineVariant),
        ) {
            Row(
                modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = ViajandoEspacios.contenido),
                horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Ubicación avanzada", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Icon(
                    if (mostrarAvanzada) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                )
            }
        }
        if (mostrarAvanzada) {
            ViajandoField(
                value = latitud,
                onValueChange = onLatitud,
                label = "Latitud (ej. -15.8402)",
                acentoBorde = esquema.tertiary,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth(),
            )
            ViajandoField(
                value = longitud,
                onValueChange = onLongitud,
                label = "Longitud (ej. -70.0219)",
                acentoBorde = esquema.tertiary,
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (mostrarMapa) {
        SelectorUbicacionNegocio(
            puntoInicial = punto,
            usarUbicacionAlAbrir = usarUbicacionAlAbrir,
            entidad = entidad,
            onCerrar = { mostrarMapa = false },
            onConfirmar = {
                onLatitud(it.latitud.toString())
                onLongitud(it.longitud.toString())
                mostrarMapa = false
            },
        )
    }
}
