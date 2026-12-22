package com.example.viajando.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.viajando.ui.theme.ViajandoEspacios

@Composable
internal fun ViajandoDialogo(
    titulo: String,
    icono: ImageVector,
    onCerrar: () -> Unit,
    confirmar: @Composable () -> Unit,
    cancelar: (@Composable () -> Unit)? = null,
    acento: ViajandoButtonAcento = ViajandoButtonAcento.TURQUESA,
    contenido: @Composable () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    val turquesa = acento == ViajandoButtonAcento.TURQUESA
    val borde = if (turquesa) esquema.tertiary else esquema.secondary
    val fondoIcono = if (turquesa) esquema.tertiaryContainer else esquema.secondaryContainer
    val tintaIcono = if (turquesa) esquema.onTertiaryContainer else esquema.onSecondaryContainer
    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            modifier = Modifier.imePadding().padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth().heightIn(max = maxHeight * .92f),
                shape = MaterialTheme.shapes.large,
                color = esquema.surfaceContainerLow,
                contentColor = esquema.onSurface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, esquema.outlineVariant),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(lerp(esquema.surfaceContainerLow, fondoIcono, .5f))
                            .padding(ViajandoEspacios.pantalla),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = MaterialTheme.shapes.small,
                            color = fondoIcono,
                            contentColor = tintaIcono,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(titulo, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                    }
                    HorizontalDivider(color = borde.copy(alpha = .55f))
                    Box(
                        modifier = Modifier.weight(1f, fill = false).fillMaxWidth()
                            .padding(ViajandoEspacios.pantalla),
                    ) { contenido() }
                    HorizontalDivider(color = esquema.outlineVariant)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(ViajandoEspacios.pequeno),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        cancelar?.invoke()
                        confirmar()
                    }
                }
            }
        }
    }
}
