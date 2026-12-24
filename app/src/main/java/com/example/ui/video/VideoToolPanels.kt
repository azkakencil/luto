package com.example.ui.video

import android.graphics.Color as AColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.JoinFull
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.video.SfxPreset
import com.example.domain.editor.CurveChannel
import com.example.domain.editor.PhotoAdjustments
import com.example.domain.model.LutItem
import com.example.domain.video.AudioTrackItem
import com.example.domain.video.CanvasBackgroundMode
import com.example.domain.video.KeyframeTrackProperty
import com.example.domain.video.OriginalStickerPreset
import com.example.domain.video.OriginalStickerPresets
import com.example.domain.video.OverlayBlendMode
import com.example.domain.video.OverlayMaskShape
import com.example.domain.video.TextAnimationStyle
import com.example.domain.video.TextOverlayItem
import com.example.domain.video.TextTemplatePreset
import com.example.domain.video.VideoAspectRatio
import com.example.domain.video.VideoClip
import com.example.domain.video.VideoEditTab
import com.example.domain.video.VideoEffectType
import com.example.domain.video.VideoFontOption
import com.example.domain.video.VideoFrameStyle
import com.example.domain.video.VideoProjectState
import com.example.domain.video.VideoProjectTemplate
import com.example.domain.video.VideoSpeedCurve
import com.example.domain.video.VideoTransitionType
import com.example.domain.video.VisualOverlayItem
import com.example.domain.video.formatMsToTime
import com.example.ui.components.HslMixerPanel
import com.example.ui.components.SplitToningPanel
import com.example.ui.components.ToneCurveEditor
import com.example.ui.theme.LabEmerald
import com.example.ui.theme.LabViolet
import kotlin.math.roundToInt

@Composable
fun VideoActiveToolDrawer(
    tab: VideoEditTab,
    project: VideoProjectState,
    playheadMs: Long,
    allLuts: List<LutItem>,
    isRecordingVoice: Boolean,
    isIndonesian: Boolean,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onMerge: () -> Unit,
    onDeleteClip: () -> Unit,
    onMoveClip: (Int) -> Unit,
    onFreezeFrame: () -> Unit,
    onAutoCut: () -> Unit,
    onUpdateClip: (recordUndo: Boolean, (VideoClip) -> VideoClip) -> Unit,
    onResetClipTransform: () -> Unit,
    onToggleMuteClip: () -> Unit,
    onApplySpeedToAll: () -> Unit,
    onApplyEffectToAll: () -> Unit,
    onApplyTransitionToAll: () -> Unit,
    onToggleKeyframe: (KeyframeTrackProperty) -> Unit,
    onPickMusic: () -> Unit,
    onAddSfx: (SfxPreset) -> Unit,
    onToggleVoiceRecord: () -> Unit,
    onExtractAudio: () -> Unit,
    onAddBeat: () -> Unit,
    onAutoBeat: () -> Unit,
    onClearBeats: () -> Unit,
    onUpdateAudio: ((AudioTrackItem) -> AudioTrackItem) -> Unit,
    onToggleMuteAudio: () -> Unit,
    onDeleteAudio: () -> Unit,
    onAddText: (TextTemplatePreset) -> Unit,
    onEditTextContent: (TextOverlayItem) -> Unit,
    onDuplicateText: () -> Unit,
    onOpenAutoSubtitle: () -> Unit,
    onOpenTtsDialog: () -> Unit,
    onUpdateText: ((TextOverlayItem) -> TextOverlayItem) -> Unit,
    onDeleteText: () -> Unit,
    onPickPip: () -> Unit,
    onPickPngElement: () -> Unit,
    onAddSticker: (OriginalStickerPreset) -> Unit,
    onDuplicateOverlay: () -> Unit,
    onUpdateOverlay: ((VisualOverlayItem) -> VisualOverlayItem) -> Unit,
    onDeleteOverlay: () -> Unit,
    onSelectLut: (String?) -> Unit,
    onLutIntensity: (Float) -> Unit,
    onSkinGuard: (Float) -> Unit,
    onOpenColorMatch: () -> Unit,
    onUpdateAdjustments: ((PhotoAdjustments) -> PhotoAdjustments) -> Unit,
    onResetAdjustments: () -> Unit,
    onSetFormat: (VideoAspectRatio) -> Unit,
    onSetBackground: (CanvasBackgroundMode, Int) -> Unit,
    onSetFrame: (VideoFrameStyle) -> Unit,
    onApplyTemplate: (VideoProjectTemplate) -> Unit,
    onToggleProxy: () -> Unit,
    onRequestResetProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clip = project.selectedClip()
    val scroll = rememberScrollState()

    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    val isDark = com.example.ui.theme.LocalIsDarkMode.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isDark) cs.surface else cs.surfaceVariant.copy(alpha = 0.55f))
            .verticalScroll(scroll)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (tab) {
            VideoEditTab.EDIT -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton("Split", Icons.Rounded.CallSplit, onClick = onSplit, modifier = Modifier.testTag("video_split_button")) }
                    item { DarkPillButton(if (isIndonesian) "Duplikat" else "Duplicate", Icons.Rounded.ContentCopy, onClick = onDuplicate) }
                    item { DarkPillButton(if (isIndonesian) "Gabung" else "Merge", Icons.Rounded.JoinFull, onClick = onMerge) }
                    item { DarkPillButton("Freeze", Icons.Rounded.Pause, onClick = onFreezeFrame) }
                    item { DarkPillButton("Auto Cut", Icons.Rounded.ContentCut, onClick = onAutoCut) }
                    if (clip != null) {
                        item {
                            DarkPillButton(
                                label = if (clip.muted) (if (isIndonesian) "Unmute" else "Unmute") else "Mute",
                                icon = if (clip.muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                active = clip.muted,
                                tint = Color(0xFFF59E0B),
                                onClick = onToggleMuteClip,
                                modifier = Modifier.testTag("video_mute_clip_button")
                            )
                        }
                    }
                    item { DarkPillButton(if (isIndonesian) "Geser ←" else "Move ←", Icons.AutoMirrored.Rounded.ArrowBack, onClick = { onMoveClip(-1) }) }
                    item { DarkPillButton(if (isIndonesian) "Geser →" else "Move →", Icons.AutoMirrored.Rounded.ArrowForward, onClick = { onMoveClip(1) }) }
                    item { DarkPillButton(if (isIndonesian) "Reset" else "Reset", Icons.Rounded.Refresh, onClick = onResetClipTransform, modifier = Modifier.testTag("video_reset_clip_button")) }
                    item { DarkPillButton(if (isIndonesian) "Hapus" else "Delete", Icons.Rounded.DeleteOutline, tint = Color(0xFFEF4444), onClick = onDeleteClip) }
                }
                if (clip != null) {
                    DarkSliderRow(
                        label = if (isIndonesian) "Kecepatan" else "Speed",
                        value = clip.speed,
                        range = 0.25f..4.0f,
                        display = "${String.format("%.2f", clip.speed)}x",
                        onValueChange = { v -> onUpdateClip(false) { it.copy(speed = v) } }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoSpeedCurve.entries) { curve ->
                            DarkPillButton(
                                label = if (isIndonesian) curve.labelId else curve.labelEn,
                                active = clip.speedCurve == curve,
                                onClick = { onUpdateClip(true) { it.copy(speedCurve = curve) } }
                            )
                        }
                        if (project.clips.size > 1) {
                            item {
                                DarkPillButton(
                                    label = if (isIndonesian) "Kecepatan ke Semua" else "Speed to All",
                                    icon = Icons.Rounded.DoneAll,
                                    tint = LabEmerald,
                                    onClick = onApplySpeedToAll
                                )
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { DarkPillButton("Reverse", active = clip.reversed, onClick = { onUpdateClip(true) { it.copy(reversed = !it.reversed) } }) }
                        item { DarkPillButton("Rotasi 90°", Icons.Rounded.RotateRight, onClick = { onUpdateClip(true) { it.copy(rotationDeg = (it.rotationDeg + 90) % 360) } }) }
                        item { DarkPillButton("Mirror H", Icons.Rounded.Flip, active = clip.mirrorH, onClick = { onUpdateClip(true) { it.copy(mirrorH = !it.mirrorH) } }) }
                        item { DarkPillButton("Mirror V", active = clip.mirrorV, onClick = { onUpdateClip(true) { it.copy(mirrorV = !it.mirrorV) } }) }
                        item { DarkPillButton(if (isIndonesian) "Stabilisasi" else "Stabilize", Icons.Rounded.CenterFocusStrong, active = clip.stabilized, onClick = { onUpdateClip(true) { it.copy(stabilized = !it.stabilized) } }) }
                        item { DarkPillButton("Tracking", active = clip.trackingActive, onClick = { onUpdateClip(true) { it.copy(trackingActive = !it.trackingActive) } }) }
                    }
                    SectionLabel(if (isIndonesian) "Crop Klip" else "Clip Crop")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            DarkPillButton(
                                label = if (isIndonesian) "Penuh" else "Full",
                                active = clip.cropRatio == null,
                                onClick = { onUpdateClip(true) { it.copy(cropRatio = null) } }
                            )
                        }
                        items(VideoAspectRatio.entries) { ratio ->
                            DarkPillButton(
                                label = ratio.label,
                                active = clip.cropRatio == ratio,
                                onClick = { onUpdateClip(true) { it.copy(cropRatio = ratio) } }
                            )
                        }
                    }
                    DarkSliderRow(
                        label = if (isIndonesian) "Zoom / Skala" else "Zoom / Scale",
                        value = clip.scale,
                        range = 0.5f..2.5f,
                        display = "${(clip.scale * 100f).roundToInt()}%",
                        onValueChange = { v -> onUpdateClip(false) { it.copy(scale = v) } }
                    )
                    DarkSliderRow(
                        label = if (isIndonesian) "Opasitas Klip" else "Clip Opacity",
                        value = clip.opacity * 100f,
                        range = 10f..100f,
                        display = "${(clip.opacity * 100f).roundToInt()}%",
                        onValueChange = { v -> onUpdateClip(false) { it.copy(opacity = v / 100f) } }
                    )
                    DarkSliderRow(
                        label = if (isIndonesian) "Fade In Klip" else "Clip Fade In",
                        value = clip.fadeInMs.toFloat(),
                        range = 0f..2000f,
                        display = "${clip.fadeInMs} ms",
                        onValueChange = { v -> onUpdateClip(false) { it.copy(fadeInMs = v.toLong()) } }
                    )
                    DarkSliderRow(
                        label = if (isIndonesian) "Fade Out Klip" else "Clip Fade Out",
                        value = clip.fadeOutMs.toFloat(),
                        range = 0f..2000f,
                        display = "${clip.fadeOutMs} ms",
                        onValueChange = { v -> onUpdateClip(false) { it.copy(fadeOutMs = v.toLong()) } }
                    )
                    if (!clip.isFreezeFrame && clip.sourceDurationMs > 600L) {
                        SectionLabel(if (isIndonesian) "Trim Presisi" else "Precision Trim")
                        DarkSliderRow(
                            label = if (isIndonesian) "Mulai" else "Trim Start",
                            value = clip.trimStartMs.toFloat(),
                            range = 0f..(clip.trimEndMs - 300L).coerceAtLeast(100L).toFloat(),
                            display = formatMsToTime(clip.trimStartMs),
                            onValueChange = { v -> onUpdateClip(false) { it.copy(trimStartMs = v.toLong().coerceIn(0L, it.trimEndMs - 300L)) } }
                        )
                        DarkSliderRow(
                            label = if (isIndonesian) "Akhir" else "Trim End",
                            value = clip.trimEndMs.toFloat(),
                            range = (clip.trimStartMs + 300L).coerceAtMost(clip.sourceDurationMs).toFloat()..clip.sourceDurationMs.toFloat(),
                            display = formatMsToTime(clip.trimEndMs),
                            onValueChange = { v -> onUpdateClip(false) { it.copy(trimEndMs = v.toLong().coerceIn(it.trimStartMs + 300L, it.sourceDurationMs)) } }
                        )
                    }
                    SectionLabel(if (isIndonesian) "Keyframe di Playhead" else "Keyframes at Playhead")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(KeyframeTrackProperty.entries) { prop ->
                            val hasAny = clip.keyframes.pointsFor(prop).isNotEmpty()
                            DarkPillButton(
                                label = "◆ ${if (isIndonesian) prop.labelId else prop.labelEn}",
                                active = hasAny,
                                tint = LabViolet,
                                onClick = { onToggleKeyframe(prop) }
                            )
                        }
                    }
                }
            }

            VideoEditTab.AUDIO -> {
                val selAudio = project.audioItems.find { it.id == project.selectedAudioId } ?: project.audioItems.firstOrNull()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton(if (isIndonesian) "Musik Lokal" else "Local Music", Icons.Rounded.MusicNote, onClick = onPickMusic) }
                    item {
                        DarkPillButton(
                            label = if (isRecordingVoice) (if (isIndonesian) "Stop Rekam" else "Stop Rec") else (if (isIndonesian) "Rekam Suara" else "Record"),
                            icon = if (isRecordingVoice) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            active = isRecordingVoice,
                            tint = Color(0xFFEF4444),
                            onClick = onToggleVoiceRecord
                        )
                    }
                    item { DarkPillButton(if (isIndonesian) "Ekstrak Audio" else "Extract Audio", Icons.Rounded.GraphicEq, onClick = onExtractAudio) }
                    item { DarkPillButton("+ Beat", onClick = onAddBeat) }
                    item { DarkPillButton("Auto Beat", Icons.Rounded.AutoAwesome, onClick = onAutoBeat) }
                    if (project.beatMarkers.isNotEmpty()) {
                        item { DarkPillButton(if (isIndonesian) "Hapus Beat" else "Clear Beats", Icons.Rounded.DeleteOutline, tint = Color(0xFFF59E0B), onClick = onClearBeats) }
                    }
                }
                SectionLabel(if (isIndonesian) "Efek Suara Orisinal (Bebas Lisensi)" else "Original Sound Effects (Royalty-Free)")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SfxPreset.entries) { sfx ->
                        DarkPillButton(if (isIndonesian) sfx.labelId else sfx.labelEn, onClick = { onAddSfx(sfx) })
                    }
                }
                if (selAudio != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            DarkPillButton(
                                label = if (selAudio.muted) "Unmute" else "Mute",
                                icon = if (selAudio.muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                active = selAudio.muted,
                                tint = Color(0xFFF59E0B),
                                onClick = onToggleMuteAudio
                            )
                        }
                        item { DarkPillButton(if (isIndonesian) "Hapus Audio" else "Delete Audio", Icons.Rounded.DeleteOutline, tint = Color(0xFFEF4444), onClick = onDeleteAudio) }
                    }
                    DarkSliderRow(
                        label = "Volume (${selAudio.label})",
                        value = selAudio.volume * 100f,
                        range = 0f..200f,
                        display = "${(selAudio.volume * 100f).roundToInt()}%",
                        onValueChange = { v -> onUpdateAudio { it.copy(volume = v / 100f, muted = v < 1f) } }
                    )
                    DarkSliderRow(
                        label = if (isIndonesian) "Geser Posisi Mulai" else "Start Offset",
                        value = selAudio.startMs.toFloat(),
                        range = 0f..project.totalDurationMs.coerceAtLeast(3000L).toFloat(),
                        display = formatMsToTime(selAudio.startMs),
                        onValueChange = { v -> onUpdateAudio { it.copy(startMs = v.toLong()) } }
                    )
                    DarkSliderRow(
                        label = "Fade In",
                        value = selAudio.fadeInMs.toFloat(),
                        range = 0f..2500f,
                        display = "${selAudio.fadeInMs} ms",
                        onValueChange = { v -> onUpdateAudio { it.copy(fadeInMs = v.toLong()) } }
                    )
                    DarkSliderRow(
                        label = "Fade Out",
                        value = selAudio.fadeOutMs.toFloat(),
                        range = 0f..2500f,
                        display = "${selAudio.fadeOutMs} ms",
                        onValueChange = { v -> onUpdateAudio { it.copy(fadeOutMs = v.toLong()) } }
                    )
                    DarkSliderRow(
                        label = "Noise Reduction",
                        value = selAudio.noiseReduction * 100f,
                        range = 0f..100f,
                        display = "${(selAudio.noiseReduction * 100f).roundToInt()}%",
                        onValueChange = { v -> onUpdateAudio { it.copy(noiseReduction = v / 100f) } }
                    )
                } else if (clip != null) {
                    DarkPillButton(
                        label = if (clip.muted) (if (isIndonesian) "Aktifkan Suara Klip" else "Unmute Clip") else (if (isIndonesian) "Bisukan Klip" else "Mute Clip"),
                        icon = if (clip.muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        active = clip.muted,
                        tint = Color(0xFFF59E0B),
                        onClick = onToggleMuteClip
                    )
                    DarkSliderRow(
                        label = if (isIndonesian) "Volume Klip Video" else "Clip Volume",
                        value = clip.volume * 100f,
                        range = 0f..200f,
                        display = "${(clip.volume * 100f).roundToInt()}%",
                        onValueChange = { v -> onUpdateClip(false) { it.copy(volume = v / 100f, muted = v < 1f) } }
                    )
                }
            }

            VideoEditTab.TEXT -> {
                val selText = project.textItems.find { it.id == project.selectedTextId } ?: project.textItems.firstOrNull()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TextTemplatePreset.entries) { tpl ->
                        DarkPillButton("+ ${if (isIndonesian) tpl.labelId else tpl.labelEn}", onClick = { onAddText(tpl) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton(if (isIndonesian) "Subtitle Otomatis" else "Auto Subtitle", Icons.Rounded.Subtitles, active = true, onClick = onOpenAutoSubtitle) }
                    item { DarkPillButton("Text to Speech", Icons.Rounded.RecordVoiceOver, tint = LabViolet, active = true, onClick = onOpenTtsDialog) }
                }
                if (selText != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { DarkPillButton(if (isIndonesian) "Ubah Teks" else "Edit Text", Icons.Rounded.Edit, active = true, onClick = { onEditTextContent(selText) }, modifier = Modifier.testTag("video_edit_text_button")) }
                        item { DarkPillButton(if (isIndonesian) "Duplikat" else "Duplicate", Icons.Rounded.ContentCopy, onClick = onDuplicateText) }
                        item { DarkPillButton(if (isIndonesian) "Hapus Teks" else "Delete Text", Icons.Rounded.DeleteOutline, tint = Color(0xFFEF4444), onClick = onDeleteText) }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoFontOption.entries) { f ->
                            DarkPillButton(f.label, active = selText.font == f, onClick = { onUpdateText { it.copy(font = f) } })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TextAnimationStyle.entries) { a ->
                            DarkPillButton(if (isIndonesian) a.labelId else a.labelEn, active = selText.animation == a, onClick = { onUpdateText { it.copy(animation = a) } })
                        }
                    }
                    ColorSwatchRow(
                        label = if (isIndonesian) "Warna Teks" else "Text Color",
                        swatches = VideoTextColorSwatches,
                        selectedArgb = selText.colorArgb,
                        onSelect = { argb -> onUpdateText { it.copy(colorArgb = argb) } }
                    )
                    ColorSwatchRow(
                        label = if (isIndonesian) "Latar Teks" else "Text Background",
                        swatches = VideoTextBgSwatches,
                        selectedArgb = selText.bgColorArgb,
                        onSelect = { argb -> onUpdateText { it.copy(bgColorArgb = argb) } }
                    )
                    DarkSliderRow(if (isIndonesian) "Ukuran" else "Scale", selText.scale, 0.5f..2.2f, "${(selText.scale * 100f).roundToInt()}%") { v ->
                        onUpdateText { it.copy(scale = v) }
                    }
                    DarkSliderRow(if (isIndonesian) "Posisi Horizontal" else "Horizontal Pos", selText.posX, 0.1f..0.9f, "${(selText.posX * 100f).roundToInt()}%") { v ->
                        onUpdateText { it.copy(posX = v) }
                    }
                    DarkSliderRow(if (isIndonesian) "Posisi Vertikal" else "Vertical Pos", selText.posY, 0.1f..0.9f, "${(selText.posY * 100f).roundToInt()}%") { v ->
                        onUpdateText { it.copy(posY = v) }
                    }
                    DarkSliderRow(if (isIndonesian) "Rotasi" else "Rotation", selText.rotationDeg, -45f..45f, "${selText.rotationDeg.roundToInt()}°") { v ->
                        onUpdateText { it.copy(rotationDeg = v) }
                    }
                    DarkSliderRow("Opacity", selText.opacity * 100f, 10f..100f, "${(selText.opacity * 100f).roundToInt()}%") { v ->
                        onUpdateText { it.copy(opacity = v / 100f) }
                    }
                    DarkSliderRow(
                        label = if (isIndonesian) "Durasi Teks" else "Duration",
                        value = selText.durationMs.toFloat(),
                        range = 600f..12000f,
                        display = "${String.format("%.1f", selText.durationMs / 1000f)}s",
                        onValueChange = { v -> onUpdateText { it.copy(endMs = it.startMs + v.toLong()) } }
                    )
                }
            }

            VideoEditTab.OVERLAY -> {
                val selOv = project.overlayItems.find { it.id == project.selectedOverlayId } ?: project.overlayItems.firstOrNull()
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton("+ Picture-in-Picture", active = true, onClick = onPickPip) }
                    if (selOv != null) {
                        item { DarkPillButton(if (isIndonesian) "Duplikat" else "Duplicate", Icons.Rounded.ContentCopy, onClick = onDuplicateOverlay) }
                        item { DarkPillButton(if (isIndonesian) "Hapus" else "Delete", Icons.Rounded.DeleteOutline, tint = Color(0xFFEF4444), onClick = onDeleteOverlay) }
                    }
                }
                if (selOv != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(OverlayBlendMode.entries) { bm ->
                            DarkPillButton(bm.labelEn, active = selOv.blendMode == bm, onClick = { onUpdateOverlay { it.copy(blendMode = bm) } })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(OverlayMaskShape.entries) { mk ->
                            DarkPillButton(if (isIndonesian) mk.labelId else mk.labelEn, active = selOv.maskShape == mk, onClick = { onUpdateOverlay { it.copy(maskShape = mk) } })
                        }
                    }
                    DarkSliderRow("Opacity", selOv.opacity * 100f, 10f..100f, "${(selOv.opacity * 100f).roundToInt()}%") { v ->
                        onUpdateOverlay { it.copy(opacity = v / 100f) }
                    }
                    DarkSliderRow(if (isIndonesian) "Skala" else "Scale", selOv.scale, 0.25f..1.8f, "${(selOv.scale * 100f).roundToInt()}%") { v ->
                        onUpdateOverlay { it.copy(scale = v) }
                    }
                    DarkSliderRow(if (isIndonesian) "Posisi Horizontal" else "Pos X", selOv.posX, 0.1f..0.9f, "${(selOv.posX * 100f).roundToInt()}%") { v ->
                        onUpdateOverlay { it.copy(posX = v) }
                    }
                    DarkSliderRow(if (isIndonesian) "Posisi Vertikal" else "Pos Y", selOv.posY, 0.1f..0.9f, "${(selOv.posY * 100f).roundToInt()}%") { v ->
                        onUpdateOverlay { it.copy(posY = v) }
                    }
                    DarkSliderRow(if (isIndonesian) "Rotasi" else "Rotation", selOv.rotationDeg, -180f..180f, "${selOv.rotationDeg.roundToInt()}°") { v ->
                        onUpdateOverlay { it.copy(rotationDeg = v) }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Chroma Key (Green Screen)", color = cs.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = selOv.chromaKeyEnabled, onCheckedChange = { onUpdateOverlay { o -> o.copy(chromaKeyEnabled = it) } })
                    }
                    if (selOv.chromaKeyEnabled) {
                        DarkSliderRow("Similarity", selOv.chromaSimilarity * 100f, 0f..100f, "${(selOv.chromaSimilarity * 100f).roundToInt()}%") { v ->
                            onUpdateOverlay { it.copy(chromaSimilarity = v / 100f) }
                        }
                        DarkSliderRow("Feather", selOv.chromaFeather * 100f, 0f..100f, "${(selOv.chromaFeather * 100f).roundToInt()}%") { v ->
                            onUpdateOverlay { it.copy(chromaFeather = v / 100f) }
                        }
                    }
                }
            }

            VideoEditTab.ELEMENTS -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton(if (isIndonesian) "+ PNG Transparan" else "+ Transparent PNG", active = true, onClick = onPickPngElement) }
                    items(OriginalStickerPresets) { st ->
                        DarkPillButton(
                            label = if (isIndonesian) st.labelId else st.labelEn,
                            tint = Color(st.colorArgb),
                            active = true,
                            onClick = { onAddSticker(st) }
                        )
                    }
                }
                SectionLabel(if (isIndonesian) "Bingkai Video" else "Video Frames")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VideoFrameStyle.entries) { fs ->
                        DarkPillButton(if (isIndonesian) fs.labelId else fs.labelEn, active = project.frameStyle == fs, onClick = { onSetFrame(fs) })
                    }
                }
                if (clip != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isIndonesian) "Hapus Background Video (Alpha Key)" else "Video Background Removal", color = cs.onSurface, fontSize = 12.sp)
                        Switch(checked = clip.bgRemoveEnabled, onCheckedChange = { onUpdateClip(true) { c -> c.copy(bgRemoveEnabled = it) } })
                    }
                    if (clip.bgRemoveEnabled) {
                        DarkSliderRow("Strength", clip.bgRemoveStrength * 100f, 0f..100f, "${(clip.bgRemoveStrength * 100f).roundToInt()}%") { v ->
                            onUpdateClip(false) { it.copy(bgRemoveStrength = v / 100f) }
                        }
                    }
                }
            }

            VideoEditTab.EFFECTS -> {
                if (clip != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoEffectType.entries) { fx ->
                            DarkPillButton(if (isIndonesian) fx.labelId else fx.labelEn, active = clip.effectType == fx, onClick = { onUpdateClip(true) { it.copy(effectType = fx) } })
                        }
                        if (project.clips.size > 1) {
                            item {
                                DarkPillButton(
                                    label = if (isIndonesian) "Terapkan ke Semua" else "Apply to All",
                                    icon = Icons.Rounded.DoneAll,
                                    tint = LabEmerald,
                                    onClick = onApplyEffectToAll
                                )
                            }
                        }
                    }
                    if (clip.effectType != VideoEffectType.NONE) {
                        DarkSliderRow(if (isIndonesian) "Intensitas Efek" else "Effect Intensity", clip.effectIntensity * 100f, 0f..100f, "${(clip.effectIntensity * 100f).roundToInt()}%") { v ->
                            onUpdateClip(false) { it.copy(effectIntensity = v / 100f) }
                        }
                    }
                }
            }

            VideoEditTab.TRANSITION -> {
                if (clip != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoTransitionType.entries) { tr ->
                            DarkPillButton(if (isIndonesian) tr.labelId else tr.labelEn, active = clip.transitionOut == tr, onClick = { onUpdateClip(true) { it.copy(transitionOut = tr) } })
                        }
                        if (project.clips.size > 1) {
                            item {
                                DarkPillButton(
                                    label = if (isIndonesian) "Terapkan ke Semua" else "Apply to All",
                                    icon = Icons.Rounded.DoneAll,
                                    tint = LabEmerald,
                                    onClick = onApplyTransitionToAll
                                )
                            }
                        }
                    }
                    DarkSliderRow(if (isIndonesian) "Durasi Transisi" else "Transition Duration", clip.transitionDurationMs.toFloat(), 150f..1200f, "${clip.transitionDurationMs} ms") { v ->
                        onUpdateClip(false) { it.copy(transitionDurationMs = v.toLong()) }
                    }
                }
            }

            VideoEditTab.LUT -> {
                val visibleLuts = remember(allLuts) { allLuts.filter { !it.isHidden } }
                DarkSliderRow(if (isIndonesian) "Intensitas LUT" else "LUT Intensity", project.lutIntensity, 0f..100f, "${project.lutIntensity.roundToInt()}%", onLutIntensity)
                DarkSliderRow("Skin Tone Protection", project.skinToneProtection, 0f..100f, "${project.skinToneProtection.roundToInt()}%", onSkinGuard)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton(if (isIndonesian) "Asli" else "None", active = project.selectedLutId == null, onClick = { onSelectLut(null) }) }
                    item { DarkPillButton("Color Match", Icons.Rounded.AutoAwesome, tint = LabViolet, onClick = onOpenColorMatch) }
                    items(visibleLuts, key = { it.id }) { lut ->
                        DarkPillButton(lut.name, active = project.selectedLutId == lut.id, onClick = { onSelectLut(lut.id) })
                    }
                }
            }

            VideoEditTab.ADJUST -> {
                var subMode by remember { mutableStateOf("basic") }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { DarkPillButton(if (isIndonesian) "Dasar" else "Basic", active = subMode == "basic", onClick = { subMode = "basic" }) }
                    item { DarkPillButton("Curves", active = subMode == "curves", onClick = { subMode = "curves" }) }
                    item { DarkPillButton("HSL", active = subMode == "hsl", onClick = { subMode = "hsl" }) }
                    item { DarkPillButton("Split Tone", active = subMode == "split", onClick = { subMode = "split" }) }
                    item { DarkPillButton("Reset", Icons.Rounded.Refresh, onClick = onResetAdjustments, modifier = Modifier.testTag("video_reset_adjust_button")) }
                }
                val a = project.adjustments
                when (subMode) {
                    "basic" -> {
                        SectionLabel(if (isIndonesian) "Preset Cepat" else "Quick Moods")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(VideoColorMoodPreset.entries) { mood ->
                                DarkPillButton(
                                    label = if (isIndonesian) mood.labelId else mood.labelEn,
                                    tint = LabViolet,
                                    onClick = { onUpdateAdjustments { mood.adjustments } }
                                )
                            }
                        }
                        DarkSliderRow("Exposure", a.exposure, -2f..2f, String.format("%+.2f EV", a.exposure)) { v -> onUpdateAdjustments { it.copy(exposure = v) } }
                        DarkSliderRow("Contrast", a.contrast * 100f, -100f..100f, "${(a.contrast * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(contrast = v / 100f) } }
                        DarkSliderRow("Brightness", a.brightness * 100f, -100f..100f, "${(a.brightness * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(brightness = v / 100f) } }
                        DarkSliderRow("Highlights", a.highlights * 100f, -100f..100f, "${(a.highlights * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(highlights = v / 100f) } }
                        DarkSliderRow("Shadows", a.shadows * 100f, -100f..100f, "${(a.shadows * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(shadows = v / 100f) } }
                        DarkSliderRow("Whites", a.whites * 100f, -100f..100f, "${(a.whites * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(whites = v / 100f) } }
                        DarkSliderRow("Blacks", a.blacks * 100f, -100f..100f, "${(a.blacks * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(blacks = v / 100f) } }
                        DarkSliderRow("Saturation", a.saturation * 100f, -100f..100f, "${(a.saturation * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(saturation = v / 100f) } }
                        DarkSliderRow("Vibrance", a.vibrance * 100f, -100f..100f, "${(a.vibrance * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(vibrance = v / 100f) } }
                        DarkSliderRow("Temperature", a.temperature * 100f, -100f..100f, "${(a.temperature * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(temperature = v / 100f) } }
                        DarkSliderRow("Tint", a.tint * 100f, -100f..100f, "${(a.tint * 100f).roundToInt()}") { v -> onUpdateAdjustments { it.copy(tint = v / 100f) } }
                        DarkSliderRow("Sharpness", a.sharpness * 100f, 0f..100f, "${(a.sharpness * 100f).roundToInt()}%") { v -> onUpdateAdjustments { it.copy(sharpness = v / 100f) } }
                        DarkSliderRow("Vignette", a.vignette * 100f, 0f..100f, "${(a.vignette * 100f).roundToInt()}%") { v -> onUpdateAdjustments { it.copy(vignette = v / 100f) } }
                        DarkSliderRow("Film Grain", a.grain * 100f, 0f..100f, "${(a.grain * 100f).roundToInt()}%") { v -> onUpdateAdjustments { it.copy(grain = v / 100f) } }
                        DarkSliderRow("Fade", a.fade * 100f, 0f..100f, "${(a.fade * 100f).roundToInt()}%") { v -> onUpdateAdjustments { it.copy(fade = v / 100f) } }
                    }
                    "curves" -> {
                        Surface(shape = RoundedCornerShape(16.dp), color = cs.surface) {
                            ToneCurveEditor(
                                adjustments = a,
                                isIndonesian = isIndonesian,
                                onCurveChange = { ch, pts ->
                                    onUpdateAdjustments {
                                        when (ch) {
                                            CurveChannel.MASTER -> it.copy(curveMaster = pts)
                                            CurveChannel.RED -> it.copy(curveRed = pts)
                                            CurveChannel.GREEN -> it.copy(curveGreen = pts)
                                            CurveChannel.BLUE -> it.copy(curveBlue = pts)
                                        }
                                    }
                                },
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    "hsl" -> {
                        Surface(shape = RoundedCornerShape(16.dp), color = cs.surface) {
                            HslMixerPanel(
                                adjustments = a,
                                isIndonesian = isIndonesian,
                                onBandChange = { ch, band ->
                                    onUpdateAdjustments { it.withHslBand(ch, band) }
                                },
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    "split" -> {
                        Surface(shape = RoundedCornerShape(16.dp), color = cs.surface) {
                            SplitToningPanel(
                                adjustments = a,
                                isIndonesian = isIndonesian,
                                onUpdate = onUpdateAdjustments,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }

            VideoEditTab.FORMAT -> {
                SectionLabel(if (isIndonesian) "Rasio Kanvas" else "Aspect Ratio")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VideoAspectRatio.entries) { ratio ->
                        DarkPillButton(ratio.label, active = project.aspectRatio == ratio, onClick = { onSetFormat(ratio) })
                    }
                }
                SectionLabel(if (isIndonesian) "Latar Kanvas" else "Canvas Background")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CanvasBackgroundMode.entries) { bg ->
                        DarkPillButton(
                            label = if (isIndonesian) bg.labelId else bg.labelEn,
                            active = project.bgMode == bg,
                            onClick = {
                                val color = if (bg == CanvasBackgroundMode.CUSTOM_COLOR) project.bgColorArgb else AColor.parseColor("#0E1530")
                                onSetBackground(bg, color)
                            }
                        )
                    }
                }
                if (project.bgMode == CanvasBackgroundMode.CUSTOM_COLOR) {
                    ColorSwatchRow(
                        label = if (isIndonesian) "Warna Latar Kustom" else "Custom Background Color",
                        swatches = VideoCanvasColorSwatches,
                        selectedArgb = project.bgColorArgb,
                        onSelect = { argb -> onSetBackground(CanvasBackgroundMode.CUSTOM_COLOR, argb) }
                    )
                }
                SectionLabel(if (isIndonesian) "Template Proyek Orisinal" else "Original Project Templates")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VideoProjectTemplate.entries) { tpl ->
                        DarkPillButton(if (isIndonesian) tpl.labelId else tpl.labelEn, tint = LabEmerald, onClick = { onApplyTemplate(tpl) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isIndonesian) "Mode Proxy (ringan untuk 4K)" else "Proxy Mode (smooth 4K edit)", color = cs.onSurface, fontSize = 12.sp)
                    Switch(checked = project.proxyModeEnabled, onCheckedChange = { onToggleProxy() })
                }
                if (project.clips.isNotEmpty()) {
                    DarkPillButton(
                        label = if (isIndonesian) "Reset / Proyek Baru" else "Reset / New Project",
                        icon = Icons.Rounded.DeleteOutline,
                        tint = Color(0xFFEF4444),
                        onClick = onRequestResetProject,
                        modifier = Modifier.testTag("video_reset_project_button")
                    )
                }
            }
        }
    }
}
