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
 * Tactile 3D iOS-inspired icon suite rendered directly via Compose Canvas so every
 * dock icon and the LUMI Messages logo stay razor-sharp with true alpha transparency,
 * layered 3D bevels, ambient shadows, and specular reflections.
 */

@Composable
fun LumiMessages3DLogo(
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.225f

        // Classic bright spring-green gradient squircle
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF67F06E),
                    Color(0xFF33D452),
                    Color(0xFF13BF38)
                )
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Crisp pure-white speech bubble with classic bottom-left curved tail
        drawSpeechBubble(
            cx = w * 0.50f,
            cy = h * 0.475f,
            rx = w * 0.34f,
            ry = h * 0.275f,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color.White)
            )
        )
    }
}

private fun DrawScope.drawSpeechBubble(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    brush: Brush
) {
    val bodyRect = Rect(cx - rx, cy - ry, cx + rx, cy + ry)
    val path = Path().apply {
        addOval(bodyRect)
    }
    drawPath(path = path, brush = brush)

    // Smooth curved tail pointing bottom-left matching classic SMS bubble geometry
    val tail = Path().apply {
        moveTo(cx - rx * 0.52f, cy + ry * 0.50f)
        quadraticTo(
            cx - rx * 0.58f, cy + ry * 0.96f,
            cx - rx * 0.92f, cy + ry * 1.12f
        )
        quadraticTo(
            cx - rx * 0.36f, cy + ry * 1.10f,
            cx - rx * 0.08f, cy + ry * 0.86f
        )
        close()
    }
    drawPath(path = tail, brush = brush)
}

/**
 * 3D iOS-inspired Inbox icon (glossy sky-blue rounded mail box with recessed pocket & white letter).
 */
@Composable
fun DockIcon3DInbox(
    selected: Boolean,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val alpha = if (selected) 1f else 0.78f
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.26f

        // Ground shadow
        drawOval(
            color = Color(0xFF0A84FF).copy(alpha = if (selected) 0.34f else 0.16f),
            topLeft = Offset(w * 0.10f, h * 0.84f),
            size = Size(w * 0.80f, h * 0.16f)
        )

        // App-tile rounded 3D base
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF56C6FF).copy(alpha = alpha),
                    Color(0xFF0A84FF).copy(alpha = alpha),
                    Color(0xFF0055CC).copy(alpha = alpha)
                )
            ),
            topLeft = Offset(w * 0.04f, h * 0.05f),
            size = Size(w * 0.92f, h * 0.88f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Inner glossy top highlight
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                startY = h * 0.05f,
                endY = h * 0.42f
            ),
            topLeft = Offset(w * 0.07f, h * 0.07f),
            size = Size(w * 0.86f, h * 0.38f),
            cornerRadius = CornerRadius(corner * 0.82f, corner * 0.82f)
        )

        // 3D white envelope / letter tucked inside
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color(0xFFDCEBFF))
            ),
            topLeft = Offset(w * 0.20f, h * 0.22f),
            size = Size(w * 0.60f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Envelope V-flap shading
        val flap = Path().apply {
            moveTo(w * 0.22f, h * 0.24f)
            lineTo(w * 0.50f, h * 0.49f)
            lineTo(w * 0.78f, h * 0.24f)
        }
        drawPath(
            path = flap,
            color = Color(0xFF60A5FA).copy(alpha = 0.7f),
            style = Stroke(width = w * 0.048f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Front sculpted inbox tray lip
        val tray = Path().apply {
            moveTo(w * 0.14f, h * 0.52f)
            lineTo(w * 0.33f, h * 0.52f)
            quadraticTo(w * 0.37f, h * 0.66f, w * 0.50f, h * 0.66f)
            quadraticTo(w * 0.63f, h * 0.66f, w * 0.67f, h * 0.52f)
            lineTo(w * 0.86f, h * 0.52f)
            lineTo(w * 0.86f, h * 0.76f)
            quadraticTo(w * 0.86f, h * 0.84f, w * 0.78f, h * 0.84f)
            lineTo(w * 0.22f, h * 0.84f)
            quadraticTo(w * 0.14f, h * 0.84f, w * 0.14f, h * 0.76f)
            close()
        }
        drawPath(
            path = tray,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFEFF6FF), Color(0xFFBDD8FC), Color(0xFF93C5FD)),
                startY = h * 0.50f,
                endY = h * 0.85f
            )
        )

        // Top glossy edge rim
        drawRoundRect(
            color = Color.White.copy(alpha = if (selected) 0.55f else 0.30f),
            topLeft = Offset(w * 0.045f, h * 0.055f),
            size = Size(w * 0.91f, h * 0.87f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = w * 0.025f)
        )
    }
}

/**
 * 3D iOS-inspired Chats / Messages icon (emerald green squircle with plump glossy 3D white bubble).
 */
@Composable
fun DockIcon3DChats(
    selected: Boolean,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val alpha = if (selected) 1f else 0.80f
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.26f

        // Ground shadow
        drawOval(
            color = Color(0xFF22C55E).copy(alpha = if (selected) 0.36f else 0.18f),
            topLeft = Offset(w * 0.10f, h * 0.84f),
            size = Size(w * 0.80f, h * 0.16f)
        )

        // Vibrant spring-green 3D tile
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF63EB75).copy(alpha = alpha),
                    Color(0xFF30D158).copy(alpha = alpha),
                    Color(0xFF19A93E).copy(alpha = alpha)
                )
            ),
            topLeft = Offset(w * 0.04f, h * 0.05f),
            size = Size(w * 0.92f, h * 0.88f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Glossy top sheen
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                startY = h * 0.05f,
                endY = h * 0.44f
            ),
            topLeft = Offset(w * 0.07f, h * 0.07f),
            size = Size(w * 0.86f, h * 0.38f),
            cornerRadius = CornerRadius(corner * 0.82f, corner * 0.82f)
        )

        // Bubble shadow
        drawSpeechBubble(
            cx = w * 0.50f,
            cy = h * 0.50f,
            rx = w * 0.30f,
            ry = h * 0.23f,
            brush = Brush.verticalGradient(listOf(Color(0x320B5D20), Color(0x180B5D20)))
        )

        // Main plump white 3D speech bubble
        drawSpeechBubble(
            cx = w * 0.50f,
            cy = h * 0.47f,
            rx = w * 0.30f,
            ry = h * 0.23f,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color(0xFFF3FBF5), Color(0xFFD6EEDA)),
                startY = h * 0.22f,
                endY = h * 0.74f
            )
        )

        // Subtle rim reflection
        drawRoundRect(
            color = Color.White.copy(alpha = if (selected) 0.55f else 0.30f),
            topLeft = Offset(w * 0.045f, h * 0.055f),
            size = Size(w * 0.91f, h * 0.87f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = w * 0.025f)
        )
    }
}

/**
 * 3D iOS-inspired Contacts icon (classic warm parchment/brown address book with colored side tabs
 * and embossed 3D person silhouette).
 */
@Composable
fun DockIcon3DContacts(
    selected: Boolean,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val alpha = if (selected) 1f else 0.80f
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.24f

        // Ground shadow
        drawOval(
            color = Color(0xFF9A6B4A).copy(alpha = if (selected) 0.34f else 0.16f),
            topLeft = Offset(w * 0.10f, h * 0.84f),
            size = Size(w * 0.80f, h * 0.16f)
        )

        // Colored index tabs on the right edge like iOS Contacts
        val tabColors = listOf(
            Color(0xFF8E8E93),
            Color(0xFF34C759),
            Color(0xFFFF9500),
            Color(0xFF007AFF)
        )
        tabColors.forEachIndexed { idx, color ->
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(w * 0.74f, h * (0.07f + idx * 0.21f)),
                size = Size(w * 0.21f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
        }

        // Front ivory/sand leather cover card
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF6EFE6).copy(alpha = alpha),
                    Color(0xFFE5D5C3).copy(alpha = alpha),
                    Color(0xFFCBB197).copy(alpha = alpha)
                )
            ),
            topLeft = Offset(w * 0.06f, h * 0.05f),
            size = Size(w * 0.74f, h * 0.88f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Left dark-brown binding spine
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF6B442A), Color(0xFF8D5E3C))
            ),
            topLeft = Offset(w * 0.06f, h * 0.05f),
            size = Size(w * 0.12f, h * 0.88f),
            cornerRadius = CornerRadius(corner * 0.85f, corner * 0.85f)
        )

        // Glossy top sheen on cover
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
                startY = h * 0.05f,
                endY = h * 0.40f
            ),
            topLeft = Offset(w * 0.08f, h * 0.07f),
            size = Size(w * 0.70f, h * 0.36f),
            cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f)
        )

        // Embossed 3D contact silhouette (head + shoulders)
        val personBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFF8D7B6C), Color(0xFF5D4C3E))
        )
        drawCircle(
            brush = personBrush,
            radius = w * 0.125f,
            center = Offset(w * 0.48f, h * 0.38f)
        )
        val shoulders = Path().apply {
            moveTo(w * 0.27f, h * 0.71f)
            quadraticTo(w * 0.28f, h * 0.52f, w * 0.48f, h * 0.52f)
            quadraticTo(w * 0.68f, h * 0.52f, w * 0.69f, h * 0.71f)
            quadraticTo(w * 0.48f, h * 0.76f, w * 0.27f, h * 0.71f)
            close()
        }
        drawPath(path = shoulders, brush = personBrush)

        // Subtle outer gloss border
        drawRoundRect(
            color = Color.White.copy(alpha = if (selected) 0.65f else 0.35f),
            topLeft = Offset(w * 0.06f, h * 0.05f),
            size = Size(w * 0.74f, h * 0.88f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = w * 0.024f)
        )
    }
}

/**
 * 3D iOS-inspired Settings icon (brushed metallic silver/graphite gear housing with concentric rings).
 */
@Composable
fun DockIcon3DSettings(
    selected: Boolean,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val alpha = if (selected) 1f else 0.80f
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.26f
        val center = Offset(w * 0.50f, h * 0.49f)

        // Ground shadow
        drawOval(
            color = Color(0xFF475569).copy(alpha = if (selected) 0.34f else 0.16f),
            topLeft = Offset(w * 0.10f, h * 0.84f),
            size = Size(w * 0.80f, h * 0.16f)
        )

        // Brushed metallic silver-gray tile
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFC5CCD6).copy(alpha = alpha),
                    Color(0xFF8E95A0).copy(alpha = alpha),
                    Color(0xFF636A75).copy(alpha = alpha)
                )
            ),
            topLeft = Offset(w * 0.04f, h * 0.05f),
            size = Size(w * 0.92f, h * 0.88f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Top gloss sweep
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.44f), Color.Transparent),
                startY = h * 0.05f,
                endY = h * 0.42f
            ),
            topLeft = Offset(w * 0.07f, h * 0.07f),
            size = Size(w * 0.86f, h * 0.38f),
            cornerRadius = CornerRadius(corner * 0.82f, corner * 0.82f)
        )

        // Recessed dark metallic well behind gears
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF272E38), Color(0xFF47505E)),
                center = center,
                radius = w * 0.37f
            ),
            radius = w * 0.36f,
            center = center
        )

        // Outer metallic gear ring teeth
        val teethCount = 12
        val toothBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFFF3F6FA), Color(0xFFAFB7C2), Color(0xFF7B8491))
        )
        for (i in 0 until teethCount) {
            val angle = i * (360f / teethCount)
            rotate(degrees = angle, pivot = center) {
                drawRoundRect(
                    brush = toothBrush,
                    topLeft = Offset(center.x - w * 0.048f, center.y - w * 0.33f),
                    size = Size(w * 0.096f, w * 0.14f),
                    cornerRadius = CornerRadius(w * 0.024f, w * 0.024f)
                )
            }
        }

        // Main gear wheel rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFFE2E8F0)),
                start = Offset(w * 0.2f, h * 0.2f),
                end = Offset(w * 0.8f, h * 0.8f)
            ),
            radius = w * 0.255f,
            center = center
        )

        // Inner recessed shadow ring
        drawCircle(
            color = Color(0xFF2D3540),
            radius = w * 0.17f,
            center = center
        )

        // Three precision spokes like iOS Settings gear
        for (i in 0 until 3) {
            val rad = (i * 120.0 - 90.0) * PI / 180.0
            drawLine(
                color = Color(0xFFDDE3EC),
                start = center,
                end = Offset(
                    center.x + (cos(rad) * w * 0.18f).toFloat(),
                    center.y + (sin(rad) * w * 0.18f).toFloat()
                ),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round
            )
        }

        // Glossy center hub cap
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFF9AA4B2), Color(0xFF475569)),
                center = Offset(center.x - w * 0.03f, center.y - w * 0.03f),
                radius = w * 0.11f
            ),
            radius = w * 0.095f,
            center = center
        )

        // Outer glass bevel rim
        drawRoundRect(
            color = Color.White.copy(alpha = if (selected) 0.58f else 0.30f),
            topLeft = Offset(w * 0.045f, h * 0.055f),
            size = Size(w * 0.91f, h * 0.87f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = w * 0.025f)
        )
    }
}
