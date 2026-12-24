package com.example.ui.theme

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.PowerManager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class GlassEffectMode { FULL, LIGHT, OFF }

val LocalGlassMode = staticCompositionLocalOf { GlassEffectMode.FULL }
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalIsDarkMode = staticCompositionLocalOf { false }

private val LutStudioLightColorScheme = lightColorScheme(
    primary = LabBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = LabInkPrimary,
    secondary = LabBlue,
    onSecondary = Color.White,
    secondaryContainer = LabBlueSoft.copy(alpha = 0.20f),
    onSecondaryContainer = LabInkPrimary,
    tertiary = LabViolet,
    onTertiary = Color.White,
    background = LabBackground,
    onBackground = LabInkPrimary,
    surface = LabSurface,
    onSurface = LabInkPrimary,
    surfaceVariant = LabSurfaceSubtle,
    onSurfaceVariant = LabInkSecondary,
    outline = LabOutline,
    outlineVariant = Color(0x120A0E17),
    error = LabCoral,
    onError = Color.White
)

private val LutStudioDarkColorScheme = darkColorScheme(
    primary = LabBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF142A4A),
    onPrimaryContainer = Color(0xFFE5F1FF),
    secondary = LabBlueSoft,
    onSecondary = Color(0xFF061529),
    secondaryContainer = Color(0xFF1B2B45),
    onSecondaryContainer = Color(0xFFDCEBFF),
    tertiary = LabViolet,
    onTertiary = Color.White,
    background = IosDarkBackground,
    onBackground = Color(0xFFF5F7FC),
    surface = IosDarkSurface,
    onSurface = Color(0xFFF5F7FC),
    surfaceVariant = IosDarkSurfaceElevated,
    onSurfaceVariant = Color(0xFF9EA9BF),
    outline = Color(0x2EFFFFFF),
    outlineVariant = Color(0x18FFFFFF),
    error = LabCoral,
    onError = Color.White
)

// iOS 26 continuous squircle geometry: generous curves & full capsules
val LutStudioShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun LutStudioTheme(
    glassMode: GlassEffectMode = GlassEffectMode.FULL,
    reduceMotion: Boolean = false,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val context = LocalContext.current
    val effectiveGlassMode = remember(glassMode, context) {
        if (glassMode == GlassEffectMode.OFF) {
            GlassEffectMode.OFF
        } else {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            if (pm?.isPowerSaveMode == true || am?.isLowRamDevice == true) {
                GlassEffectMode.LIGHT
            } else {
                glassMode
            }
        }
    }
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalGlassMode provides effectiveGlassMode,
        LocalReduceMotion provides reduceMotion,
        LocalIsDarkMode provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) LutStudioDarkColorScheme else LutStudioLightColorScheme,
            typography = LutStudioTypography,
            shapes = LutStudioShapes,
            content = content
        )
    }
}
