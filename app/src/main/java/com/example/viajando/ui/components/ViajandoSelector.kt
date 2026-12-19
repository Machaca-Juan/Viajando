package com.example.viajando.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.theme.ViajandoEspacios

/** Selector de solo lectura para formularios con opciones predefinidas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ViajandoSelector(
    etiqueta: String,
    indicacion: String,
    opciones: List<T>,
    seleccion: T?,
    textoOpcion: (T) -> String,
    onSeleccionar: (T) -> Unit,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    acento: Color = MaterialTheme.colorScheme.secondary,
) {
    var abierto by remember { mutableStateOf(false) }
    val disponible = habilitado && opciones.isNotEmpty()
    val expandido = abierto && disponible
    val esquema = MaterialTheme.colorScheme
    val fondo = if (expandido) fondoControlActivo(acento) else Color.Transparent

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { abierto = it && disponible },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = seleccion?.let(textoOpcion) ?: indicacion,
            onValueChange = {},
            label = { Text(etiqueta, style = MaterialTheme.typography.labelMedium) },
            leadingIcon = { Icon(icono, contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier.fillMaxWidth().menuAnchor(
                ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                enabled = disponible,
            ),
            shape = MaterialTheme.shapes.medium,
            singleLine = true,
            readOnly = true,
            enabled = disponible,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = fondo,
                unfocusedContainerColor = fondo,
                disabledContainerColor = Color.Transparent,
                focusedBorderColor = acento,
                unfocusedBorderColor = acento,
                disabledBorderColor = acento.copy(alpha = 0.4f),
                focusedLabelColor = esquema.onSurface,
                focusedLeadingIconColor = esquema.onSurface,
                unfocusedLeadingIconColor = esquema.onSurfaceVariant,
                focusedTrailingIconColor = esquema.onSurface,
                unfocusedTrailingIconColor = esquema.onSurfaceVariant,
                disabledTextColor = esquema.onSurfaceVariant,
                disabledLabelColor = esquema.onSurfaceVariant,
            ),
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { abierto = false },
            containerColor = esquema.surfaceContainerLow,
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(textoOpcion(opcion)) },
                    onClick = {
                        onSeleccionar(opcion)
                        abierto = false
                    },
                    modifier = Modifier.semantics { selected = opcion == seleccion },
                    trailingIcon = if (opcion == seleccion) {
                        { Icon(Icons.Filled.Check, contentDescription = null, tint = esquema.onSurface) }
                    } else null,
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

/** Control para secciones de un formulario que se despliegan en la propia pantalla. */
@Composable
fun ViajandoDesplegable(
    texto: String,
    expandido: Boolean,
    onClick: () -> Unit,
    habilitado: Boolean = true,
    acento: Color = MaterialTheme.colorScheme.secondary,
    icono: ImageVector? = null,
) {
    val esquema = MaterialTheme.colorScheme
    val activo = expandido && habilitado
    Surface(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().semantics {
            stateDescription = if (expandido) "Expandido" else "Contraído"
        },
        shape = MaterialTheme.shapes.medium,
        color = if (activo) fondoControlActivo(acento) else Color.Transparent,
        contentColor = if (habilitado) esquema.onSurface else esquema.onSurfaceVariant,
        border = BorderStroke(1.dp, if (habilitado) acento else acento.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp).padding(
                horizontal = ViajandoEspacios.contenido,
                vertical = ViajandoEspacios.pequeno,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
        ) {
            icono?.let { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) }
            Text(texto, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Icon(if (expandido) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
        }
    }
}
