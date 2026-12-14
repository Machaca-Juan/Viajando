package com.example.viajando.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Jerarquía única para títulos, fichas, campos y textos secundarios de todos los módulos. */
private val baseTypography = Typography()

internal val ViajandoTypography = baseTypography.copy(
    displayLarge = baseTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
    displayMedium = baseTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif),
    displaySmall = baseTypography.displaySmall.copy(fontFamily = FontFamily.SansSerif),
    headlineLarge = baseTypography.headlineLarge.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 28.sp, lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.35).sp
    ),
    headlineMedium = baseTypography.headlineMedium.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 24.sp, lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp
    ),
    headlineSmall = baseTypography.headlineSmall.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 21.sp, lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp
    ),
    titleLarge = baseTypography.titleLarge.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 18.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp
    ),
    titleMedium = baseTypography.titleMedium.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 21.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp
    ),
    titleSmall = baseTypography.titleSmall.copy(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium
    ),
    bodyLarge = baseTypography.bodyLarge.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.sp
    ),
    bodyMedium = baseTypography.bodyMedium.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp
    ),
    bodySmall = baseTypography.bodySmall.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 18.sp
    ),
    labelLarge = baseTypography.labelLarge.copy(
        fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 18.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = baseTypography.labelMedium.copy(fontFamily = FontFamily.SansSerif),
    labelSmall = baseTypography.labelSmall.copy(fontFamily = FontFamily.SansSerif),
)
