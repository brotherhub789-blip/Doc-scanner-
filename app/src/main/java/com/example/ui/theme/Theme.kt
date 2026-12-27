package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF303030)

private val DocScannerDarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = OnAmber,
    primaryContainer = AmberDim,
    onPrimaryContainer = AmberBright,
    secondary = BlueSecondary,
    onSecondary = OnBlue,
    secondaryContainer = BlueSoft,
    onSecondaryContainer = CrispWhite,
    tertiary = GreenActivatedBright,
    onTertiary = CrispWhite,
    background = PureBlack,
    onBackground = CrispWhite,
    surface = DarkSurface,
    onSurface = CrispWhite,
    surfaceVariant = DarkCard,
    onSurfaceVariant = MutedGrey,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCardElevated,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = DarkBorder,
    outlineVariant = DarkDivider,
    error = RedDanger,
    onError = CrispWhite
)

private val DocScannerLightColorScheme = lightColorScheme(
    primary = AmberPrimary,
    onPrimary = OnAmber,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFECB3),
    onPrimaryContainer = OnAmber,
    secondary = BlueSecondary,
    onSecondary = OnBlue,
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFFD6EAFC),
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF0D47A1),
    tertiary = GreenActivated,
    onTertiary = CrispWhite,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightSubtext,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = RedDanger,
    onError = CrispWhite
)

val DocScannerShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DocScannerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DocScannerDarkColorScheme else DocScannerLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = DocScannerShapes,
        content = content
    )
}
