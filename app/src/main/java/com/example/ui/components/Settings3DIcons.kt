package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared sculptural 3D rounded cushion tile used by every Settings category icon.
 * Crafted to pop brightly in both Light Mode and deep Dark Mode levels.
 */
private fun DrawScope.drawSettings3DTile(
    glowColor: Color,
    lipDark: Color,
    lipLight: Color,
    topColor: Color,
    midColor: Color,
    bottomColor: Color,
    rimHighlight: Color,
    isDark: Boolean
) {
    val w = size.width
    val h = size.height
    val padX = w * 0.08f
    val tileW = w - padX * 2f
    val tileH = h * 0.80f
    val topY = h * 0.06f
    val corner = tileW * 0.30f

    // Ambient colored glow underneath the tile for crisp lift in Dark & Light modes
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = if (isDark) 0.56f else 0.36f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.90f),
            radius = w * 0.48f
        ),
        topLeft = Offset(w * 0.04f, h * 0.72f),
        size = Size(w * 0.92f, h * 0.28f)
    )

    // 3D extruded bottom pedestal lip
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(lipDark, lipLight, lipDark),
            startX = padX,
            endX = padX + tileW
        ),
        topLeft = Offset(padX, topY + h * 0.075f),
        size = Size(tileW, tileH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Main jewel cushion body
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(topColor, midColor, bottomColor),
            start = Offset(padX, topY),
            end = Offset(padX + tileW, topY + tileH)
        ),
        topLeft = Offset(padX, topY),
        size = Size(tileW, tileH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Translucent top specular dome
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.44f), Color.White.copy(alpha = 0.0f)),
            startY = topY + tileH * 0.03f,
            endY = topY + tileH * 0.48f
        ),
        topLeft = Offset(padX + tileW * 0.09f, topY + tileH * 0.05f),
        size = Size(tileW * 0.82f, tileH * 0.42f),
        cornerRadius = CornerRadius(corner * 0.78f, corner * 0.78f)
    )

    // Crisp jewel bevel border
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(rimHighlight.copy(alpha = 0.85f), Color.Transparent),
            startY = topY,
            endY = topY + tileH
        ),
        topLeft = Offset(padX, topY),
        size = Size(tileW, tileH),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.028f)
    )
}

/** 1. Messaging & SIM — Royal blue/cyan tile with tilted 3D gold-contact SIM card & emerald chat dot. */
@Composable
fun Settings3DMessagingIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFF0EA5E9),
            lipDark = Color(0xFF172554),
            lipLight = Color(0xFF1D4ED8),
            topColor = Color(0xFF38BDF8),
            midColor = Color(0xFF2563EB),
            bottomColor = Color(0xFF1E3A8A),
            rimHighlight = Color(0xFFBAE6FD),
            isDark = isDark
        )

        rotate(degrees = -10f, pivot = Offset(w * 0.50f, h * 0.47f)) {
            val sx = w * 0.28f
            val sy = h * 0.22f
            val sw = w * 0.42f
            val sh = h * 0.50f
            val cut = w * 0.11f

            val simPath = Path().apply {
                moveTo(sx + w * 0.04f, sy)
                lineTo(sx + sw - cut, sy)
                lineTo(sx + sw, sy + cut)
                lineTo(sx + sw, sy + sh - w * 0.04f)
                quadraticTo(sx + sw, sy + sh, sx + sw - w * 0.04f, sy + sh)
                lineTo(sx + w * 0.04f, sy + sh)
                quadraticTo(sx, sy + sh, sx, sy + sh - w * 0.04f)
                lineTo(sx, sy + w * 0.04f)
                quadraticTo(sx, sy, sx + w * 0.04f, sy)
                close()
            }

            // SIM card drop shadow
            drawPath(
                path = simPath.apply { translate(Offset(w * 0.02f, h * 0.04f)) },
                color = Color(0xFF0B1120).copy(alpha = 0.34f)
            )
            simPath.translate(Offset(-w * 0.02f, -h * 0.04f))

            // Glossy pearl SIM card body
            drawPath(
                path = simPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE0F2FE), Color(0xFFBAE6FD)),
                    start = Offset(sx, sy),
                    end = Offset(sx + sw, sy + sh)
                )
            )

            // 3D Gold chip plate
            val cx = sx + sw * 0.18f
            val cy = sy + sh * 0.38f
            val cw = sw * 0.64f
            val ch = sh * 0.44f
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFD97706)),
                    start = Offset(cx, cy),
                    end = Offset(cx + cw, cy + ch)
                ),
                topLeft = Offset(cx, cy),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            // Chip contact lines
            val lineColor = Color(0xFF92400E).copy(alpha = 0.65f)
            val stroke = w * 0.018f
            drawLine(lineColor, Offset(cx + cw * 0.5f, cy), Offset(cx + cw * 0.5f, cy + ch), strokeWidth = stroke)
            drawLine(lineColor, Offset(cx, cy + ch * 0.5f), Offset(cx + cw, cy + ch * 0.5f), strokeWidth = stroke)
        }

        // Floating glossy emerald message status orb
        val dotCenter = Offset(w * 0.72f, h * 0.25f)
        drawCircle(
            color = Color(0xFF064E3B).copy(alpha = 0.36f),
            radius = w * 0.11f,
            center = dotCenter.copy(y = dotCenter.y + h * 0.025f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF047857)),
                center = dotCenter.copy(x = dotCenter.x - w * 0.03f, y = dotCenter.y - h * 0.03f),
                radius = w * 0.13f
            ),
            radius = w * 0.105f,
            center = dotCenter
        )
    }
}

/** 2. Themes & Wallpapers — Vivid violet/magenta/coral sunset tile with 3D photo frame, sun & peaks. */
@Composable
fun Settings3DThemesIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFFEC4899),
            lipDark = Color(0xFF4C1D95),
            lipLight = Color(0xFFBE185D),
            topColor = Color(0xFFA855F7),
            midColor = Color(0xFFEC4899),
            bottomColor = Color(0xFFF97316),
            rimHighlight = Color(0xFFFCE7F3),
            isDark = isDark
        )

        val fx = w * 0.23f
        val fy = h * 0.24f
        val fw = w * 0.54f
        val fh = h * 0.44f
        val fr = CornerRadius(w * 0.09f, w * 0.09f)

        // Photo frame shadow
        drawRoundRect(
            color = Color(0xFF3B0764).copy(alpha = 0.35f),
            topLeft = Offset(fx + w * 0.01f, fy + h * 0.04f),
            size = Size(fw, fh),
            cornerRadius = fr
        )
        // Glossy white outer frame
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFCE7F3))),
            topLeft = Offset(fx, fy),
            size = Size(fw, fh),
            cornerRadius = fr
        )

        // Inner twilight sky
        val ix = fx + w * 0.045f
        val iy = fy + h * 0.045f
        val iw = fw - w * 0.09f
        val ih = fh - h * 0.09f
        val ir = CornerRadius(w * 0.055f, w * 0.055f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF312E81), Color(0xFF8B5CF6), Color(0xFFFB7185))
            ),
            topLeft = Offset(ix, iy),
            size = Size(iw, ih),
            cornerRadius = ir
        )

        // Glowing golden sun
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFF97316)),
                center = Offset(ix + iw * 0.72f, iy + ih * 0.30f),
                radius = w * 0.09f
            ),
            radius = w * 0.068f,
            center = Offset(ix + iw * 0.73f, iy + ih * 0.31f)
        )

        // Back peak
        val peak1 = Path().apply {
            moveTo(ix, iy + ih)
            lineTo(ix + iw * 0.34f, iy + ih * 0.42f)
            lineTo(ix + iw * 0.72f, iy + ih)
            close()
        }
        drawPath(
            peak1,
            brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)))
        )

        // Front peak
        val peak2 = Path().apply {
            moveTo(ix + iw * 0.35f, iy + ih)
            lineTo(ix + iw * 0.72f, iy + ih * 0.56f)
            lineTo(ix + iw, iy + ih)
            close()
        }
        drawPath(
            peak2,
            brush = Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF047857)))
        )
    }
}

/** 3. Display & Icon — Aqua/teal/emerald tile with glossy 3D artist palette & jewel paint dots. */
@Composable
fun Settings3DAppearanceIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFF06B6D4),
            lipDark = Color(0xFF0F766E),
            lipLight = Color(0xFF0891B2),
            topColor = Color(0xFF22D3EE),
            midColor = Color(0xFF06B6D4),
            bottomColor = Color(0xFF059669),
            rimHighlight = Color(0xFFCFFAFE),
            isDark = isDark
        )

        val palette = Path().apply {
            addOval(Rect(Offset(w * 0.22f, h * 0.23f), Size(w * 0.56f, h * 0.47f)))
        }
        drawPath(
            path = Path().apply { addPath(palette, Offset(0f, h * 0.04f)) },
            color = Color(0xFF042F2E).copy(alpha = 0.30f)
        )
        drawPath(
            path = palette,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFECFEFF), Color(0xFFCCFBF1)),
                start = Offset(w * 0.22f, h * 0.23f),
                end = Offset(w * 0.78f, h * 0.70f)
            )
        )

        // Thumb notch
        drawCircle(
            color = Color(0xFF0891B2),
            radius = w * 0.072f,
            center = Offset(w * 0.61f, h * 0.54f)
        )

        // Vivid 3D jewel paint droplets
        val dots = listOf(
            Triple(Offset(w * 0.36f, h * 0.40f), Color(0xFFFB7185), Color(0xFFE11D48)),
            Triple(Offset(w * 0.48f, h * 0.32f), Color(0xFFFDE047), Color(0xFFF59E0B)),
            Triple(Offset(w * 0.62f, h * 0.37f), Color(0xFFC084FC), Color(0xFF7C3AED)),
            Triple(Offset(w * 0.41f, h * 0.56f), Color(0xFF60A5FA), Color(0xFF2563EB))
        )
        dots.forEach { (center, light, dark) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(light, dark),
                    center = Offset(center.x - w * 0.015f, center.y - h * 0.015f),
                    radius = w * 0.08f
                ),
                radius = w * 0.062f,
                center = center
            )
        }
    }
}

/** 4. Notifications — Warm amber/orange/gold tile with plump 3D ringing bell & coral badge. */
@Composable
fun Settings3DNotificationsIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFFF59E0B),
            lipDark = Color(0xFF9A3412),
            lipLight = Color(0xFFEA580C),
            topColor = Color(0xFFFDE047),
            midColor = Color(0xFFF97316),
            bottomColor = Color(0xFFEA580C),
            rimHighlight = Color(0xFFFEF9C3),
            isDark = isDark
        )

        val bell = Path().apply {
            moveTo(w * 0.50f, h * 0.21f)
            cubicTo(w * 0.33f, h * 0.21f, w * 0.31f, h * 0.39f, w * 0.29f, h * 0.51f)
            lineTo(w * 0.23f, h * 0.59f)
            quadraticTo(w * 0.21f, h * 0.63f, w * 0.26f, h * 0.63f)
            lineTo(w * 0.74f, h * 0.63f)
            quadraticTo(w * 0.79f, h * 0.63f, w * 0.77f, h * 0.59f)
            lineTo(w * 0.71f, h * 0.51f)
            cubicTo(w * 0.69f, h * 0.39f, w * 0.67f, h * 0.21f, w * 0.50f, h * 0.21f)
            close()
        }

        // Shadow under bell
        drawPath(
            path = Path().apply { addPath(bell, Offset(0f, h * 0.045f)) },
            color = Color(0xFF7C2D12).copy(alpha = 0.36f)
        )

        // Clapper sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFFB45309)),
                center = Offset(w * 0.48f, h * 0.66f),
                radius = w * 0.10f
            ),
            radius = w * 0.072f,
            center = Offset(w * 0.50f, h * 0.66f)
        )

        // Top loop
        drawCircle(
            color = Color.White,
            radius = w * 0.055f,
            center = Offset(w * 0.50f, h * 0.20f)
        )

        // Glossy white/gold bell dome
        drawPath(
            path = bell,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFFFFBEB), Color(0xFFFDE68A)),
                start = Offset(w * 0.30f, h * 0.22f),
                end = Offset(w * 0.72f, h * 0.64f)
            )
        )

        // Coral red notification dot
        val dot = Offset(w * 0.69f, h * 0.27f)
        drawCircle(
            color = Color(0xFF7F1D1D).copy(alpha = 0.36f),
            radius = w * 0.10f,
            center = Offset(dot.x, dot.y + h * 0.02f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDA4AF), Color(0xFFF43F5E), Color(0xFFBE123C)),
                center = Offset(dot.x - w * 0.025f, dot.y - h * 0.025f),
                radius = w * 0.12f
            ),
            radius = w * 0.095f,
            center = dot
        )
    }
}

/** 5. Privacy & Safety — Crimson/rose/coral tile with sculptural 3D shield & bright checkmark. */
@Composable
fun Settings3DPrivacyIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFFF43F5E),
            lipDark = Color(0xFF881337),
            lipLight = Color(0xFFBE123C),
            topColor = Color(0xFFFB7185),
            midColor = Color(0xFFE11D48),
            bottomColor = Color(0xFF9F1239),
            rimHighlight = Color(0xFFFFE4E6),
            isDark = isDark
        )

        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.19f)
            lineTo(w * 0.75f, h * 0.29f)
            cubicTo(w * 0.75f, h * 0.52f, w * 0.65f, h * 0.64f, w * 0.50f, h * 0.74f)
            cubicTo(w * 0.35f, h * 0.64f, w * 0.25f, h * 0.52f, w * 0.25f, h * 0.29f)
            close()
        }

        drawPath(
            path = Path().apply { addPath(shield, Offset(0f, h * 0.04f)) },
            color = Color(0xFF4C0519).copy(alpha = 0.42f)
        )
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFFFF1F2), Color(0xFFFECDD3)),
                start = Offset(w * 0.28f, h * 0.20f),
                end = Offset(w * 0.72f, h * 0.74f)
            )
        )

        // Inner check stroke
        val check = Path().apply {
            moveTo(w * 0.39f, h * 0.46f)
            lineTo(w * 0.47f, h * 0.55f)
            lineTo(w * 0.62f, h * 0.38f)
        }
        drawPath(
            path = check,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF059669)),
                start = Offset(w * 0.39f, h * 0.38f),
                end = Offset(w * 0.62f, h * 0.55f)
            ),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** 6. Storage & Data — Emerald/mint/cyan tile with stacked glossy 3D cylindrical database discs. */
@Composable
fun Settings3DStorageIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFF10B981),
            lipDark = Color(0xFF064E3B),
            lipLight = Color(0xFF047857),
            topColor = Color(0xFF5EEAD4),
            midColor = Color(0xFF10B981),
            bottomColor = Color(0xFF047857),
            rimHighlight = Color(0xFFCCFBF1),
            isDark = isDark
        )

        val discW = w * 0.52f
        val discH = h * 0.16f
        val leftX = (w - discW) / 2f
        val ys = listOf(h * 0.52f, h * 0.39f, h * 0.26f)

        ys.forEachIndexed { idx, y ->
            // Cylinder side lip
            drawRoundRect(
                color = if (idx == 0) Color(0xFF0F766E).copy(alpha = 0.55f) else Color(0xFF99F6E4),
                topLeft = Offset(leftX, y + h * 0.045f),
                size = Size(discW, discH),
                cornerRadius = CornerRadius(discH * 0.6f, discH * 0.6f)
            )
            // Glossy disc face
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFFECFDF5), Color(0xFFA7F3D0)),
                    start = Offset(leftX, y),
                    end = Offset(leftX + discW, y + discH)
                ),
                topLeft = Offset(leftX, y),
                size = Size(discW, discH)
            )
            // Tiny status LED dot
            drawCircle(
                color = when (idx) {
                    2 -> Color(0xFF38BDF8)
                    1 -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                },
                radius = w * 0.026f,
                center = Offset(leftX + discW * 0.24f, y + discH * 0.56f)
            )
        }
    }
}

/** 7. About Messages — Vibrant sapphire/indigo/cyan 3D glass badge with sculptural "i" & sparkle. */
@Composable
fun Settings3DAboutIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFF6366F1),
            lipDark = Color(0xFF1E1B4B),
            lipLight = Color(0xFF4338CA),
            topColor = Color(0xFF38BDF8),
            midColor = Color(0xFF6366F1),
            bottomColor = Color(0xFF4338CA),
            rimHighlight = Color(0xFFE0E7FF),
            isDark = isDark
        )

        // Sculpted soft-white glowing inner ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = w * 0.34f
            ),
            radius = w * 0.30f,
            center = Offset(w * 0.5f, h * 0.46f)
        )

        // Shadow for "i"
        drawCircle(
            color = Color(0xFF1E1B4B).copy(alpha = 0.38f),
            radius = w * 0.068f,
            center = Offset(w * 0.50f, h * 0.305f)
        )
        drawRoundRect(
            color = Color(0xFF1E1B4B).copy(alpha = 0.38f),
            topLeft = Offset(w * 0.44f, h * 0.42f),
            size = Size(w * 0.12f, h * 0.27f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Glossy white/cyan 3D "i" dot & stem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFE0F2FE)),
                center = Offset(w * 0.48f, h * 0.26f),
                radius = w * 0.09f
            ),
            radius = w * 0.068f,
            center = Offset(w * 0.50f, h * 0.28f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color(0xFFBAE6FD))
            ),
            topLeft = Offset(w * 0.44f, h * 0.395f),
            size = Size(w * 0.12f, h * 0.27f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Golden corner sparkle
        val sp = Offset(w * 0.72f, h * 0.25f)
        val r = w * 0.075f
        val star = Path().apply {
            moveTo(sp.x, sp.y - r)
            quadraticTo(sp.x, sp.y, sp.x + r, sp.y)
            quadraticTo(sp.x, sp.y, sp.x, sp.y + r)
            quadraticTo(sp.x, sp.y, sp.x - r, sp.y)
            quadraticTo(sp.x, sp.y, sp.x, sp.y - r)
            close()
        }
        drawPath(star, color = Color(0xFFFDE047))
    }
}

/** 8. Default SMS Banner — Verified emerald/cyan 3D shield-bubble when active, warm amber when unset. */
@Composable
fun Settings3DDefaultSmsIcon(
    isDefault: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (isDefault) {
            drawSettings3DTile(
                glowColor = Color(0xFF10B981),
                lipDark = Color(0xFF064E3B),
                lipLight = Color(0xFF059669),
                topColor = Color(0xFF34D399),
                midColor = Color(0xFF10B981),
                bottomColor = Color(0xFF0D9488),
                rimHighlight = Color(0xFFD1FAE5),
                isDark = isDark
            )
        } else {
            drawSettings3DTile(
                glowColor = Color(0xFFF59E0B),
                lipDark = Color(0xFF92400E),
                lipLight = Color(0xFFD97706),
                topColor = Color(0xFFFDE047),
                midColor = Color(0xFFF59E0B),
                bottomColor = Color(0xFFEA580C),
                rimHighlight = Color(0xFFFEF3C7),
                isDark = isDark
            )
        }

        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.29f)
            cubicTo(w * 0.74f, h * 0.51f, w * 0.64f, h * 0.63f, w * 0.50f, h * 0.73f)
            cubicTo(w * 0.36f, h * 0.63f, w * 0.26f, h * 0.51f, w * 0.26f, h * 0.29f)
            close()
        }
        drawPath(
            path = Path().apply { addPath(shield, Offset(0f, h * 0.04f)) },
            color = Color.Black.copy(alpha = 0.26f)
        )
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF0FDF4)))
        )

        if (isDefault) {
            val check = Path().apply {
                moveTo(w * 0.39f, h * 0.46f)
                lineTo(w * 0.47f, h * 0.54f)
                lineTo(w * 0.62f, h * 0.38f)
            }
            drawPath(
                check,
                color = Color(0xFF059669),
                style = Stroke(width = w * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            drawRoundRect(
                color = Color(0xFFD97706),
                topLeft = Offset(w * 0.465f, h * 0.32f),
                size = Size(w * 0.07f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
            )
            drawCircle(
                color = Color(0xFFD97706),
                radius = w * 0.04f,
                center = Offset(w * 0.50f, h * 0.58f)
            )
        }
    }
}

/** 9. Caller Origin Lookup — Vibrant sky/cobalt/violet 3D globe + golden-rimmed magnifier. */
@Composable
fun Settings3DOriginLookupIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isDark: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawSettings3DTile(
            glowColor = Color(0xFF38BDF8),
            lipDark = Color(0xFF0C4A6E),
            lipLight = Color(0xFF0284C7),
            topColor = Color(0xFF38BDF8),
            midColor = Color(0xFF0284C7),
            bottomColor = Color(0xFF4F46E5),
            rimHighlight = Color(0xFFE0F2FE),
            isDark = isDark
        )

        val gc = Offset(w * 0.46f, h * 0.45f)
        val gr = w * 0.23f
        // Globe sphere
        drawCircle(
            color = Color(0xFF082F49).copy(alpha = 0.32f),
            radius = gr,
            center = Offset(gc.x, gc.y + h * 0.03f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF7DD3FC), Color(0xFF0EA5E9), Color(0xFF1D4ED8)),
                center = Offset(gc.x - gr * 0.3f, gc.y - gr * 0.3f),
                radius = gr * 1.6f
            ),
            radius = gr,
            center = gc
        )
        // Latitude & longitude lines
        val gridStroke = Stroke(width = w * 0.022f)
        drawOval(
            color = Color.White.copy(alpha = 0.78f),
            topLeft = Offset(gc.x - gr * 0.45f, gc.y - gr),
            size = Size(gr * 0.90f, gr * 2f),
            style = gridStroke
        )
        drawLine(
            color = Color.White.copy(alpha = 0.78f),
            start = Offset(gc.x - gr, gc.y),
            end = Offset(gc.x + gr, gc.y),
            strokeWidth = w * 0.022f
        )

        // Small glowing emerald land pin dot
        drawCircle(
            color = Color(0xFF6EE7B7),
            radius = w * 0.042f,
            center = Offset(gc.x - gr * 0.28f, gc.y - gr * 0.26f)
        )

        // Magnifying glass handle + golden rim in front-right
        val lensCenter = Offset(w * 0.62f, h * 0.56f)
        val lensR = w * 0.11f
        val angleRad = 45.0 * PI / 180.0
        drawLine(
            color = Color(0xFFFDE047),
            start = Offset(
                lensCenter.x + (cos(angleRad) * lensR * 0.9f).toFloat(),
                lensCenter.y + (sin(angleRad) * lensR * 0.9f).toFloat()
            ),
            end = Offset(w * 0.79f, h * 0.73f),
            strokeWidth = w * 0.058f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFE0F2FE).copy(alpha = 0.85f),
            radius = lensR,
            center = lensCenter
        )
        drawCircle(
            color = Color(0xFFFACC15),
            radius = lensR,
            center = lensCenter,
            style = Stroke(width = w * 0.042f)
        )
    }
}
