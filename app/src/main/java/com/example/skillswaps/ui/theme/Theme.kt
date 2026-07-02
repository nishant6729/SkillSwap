package com.example.skillswaps.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary            = SkillSwapGold,
    onPrimary          = Color.White,
    primaryContainer   = SkillSwapGoldLight,
    onPrimaryContainer = SkillSwapBrown,

    secondary          = SkillSwapBrown,
    onSecondary        = Color.White,
    secondaryContainer = SkillSwapBrownLight,
    onSecondaryContainer = SkillSwapCream,

    tertiary           = SkillSwapTeal,
    onTertiary         = Color.White,
    tertiaryContainer  = Color(0xFFB2DFDB),
    onTertiaryContainer = SkillSwapTealDark,

    background         = SkillSwapCream,
    onBackground       = SkillSwapBlack,

    surface            = SkillSwapWhite,
    onSurface          = SkillSwapBlack,
    surfaceVariant     = SkillSwapCreamDark,
    onSurfaceVariant   = SkillSwapGray700,

    error              = SkillSwapRed,
    onError            = Color.White,
    errorContainer     = Color(0xFFFFDAD6),
    onErrorContainer   = Color(0xFF410002),

    outline            = SkillSwapGray400,
    outlineVariant     = SkillSwapGray200,

    inverseSurface     = SkillSwapGray900,
    inverseOnSurface   = SkillSwapGray100,
    inversePrimary     = DarkGoldAccent
)

private val DarkColorScheme = darkColorScheme(
    primary            = DarkGoldAccent,
    onPrimary          = SkillSwapBrown,
    primaryContainer   = SkillSwapGoldDark,
    onPrimaryContainer = DarkCreamText,

    secondary          = SkillSwapBrownLight,
    onSecondary        = Color.White,
    secondaryContainer = SkillSwapBrown,
    onSecondaryContainer = DarkCreamText,

    tertiary           = Color(0xFF80CBC4),
    onTertiary         = SkillSwapTealDark,
    tertiaryContainer  = SkillSwapTealDark,
    onTertiaryContainer = Color(0xFFB2DFDB),

    background         = DarkBackground,
    onBackground       = DarkCreamText,

    surface            = DarkSurface,
    onSurface          = DarkCreamText,
    surfaceVariant     = DarkSurfaceVariant,
    onSurfaceVariant   = SkillSwapGray400,

    error              = SkillSwapRedLight,
    onError            = Color(0xFF690005),
    errorContainer     = Color(0xFF93000A),
    onErrorContainer   = Color(0xFFFFDAD6),

    outline            = SkillSwapGray600,
    outlineVariant     = SkillSwapGray800,

    inverseSurface     = SkillSwapGray100,
    inverseOnSurface   = SkillSwapGray900,
    inversePrimary     = SkillSwapGold
)

@Composable
fun SkillSwapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SkillSwapShapes,
        content = content
    )
}