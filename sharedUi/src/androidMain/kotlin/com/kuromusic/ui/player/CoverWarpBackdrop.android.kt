package com.kuromusic.ui.player

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Size
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private const val WARP_COLUMNS = 10
private const val WARP_ROWS = 16
private const val WARP_ZOOM = 1.6f
private const val WARP_STEPS_PER_SECOND = 30f
private const val WARP_BITMAP_PX = 48
private const val WARP_BLUR_RADIUS = 2
private const val WARP_BLUR_PASSES = 2

@Composable
actual fun CoverWarpBackdrop(
    imageUrl: String?,
    animate: Boolean,
    modifier: Modifier,
) {
    val context = LocalContext.current
    var picture by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(imageUrl) {
        picture = null
        if (imageUrl.isNullOrBlank()) return@LaunchedEffect
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .allowHardware(false)
            .size(Size(WARP_BITMAP_PX, WARP_BITMAP_PX))
            .build()
        picture = runCatching {
            val result = SingletonImageLoader.get(context).execute(request)
            (result as? SuccessResult)?.image?.toBitmap()?.let { soft(it) }
        }.getOrNull()
    }

    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        while (isActive) {
            withInfiniteAnimationFrameNanos { frameNanos ->
                time = ((frameNanos / 1_000_000f) * 0.001f).mod(100f)
            }
            delay(30L)
        }
    }

    val vertices = remember { FloatArray((WARP_COLUMNS + 1) * (WARP_ROWS + 1) * 2) }
    val paint = remember { Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG) }

    Canvas(modifier) {
        val bitmap = picture ?: return@Canvas
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val t = (floor(time * WARP_STEPS_PER_SECOND) / WARP_STEPS_PER_SECOND) * 0.5f
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        var index = 0
        for (row in 0..WARP_ROWS) {
            val v = row.toFloat() / WARP_ROWS
            for (column in 0..WARP_COLUMNS) {
                val u = column.toFloat() / WARP_COLUMNS
                val wx = sin(v * 3.0f + t) * 0.05f + cos(u * 2.0f - t * 0.6f) * 0.04f
                val wy = cos(u * 3.0f + t * 0.7f) * 0.05f + sin(v * 2.5f + t * 0.9f) * 0.04f
                vertices[index++] = cx + ((u - wx) - 0.5f) * w * WARP_ZOOM
                vertices[index++] = cy + ((v - wy) - 0.5f) * h * WARP_ZOOM
            }
        }
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawBitmapMesh(
                bitmap,
                WARP_COLUMNS,
                WARP_ROWS,
                vertices,
                0,
                null,
                0,
                paint,
            )
        }
    }
}

private suspend fun soft(input: Bitmap): Bitmap = withContext(Dispatchers.Default) {
    val width = input.width
    val height = input.height
    if (width <= 0 || height <= 0) return@withContext input
    val software = if (input.config == Bitmap.Config.HARDWARE) {
        input.copy(Bitmap.Config.ARGB_8888, false) ?: return@withContext input
    } else {
        input
    }
    val pixels = IntArray(width * height)
    software.getPixels(pixels, 0, width, 0, 0, width, height)
    repeat(WARP_BLUR_PASSES) {
        boxBlur(pixels, width, height, WARP_BLUR_RADIUS, horizontal = true)
        boxBlur(pixels, width, height, WARP_BLUR_RADIUS, horizontal = false)
    }
    Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

private fun boxBlur(pixels: IntArray, width: Int, height: Int, radius: Int, horizontal: Boolean) {
    val lines = if (horizontal) height else width
    val length = if (horizontal) width else height
    val line = IntArray(length)
    val window = radius * 2 + 1
    for (l in 0 until lines) {
        fun at(i: Int) = if (horizontal) l * width + i else i * width + l
        for (i in 0 until length) line[i] = pixels[at(i)]
        var r = 0
        var g = 0
        var b = 0
        for (k in -radius..radius) {
            val p = line[k.coerceIn(0, length - 1)]
            r += p shr 16 and 0xFF
            g += p shr 8 and 0xFF
            b += p and 0xFF
        }
        for (i in 0 until length) {
            pixels[at(i)] = (0xFF shl 24) or ((r / window) shl 16) or ((g / window) shl 8) or (b / window)
            val out = line[(i - radius).coerceIn(0, length - 1)]
            val inn = line[(i + radius + 1).coerceIn(0, length - 1)]
            r += (inn shr 16 and 0xFF) - (out shr 16 and 0xFF)
            g += (inn shr 8 and 0xFF) - (out shr 8 and 0xFF)
            b += (inn and 0xFF) - (out and 0xFF)
        }
    }
}
