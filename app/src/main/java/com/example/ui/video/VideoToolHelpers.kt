package com.example.ui.video

import android.graphics.Color as AColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.editor.PhotoAdjustments
import com.example.ui.components.GlassDropletSlider
import com.example.ui.theme.LabBlue
import com.example.ui.theme.LabBlueSoft

internal val VideoTextColorSwatches: List<Pair<String, Int>> = listOf(
    "White" to AColor.WHITE,
    "Black" to AColor.BLACK,
    "Yellow" to AColor.parseColor("#FACC15"),
    "Cyan" to AColor.parseColor("#22D3EE"),
    "Coral" to AColor.parseColor("#FB7185"),
    "Blue" to AColor.parseColor("#3B82F6"),
    "Emerald" to AColor.parseColor("#10B981"),
    "Amber" to AColor.parseColor("#F59E0B")
)

internal val VideoTextBgSwatches: List<Pair<String, Int>> = listOf(
    "Clear" to AColor.TRANSPARENT,
    "Dark 60" to AColor.argb(155, 0, 0, 0),
    "Black" to AColor.argb(235, 0, 0, 0),
    "White" to AColor.argb(225, 255, 255, 255),
    "Blue" to AColor.argb(210, 10, 132, 255),
    "Red" to AColor.argb(215, 239, 68, 68)
)

internal val VideoCanvasColorSwatches: List<Pair<String, Int>> = listOf(
    "Midnight" to AColor.parseColor("#0E1530"),
    "Obsidian" to AColor.parseColor("#111318"),
    "Slate" to AColor.parseColor("#334155"),
    "Warm Cream" to AColor.parseColor("#F5EFE6"),
    "Ocean" to AColor.parseColor("#0B3B5E"),
    "Forest" to AColor.parseColor("#0D3B2E"),
    "Wine" to AColor.parseColor("#4A1426"),
    "Sand" to AColor.parseColor("#C2A88D")
)

enum class VideoColorMoodPreset(
    val labelId: String,
    val labelEn: String,
    val adjustments: PhotoAdjustments
) {
    WARM(
        "Hangat",
        "Warm",
        PhotoAdjustments(exposure = 0.1f, temperature = 0.32f, vibrance = 0.22f, highlights = -0.15f, shadows = 0.18f)
    ),
    COOL(
        "Sejuk",
        "Cool",
        PhotoAdjustments(temperature = -0.32f, tint = -0.06f, contrast = 0.14f, shadows = 0.10f)
    ),
    MATTE(
        "Matte",
        "Matte",
        PhotoAdjustments(fade = 0.34f, contrast = -0.10f, blacks = 0.18f, highlights = -0.16f, saturation = -0.12f)
    ),
    VIVID(
        "Vivid",
        "Vivid",
        PhotoAdjustments(contrast = 0.20f, vibrance = 0.36f, saturation = 0.14f, sharpness = 0.28f)
    ),
    BW(
        "Hitam Putih",
        "B&W",
        PhotoAdjustments(saturation = -1.0f, contrast = 0.32f, blacks = -0.10f, highlights = 0.12f, grain = 0.20f)
    ),
    CINEMA(
        "Sinema",
        "Cinema",
        PhotoAdjustments(
            contrast = 0.18f,
            fade = 0.12f,
            vignette = 0.35f,
            splitShadowHue = 205f,
            splitShadowSat = 0.24f,
            splitHighlightHue = 38f,
            splitHighlightSat = 0.20f
        )
    )
}

@Composable
internal fun DarkPillButton(
    label: String,
    icon: ImageVector? = null,
    active: Boolean = false,
    tint: Color = LabBlue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = com.example.ui.theme.LocalIsDarkMode.current
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    val bgColor = if (active) tint else if (isDark) cs.surfaceVariant else cs.surface
    val borderColor = if (active) Color.White.copy(alpha = 0.5f) else cs.outline
    val contentColor = if (active) Color.White else cs.onSurface
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(16.dp))
            }
            Text(
                text = label,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun DarkSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onValueChange: (Float) -> Unit
) {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = cs.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(display, color = cs.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        GlassDropletSlider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
internal fun ColorSwatchRow(
    label: String,
    swatches: List<Pair<String, Int>>,
    selectedArgb: Int,
    onSelect: (Int) -> Unit
) {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionLabel(label)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(swatches, key = { it.first }) { (name, argb) ->
                val isSelected = argb == selectedArgb
                val isTransparent = AColor.alpha(argb) == 0
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.RadioButton) { onSelect(argb) }
                        .semantics { contentDescription = name },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 32.dp else 28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isTransparent) {
                                    Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF1E293B)))
                                } else {
                                    Brush.linearGradient(listOf(Color(argb), Color(argb)))
                                }
                            )
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) cs.primary else cs.outlineStrongOrDefault(),
                                shape = CircleShape
                            )
                    ) {
                        if (isTransparent) {
                            Text(
                                text = "×",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.material3.ColorScheme.outlineStrongOrDefault(): Color =
    outline.copy(alpha = (outline.alpha * 1.8f).coerceAtMost(0.6f))
