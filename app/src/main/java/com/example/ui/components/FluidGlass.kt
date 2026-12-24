package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.PowerManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BlobBlue
import com.example.ui.theme.BlobCoral
import com.example.ui.theme.BlobCyan
import com.example.ui.theme.BlobDarkBlue
import com.example.ui.theme.BlobDarkCyan
import com.example.ui.theme.BlobDarkIndigo
import com.example.ui.theme.BlobViolet
import com.example.ui.theme.GlassEffectMode
import com.example.ui.theme.GlassInnerSheenDark
import com.example.ui.theme.GlassInnerSheenLight
import com.example.ui.theme.GlassRimGradient
import com.example.ui.theme.GlassRimGradientDark
import com.example.ui.theme.IosDarkBackground
import com.example.ui.theme.IosDarkGlassTint
import com.example.ui.theme.IosDarkSurface
import com.example.ui.theme.LabAmber
import com.example.ui.theme.LabBackground
import com.example.ui.theme.LabBlackDisabled
import com.example.ui.theme.LabBlue
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabBlueShadow
import com.example.ui.theme.LabCoral
import com.example.ui.theme.LabInkPrimary
import com.example.ui.theme.LabInkSecondary
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceSubtle
import com.example.ui.theme.LocalGlassMode
import com.example.ui.theme.LocalIsDarkMode
import com.example.ui.theme.LocalReduceMotion

fun resolveEffectiveGlassMode(context: Context, requested: GlassEffectMode): GlassEffectMode {
    if (requested == GlassEffectMode.OFF) return GlassEffectMode.OFF
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    if (powerManager?.isPowerSaveMode == true || activityManager?.isLowRamDevice == true) {
        return GlassEffectMode.LIGHT
    }
    return requested
}

/**
 * Lightweight iOS 26 atmospheric backdrop cached via drawWithCache.
 * Zero per-frame allocations and zero idle GPU animation for silky 60/120fps scrolling.
 */
@Composable
fun FluidLabBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val effectiveMode = LocalGlassMode.current
    val isDark = LocalIsDarkMode.current

    val bgColor = if (isDark) IosDarkBackground else LabBackground
    val backdropModifier = if (effectiveMode != GlassEffectMode.OFF) {
        Modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val circles = if (isDark) {
                val c1 = Offset(w * 0.18f, h * 0.12f)
                val c2 = Offset(w * 0.86f, h * 0.24f)
                val c3 = Offset(w * 0.36f, h * 0.82f)
                listOf(
                    Triple(c1, w * 0.72f, Brush.radialGradient(listOf(BlobDarkBlue, Color.Transparent), center = c1, radius = w * 0.72f)),
                    Triple(c2, w * 0.65f, Brush.radialGradient(listOf(BlobDarkIndigo, Color.Transparent), center = c2, radius = w * 0.65f)),
                    Triple(c3, w * 0.68f, Brush.radialGradient(listOf(BlobDarkCyan, Color.Transparent), center = c3, radius = w * 0.68f))
                )
            } else {
                val c1 = Offset(w * 0.16f, h * 0.10f)
                val c2 = Offset(w * 0.88f, h * 0.24f)
                val c3 = Offset(w * 0.28f, h * 0.80f)
                val c4 = Offset(w * 0.84f, h * 0.88f)
                listOf(
                    Triple(c1, w * 0.68f, Brush.radialGradient(listOf(BlobCyan, Color.Transparent), center = c1, radius = w * 0.68f)),
                    Triple(c2, w * 0.62f, Brush.radialGradient(listOf(BlobViolet, Color.Transparent), center = c2, radius = w * 0.62f)),
                    Triple(c3, w * 0.72f, Brush.radialGradient(listOf(BlobBlue, Color.Transparent), center = c3, radius = w * 0.72f)),
                    Triple(c4, w * 0.48f, Brush.radialGradient(listOf(BlobCoral, Color.Transparent), center = c4, radius = w * 0.48f))
                )
            }
            onDrawBehind {
                circles.forEach { (center, radius, brush) ->
                    drawCircle(brush = brush, center = center, radius = radius)
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .then(backdropModifier),
        content = content
    )
}

/**
 * Multi-layered iOS 26 Liquid Glass surface with optical diagonal rim,
 * inner top specular sheen, and soft ambient floating shadow.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    alpha: Float = 0.72f,
    elevation: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val effectiveMode = LocalGlassMode.current
    val isDark = LocalIsDarkMode.current

    val surfaceColor = if (isDark) {
        when (effectiveMode) {
            GlassEffectMode.FULL -> IosDarkGlassTint.copy(alpha = alpha.coerceIn(0.62f, 0.88f))
            GlassEffectMode.LIGHT -> Color(0xFF1A1E27).copy(alpha = 0.90f)
            GlassEffectMode.OFF -> IosDarkSurface
        }
    } else {
        when (effectiveMode) {
            GlassEffectMode.FULL -> Color.White.copy(alpha = alpha.coerceIn(0.58f, 0.84f))
            GlassEffectMode.LIGHT -> Color.White.copy(alpha = 0.88f)
            GlassEffectMode.OFF -> LabSurface
        }
    }

    val sheenBrush = when {
        effectiveMode == GlassEffectMode.OFF -> null
        isDark -> GlassInnerSheenDark
        else -> GlassInnerSheenLight
    }

    val shadowColor = if (isDark) Color.Transparent else Color(0x120A1D42)
    val rimBorder = when {
        effectiveMode == GlassEffectMode.OFF -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        isDark -> BorderStroke(1.dp, GlassRimGradientDark)
        else -> BorderStroke(1.dp, GlassRimGradient)
    }
    val effectiveElevation = when {
        isDark || effectiveMode != GlassEffectMode.FULL -> 0.dp
        else -> elevation.coerceAtMost(4.dp)
    }

    Box(
        modifier = modifier
            .then(
                if (effectiveElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = effectiveElevation,
                        shape = shape,
                        ambientColor = shadowColor,
                        spotColor = if (isDark) Color(0x70000000) else LabBlueShadow
                    )
                } else Modifier
            )
            .clip(shape)
            .background(surfaceColor, shape)
            .then(
                if (sheenBrush != null) Modifier.background(sheenBrush, shape) else Modifier
            )
            .border(border = rimBorder, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassBlurBackdrop(
    modifier: Modifier = Modifier,
    blurRadius: Float = 24f,
    content: @Composable BoxScope.() -> Unit
) {
    val mode = LocalGlassMode.current
    val blurModifier = if (mode == GlassEffectMode.FULL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.graphicsLayer {
            renderEffect = RenderEffect.createBlurEffect(
                blurRadius, blurRadius, Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }
    } else {
        Modifier
    }
    Box(modifier = modifier.then(blurModifier), content = content)
}

/**
 * iOS 26 prominent Liquid Glass capsule CTA button in System Blue with top specular sheen.
 */
@Composable
fun PrimaryGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val isDark = LocalIsDarkMode.current
    val baseBrush = when {
        !enabled -> {
            val disabledColor = if (isDark) Color(0xFF282D3A) else LabBlackDisabled
            Brush.verticalGradient(listOf(disabledColor, disabledColor))
        }
        isDark -> Brush.verticalGradient(listOf(Color(0xFF2E97FF), LabBlueDark))
        else -> Brush.verticalGradient(listOf(Color(0xFF2E95FF), LabBlue))
    }
    val contentColor = if (!enabled && isDark) Color(0xFF7B8499) else Color.White
    val borderBrush = if (enabled) {
        Brush.verticalGradient(listOf(Color(0x70FFFFFF), Color(0x18FFFFFF)))
    } else {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(
                if (enabled && !isDark) {
                    Modifier.shadow(
                        elevation = 3.dp,
                        shape = CircleShape,
                        ambientColor = LabBlue.copy(alpha = 0.18f),
                        spotColor = LabBlue.copy(alpha = 0.22f)
                    )
                } else Modifier
            )
            .clip(CircleShape)
            .background(baseBrush, CircleShape)
            .border(1.dp, borderBrush, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ShimmerSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp)
) {
    val isDark = LocalIsDarkMode.current
    val base = if (isDark) Color(0xFF1F2430) else Color(0xFFE6ECF5)
    Box(modifier = modifier.clip(shape).background(base))
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkMode.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlassSurface(
            modifier = Modifier.size(86.dp),
            shape = CircleShape,
            alpha = 0.78f,
            elevation = 12.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDark) LabBlueDark else LabBlue,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            PrimaryGradientButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkMode.current
    GlassSurface(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(26.dp),
        alpha = 0.82f,
        elevation = 12.dp,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = LabCoral,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) LabBlueDark else LabBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(retryLabel)
            }
        }
    }
}

@Composable
fun OfflineBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkMode.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = LabAmber.copy(alpha = if (isDark) 0.18f else 0.14f),
        border = BorderStroke(1.dp, LabAmber.copy(alpha = if (isDark) 0.45f else 0.38f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = if (isDark) Color(0xFFFFB340) else Color(0xFFB45309),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = if (isDark) Color(0xFFFFD48A) else Color(0xFF78350F)
            )
        }
    }
}
