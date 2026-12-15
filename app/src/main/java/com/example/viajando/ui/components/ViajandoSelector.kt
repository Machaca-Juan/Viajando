package com.example.viajando.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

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
) {
    var abierto by remember { mutableStateOf(false) }
    val disponible = habilitado && opciones.isNotEmpty()
    val expandido = abierto && disponible
    val esquema = MaterialTheme.colorScheme
    val fondo = lerp(esquema.surface, esquema.secondaryContainer, 0.6f)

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
                disabledContainerColor = esquema.surfaceContainerLow,
                focusedBorderColor = esquema.secondary,
                unfocusedBorderColor = esquema.secondary,
                disabledBorderColor = esquema.outlineVariant,
                focusedLabelColor = esquema.onSecondaryContainer,
                unfocusedLabelColor = esquema.onSecondaryContainer,
                focusedLeadingIconColor = esquema.onSecondaryContainer,
                unfocusedLeadingIconColor = esquema.onSecondaryContainer,
                focusedTrailingIconColor = esquema.onSecondaryContainer,
                unfocusedTrailingIconColor = esquema.onSecondaryContainer,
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
                        { Icon(Icons.Filled.Check, contentDescription = null, tint = esquema.onTertiaryContainer) }
                    } else null,
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}
