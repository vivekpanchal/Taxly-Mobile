package com.taxly.mobile.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IndigoPrimary = Color(0xFF4F46E5) // Vibrant Indigo
val IndigoDark = Color(0xFF3730A3)
val EmeraldSavings = Color(0xFF10B981) // Neon Emerald Green
val EmeraldBg = Color(0xFFECFDF5)
val RoseOldRegime = Color(0xFFF43F5E)
val AmberTip = Color(0xFFF59E0B)
val AmberBg = Color(0xFFFEF3C7)
val CardSurface = Color(0xFFFFFFFF)
val AppBackground = Color(0xFFF3F4F6)

private val TaxlyColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    secondary = EmeraldSavings,
    surface = CardSurface,
    background = AppBackground,
)

@Composable
fun TaxlyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TaxlyColorScheme,
        content = content,
    )
}
