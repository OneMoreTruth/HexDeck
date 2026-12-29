package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * High-performance asynchronous drawable bitmap & pre-blurred backdrop cache.
 *
 * Prevents UI-thread stalls and OOM/GC thrashing caused by synchronously decoding
 * full-resolution JPEGs/PNGs (or density-upscaling res/drawable/ assets by 3x-4x)
 * inside LazyVerticalGrid / LazyRow scrolling lists, and eliminates expensive
 * per-frame live GPU RenderEffect.blur(55.dp) passes on the static screen backdrop.
 */
object DrawableBitmapCache {

    private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
    private val cacheSizeKb = (maxMemoryKb / 6).coerceIn(16 * 1024, 48 * 1024)

    private val imageCache = object : LruCache<String, ImageBitmap>(cacheSizeKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return (value.asAndroidBitmap().allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    private val backdropCache = object : LruCache<Int, ImageBitmap>(16) {}
    private val inFlightImages = ConcurrentHashMap<String, CompletableDeferred<ImageBitmap?>>()
    private val inFlightBackdrops = ConcurrentHashMap<Int, CompletableDeferred<ImageBitmap?>>()

    fun getCached(@DrawableRes resId: Int, maxWidthPx: Int): ImageBitmap? =
        imageCache.get("$resId:$maxWidthPx")

    fun getCachedBackdrop(@DrawableRes resId: Int): ImageBitmap? =
        backdropCache.get(resId)

    suspend fun loadDrawable(
        context: Context,
        @DrawableRes resId: Int,
        maxWidthPx: Int,
        preferRgb565: Boolean = true
    ): ImageBitmap? {
        val key = "$resId:$maxWidthPx"
        imageCache.get(key)?.let { return it }

        val newDeferred = CompletableDeferred<ImageBitmap?>()
        val existing = inFlightImages.putIfAbsent(key, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        try {
            val result = withContext(Dispatchers.IO) {
                imageCache.get(key)?.let { return@withContext it }
                val resources = context.resources
                val boundsOpts = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                    inScaled = false
                }
                BitmapFactory.decodeResource(resources, resId, boundsOpts)
                if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
                    return@withContext null
                }

                val sampleSize = calculateInSampleSize(boundsOpts.outWidth, maxWidthPx)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inScaled = false
                    inPreferredConfig = if (preferRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
                    inDither = false
                }

                val raw = runCatching {
                    BitmapFactory.decodeResource(resources, resId, decodeOpts)
                }.getOrNull() ?: return@withContext null

                val finalBitmap = if (raw.width > maxWidthPx && maxWidthPx > 0) {
                    val targetHeight = (raw.height.toFloat() * maxWidthPx / raw.width.toFloat())
                        .toInt()
                        .coerceAtLeast(1)
                    val scaled = Bitmap.createScaledBitmap(raw, maxWidthPx, targetHeight, true)
                    if (scaled != raw) {
                        raw.recycle()
                    }
                    scaled
                } else {
                    raw
                }

                val imageBitmap = finalBitmap.asImageBitmap()
                imageCache.put(key, imageBitmap)
                imageBitmap
            }
            newDeferred.complete(result)
            return result
        } catch (t: Throwable) {
            newDeferred.complete(null)
            throw t
        } finally {
            if (!newDeferred.isCompleted) {
                newDeferred.complete(null)
            }
            inFlightImages.remove(key, newDeferred)
        }
    }

    /**
     * Decodes a tiny downsampled copy (~72px wide), applies 2.2x saturation + smooth
     * multi-pass box blur + 35% dark scrim ONCE off the main thread, and caches it.
     * Scaling this tiny blurred bitmap to fill the screen is visually equivalent to a
     * heavy 55dp Gaussian blur while costing <0.2ms per frame with zero RenderEffect lag.
     */
    suspend fun loadBlurredBackdrop(
        context: Context,
        @DrawableRes resId: Int
    ): ImageBitmap? {
        backdropCache.get(resId)?.let { return it }

        val newDeferred = CompletableDeferred<ImageBitmap?>()
        val existing = inFlightBackdrops.putIfAbsent(resId, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        try {
            val result = withContext(Dispatchers.Default) {
                backdropCache.get(resId)?.let { return@withContext it }
                val resources = context.resources
                val boundsOpts = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                    inScaled = false
                }
                BitmapFactory.decodeResource(resources, resId, boundsOpts)
                if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
                    return@withContext null
                }

                val targetWidth = 72
                val sampleSize = calculateInSampleSize(boundsOpts.outWidth, targetWidth * 2)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val decoded = runCatching {
                    BitmapFactory.decodeResource(resources, resId, decodeOpts)
                }.getOrNull() ?: return@withContext null

                val scaledHeight = (decoded.height.toFloat() / decoded.width.toFloat() * targetWidth)
                    .toInt()
                    .coerceIn(72, 144)
                val small = Bitmap.createScaledBitmap(decoded, targetWidth, scaledHeight, true)
                if (small != decoded) decoded.recycle()

                // Apply 2.2x saturation + 0.65x brightness (matching 35% black scrim) in one paint pass
                val saturated = Bitmap.createBitmap(small.width, small.height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(saturated)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                val cm = ColorMatrix().apply { setSaturation(2.2f) }
                val darken = ColorMatrix(
                    floatArrayOf(
                        0.65f, 0f, 0f, 0f, 0f,
                        0f, 0.65f, 0f, 0f, 0f,
                        0f, 0f, 0.65f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(darken)
                paint.colorFilter = ColorMatrixColorFilter(cm)
                canvas.drawBitmap(small, 0f, 0f, paint)
                small.recycle()

                // Fast 3-pass separable box blur (approximates smooth Gaussian blur) on tiny 72px bitmap (<1ms!)
                fastBoxBlurInPlace(saturated, radius = 6, passes = 3)

                val imageBitmap = saturated.asImageBitmap()
                backdropCache.put(resId, imageBitmap)
                imageBitmap
            }
            newDeferred.complete(result)
            return result
        } catch (t: Throwable) {
            newDeferred.complete(null)
            throw t
        } finally {
            if (!newDeferred.isCompleted) {
                newDeferred.complete(null)
            }
            inFlightBackdrops.remove(resId, newDeferred)
        }
    }

    suspend fun preloadBackdrops(context: Context, @DrawableRes resIds: List<Int>) {
        withContext(Dispatchers.Default) {
            coroutineScope {
                resIds.map { resId ->
                    async {
                        if (backdropCache.get(resId) == null) {
                            loadBlurredBackdrop(context, resId)
                        }
                    }
                }.awaitAll()
            }
        }
    }

    private fun calculateInSampleSize(srcWidth: Int, targetMaxWidth: Int): Int {
        var inSampleSize = 1
        while (srcWidth / (inSampleSize * 2) >= targetMaxWidth) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun fastBoxBlurInPlace(bitmap: Bitmap, radius: Int, passes: Int) {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 2 || h <= 2 || radius < 1) return

        val pixels = IntArray(w * h)
        val temp = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val div = radius * 2 + 1

        repeat(passes) {
            // Horizontal pass
            for (y in 0 until h) {
                val rowOffset = y * w
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (i in -radius..radius) {
                    val px = pixels[rowOffset + i.coerceIn(0, w - 1)]
                    rSum += (px ushr 16) and 0xFF
                    gSum += (px ushr 8) and 0xFF
                    bSum += px and 0xFF
                }
                for (x in 0 until w) {
                    temp[rowOffset + x] = (0xFF shl 24) or
                        ((rSum / div) shl 16) or
                        ((gSum / div) shl 8) or
                        (bSum / div)
                    val outPx = pixels[rowOffset + (x - radius).coerceIn(0, w - 1)]
                    val inPx = pixels[rowOffset + (x + radius + 1).coerceIn(0, w - 1)]
                    rSum += ((inPx ushr 16) and 0xFF) - ((outPx ushr 16) and 0xFF)
                    gSum += ((inPx ushr 8) and 0xFF) - ((outPx ushr 8) and 0xFF)
                    bSum += (inPx and 0xFF) - (outPx and 0xFF)
                }
            }

            // Vertical pass
            for (x in 0 until w) {
                var rSum = 0
                var gSum = 0
                var bSum = 0
                for (i in -radius..radius) {
                    val px = temp[i.coerceIn(0, h - 1) * w + x]
                    rSum += (px ushr 16) and 0xFF
                    gSum += (px ushr 8) and 0xFF
                    bSum += px and 0xFF
                }
                for (y in 0 until h) {
                    pixels[y * w + x] = (0xFF shl 24) or
                        ((rSum / div) shl 16) or
                        ((gSum / div) shl 8) or
                        (bSum / div)
                    val outPx = temp[(y - radius).coerceIn(0, h - 1) * w + x]
                    val inPx = temp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                    rSum += ((inPx ushr 16) and 0xFF) - ((outPx ushr 16) and 0xFF)
                    gSum += ((inPx ushr 8) and 0xFF) - ((outPx ushr 8) and 0xFF)
                    bSum += (inPx and 0xFF) - (outPx and 0xFF)
                }
            }
        }

        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}

/**
 * Non-blocking, downsampled, LruCached drawable image renderer for smooth 60/120fps scrolling.
 */
@Composable
fun FastDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    maxWidthPx: Int = 320,
    preferRgb565: Boolean = true,
    contentScale: ContentScale = ContentScale.Crop,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
    placeholderColor: Color = Color.Transparent
) {
    val context = LocalContext.current
    val initial = remember(resId, maxWidthPx) {
        DrawableBitmapCache.getCached(resId, maxWidthPx)
    }
    val bitmap by produceState(initialValue = initial, key1 = resId, key2 = maxWidthPx) {
        val cached = DrawableBitmapCache.getCached(resId, maxWidthPx)
        if (cached != null) {
            value = cached
        } else {
            value = null
            value = DrawableBitmapCache.loadDrawable(
                context = context,
                resId = resId,
                maxWidthPx = maxWidthPx,
                preferRgb565 = preferRgb565
            )
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alpha = alpha,
            colorFilter = colorFilter,
            filterQuality = FilterQuality.Medium,
            modifier = modifier
        )
    } else if (placeholderColor != Color.Transparent) {
        Box(modifier = modifier.background(placeholderColor))
    } else {
        Box(modifier = modifier)
    }
}

/**
 * Preloads the main screen blurred backdrops off-thread once so tab switches are instant.
 */
@Composable
fun PreloadScreenBackdrops(@DrawableRes resIds: List<Int>) {
    val context = LocalContext.current
    LaunchedEffect(resIds) {
        DrawableBitmapCache.preloadBackdrops(context, resIds)
    }
}
