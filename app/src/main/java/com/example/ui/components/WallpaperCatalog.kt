package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size as CoilSize
import com.example.R
import com.example.data.model.AppWallpaper
import com.example.data.model.WallpaperBaseArt
import com.example.data.model.WallpaperOverlayStyle
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@DrawableRes
fun WallpaperBaseArt.toDrawableRes(): Int? = when (this) {
    WallpaperBaseArt.NONE -> null
    WallpaperBaseArt.NATURE_ALPINE -> R.drawable.img_wp_nature_1798276229707
    WallpaperBaseArt.NATURE_FOREST -> R.drawable.img_wp_nature_forest_1798279394296
    WallpaperBaseArt.NATURE_SAKURA -> R.drawable.img_wp_nature_sakura_1798279547818
    WallpaperBaseArt.OCEAN_WAVES -> R.drawable.img_wp_ocean_1798276231514
    WallpaperBaseArt.OCEAN_BIOLUM -> R.drawable.img_wp_ocean_biolum_1798279394420
    WallpaperBaseArt.OCEAN_SUNSET -> R.drawable.img_wp_ocean_sunset_1798279394401
    WallpaperBaseArt.BEACH_LAGOON -> R.drawable.img_wp_beach_1798276229958
    WallpaperBaseArt.BEACH_SUNSET -> R.drawable.wp_beach_sunset_1798303674891
    WallpaperBaseArt.BEACH_PINK -> R.drawable.wp_beach_pink_1798303832506
    WallpaperBaseArt.BEACH_MOONLIGHT -> R.drawable.wp_beach_moonlight_1798303674205
    WallpaperBaseArt.SPACE_NEBULA -> R.drawable.img_wp_space_1798276229355
    WallpaperBaseArt.SPACE_SATURN -> R.drawable.img_wp_space_saturn_1798279579361
    WallpaperBaseArt.SPACE_GALAXY -> R.drawable.img_wp_space_galaxy_1798279578487
    WallpaperBaseArt.MOON_SILVER -> R.drawable.wp_moon_silver_1798281016331
    WallpaperBaseArt.MOON_ECLIPSE -> R.drawable.wp_moon_eclipse_1798281056871
    WallpaperBaseArt.MOON_CRESCENT -> R.drawable.wp_moon_crescent_1798281153232
    WallpaperBaseArt.BLACK_HOLE_GOLD -> R.drawable.wp_blackhole_gold_1798281017733
    WallpaperBaseArt.BLACK_HOLE_VIOLET -> R.drawable.wp_blackhole_violet_1798281019096
    WallpaperBaseArt.GALAXY_ANDROMEDA -> R.drawable.wp_galaxy_andromeda_1798377501290
    WallpaperBaseArt.GALAXY_CRIMSON -> R.drawable.wp_galaxy_crimson_1798377505143
    WallpaperBaseArt.GALAXY_EMERALD -> R.drawable.wp_galaxy_emerald_1798377502538
    WallpaperBaseArt.MILKYWAY_CORE -> R.drawable.wp_milkyway_core_1798377499784
    WallpaperBaseArt.MILKYWAY_AURORA -> R.drawable.wp_milkyway_aurora_1798377504381
    WallpaperBaseArt.MILKYWAY_DESERT -> R.drawable.wp_milkyway_desert_1798377504099
}

@DrawableRes
fun AppWallpaper.resolveDrawableRes(): Int? = baseArt.toDrawableRes()

/**
 * Builds a cached GPU ColorMatrix combining luminance-preserving hue rotation,
 * saturation adjustment, and brightness offset. Returns null when unmodified.
 */
fun buildWallpaperColorFilter(wallpaper: AppWallpaper): ColorFilter? {
    val needsHue = wallpaper.hueShiftDeg != 0f
    val needsSat = wallpaper.saturation != 1.0f
    val needsBright = wallpaper.brightness != 0f
    if (!needsHue && !needsSat && !needsBright) return null

    val result = ColorMatrix()

    if (needsHue) {
        val rad = Math.toRadians(wallpaper.hueShiftDeg.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        // Standard W3C/SVG luminance-preserving hue rotation coefficients
        val rW = 0.213f
        val gW = 0.715f
        val bW = 0.072f
        val hueMatrix = ColorMatrix(
            floatArrayOf(
                rW + cosA * (1f - rW) + sinA * (-rW),
                gW + cosA * (-gW) + sinA * (-gW),
                bW + cosA * (-bW) + sinA * (1f - bW),
                0f, 0f,
                rW + cosA * (-rW) + sinA * 0.143f,
                gW + cosA * (1f - gW) + sinA * 0.140f,
                bW + cosA * (-bW) + sinA * -0.283f,
                0f, 0f,
                rW + cosA * (-rW) + sinA * -(1f - rW),
                gW + cosA * (-gW) + sinA * gW,
                bW + cosA * (1f - bW) + sinA * bW,
                0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.timesAssign(hueMatrix)
    }

    if (needsSat) {
        val satMatrix = ColorMatrix()
        satMatrix.setToSaturation(wallpaper.saturation)
        result.timesAssign(satMatrix)
    }

    if (needsBright) {
        val b = wallpaper.brightness
        val brightMatrix = ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, b,
                0f, 1f, 0f, 0f, b,
                0f, 0f, 1f, 0f, b,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.timesAssign(brightMatrix)
    }

    return ColorFilter.colorMatrix(result)
}

/**
 * Renders any of the 122 wallpaper themes efficiently using the 22 cached 8K textures
 * plus GPU color grading, framing transforms, atmospheric washes, and deterministic
 * lightweight Canvas optical accents (zero runtime blur allocation inside gallery cards).
 */
@Composable
fun WallpaperArtwork(
    wallpaper: AppWallpaper,
    modifier: Modifier = Modifier,
    isThumbnail: Boolean = false
) {
    val drawableRes = wallpaper.resolveDrawableRes() ?: return
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val colorFilter = remember(wallpaper.id) { buildWallpaperColorFilter(wallpaper) }
    val tintBrush = remember(wallpaper.id) {
        if (wallpaper.tintAlpha <= 0f) {
            null
        } else {
            val base = Color(wallpaper.tintHex)
            val secondary = Color(wallpaper.secondaryAccentHex)
            Brush.verticalGradient(
                listOf(
                    base.copy(alpha = wallpaper.tintAlpha * 0.85f),
                    secondary.copy(alpha = wallpaper.tintAlpha * 0.35f),
                    base.copy(alpha = wallpaper.tintAlpha * 1.15f)
                )
            )
        }
    }

    val context = LocalContext.current
    val imageModel = remember(drawableRes, isThumbnail, context) {
        if (isThumbnail) {
            drawableRes
        } else {
            ImageRequest.Builder(context)
                .data(drawableRes)
                .size(CoilSize.ORIGINAL)
                .allowHardware(true)
                .crossfade(false)
                .build()
        }
    }

    Box(modifier = modifier.clipToBounds()) {
        AsyncImage(
            model = imageModel,
            contentDescription = if (isThumbnail) wallpaper.title else null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            filterQuality = if (isThumbnail) FilterQuality.Medium else FilterQuality.High,
            colorFilter = colorFilter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = (if (wallpaper.mirrorX) -1f else 1f) * wallpaper.scale
                    scaleY = wallpaper.scale
                }
        )

        if (tintBrush != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tintBrush)
            )
        }

        if (wallpaper.overlayStyle != WallpaperOverlayStyle.NONE) {
            WallpaperOpticalOverlay(
                seed = wallpaper.id.hashCode(),
                style = wallpaper.overlayStyle,
                accent = Color(wallpaper.accentHex),
                secondary = Color(wallpaper.secondaryAccentHex),
                isThumbnail = isThumbnail,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private data class ParticleSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusFrac: Float,
    val alpha: Float
)

@Composable
private fun WallpaperOpticalOverlay(
    seed: Int,
    style: WallpaperOverlayStyle,
    accent: Color,
    secondary: Color,
    isThumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    val particles = remember(seed, style, isThumbnail) {
        val rng = Random(seed)
        val count = when (style) {
            WallpaperOverlayStyle.STARS -> if (isThumbnail) 16 else 44
            WallpaperOverlayStyle.PETALS -> if (isThumbnail) 10 else 24
            else -> 0
        }
        List(count) {
            ParticleSpec(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat() * if (style == WallpaperOverlayStyle.STARS) 0.72f else 0.95f,
                radiusFrac = when (style) {
                    WallpaperOverlayStyle.STARS -> 0.0022f + rng.nextFloat() * 0.0042f
                    WallpaperOverlayStyle.PETALS -> 0.006f + rng.nextFloat() * 0.011f
                    else -> 0f
                },
                alpha = 0.25f + rng.nextFloat() * 0.65f
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)

        when (style) {
            WallpaperOverlayStyle.STARS -> {
                for (p in particles) {
                    val c = Offset(p.xFrac * w, p.yFrac * h)
                    val r = (p.radiusFrac * minDim).coerceAtLeast(1.1f)
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha),
                        radius = r,
                        center = c
                    )
                }
            }

            WallpaperOverlayStyle.PETALS -> {
                for (p in particles) {
                    val c = Offset(p.xFrac * w, p.yFrac * h)
                    val r = (p.radiusFrac * minDim).coerceAtLeast(2f)
                    drawCircle(
                        color = secondary.copy(alpha = p.alpha * 0.42f),
                        radius = r * 1.45f,
                        center = c
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha * 0.55f),
                        radius = r * 0.55f,
                        center = c
                    )
                }
            }

            WallpaperOverlayStyle.AURORA -> {
                val auroraPath = Path().apply {
                    moveTo(-w * 0.1f, h * 0.28f)
                    cubicTo(w * 0.25f, h * 0.14f, w * 0.65f, h * 0.36f, w * 1.1f, h * 0.18f)
                    lineTo(w * 1.1f, h * 0.44f)
                    cubicTo(w * 0.62f, h * 0.52f, w * 0.28f, h * 0.30f, -w * 0.1f, h * 0.42f)
                    close()
                }
                drawPath(
                    path = auroraPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent.copy(alpha = 0.22f),
                            secondary.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        start = Offset(0f, h * 0.2f),
                        end = Offset(w, h * 0.4f)
                    )
                )
            }

            WallpaperOverlayStyle.CRESCENT_GLOW -> {
                val center = Offset(w * 0.5f, h * 0.34f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.20f),
                            secondary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = minDim * 0.52f
                    ),
                    radius = minDim * 0.52f,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = minDim * 0.30f,
                    center = center,
                    style = Stroke(width = minDim * 0.004f)
                )
            }

            WallpaperOverlayStyle.EVENT_HORIZON -> {
                val center = Offset(w * 0.5f, h * 0.44f)
                val rx = minDim * 0.38f
                val ry = minDim * 0.38f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent.copy(alpha = 0.22f),
                            secondary.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = rx * 1.45f
                    ),
                    radius = rx * 1.45f,
                    center = center
                )
                rotate(degrees = -18f, pivot = center) {
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(
                                accent.copy(alpha = 0.36f),
                                Color.White.copy(alpha = 0.26f),
                                secondary.copy(alpha = 0.30f)
                            )
                        ),
                        topLeft = Offset(center.x - rx * 1.25f, center.y - ry * 0.28f),
                        size = Size(rx * 2.5f, ry * 0.56f),
                        style = Stroke(width = minDim * 0.008f)
                    )
                }
            }

            WallpaperOverlayStyle.SUNBEAMS -> {
                rotate(degrees = -22f, pivot = Offset(w * 0.2f, 0f)) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                secondary.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            startX = w * 0.10f,
                            endX = w * 0.72f
                        ),
                        topLeft = Offset(w * 0.05f, -h * 0.15f),
                        size = Size(w * 0.75f, h * 1.3f)
                    )
                }
            }

            WallpaperOverlayStyle.RIPPLES -> {
                val baseY = h * 0.68f
                for (i in 0..3) {
                    val y = baseY + i * (h * 0.065f)
                    drawArc(
                        color = secondary.copy(alpha = 0.18f - i * 0.03f),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(w * 0.08f, y),
                        size = Size(w * 0.84f, h * 0.12f),
                        style = Stroke(width = minDim * 0.005f)
                    )
                }
            }

            WallpaperOverlayStyle.NONE -> Unit
        }
    }
}
