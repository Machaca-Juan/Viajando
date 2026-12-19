package com.example.viajando.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Paleta de marca centralizada: blanco y azul pizarra como base, rosa y turquesa como acentos. */
object ViajandoColor {
    val Rosa = Color(0xFFFF5D8F)
    val RosaProfundo = Color(0xFFE63B70)
    val RosaSuave = Color(0xFFFFE5ED)
    val TintaRosa = Color(0xFF6B1634)
    val Turquesa = Color(0xFF35C9B3)
    val TurquesaProfundo = Color(0xFF087E77)
    val TurquesaSuave = Color(0xFFCCF4ED)
    val Dorado = Color(0xFFE6AE4D)
    val DoradoSuave = Color(0xFFFFF2D5)
    val DoradoSeleccionado = Color(0xFFFFE4AC)
    val TintaDorada = Color(0xFF60400D)
    val DoradoNoche = Color(0xFFE7BA65)
    val FondoDoradoNoche = Color(0xFF32281A)
    val DoradoSeleccionadoNoche = Color(0xFF533B1D)
    val TintaDoradaNoche = Color(0xFFFFE2AB)

    val FondoClaro = Color(0xFFF4F5F7)
    val SuperficieClara = Color(0xFFFFFFFF)
    val SuperficieClaraBaja = Color(0xFFFFFFFF)
    val SuperficieAzulClara = Color(0xFFF1F3F6)
    val Tinta = Color(0xFF1E293B)
    val TextoSecundario = Color(0xFF64748B)
    val BordeClaro = Color(0xFFE5E7EB)
    val AzulPrincipal = Color(0xFF334155)

    val FondoOscuro = Color(0xFF0F172A)
    val SuperficieOscura = Color(0xFF111C33)
    val SuperficieOscuraBaja = Color(0xFF17243A)
    val SuperficieOscuraAlta = Color(0xFF1E2D46)
    val SuperficieOscuraElevada = Color(0xFF263750)
    val TextoOscuro = Color(0xFFFFFFFF)
    val TextoOscuroSecundario = Color(0xFFCBD5E1)
    val BordeOscuro = Color(0xFF40516B)
    val RosaNoche = Color(0xFFFF7FA4)
    val TurquesaNoche = Color(0xFF5DE0CC)
    val BordeGastronomia = Color(0xFFCE692E)
    val BordeGastronomiaNoche = Color(0xFFF0A36E)
    val BordeAlojamiento = Color(0xFF4576B8)
    val BordeAlojamientoNoche = Color(0xFF8DB4F0)
    val BordeMovilidad = Color(0xFF8060B6)
    val BordeMovilidadNoche = Color(0xFFC1A4EE)
    val BordeCompras = Color(0xFFAA7625)
    val BordeComprasNoche = Color(0xFFE7BA65)
    val BordeBienestar = Color(0xFF56833F)
    val BordeBienestarNoche = Color(0xFFA6CC87)

    // Fondos muy suaves para distinguir categorías sin convertir la tarjeta en un bloque saturado.
    val SuperficieNaturaleza = Color(0xFFEAF8F5)
    val SuperficieCultura = Color(0xFFFFEDF2)
    val SuperficieGastronomia = Color(0xFFFFF2E8)
    val SuperficieAlojamiento = Color(0xFFEEF3F9)
    val SuperficieMovilidad = Color(0xFFF3EDFA)
    val SuperficieCompras = Color(0xFFFBF3E1)
    val SuperficieBienestar = Color(0xFFEDF5E7)
    val SuperficieNaturalezaOscura = Color(0xFF15342F)
    val SuperficieCulturaOscura = Color(0xFF392532)
    val SuperficieGastronomiaOscura = Color(0xFF382E2A)
    val SuperficieAlojamientoOscura = Color(0xFF202E45)
    val SuperficieMovilidadOscura = Color(0xFF2E2645)
    val SuperficieComprasOscura = Color(0xFF372E22)
    val SuperficieBienestarOscura = Color(0xFF233528)
}

internal val ViajandoClaro = lightColorScheme(
    primary = ViajandoColor.AzulPrincipal,
    onPrimary = ViajandoColor.FondoClaro,
    primaryContainer = Color(0xFFE2E8F0),
    onPrimaryContainer = ViajandoColor.Tinta,
    secondary = ViajandoColor.Rosa,
    onSecondary = Color(0xFF3F1725),
    secondaryContainer = ViajandoColor.RosaSuave,
    onSecondaryContainer = ViajandoColor.TintaRosa,
    tertiary = ViajandoColor.Turquesa,
    onTertiary = Color(0xFF003C37),
    tertiaryContainer = ViajandoColor.TurquesaSuave,
    onTertiaryContainer = Color(0xFF064E48),
    error = Color(0xFFBA1A48),
    errorContainer = Color(0xFFFFD9DF),
    onErrorContainer = Color(0xFF410012),
    background = ViajandoColor.FondoClaro,
    onBackground = ViajandoColor.Tinta,
    surface = ViajandoColor.SuperficieClara,
    onSurface = ViajandoColor.Tinta,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = ViajandoColor.TextoSecundario,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = ViajandoColor.SuperficieClaraBaja,
    surfaceContainer = Color(0xFFF8FAFC),
    surfaceContainerHigh = ViajandoColor.SuperficieAzulClara,
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = Color(0xFF94A3B8),
    outlineVariant = ViajandoColor.BordeClaro,
    inverseSurface = Color(0xFF263445),
    inverseOnSurface = Color(0xFFF8FAFC),
    inversePrimary = ViajandoColor.RosaProfundo,
)

internal val ViajandoOscuro = darkColorScheme(
    primary = Color(0xFFD5E1F5),
    onPrimary = ViajandoColor.FondoOscuro,
    primaryContainer = Color(0xFF334155),
    onPrimaryContainer = ViajandoColor.TextoOscuro,
    secondary = ViajandoColor.RosaNoche,
    onSecondary = Color(0xFF3F1725),
    secondaryContainer = Color(0xFF51253A),
    onSecondaryContainer = Color(0xFFFFD9E5),
    tertiary = ViajandoColor.TurquesaNoche,
    onTertiary = Color(0xFF003C37),
    tertiaryContainer = Color(0xFF174E4A),
    onTertiaryContainer = Color(0xFFC7F7EE),
    error = Color(0xFFFFB2C0),
    errorContainer = Color(0xFF670A2A),
    onErrorContainer = Color(0xFFFFD9DF),
    background = ViajandoColor.FondoOscuro,
    onBackground = ViajandoColor.TextoOscuro,
    surface = ViajandoColor.FondoOscuro,
    onSurface = ViajandoColor.TextoOscuro,
    surfaceVariant = Color(0xFF26364E),
    onSurfaceVariant = ViajandoColor.TextoOscuroSecundario,
    surfaceContainerLowest = Color(0xFF0B1220),
    surfaceContainerLow = ViajandoColor.SuperficieOscura,
    surfaceContainer = ViajandoColor.SuperficieOscuraBaja,
    surfaceContainerHigh = ViajandoColor.SuperficieOscuraAlta,
    surfaceContainerHighest = ViajandoColor.SuperficieOscuraElevada,
    outline = Color(0xFF8292A9),
    outlineVariant = ViajandoColor.BordeOscuro,
    inverseSurface = Color(0xFFE2E8F0),
    inverseOnSurface = Color(0xFF0F172A),
    inversePrimary = ViajandoColor.RosaProfundo,
)
