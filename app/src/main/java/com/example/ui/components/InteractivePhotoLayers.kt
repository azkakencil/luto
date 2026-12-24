package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.editor.OverlayLayer
import com.example.domain.editor.OverlayLayerType
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun rotateAndScalePhotoPan(pan: Offset, scale: Float, rotationDeg: Float): Offset {
    val rad = Math.toRadians(rotationDeg.toDouble())
    val c = cos(rad).toFloat()
    val s = sin(rad).toFloat()
    val sx = pan.x * scale
    val sy = pan.y * scale
    return Offset(sx * c - sy * s, sx * s + sy * c)
}

/**
 * Interactive overlay stage drawn on top of the Photo Editor preview.
 * Every text, sticker, watermark, and PNG element can be tapped to select,
 * dragged anywhere with one finger, or resized/rotated with two fingers.
 */
@Composable
fun BoxScope.InteractivePhotoLayers(
    layers: List<OverlayLayer>,
    elementBitmaps: Map<String, Bitmap>,
    selectedLayerId: String?,
    stageWidthPx: Int,
    stageHeightPx: Int,
    isIndonesian: Boolean,
    onSelectLayer: (String) -> Unit,
    onTransformLayer: (id: String, x: Float, y: Float, scale: Float, rotationDeg: Float) -> Unit,
    onDeleteSelected: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val w = stageWidthPx.coerceAtLeast(1).toFloat()
    val h = stageHeightPx.coerceAtLeast(1).toFloat()

    layers.forEach { layer ->
        val isSelected = layer.id == selectedLayerId
        val latestLayer by rememberUpdatedState(layer)
        val xOff = ((layer.x - 0.5f) * w).roundToInt()
        val yOff = ((layer.y - 0.5f) * h).roundToInt()

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(xOff, yOff) }
                .graphicsLayer {
                    val s = layer.scale.coerceIn(0.35f, 2.8f)
                    scaleX = s
                    scaleY = s
                    rotationZ = layer.rotationDeg
                    alpha = layer.opacity.coerceIn(0.1f, 1f)
                }
                .pointerInput(layer.id) {
                    detectTapGestures { onSelectLayer(layer.id) }
                }
                .pointerInput(layer.id, stageWidthPx, stageHeightPx) {
                    detectTransformGestures { _, pan, zoom, rotation ->
                        val cur = latestLayer
                        val delta = rotateAndScalePhotoPan(pan, cur.scale, cur.rotationDeg)
                        val nx = (cur.x + delta.x / w).coerceIn(0.05f, 0.95f)
                        val ny = (cur.y + delta.y / h).coerceIn(0.05f, 0.95f)
                        val ns = (cur.scale * zoom).coerceIn(0.35f, 2.8f)
                        val nr = (cur.rotationDeg + rotation).coerceIn(-180f, 180f)
                        onTransformLayer(cur.id, nx, ny, ns, nr)
                    }
                }
                .then(
                    if (isSelected) {
                        Modifier
                            .border(2.dp, cs.primary, RoundedCornerShape(10.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    } else Modifier
                )
        ) {
            when (layer.type) {
                OverlayLayerType.TEXT, OverlayLayerType.WATERMARK -> {
                    Text(
                        text = layer.text.ifBlank { layer.label },
                        color = Color(layer.colorArgb),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        style = if (layer.shadowEnabled) {
                            TextStyle(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            )
                        } else TextStyle.Default
                    )
                }
                OverlayLayerType.STICKER -> {
                    Surface(
                        shape = CircleShape,
                        color = Color(layer.colorArgb)
                    ) {
                        Text(
                            text = layer.text.ifBlank { layer.label },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                OverlayLayerType.IMAGE_ELEMENT -> {
                    val bmp = elementBitmaps[layer.id]
                    if (bmp != null && !bmp.isRecycled) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = layer.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(120.dp)
                        )
                    }
                }
            }
        }
    }

    // Floating quick bar when a layer is selected so users know they can drag/resize or delete it
    if (selectedLayerId != null && layers.any { it.id == selectedLayerId }) {
        Surface(
            shape = CircleShape,
            color = cs.surface.copy(alpha = 0.90f),
            border = androidx.compose.foundation.BorderStroke(1.dp, cs.outline),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenWith,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (isIndonesian) "Geser / cubit" else "Drag / pinch",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                IconButton(onClick = onDeleteSelected) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = if (isIndonesian) "Hapus lapisan" else "Delete layer",
                        tint = cs.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Overlay indicator for active Frame styles when layers are rendered live above the photo.
 */
@Composable
fun BoxScope.FrameBorderOverlayHint(visible: Boolean) {
    if (!visible) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    )
}
