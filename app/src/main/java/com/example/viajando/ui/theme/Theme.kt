package com.example.viajando.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

enum class ModoApariencia { SISTEMA, CLARO, OSCURO }

internal data class ControlApariencia(val oscuro: Boolean, val alternar: () -> Unit)

internal val LocalControlApariencia = compositionLocalOf<ControlApariencia?> { null }

@Composable
internal fun ModoApariencia.esOscuro(): Boolean = when (this) {
    ModoApariencia.SISTEMA -> isSystemInDarkTheme()
    ModoApariencia.CLARO -> false
    ModoApariencia.OSCURO -> true
}

private val ViajandoFormas = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Tema único de Viajando. Cada módulo debe consumir sus colores desde MaterialTheme. */
@Composable
fun ViajandoTheme(
    modoApariencia: ModoApariencia = ModoApariencia.SISTEMA,
    onCambiarApariencia: ((ModoApariencia) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val oscuro = modoApariencia.esOscuro()
    val control = onCambiarApariencia?.let { cambiar ->
        ControlApariencia(oscuro = oscuro) {
            cambiar(if (oscuro) ModoApariencia.CLARO else ModoApariencia.OSCURO)
        }
    }

    CompositionLocalProvider(LocalControlApariencia provides control) {
        MaterialTheme(
            colorScheme = if (oscuro) ViajandoOscuro else ViajandoClaro,
            typography = ViajandoTypography,
            shapes = ViajandoFormas,
            content = content,
        )
    }
}
