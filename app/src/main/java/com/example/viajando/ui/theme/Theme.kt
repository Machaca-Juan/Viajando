package com.example.viajando.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class ModoApariencia { SISTEMA, CLARO, OSCURO }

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
    content: @Composable () -> Unit,
) {
    val usaTemaOscuro = when (modoApariencia) {
        ModoApariencia.SISTEMA -> isSystemInDarkTheme()
        ModoApariencia.CLARO -> false
        ModoApariencia.OSCURO -> true
    }

    MaterialTheme(
        colorScheme = if (usaTemaOscuro) ViajandoOscuro else ViajandoClaro,
        typography = ViajandoTypography,
        shapes = ViajandoFormas,
        content = content,
    )
}
