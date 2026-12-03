package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class LkExtraColors(
    val bgDeep: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val borderSubtle: Color,
    val accentMint: Color,
    val accentCyan: Color,
    val accentGold: Color,
    val accentDanger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val meterInactive: Color,
    val isDark: Boolean
)

val LocalLkColors = staticCompositionLocalOf {
    LkExtraColors(
        bgDeep = LkDarkBg,
        cardSurface = LkDarkSurface,
        cardElevated = LkDarkSurfaceVariant,
        borderSubtle = LkDarkBorder,
        accentMint = LkMintGreen,
        accentCyan = LkCyanBlue,
        accentGold = LkGold,
        accentDanger = LkCoralRed,
        textPrimary = LkDarkTextPrimary,
        textSecondary = LkDarkTextSecondary,
        meterInactive = Color(0xFF1A283A),
        isDark = true
    )
}

private val LkDarkColorScheme = darkColorScheme(
    primary = LkMintGreen,
    onPrimary = Color(0xFF041C14),
    primaryContainer = Color(0xFF0E332B),
    onPrimaryContainer = LkMintGreen,
    secondary = LkCyanBlue,
    onSecondary = Color(0xFF031A26),
    secondaryContainer = Color(0xFF102A3E),
    onSecondaryContainer = LkCyanBlue,
    tertiary = LkGold,
    background = LkDarkBg,
    onBackground = LkDarkTextPrimary,
    surface = LkDarkSurface,
    onSurface = LkDarkTextPrimary,
    surfaceVariant = LkDarkSurfaceVariant,
    onSurfaceVariant = LkDarkTextSecondary,
    outline = LkDarkBorder,
    error = LkCoralRed,
    onError = Color.White
)

private val LkLightColorScheme = lightColorScheme(
    primary = LkEmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFFD97706),
    background = LkLightBg,
    onBackground = LkLightTextPrimary,
    surface = LkLightSurface,
    onSurface = LkLightTextPrimary,
    surfaceVariant = LkLightSurfaceVariant,
    onSurfaceVariant = LkLightTextSecondary,
    outline = LkLightBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun LkBoosterTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LkDarkColorScheme else LkLightColorScheme
    val extraColors = if (darkTheme) {
        LkExtraColors(
            bgDeep = LkDarkBg,
            cardSurface = LkDarkSurface,
            cardElevated = LkDarkSurfaceVariant,
            borderSubtle = LkDarkBorder,
            accentMint = LkMintGreen,
            accentCyan = LkCyanBlue,
            accentGold = LkGold,
            accentDanger = LkCoralRed,
            textPrimary = LkDarkTextPrimary,
            textSecondary = LkDarkTextSecondary,
            meterInactive = Color(0xFF182638),
            isDark = true
        )
    } else {
        LkExtraColors(
            bgDeep = LkLightBg,
            cardSurface = LkLightSurface,
            cardElevated = LkLightSurfaceVariant,
            borderSubtle = LkLightBorder,
            accentMint = LkEmeraldDeep,
            accentCyan = Color(0xFF0284C7),
            accentGold = Color(0xFFD97706),
            accentDanger = Color(0xFFDC2626),
            textPrimary = LkLightTextPrimary,
            textSecondary = LkLightTextSecondary,
            meterInactive = Color(0xFFD6E2EE),
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalLkColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LkTypography,
            content = content
        )
    }
}
