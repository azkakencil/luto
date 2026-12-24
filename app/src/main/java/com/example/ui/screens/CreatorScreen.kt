package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.preview.LutPreviewEngine
import com.example.domain.lut.ProceduralLutGenerator
import com.example.domain.model.LutCategory
import com.example.domain.model.LutRecipe
import com.example.domain.model.SampleScene
import com.example.ui.CreatorState
import com.example.ui.adaptive.LocalLutWindowInfo
import com.example.ui.components.BeforeAfterImageView
import com.example.ui.components.GlassDropletSlider
import com.example.ui.components.GlassSurface
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.strings.LutStrings
import com.example.ui.theme.LabBlack
import com.example.ui.theme.LabBlue
import com.example.ui.theme.LabInkPrimary
import com.example.ui.theme.LabInkSecondary
import com.example.ui.theme.LabSurface
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatorScreen(
    state: CreatorState,
    isIndonesian: Boolean,
    strings: LutStrings,
    previewEngine: LutPreviewEngine,
    onUpdateRecipe: ((LutRecipe) -> LutRecipe) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onReset: () -> Unit,
    onNameChange: (String) -> Unit,
    onCategoryChange: (LutCategory) -> Unit,
    onSampleSceneChange: (SampleScene) -> Unit,
    onSaveLut: () -> Unit,
    onBack: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    var splitFraction by remember { mutableFloatStateOf(0.5f) }
    var isHoldingOriginal by remember { mutableStateOf(false) }
    var beforeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var afterBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(state.sampleScene) {
        beforeBitmap = previewEngine.loadSampleBitmap(state.sampleScene, maxWidth = 600)
    }

    LaunchedEffect(beforeBitmap, state.recipe) {
        val src = beforeBitmap ?: return@LaunchedEffect
        val cube = ProceduralLutGenerator.generateFromRecipe(state.recipe, size = 17, title = state.lutName)
        afterBitmap = previewEngine.applyLutToBitmap(src, cube, 1f)
    }

    val windowInfo = LocalLutWindowInfo.current
    val hPad = windowInfo.horizontalPadding
    val isUltraCompact = windowInfo.widthDp < 340.dp

    val headerBlock: @Composable () -> Unit = {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = hPad, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("creator_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isIndonesian) "Kembali" else "Back",
                            tint = LabInkPrimary
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    strings.creatorTitle,
                    style = if (isUltraCompact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayLarge,
                    color = LabInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, Color(0x180E1530))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onUndo, enabled = state.undoStack.isNotEmpty()) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = strings.undo)
                    }
                    IconButton(onClick = onRedo, enabled = state.redoStack.isNotEmpty()) {
                        Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = strings.redo)
                    }
                    IconButton(onClick = onReset) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = strings.creatorReset)
                    }
                }
            }
        }
    }

    val sampleRowBlock: @Composable () -> Unit = {
        LazyRow(
            contentPadding = PaddingValues(horizontal = hPad),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SampleScene.entries) { scene ->
                val label = when (scene) {
                    SampleScene.PORTRAIT -> if (isIndonesian) "Potret" else "Portrait"
                    SampleScene.LANDSCAPE -> if (isIndonesian) "Lanskap" else "Landscape"
                    SampleScene.FOOD -> if (isIndonesian) "Makanan" else "Food"
                    SampleScene.NIGHT -> if (isIndonesian) "Malam" else "Night"
                }
                FilterChip(
                    selected = state.sampleScene == scene,
                    onClick = { onSampleSceneChange(scene) },
                    label = { Text(label, maxLines = 1) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LabBlack,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }

    val controlsBlock: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
        item {
            GlassSurface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = hPad),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecipeSliderRow(strings.creatorExposure, state.recipe.exposure, -1.5f..1.5f, "EV") { v ->
                        onUpdateRecipe { it.copy(exposure = v) }
                    }
                    RecipeSliderRow(strings.creatorContrast, state.recipe.contrast, -1f..1f) { v ->
                        onUpdateRecipe { it.copy(contrast = v) }
                    }
                    RecipeSliderRow(strings.creatorTemperature, state.recipe.temperature, -1f..1f) { v ->
                        onUpdateRecipe { it.copy(temperature = v) }
                    }
                    RecipeSliderRow(strings.creatorTint, state.recipe.tint, -1f..1f) { v ->
                        onUpdateRecipe { it.copy(tint = v) }
                    }
                    RecipeSliderRow(strings.creatorSaturation, state.recipe.saturation, -1f..1f) { v ->
                        onUpdateRecipe { it.copy(saturation = v) }
                    }
                    RecipeSliderRow(strings.creatorShadows, state.recipe.shadows, -1f..1f) { v ->
                        onUpdateRecipe { it.copy(shadows = v) }
                    }
                    RecipeSliderRow(strings.creatorHighlights, state.recipe.highlights, -1f..1f) { v ->
                        onUpdateRecipe { it.copy(highlights = v) }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = hPad),
                shape = RoundedCornerShape(24.dp),
                color = LabSurface,
                border = BorderStroke(1.dp, Color(0x140E1530))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.lutName,
                        onValueChange = onNameChange,
                        label = { Text(if (isIndonesian) "Nama LUT Baru" else "New LUT Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LabBlue,
                            unfocusedBorderColor = Color(0x220E1530)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("creator_name_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LutCategory.entries.take(8)) { cat ->
                            FilterChip(
                                selected = state.category == cat,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat.label(isIndonesian), maxLines = 1) },
                                shape = CircleShape
                            )
                        }
                    }
                    PrimaryGradientButton(
                        text = if (state.isSaving) "…" else strings.creatorSave,
                        icon = Icons.Rounded.Save,
                        enabled = !state.isSaving,
                        onClick = onSaveLut,
                        modifier = Modifier.fillMaxWidth().testTag("creator_save_button")
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useSplit = maxWidth >= 760.dp || (maxWidth >= 560.dp && maxWidth > maxHeight)
        if (useSplit) {
            Column(modifier = Modifier.fillMaxSize()) {
                headerBlock()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .padding(horizontal = hPad),
                            contentAlignment = Alignment.Center
                        ) {
                            BeforeAfterImageView(
                                beforeBitmap = beforeBitmap,
                                afterBitmap = afterBitmap,
                                splitFraction = splitFraction,
                                onSplitChange = { splitFraction = it },
                                beforeLabel = strings.before,
                                afterLabel = strings.after,
                                isHoldingOriginal = isHoldingOriginal,
                                onHoldOriginalChange = { isHoldingOriginal = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                            )
                        }
                        sampleRowBlock()
                    }
                    LazyColumn(
                        modifier = Modifier.weight(0.95f).fillMaxHeight(),
                        contentPadding = contentPadding,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        content = controlsBlock
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { headerBlock() }
                item {
                    BeforeAfterImageView(
                        beforeBitmap = beforeBitmap,
                        afterBitmap = afterBitmap,
                        splitFraction = splitFraction,
                        onSplitChange = { splitFraction = it },
                        beforeLabel = strings.before,
                        afterLabel = strings.after,
                        isHoldingOriginal = isHoldingOriginal,
                        onHoldOriginalChange = { isHoldingOriginal = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .heightIn(max = 340.dp)
                            .aspectRatio(4f / 3f)
                    )
                }
                item { sampleRowBlock() }
                controlsBlock()
            }
        }
    }
}

@Composable
private fun RecipeSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String = "",
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = LabInkPrimary)
            val txt = String.format(Locale.US, "%+.2f%s", value, suffix)
            Text(txt, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = LabBlue)
        }
        GlassDropletSlider(
            value = value,
            onValueChange = onChange,
            valueRange = range
        )
    }
}
