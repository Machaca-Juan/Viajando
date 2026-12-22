package com.example.viajando.ui.screens.cuentas.negocios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.viajando.feature.cuentas.model.CoordenadasNegocio
import com.example.viajando.ui.components.ViajandoBotonConBorde
import com.example.viajando.ui.components.ViajandoButtonAcento
import com.example.viajando.ui.components.ViajandoDesplegable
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
        ViajandoBotonConBorde(
            onClick = { abrirMapa(usarUbicacion = false) },
            enabled = habilitado,
            icono = Icons.Outlined.Map,
            acento = ViajandoButtonAcento.TURQUESA,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (punto == null) "Elegir en el mapa" else "Cambiar punto en el mapa") }
        ViajandoBotonConBorde(
            onClick = { abrirMapa(usarUbicacion = true) },
            enabled = habilitado,
            icono = Icons.Outlined.MyLocation,
            acento = ViajandoButtonAcento.TURQUESA,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Usar mi ubicación") }
        ViajandoDesplegable(
            texto = "Ubicación avanzada",
            expandido = mostrarAvanzada,
            onClick = { mostrarAvanzada = !mostrarAvanzada },
            habilitado = habilitado,
            acento = esquema.tertiary,
            icono = Icons.Outlined.Tune,
        )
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
