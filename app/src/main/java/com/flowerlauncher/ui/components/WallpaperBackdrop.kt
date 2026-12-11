package com.flowerlauncher.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.flowerlauncher.theme.IosEra
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.IosThemeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val wallpaperCache = mutableMapOf<String, ImageBitmap>()

/**
 * High-performance iOS Wallpaper Backdrop:
 * - Pre-renders authentic iOS curved light-ribbon / glass wave artwork ONCE offscreen into a cached ImageBitmap
 *   (eliminates per-frame Canvas shader lag).
 * - Supports user-selected official iOS wallpaper images from device Gallery via customWallpaperUri.
 * - Applies static RenderEffect blur on Android 12+ when overlays are open (zero frame-by-frame blur animation lag).
 */
@Composable
fun WallpaperBackdrop(
    useSystemWallpaper: Boolean,
    customWallpaperUri: String?,
    blurred: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    val context = LocalContext.current

    var renderedBitmap by remember(tokens.era, customWallpaperUri) {
        mutableStateOf(
            if (customWallpaperUri == null) wallpaperCache[tokens.era.id] else null
        )
    }

    LaunchedEffect(tokens.era, customWallpaperUri, useSystemWallpaper) {
        if (useSystemWallpaper) return@LaunchedEffect
        val loaded = withContext(Dispatchers.Default) {
            if (!customWallpaperUri.isNullOrBlank()) {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(customWallpaperUri))?.use { stream ->
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }
                }.getOrNull()
            } else {
                wallpaperCache.getOrPut(tokens.era.id) {
                    renderAuthenticIosWallpaper(tokens)
                }
            }
        }
        if (loaded != null) {
            renderedBitmap = loaded
        }
    }

    val blurMod = if (blurred && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(20.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (!useSystemWallpaper) {
            val bmp = renderedBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tokens.wallpaperStops.first())
                )
            }
        }

        if (blurred) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color(0xFF0A0D16).copy(
                            alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.28f else 0.54f
                        )
                    )
            )
        }
    }
}

/**
 * Renders iconic iOS sweeping curved ribbon & depth-wave wallpaper artwork offscreen once per era.
 * Matches iOS 18's luminous curved split wave, iOS 16/17's layered ribbons, and iOS 26's Liquid Glass folds.
 */
private fun renderAuthenticIosWallpaper(tokens: IosThemeTokens): ImageBitmap {
    val w = 540
    val h = 1170
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val stops = tokens.wallpaperStops.map { it.toArgb() }.toIntArray()

    // Base rich vertical atmospheric sky/depth layer
    paint.shader = LinearGradient(
        0f, 0f, w.toFloat() * 0.35f, h.toFloat(),
        stops,
        null,
        Shader.TileMode.CLAMP
    )
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

    when (tokens.era) {
        IosEra.IOS_18 -> {
            // Iconic iOS 18 warm blush/gold top-left + sweeping deep teal-blue diagonal wave (matches reference!)
            paint.shader = LinearGradient(
                0f, 0f, w.toFloat(), h * 0.55f,
                intArrayOf(0xFFF6C6BD.toInt(), 0xFFF3B7C2.toInt(), 0xFFD2A4C0.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

            val outerWave = Path().apply {
                moveTo(w * 0.92f, 0f)
                cubicTo(w * 0.48f, h * 0.20f, w * 0.58f, h * 0.56f, 0f, h * 0.78f)
                lineTo(0f, h.toFloat())
                lineTo(w.toFloat(), h.toFloat())
                lineTo(w.toFloat(), 0f)
                close()
            }
            paint.shader = LinearGradient(
                w * 0.1f, h * 0.2f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF4F8CA8.toInt(), 0xFF175572.toInt(), 0xFF0A2438.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(outerWave, paint)

            val innerWave = Path().apply {
                moveTo(w.toFloat(), h * 0.22f)
                cubicTo(w * 0.45f, h * 0.42f, w * 0.52f, h * 0.72f, 0f, h * 0.94f)
                lineTo(0f, h.toFloat())
                lineTo(w.toFloat(), h.toFloat())
                close()
            }
            paint.shader = LinearGradient(
                0f, h * 0.35f, w.toFloat(), h.toFloat(),
                intArrayOf(0xFF1D6E8C.toInt(), 0xFF0B354D.toInt(), 0xFF071B2B.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(innerWave, paint)
        }

        IosEra.IOS_26 -> {
            // Iconic iOS 26 Liquid Glass translucent folded cyan/sapphire/iridescent curves
            val fold1 = Path().apply {
                moveTo(0f, h * 0.18f)
                cubicTo(w * 0.55f, h * 0.05f, w * 0.35f, h * 0.52f, w.toFloat(), h * 0.38f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }
            paint.shader = LinearGradient(
                0f, h * 0.12f, w.toFloat(), h * 0.85f,
                intArrayOf(0xCC38BDF8.toInt(), 0xCC0284C7.toInt(), 0xDD1E1B4B.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(fold1, paint)

            val fold2 = Path().apply {
                moveTo(0f, h * 0.52f)
                cubicTo(w * 0.42f, h * 0.36f, w * 0.64f, h * 0.74f, w.toFloat(), h * 0.58f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }
            paint.shader = LinearGradient(
                0f, h * 0.42f, w.toFloat(), h.toFloat(),
                intArrayOf(0xAA7DD3FC.toInt(), 0xCC6366F1.toInt(), 0xEE0F172A.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(fold2, paint)

            // Specular highlight bloom
            paint.shader = RadialGradient(
                w * 0.72f, h * 0.25f, w * 0.65f,
                intArrayOf(0x70E0F2FE, 0x0038BDF8),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(w * 0.72f, h * 0.25f, w * 0.65f, paint)
        }

        else -> {
            // Sweeping iOS era ribbon curves + luminous depth bloom
            val ribbon1 = Path().apply {
                moveTo(0f, h * 0.28f)
                cubicTo(w * 0.45f, h * 0.14f, w * 0.62f, h * 0.52f, w.toFloat(), h * 0.36f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }
            paint.shader = LinearGradient(
                0f, h * 0.2f, w.toFloat(), h * 0.9f,
                intArrayOf(
                    tokens.wallpaperOrbPrimary.copy(alpha = 0.65f).toArgb(),
                    tokens.wallpaperStops[1].toArgb(),
                    tokens.wallpaperStops[0].toArgb()
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(ribbon1, paint)

            val ribbon2 = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.38f, h * 0.48f, w * 0.70f, h * 0.80f, w.toFloat(), h * 0.64f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }
            paint.shader = LinearGradient(
                0f, h * 0.5f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    tokens.wallpaperOrbSecondary.copy(alpha = 0.58f).toArgb(),
                    tokens.wallpaperStops.last().toArgb()
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(ribbon2, paint)
        }
    }

    return bmp.asImageBitmap()
}
