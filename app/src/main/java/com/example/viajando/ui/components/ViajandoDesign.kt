package com.example.viajando.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.example.viajando.ui.theme.ViajandoEspacios
import com.example.viajando.ui.theme.ViajandoColor
import com.example.viajando.ui.theme.LocalControlApariencia

/** Variantes por categoría para que los servicios se distingan con la misma identidad visual. */
enum class ViajandoCardTipo {
    GENERAL, DESTACADA, NATURALEZA, CULTURA, GASTRONOMIA, ALOJAMIENTO, MOVILIDAD, COMPRAS, BIENESTAR,
}

fun tipoTarjetaServicio(
    categoria: String?,
    porDefecto: ViajandoCardTipo = ViajandoCardTipo.GENERAL,
): ViajandoCardTipo = when (categoria.orEmpty().trim().lowercase()) {
    "naturaleza", "naturaleza y miradores", "aventura", "aire libre" -> ViajandoCardTipo.NATURALEZA
    "cultura", "historia", "museo", "historia y cultura", "pueblos y plazas",
    "festividad", "festividades", "otros lugares turísticos" -> ViajandoCardTipo.CULTURA
    "gastronomía", "gastronomia", "restaurante", "comida", "comida y bebidas",
    "productos envasados" -> ViajandoCardTipo.GASTRONOMIA
    "alojamiento", "hospedaje", "hotel" -> ViajandoCardTipo.ALOJAMIENTO
    "transporte y alquiler", "tours y guías", "paseos y actividades" -> ViajandoCardTipo.MOVILIDAD
    "compras y artesanías", "ropa y equipo de viaje" -> ViajandoCardTipo.COMPRAS
    "salud y bienestar", "productos de cuidado personal" -> ViajandoCardTipo.BIENESTAR
    "servicios para viajeros", "otra oferta" -> ViajandoCardTipo.DESTACADA
    else -> porDefecto
}

/**
 * Tarjeta común para lugares, negocios, paradas del itinerario y bloques del perfil.
 * Las tarjetas generales se elevan ligeramente sobre el fondo de la pantalla.
 */
@Composable
fun ViajandoCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(ViajandoEspacios.contenido),
    tipo: ViajandoCardTipo = ViajandoCardTipo.GENERAL,
    bordePersonalizado: Color? = null,
    fondoNeutro: Boolean = false,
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
        ViajandoCardTipo.MOVILIDAD ->
            (if (oscuro) ViajandoColor.SuperficieMovilidadOscura else ViajandoColor.SuperficieMovilidad) to
                (if (oscuro) ViajandoColor.BordeMovilidadNoche else ViajandoColor.BordeMovilidad)
        ViajandoCardTipo.COMPRAS ->
            (if (oscuro) ViajandoColor.SuperficieComprasOscura else ViajandoColor.SuperficieCompras) to
                (if (oscuro) ViajandoColor.BordeComprasNoche else ViajandoColor.BordeCompras)
        ViajandoCardTipo.BIENESTAR ->
            (if (oscuro) ViajandoColor.SuperficieBienestarOscura else ViajandoColor.SuperficieBienestar) to
                (if (oscuro) ViajandoColor.BordeBienestarNoche else ViajandoColor.BordeBienestar)
    }
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (fondoNeutro) MaterialTheme.colorScheme.surfaceContainerLow else fondo,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if ((tipo == ViajandoCardTipo.GENERAL || fondoNeutro) && !oscuro) 1.dp else 0.dp,
        ),
        border = BorderStroke(1.dp, bordePersonalizado ?: borde),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(ViajandoEspacios.pequeno),
            content = content,
        )
    }
}

/** Encabezado compartido con el selector de apariencia de la aplicación. */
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
                ViajandoThemeButton()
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
private fun ViajandoThemeButton() {
    val control = LocalControlApariencia.current ?: return
    val esquema = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = control.alternar,
        modifier = Modifier.size(48.dp),
        shape = MaterialTheme.shapes.small,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = esquema.secondaryContainer,
            contentColor = esquema.onSecondaryContainer,
        ),
    ) {
        Icon(
            imageVector = if (control.oscuro) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
            contentDescription = if (control.oscuro) "Cambiar a modo claro" else "Cambiar a modo oscuro",
        )
    }
}

/** Tinte compartido por campos enfocados y selectores abiertos. */
@Composable
internal fun fondoControlActivo(acento: Color): Color =
    lerp(MaterialTheme.colorScheme.surface, acento, 0.12f)

/** Los campos en reposo toman la superficie que los contiene. */
@Composable
fun ViajandoOutlinedFieldColors(acentoBorde: Color? = null): TextFieldColors {
    val esquema = MaterialTheme.colorScheme
    val acento = acentoBorde ?: esquema.secondary
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fondoControlActivo(acento),
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        focusedBorderColor = acento,
        unfocusedBorderColor = acento,
        disabledBorderColor = acento.copy(alpha = 0.4f),
        focusedLabelColor = esquema.onSurface,
        cursorColor = esquema.onSurface,
    )
}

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
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    supportingText: String? = null,
    acentoBorde: Color? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        supportingText = supportingText?.let { mensaje -> { Text(mensaje) } },
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        isError = isError,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.medium,
        colors = ViajandoOutlinedFieldColors(acentoBorde),
    )
}

/**
 * Etiqueta reutilizable para estados como PENDIENTE, PUBLICADO, RECHAZADO,
 * o estados de una parada/itinerario. El color se adapta al tema oscuro.
 */
@Composable
fun ViajandoStatusChip(
    texto: String,
    modifier: Modifier = Modifier,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.PRINCIPAL,
) {
    val esquema = MaterialTheme.colorScheme
    val normalized = texto.uppercase()
    val (fondo, frente) = when {
        acento == ViajandoButtonAcento.ROSA -> esquema.secondaryContainer to esquema.onSecondaryContainer
        acento == ViajandoButtonAcento.TURQUESA -> esquema.tertiaryContainer to esquema.onTertiaryContainer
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

@Composable
internal fun ViajandoEtiquetaDorada(
    texto: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
) {
    val oscuro = MaterialTheme.colorScheme.background == ViajandoColor.FondoOscuro
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (oscuro) ViajandoColor.FondoDoradoNoche else ViajandoColor.DoradoSuave,
        contentColor = if (oscuro) ViajandoColor.TintaDoradaNoche else ViajandoColor.TintaDorada,
        border = BorderStroke(1.dp, if (oscuro) ViajandoColor.DoradoNoche else ViajandoColor.Dorado),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(texto, style = MaterialTheme.typography.labelMedium)
        }
    }
}
