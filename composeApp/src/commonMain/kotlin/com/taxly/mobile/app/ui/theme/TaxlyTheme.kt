package com.taxly.mobile.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val IndigoPrimary = Color(0xFF4F46E5)
val IndigoDark = Color(0xFF3730A3)
val IndigoSoft = Color(0xFFEEF2FF)
val EmeraldSavings = Color(0xFF10B981)
val EmeraldBg = Color(0xFFECFDF5)
val RoseOldRegime = Color(0xFFF43F5E)
val RoseBg = Color(0xFFFFF1F2)
val AmberTip = Color(0xFFF59E0B)
val AmberBg = Color(0xFFFFFBEB)
val AmberText = Color(0xFF92400E)

// Neutral (slate) scale — use these instead of raw Color.Gray/White for any new text or surface.
val Neutral900 = Color(0xFF0F172A)
val Neutral600 = Color(0xFF475569)
val Neutral400 = Color(0xFF94A3B8)
val Neutral200 = Color(0xFFE2E8F0)
val Neutral100 = Color(0xFFF1F5F9)
val Neutral50 = Color(0xFFF8FAFC)
val CardSurface = Color(0xFFFFFFFF)
val AppBackground = Neutral50

private val TaxlyColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoSoft,
    onPrimaryContainer = IndigoDark,
    secondary = EmeraldSavings,
    onSecondary = Color.White,
    background = AppBackground,
    onBackground = Neutral900,
    surface = CardSurface,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral600,
    outline = Neutral200,
    error = RoseOldRegime,
)

private val baseTypography = Typography()
private val TaxlyTypography = baseTypography.copy(
    headlineLarge = baseTypography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp),
    titleLarge = baseTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = baseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = baseTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = baseTypography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
    labelSmall = baseTypography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
)

/** Consistent spacing scale — prefer these over ad-hoc dp values. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

/** Standard card corner radius used across the app. */
val CardCorner = 16.dp

@Composable
fun TaxlyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TaxlyColorScheme,
        typography = TaxlyTypography,
        content = content,
    )
}
