package com.example.data.preview

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.example.R
import com.example.domain.lut.CubeLut
import com.example.domain.model.SampleScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Generates and caches ~480px WebP preview thumbnails offline by applying each LUT
 * to the bundled license-free reference photos (portrait, landscape, food, night).
 */
class LutPreviewEngine(private val context: Context) {
    private val previewDir = File(context.cacheDir, "previews").apply { mkdirs() }
    private val sampleLock = Mutex()
    private val sampleBitmaps = mutableMapOf<Pair<SampleScene, Int>, Bitmap>()

    // Cap parallel background renders so Main/RenderThread always keep free CPU cores (no 30fps freezes)
    private val renderSemaphore = Semaphore(if (Runtime.getRuntime().availableProcessors() <= 4) 1 else 2)

    // Adaptive RAM cache (6–14 MB depending on device memory class) for smooth scrolling with low GC pressure
    private val cacheBytes: Int = run {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memClassMb = am?.memoryClass ?: 128
        (memClassMb / 10).coerceIn(6, 14) * 1024 * 1024
    }
    private val memoryCache = object : LruCache<String, Bitmap>(cacheBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun getSampleResId(scene: SampleScene): Int = when (scene) {
        SampleScene.PORTRAIT -> R.drawable.img_sample_portrait
        SampleScene.LANDSCAPE -> R.drawable.img_sample_landscape
        SampleScene.FOOD -> R.drawable.img_sample_food
        SampleScene.NIGHT -> R.drawable.img_sample_night
    }

    suspend fun loadSampleBitmap(scene: SampleScene, maxWidth: Int = 480): Bitmap =
        withContext(Dispatchers.IO) {
            if (maxWidth <= 500) {
                val key = scene to maxWidth
                sampleLock.withLock {
                    sampleBitmaps[key]?.takeIf { !it.isRecycled }?.let { return@withLock it }
                    val decoded = decodeSampledResource(getSampleResId(scene), maxWidth)
                    sampleBitmaps[key] = decoded
                    decoded
                }
            } else {
                decodeSampledResource(getSampleResId(scene), maxWidth)
            }
        }

    /**
     * Returns graded preview Bitmap (cached in RAM + disk WebP).
     */
    suspend fun getOrRenderPreview(
        lutId: String,
        version: Int,
        scene: SampleScene,
        intensity: Int,
        lutProvider: suspend () -> CubeLut,
        maxWidth: Int = 480
    ): Bitmap = withContext(Dispatchers.IO) {
        val cacheKey = "${lutId}_v${version}_${scene.name}_${intensity}_$maxWidth"
        memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return@withContext it }

        renderSemaphore.withPermit {
            memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return@withPermit it }

            val diskFile = File(previewDir, "$cacheKey.webp")
            if (diskFile.exists() && maxWidth <= 500) {
                val opts = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                BitmapFactory.decodeFile(diskFile.absolutePath, opts)?.let { bmp ->
                    memoryCache.put(cacheKey, bmp)
                    return@withPermit bmp
                }
            }

            val source = loadSampleBitmap(scene, maxWidth)
            val lut = lutProvider()
            val graded = applyLutToBitmap(source, lut, intensity / 100f)
            memoryCache.put(cacheKey, graded)

            if (maxWidth <= 500) {
                runCatching {
                    FileOutputStream(diskFile).use { out ->
                        @Suppress("DEPRECATION")
                        graded.compress(Bitmap.CompressFormat.WEBP, 76, out)
                    }
                }
            }
            graded
        }
    }

    /**
     * Applies a CubeLut with tetrahedral interpolation and blend intensity onto any Bitmap
     * on a background dispatcher. Uses bit-shifts and RGB_565 output for half RAM when opaque.
     */
    suspend fun applyLutToBitmap(
        source: Bitmap,
        lut: CubeLut,
        intensity: Float
    ): Bitmap = withContext(Dispatchers.Default) {
        val w = source.width
        val h = source.height
        val t = intensity.coerceIn(0f, 1f)
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)
        val outRgb = FloatArray(3)
        val inv255 = 1f / 255f

        for (i in pixels.indices) {
            val px = pixels[i]
            val r = ((px ushr 16) and 0xFF) * inv255
            val g = ((px ushr 8) and 0xFF) * inv255
            val b = (px and 0xFF) * inv255
            lut.sampleTetrahedral(r, g, b, outRgb)
            val nr = ((r + (outRgb[0] - r) * t) * 255f).toInt().coerceIn(0, 255)
            val ng = ((g + (outRgb[1] - g) * t) * 255f).toInt().coerceIn(0, 255)
            val nb = ((b + (outRgb[2] - b) * t) * 255f).toInt().coerceIn(0, 255)
            pixels[i] = (px and -0x1000000) or (nr shl 16) or (ng shl 8) or nb
        }
        val config = if (source.hasAlpha()) Bitmap.Config.ARGB_8888 else Bitmap.Config.RGB_565
        val temp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        temp.setPixels(pixels, 0, w, 0, 0, w, h)
        if (config == Bitmap.Config.RGB_565) {
            val compact = temp.copy(Bitmap.Config.RGB_565, false)
            if (compact != null) {
                temp.recycle()
                return@withContext compact
            }
        }
        temp
    }

    /**
     * Computes 48-bin RGB + Luma histogram arrays normalized 0f..1f for Studio inspection
     * using row-strided reads to avoid allocating a full-frame pixel array.
     */
    suspend fun computeHistogram(bitmap: Bitmap): HistogramData = withContext(Dispatchers.Default) {
        val bins = 48
        val rHist = FloatArray(bins)
        val gHist = FloatArray(bins)
        val bHist = FloatArray(bins)
        val lHist = FloatArray(bins)
        val w = bitmap.width
        val h = bitmap.height
        val rowStep = maxOf(1, h / 100)
        val colStep = maxOf(1, w / 140)
        val rowPixels = IntArray(w)
        val lastBin = bins - 1
        var y = 0
        while (y < h) {
            bitmap.getPixels(rowPixels, 0, w, 0, y, w, 1)
            var x = 0
            while (x < w) {
                val px = rowPixels[x]
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                val l = (0.2126f * r + 0.7152f * g + 0.0722f * b).toInt().coerceIn(0, 255)
                rHist[(r * lastBin) / 255] += 1f
                gHist[(g * lastBin) / 255] += 1f
                bHist[(b * lastBin) / 255] += 1f
                lHist[(l * lastBin) / 255] += 1f
                x += colStep
            }
            y += rowStep
        }
        var maxVal = 1f
        for (k in 0 until bins) {
            if (rHist[k] > maxVal) maxVal = rHist[k]
            if (gHist[k] > maxVal) maxVal = gHist[k]
            if (bHist[k] > maxVal) maxVal = bHist[k]
            if (lHist[k] > maxVal) maxVal = lHist[k]
        }
        val invMax = 1f / maxVal
        for (k in 0 until bins) {
            rHist[k] *= invMax
            gHist[k] *= invMax
            bHist[k] *= invMax
            lHist[k] *= invMax
        }
        HistogramData(rHist, gHist, bHist, lHist)
    }

    fun trimMemory() {
        memoryCache.trimToSize(cacheBytes / 4)
        sampleBitmaps.clear()
    }

    fun clearDiskAndMemoryCache(): Long {
        memoryCache.evictAll()
        sampleBitmaps.clear()
        var freed = 0L
        previewDir.listFiles()?.forEach { file ->
            freed += file.length()
            file.delete()
        }
        return freed
    }

    fun getCacheSizeBytes(): Long {
        return previewDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    private fun decodeSampledResource(resId: Int, targetWidth: Int): Bitmap {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, opts)
        var sampleSize = 1
        while (opts.outWidth / sampleSize > targetWidth * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val raw = BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
        if (raw.width <= targetWidth) return raw
        val targetHeight = (raw.height.toFloat() * (targetWidth.toFloat() / raw.width)).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(raw, targetWidth, targetHeight, true)
        if (scaled !== raw) raw.recycle()
        return scaled
    }
}

data class HistogramData(
    val red: FloatArray,
    val green: FloatArray,
    val blue: FloatArray,
    val luma: FloatArray
)
