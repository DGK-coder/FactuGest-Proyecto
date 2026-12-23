package com.example.factugest.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Material 3 no incluye un par de colores para avisos pendientes.
internal data class PendingColors(val container: Color, val content: Color)

internal val LightPendingColors = PendingColors(Color(0xFFFFE2A6), Color(0xFF593500))
internal val DarkPendingColors = PendingColors(Color(0xFF603C00), Color(0xFFFFE2A6))

internal data class SemanticTextColors(val selectedNavigation: Color, val errorMessage: Color)

internal val LightColorScheme = lightColorScheme(

    // Colores principales
    primary = Color(0xFF0485D5),
    onPrimary = Color(0xFF081015),
    primaryContainer = Color(0xFFDCF2FF),
    onPrimaryContainer = Color(0xFF081015),

    // Colores secundarios
    secondary = Color(0xFF316580),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCF2FF),
    onSecondaryContainer = Color(0xFF081015),

    // Confirmaciones y estados positivos
    tertiary = Color(0xFF12CD41),
    onTertiary = Color(0xFF081015),
    tertiaryContainer = Color(0xFFC9F7D3),
    onTertiaryContainer = Color(0xFF003914),

    // Errores
    error = Color(0xFFEB2D2D),
    onError = Color(0xFF000000),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),

    // Fondo y superficies
    background = Color(0xFFF7FBFD),
    onBackground = Color(0xFF081015),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF081015),
    surfaceVariant = Color(0xFFE1EDF4),
    onSurfaceVariant = Color(0xFF414D56),

    // Bordes
    outline = Color(0xFF75838C),
    outlineVariant = Color(0xFFC3D1DA),

    // Contenedores
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F7FA),
    surfaceContainer = Color(0xFFEAF2F7),
    surfaceContainerHigh = Color(0xFFE2EDF4),
    surfaceContainerHighest = Color(0xFFDAE7EF),

    surfaceDim = Color(0xFFD4E0E7),
    surfaceBright = Color(0xFFF7FBFD),

    // Colores inversos
    inverseSurface = Color(0xFF25323A),
    inverseOnSurface = Color(0xFFF0F7FC),
    inversePrimary = Color(0xFF85CFFF)
)

internal val DarkColorScheme = darkColorScheme(

    // Colores principales
    primary = Color(0xFF85CFFF),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF004D75),
    onPrimaryContainer = Color(0xFFDCF2FF),

    // Colores secundarios
    secondary = Color(0xFFADCDE0),
    onSecondary = Color(0xFF173344),
    secondaryContainer = Color(0xFF294B60),
    onSecondaryContainer = Color(0xFFDCF2FF),

    // Confirmaciones y estados positivos
    tertiary = Color(0xFF12CD41),
    onTertiary = Color(0xFF003914),
    tertiaryContainer = Color(0xFF005321),
    onTertiaryContainer = Color(0xFFC9F7D3),

    // Errores
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    // Fondo y superficies
    background = Color(0xFF081015),
    onBackground = Color(0xFFE2EDF4),
    surface = Color(0xFF101A22),
    onSurface = Color(0xFFE2EDF4),
    surfaceVariant = Color(0xFF303F49),
    onSurfaceVariant = Color(0xFFC3D1DA),

    // Bordes
    outline = Color(0xFF8998A2),
    outlineVariant = Color(0xFF414D56),

    // Contenedores
    surfaceContainerLowest = Color(0xFF060C10),
    surfaceContainerLow = Color(0xFF101A22),
    surfaceContainer = Color(0xFF16222B),
    surfaceContainerHigh = Color(0xFF1E2C36),
    surfaceContainerHighest = Color(0xFF293943),

    surfaceDim = Color(0xFF081015),
    surfaceBright = Color(0xFF344650),

    // Colores inversos
    inverseSurface = Color(0xFFE2EDF4),
    inverseOnSurface = Color(0xFF25323A),
    inversePrimary = Color(0xFF006493)
)

// Solo se ajusta el texto. Los iconos y bordes conservan sus colores Material.
internal val LightTextColors = SemanticTextColors(
    selectedNavigation = LightColorScheme.secondary,
    errorMessage = LightColorScheme.onErrorContainer
)
internal val DarkTextColors = SemanticTextColors(
    selectedNavigation = DarkColorScheme.primary,
    errorMessage = DarkColorScheme.error
)
