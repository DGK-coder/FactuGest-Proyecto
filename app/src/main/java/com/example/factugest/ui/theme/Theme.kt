package com.example.factugest.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalPendingColors = staticCompositionLocalOf { LightPendingColors }
internal val LocalTextColors = staticCompositionLocalOf { LightTextColors }

@Composable
fun FactuGestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val pendingColors = if (darkTheme) DarkPendingColors else LightPendingColors
    CompositionLocalProvider(
        LocalPendingColors provides pendingColors,
        LocalTextColors provides if (darkTheme) DarkTextColors else LightTextColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
