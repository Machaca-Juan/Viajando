package com.example.viajando.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.theme.ViajandoColor

/** Rosa pastel para acciones principales y turquesa para las acciones de viaje. */
enum class ViajandoButtonAcento { PRINCIPAL, ROSA, TURQUESA }

@Composable
fun ViajandoButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.PRINCIPAL,
    icono: ImageVector? = null,
) {
    val turquesa = acento == ViajandoButtonAcento.TURQUESA
    val esquema = MaterialTheme.colorScheme
    val colorBorde = if (turquesa) esquema.tertiary else esquema.secondary
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (enabled) colorBorde else MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (turquesa) esquema.tertiaryContainer else ViajandoColor.RosaSuave,
            contentColor = if (turquesa) esquema.onTertiaryContainer else ViajandoColor.TintaRosa,
        ),
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Acción secundaria de navegación con flecha y borde neutro. */
@Composable
fun ViajandoBackButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val esquema = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (enabled) esquema.outline else esquema.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = esquema.onSurfaceVariant),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}
