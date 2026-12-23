package com.example.factugest.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.factugest.R

private val dmSans = FontFamily(
    Font(R.font.dm_sans_light, FontWeight.Light),
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_medium, FontWeight.Medium),
    Font(R.font.dm_sans_semibold, FontWeight.SemiBold),
    Font(R.font.dm_sans_bold, FontWeight.Bold)
)

val Typography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = dmSans),
        displayMedium = displayMedium.copy(fontFamily = dmSans),
        displaySmall = displaySmall.copy(fontFamily = dmSans),
        headlineLarge = headlineLarge.copy(fontFamily = dmSans),
        headlineMedium = headlineMedium.copy(fontFamily = dmSans, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = dmSans),
        titleLarge = titleLarge.copy(fontFamily = dmSans),
        titleMedium = titleMedium.copy(fontFamily = dmSans, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = dmSans),
        bodyLarge = bodyLarge.copy(fontFamily = dmSans, fontWeight = FontWeight.Medium),
        bodyMedium = bodyMedium.copy(fontFamily = dmSans, fontWeight = FontWeight.Light),
        bodySmall = bodySmall.copy(fontFamily = dmSans, fontWeight = FontWeight.Light),
        labelLarge = labelLarge.copy(fontFamily = dmSans, fontWeight = FontWeight.Medium),
        labelMedium = labelMedium.copy(fontFamily = dmSans),
        labelSmall = labelSmall.copy(fontFamily = dmSans)
    )
}
