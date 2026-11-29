package com.example.viajando.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val fuenteViajando = FontFamily.Default

private fun TextStyle.conFuenteViajando() = copy(fontFamily = fuenteViajando)

internal val ViajandoTypography = Typography().run {
    copy(
        displayLarge = displayLarge.conFuenteViajando(),
        displayMedium = displayMedium.conFuenteViajando(),
        displaySmall = displaySmall.conFuenteViajando(),
        headlineLarge = headlineLarge.conFuenteViajando(),
        headlineMedium = headlineMedium.conFuenteViajando(),
        headlineSmall = headlineSmall.conFuenteViajando().copy(
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        titleLarge = titleLarge.conFuenteViajando(),
        titleMedium = titleMedium.conFuenteViajando().copy(
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        titleSmall = titleSmall.conFuenteViajando(),
        bodyLarge = bodyLarge.conFuenteViajando().copy(fontSize = 16.sp),
        bodyMedium = bodyMedium.conFuenteViajando(),
        bodySmall = bodySmall.conFuenteViajando(),
        labelLarge = labelLarge.conFuenteViajando().copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        ),
        labelMedium = labelMedium.conFuenteViajando(),
        labelSmall = labelSmall.conFuenteViajando(),
    )
}