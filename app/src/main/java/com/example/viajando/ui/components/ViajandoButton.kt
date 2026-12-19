package com.example.viajando.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.theme.ViajandoColor

enum class ViajandoButtonAcento { PRINCIPAL, ROSA, TURQUESA }
enum class ViajandoButtonEstilo { PRINCIPAL, BORDE }

private val espacioInternoBoton = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

/** Reserva el relleno de marca para la acción principal del bloque o pantalla. */
@Composable
fun ViajandoButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.PRINCIPAL,
    icono: ImageVector? = null,
    estilo: ViajandoButtonEstilo = ViajandoButtonEstilo.PRINCIPAL,
) {
    val contenido: @Composable RowScope.() -> Unit = {
        Text(texto, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }

    if (estilo == ViajandoButtonEstilo.BORDE) {
        ViajandoBotonConBorde(onClick, modifier, enabled, icono, acento, contenido)
        return
    }

    val turquesa = acento == ViajandoButtonAcento.TURQUESA
    val esquema = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, when {
            !enabled -> esquema.outlineVariant
            turquesa -> esquema.tertiary
            else -> esquema.secondary
        }),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (turquesa) esquema.tertiaryContainer else esquema.secondaryContainer,
            contentColor = if (turquesa) esquema.onTertiaryContainer else esquema.onSecondaryContainer,
            disabledContainerColor = esquema.surfaceContainerHigh,
            disabledContentColor = esquema.onSurfaceVariant.copy(alpha = 0.65f),
        ),
        contentPadding = espacioInternoBoton,
    ) {
        IconoDelBoton(icono ?: Icons.AutoMirrored.Outlined.ArrowForward)
        contenido()
    }
}

@Composable
fun ViajandoBotonConBorde(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icono: ImageVector? = null,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.PRINCIPAL,
    contenido: @Composable RowScope.() -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    val (borde, texto) = when (acento) {
        ViajandoButtonAcento.ROSA -> esquema.secondary to esquema.onSecondaryContainer
        ViajandoButtonAcento.TURQUESA -> esquema.tertiary to esquema.onTertiaryContainer
        ViajandoButtonAcento.PRINCIPAL -> esquema.outline to esquema.onSurface
    }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (enabled) borde else esquema.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = texto),
        contentPadding = espacioInternoBoton,
    ) {
        icono?.let { IconoDelBoton(it) }
        contenido()
    }
}

@Composable
fun ViajandoBotonTexto(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icono: ImageVector? = null,
    contenido: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        contentPadding = espacioInternoBoton,
    ) {
        icono?.let { IconoDelBoton(it) }
        contenido()
    }
}

@Composable
fun ViajandoBackButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    ViajandoBotonConBorde(onClick, modifier, enabled, Icons.AutoMirrored.Filled.ArrowBack) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Borde por grupo de catálogo y fondo suave para el filtro activo. */
@Composable
fun ViajandoFiltro(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.PRINCIPAL,
    dorado: Boolean = false,
    fondoEnReposo: Boolean = false,
) {
    val esquema = MaterialTheme.colorScheme
    val oscuro = esquema.background == ViajandoColor.FondoOscuro
    val (borde, fondo, texto) = if (dorado) {
        if (oscuro) Triple(ViajandoColor.DoradoNoche, ViajandoColor.DoradoSeleccionadoNoche, ViajandoColor.TintaDoradaNoche)
        else Triple(ViajandoColor.Dorado, ViajandoColor.DoradoSeleccionado, ViajandoColor.TintaDorada)
    } else when (acento) {
        ViajandoButtonAcento.ROSA -> Triple(esquema.secondary, esquema.secondaryContainer, esquema.onSecondaryContainer)
        ViajandoButtonAcento.TURQUESA -> Triple(esquema.tertiary, esquema.tertiaryContainer, esquema.onTertiaryContainer)
        ViajandoButtonAcento.PRINCIPAL -> Triple(esquema.outline, esquema.surfaceContainerHighest, esquema.onSurface)
    }
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        leadingIcon = if (selected) { { Icon(Icons.Filled.Check, contentDescription = null, tint = texto, modifier = Modifier.size(16.dp)) } }
            else null,
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = borde,
            selectedBorderColor = borde,
            selectedBorderWidth = 1.dp,
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = when {
                dorado && oscuro -> ViajandoColor.FondoDoradoNoche
                dorado -> ViajandoColor.DoradoSuave
                fondoEnReposo -> lerp(esquema.surface, fondo, 0.55f)
                else -> Color.Transparent
            },
            labelColor = texto,
            selectedContainerColor = fondo,
            selectedLabelColor = texto,
        ),
    )
}

@Composable
private fun IconoDelBoton(icono: ImageVector) {
    Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp))
}
