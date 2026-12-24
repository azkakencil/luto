package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LabBlue
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabCoral
import com.example.ui.theme.LabCyan
import com.example.ui.theme.LabInkPrimary
import com.example.ui.theme.LocalIsDarkMode
import com.example.ui.theme.LocalReduceMotion
import kotlin.math.roundToInt

/**
 * Press-to-0.965f spring scale wrapper matching iOS 26 tactile feedback.
 */
@Composable
fun SpringPressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "card_press_scale"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        content()
    }
}

/**
 * iOS 26 Liquid Glass favorite orb with spring pop & accessible 48dp minimum touch target.
 */
@Composable
fun LiquidFavoriteButton(
    isFavorite: Boolean,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val scaleState = animateFloatAsState(
        targetValue = if (isFavorite && !reduceMotion) 1.16f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "fav_pop"
    )
    IconButton(
        onClick = onToggle,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xE0FFFFFF), Color(0xB8EDF2FA))
                    ),
                    shape = CircleShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(Color.White, Color(0x55FFFFFF))),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = contentDescription,
                tint = if (isFavorite) LabCoral else LabInkPrimary.copy(alpha = 0.75f),
                modifier = Modifier
                    .size(19.dp)
                    .graphicsLayer {
                        val s = scaleState.value
                        scaleX = s
                        scaleY = s
                    }
            )
        }
    }
}

/**
 * Authentic iOS 26 Liquid Glass slider featuring a wide glossy capsule thumb
 * and sleek translucent track with haptic detents at 0%, 50%, and 100%.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassDropletSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    modifier: Modifier = Modifier,
    testTag: String = "glass_slider",
    onValueChangeFinished: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkMode.current
    val accent = if (isDark) LabBlueDark else LabBlue
    var lastDetent by remember { mutableIntStateOf(-1) }

    Slider(
        value = value,
        onValueChange = { next ->
            val norm = ((next - valueRange.start) / (valueRange.endInclusive - valueRange.start))
            val detent = when {
                norm <= 0.01f -> 0
                norm in 0.49f..0.51f -> 50
                norm >= 0.99f -> 100
                else -> -1
            }
            if (detent != -1 && detent != lastDetent) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            lastDetent = detent
            onValueChange(next)
        },
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        thumb = {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(22.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x24000000),
                        spotColor = Color(0x24000000)
                    )
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(Color.White, Color(0xFFF0F5FF))
                        ),
                        shape = CircleShape
                    )
                    .border(
                        width = 0.8.dp,
                        color = if (isDark) Color(0x55FFFFFF) else Color(0x220A0E17),
                        shape = CircleShape
                    )
            )
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = SliderDefaults.colors(
                    activeTrackColor = accent,
                    inactiveTrackColor = if (isDark) Color(0x2EFFFFFF) else Color(0x180A0E17)
                ),
                thumbTrackGapSize = 2.dp,
                trackInsideCornerSize = 4.dp,
                modifier = Modifier.height(6.dp)
            )
        },
        modifier = modifier.testTag(testTag)
    )
}

/**
 * Un-tinted pure photo Before/After comparison viewer with draggable Liquid Glass divider handle.
 */
@Composable
fun BeforeAfterImageView(
    beforeBitmap: Bitmap?,
    afterBitmap: Bitmap?,
    splitFraction: Float,
    onSplitChange: (Float) -> Unit,
    beforeLabel: String,
    afterLabel: String,
    modifier: Modifier = Modifier,
    isHoldingOriginal: Boolean = false,
    onHoldOriginalChange: (Boolean) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkMode.current
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(if (isDark) Color(0xFF151922) else Color(0xFFE7ECF6))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onHoldOriginalChange(true)
                        tryAwaitRelease()
                        onHoldOriginalChange(false)
                    }
                )
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                    if (fraction in 0.49f..0.51f) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onSplitChange(fraction)
                }
            }
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val effectiveSplit = if (isHoldingOriginal) 1f else splitFraction

        if (afterBitmap != null) {
            Image(
                bitmap = afterBitmap.asImageBitmap(),
                contentDescription = afterLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (beforeBitmap != null) {
            Image(
                bitmap = beforeBitmap.asImageBitmap(),
                contentDescription = beforeLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        clipRect(right = size.width * effectiveSplit) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )
        }

        if (!isHoldingOriginal) {
            val dividerX = (widthPx * effectiveSplit).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(dividerX - 2, 0) }
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.92f))
            )
            // Draggable Liquid Glass handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset { IntOffset(dividerX - 22.dp.roundToPx(), 0) }
                    .size(44.dp)
                    .shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.22f))
                    .background(
                        brush = Brush.verticalGradient(listOf(Color(0xE8FFFFFF), Color(0xC8F0F6FF))),
                        shape = CircleShape
                    )
                    .border(
                        1.2.dp,
                        Brush.linearGradient(listOf(Color.White, Color(0x80B4D4FF))),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    tint = LabInkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Minimal frosted dark corner pills outside center area
        Surface(
            shape = CircleShape,
            color = Color(0x940A0E17),
            border = BorderStroke(0.6.dp, Color(0x38FFFFFF)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = beforeLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        if (!isHoldingOriginal) {
            Surface(
                shape = CircleShape,
                color = Color(0x940A0E17),
                border = BorderStroke(0.6.dp, LabCyan.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Text(
                    text = afterLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
