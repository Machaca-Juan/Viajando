package com.example.viajando.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.theme.ViajandoColor
import com.example.viajando.ui.theme.ModoApariencia

/** Variantes por categoría para que los servicios se distingan con la misma identidad visual. */
enum class ViajandoCardTipo { GENERAL, DESTACADA, NATURALEZA, CULTURA, GASTRONOMIA, ALOJAMIENTO }

fun tipoTarjetaServicio(categoria: String?): ViajandoCardTipo = when (categoria.orEmpty().lowercase()) {
    in listOf("naturaleza", "aventura", "aire libre") -> ViajandoCardTipo.NATURALEZA
    in listOf("cultura", "historia", "museo") -> ViajandoCardTipo.CULTURA
    in listOf("gastronomía", "gastronomia", "restaurante", "comida") -> ViajandoCardTipo.GASTRONOMIA
    in listOf("alojamiento", "hospedaje", "hotel") -> ViajandoCardTipo.ALOJAMIENTO
    else -> ViajandoCardTipo.GENERAL
}

/**
 * Tarjeta común para lugares, negocios, paradas del itinerario y bloques del perfil.
 * Mantiene el mismo radio, borde, fondo y separación en los tres módulos.
 */
@Composable
fun ViajandoCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(ViajandoEspacios.contenido),
    tipo: ViajandoCardTipo = ViajandoCardTipo.GENERAL,
    content: @Composable ColumnScope.() -> Unit,
) {
    val oscuro = MaterialTheme.colorScheme.background == ViajandoColor.FondoOscuro
    val (fondo, borde) = when (tipo) {
        ViajandoCardTipo.GENERAL ->
            MaterialTheme.colorScheme.surfaceContainerLow to MaterialTheme.colorScheme.outlineVariant
        ViajandoCardTipo.DESTACADA, ViajandoCardTipo.NATURALEZA ->
            (if (oscuro) ViajandoColor.SuperficieNaturalezaOscura else ViajandoColor.SuperficieNaturaleza) to
                (if (oscuro) ViajandoColor.TurquesaNoche else ViajandoColor.Turquesa)
        ViajandoCardTipo.CULTURA ->
            (if (oscuro) ViajandoColor.SuperficieCulturaOscura else ViajandoColor.SuperficieCultura) to
                (if (oscuro) ViajandoColor.RosaNoche else ViajandoColor.Rosa)
        ViajandoCardTipo.GASTRONOMIA ->
            (if (oscuro) ViajandoColor.SuperficieGastronomiaOscura else ViajandoColor.SuperficieGastronomia) to
                (if (oscuro) ViajandoColor.BordeGastronomiaNoche else ViajandoColor.BordeGastronomia)
        ViajandoCardTipo.ALOJAMIENTO ->
            (if (oscuro) ViajandoColor.SuperficieAlojamientoOscura else ViajandoColor.SuperficieAlojamiento) to
                (if (oscuro) ViajandoColor.BordeAlojamientoNoche else ViajandoColor.BordeAlojamiento)
    }
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = fondo,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, borde),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
            content = content,
        )
    }
}

/** Encabezado de ancho completo con una línea inferior y espacio para una acción a la derecha. */
@Composable
fun ViajandoPageTitle(
    titulo: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = ViajandoEspacios.pantalla, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icono != null) ViajandoIcono(icono, tamano = 32.dp)
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                trailingContent?.invoke(this)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** Fondo turquesa para iconos de encabezado y acciones de viaje. */
@Composable
fun ViajandoIcono(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    tamano: Dp = 44.dp,
) {
    Surface(
        modifier = modifier.size(tamano),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(tamano / 2))
        }
    }
}

@Composable
fun ViajandoThemeButton(
    modo: ModoApariencia,
    onCambiar: (ModoApariencia) -> Unit,
) {
    val oscuro = when (modo) {
        ModoApariencia.SISTEMA -> isSystemInDarkTheme()
        ModoApariencia.CLARO -> false
        ModoApariencia.OSCURO -> true
    }
    FilledTonalIconButton(
        onClick = { onCambiar(if (oscuro) ModoApariencia.CLARO else ModoApariencia.OSCURO) },
        modifier = Modifier.size(48.dp),
        shape = MaterialTheme.shapes.small,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = ViajandoColor.RosaSuave,
            contentColor = ViajandoColor.TintaRosa,
        ),
    ) {
        Icon(
            imageVector = if (oscuro) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
            contentDescription = if (oscuro) "Cambiar a modo claro" else "Cambiar a modo oscuro",
        )
    }
}

/** Campos blancos para destacar sobre tarjetas teñidas; solo el borde/etiqueta usa el rosa. */
@Composable
fun ViajandoOutlinedFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    disabledContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = MaterialTheme.colorScheme.surface,
    focusedBorderColor = MaterialTheme.colorScheme.secondary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
    cursorColor = MaterialTheme.colorScheme.secondary,
)

/** Panel breve para marca o bienvenida. Mantenerlo compacto y reservarlo para acceso/introducción. */
@Composable
fun ViajandoGradientPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(CutCornerShape(topEnd = 24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.secondaryContainer,
                    )
                )
            )
            .padding(horizontal = ViajandoEspacios.contenido, vertical = ViajandoEspacios.pantalla),
    ) {
        Column(content = content)
    }
}

/** Campo recomendado para formularios de cuenta, búsqueda y ficha de negocio. */
@Composable
fun ViajandoField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine,
        isError = isError,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.medium,
        colors = ViajandoOutlinedFieldColors(),
    )
}

/**
 * Etiqueta reutilizable para estados como PENDIENTE, PUBLICADO, RECHAZADO,
 * o estados de una parada/itinerario. El color se adapta al tema oscuro.
 */
@Composable
fun ViajandoStatusChip(texto: String, modifier: Modifier = Modifier) {
    val normalized = texto.uppercase()
    val (fondo, frente) = when {
        normalized.contains("PUBLIC") || normalized.contains("APROB") || normalized.contains("COMPLET") ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        normalized.contains("RECHAZ") || normalized.contains("ERROR") || normalized.contains("CANCEL") ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        color = fondo,
        contentColor = frente,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
