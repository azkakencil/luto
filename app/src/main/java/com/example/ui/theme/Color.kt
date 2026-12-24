package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core iOS 26 Liquid Glass Palette (keeping token names for app-wide compatibility)
val LabBackground = Color(0xFFF2F4F8)
val LabSurface = Color(0xFFFFFFFF)
val LabSurfaceElevated = Color(0xFFF8FAFE)
val LabSurfaceSubtle = Color(0xFFE9EEF6)

// Dark OLED iOS 26 Canvas & Glass Tint
val IosDarkBackground = Color(0xFF000000)
val IosDarkSurface = Color(0xFF14171F)
val IosDarkSurfaceElevated = Color(0xFF1D222D)
val IosDarkGlassTint = Color(0xCC1B1F29)

val LabInkPrimary = Color(0xFF0A0E17)
val LabInkSecondary = Color(0xFF5A657A)
val LabInkTertiary = Color(0xFF8A94A8)
val LabBlack = Color(0xFF0C0D12)
val LabBlackDisabled = Color(0xFFBCC4D4)

// iOS 26 System Accents
val LabBlue = Color(0xFF007AFF)
val LabBlueDark = Color(0xFF0A84FF)
val LabBlueSoft = Color(0xFF56A8FF)
val LabViolet = Color(0xFF5E5CE6)
val LabCyan = Color(0xFF32ADE6)
val LabCoral = Color(0xFFFF375F)
val LabEmerald = Color(0xFF34C759)
val LabAmber = Color(0xFFFF9F0A)

// Specular Borders & Optical Shadows
val LabOutline = Color(0x140A0E17)
val LabOutlineStrong = Color(0x280A0E17)
val LabGlassBorderTop = Color(0xF5FFFFFF)
val LabGlassBorderBottom = Color(0x88B4D4FF)
val LabBlueShadow = Color(0x22007AFF)

// Soft iOS 26 Wallpaper Light Pools
val BlobCyan = Color(0x2864D2FF)
val BlobBlue = Color(0x24007AFF)
val BlobViolet = Color(0x1C5E5CE6)
val BlobCoral = Color(0x14FF6482)

// Subtle Dark Mode Aurora Light Pools
val BlobDarkBlue = Color(0x2E0A84FF)
val BlobDarkIndigo = Color(0x245E5CE6)
val BlobDarkCyan = Color(0x1A64D2FF)

// Optical Gradients
val LabBlueAccentGradient = Brush.linearGradient(
    colors = listOf(LabBlue, LabBlueSoft)
)

val PrimaryLabGradient = Brush.linearGradient(
    colors = listOf(LabBlue, Color(0xFF47A3FF), LabViolet)
)

val PrimaryLabGradientSoft = Brush.linearGradient(
    colors = listOf(LabBlue.copy(alpha = 0.14f), LabBlueSoft.copy(alpha = 0.14f))
)

// Diagonal Liquid Glass Specular Rims
val GlassRimGradient = Brush.linearGradient(
    colors = listOf(
        LabGlassBorderTop,
        Color(0x58FFFFFF),
        Color(0x38D6E6FF),
        LabGlassBorderBottom
    )
)

val GlassRimGradientDark = Brush.linearGradient(
    colors = listOf(
        Color(0x5AFFFFFF),
        Color(0x14FFFFFF),
        Color(0x10FFFFFF),
        Color(0x337CC2FF)
    )
)

// Internal Top Specular Sheen for Liquid Glass Panels
val GlassInnerSheenLight = Brush.verticalGradient(
    colors = listOf(
        Color(0x66FFFFFF),
        Color(0x18FFFFFF),
        Color(0x00FFFFFF),
        Color(0x18DCEBFF)
    )
)

val GlassInnerSheenDark = Brush.verticalGradient(
    colors = listOf(
        Color(0x24FFFFFF),
        Color(0x08FFFFFF),
        Color(0x00FFFFFF),
        Color(0x1264B5FF)
    )
)
