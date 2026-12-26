package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.core.FormatUtils
import com.example.data.model.AppTab
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.theme.LumiCyanHighlight
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Full-bleed luminous optical backdrop with slowly drifting soft pearlescent light orbs
 * behind all soft white transparent dynamic glass surfaces.
 */
@Composable
fun LiquidBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLumiGlass.current
    val bgRes = if (glass.isDark) R.drawable.img_glass_bg_dark else R.drawable.img_glass_bg_light
    val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

    val infiniteTransition = rememberInfiniteTransition(label = "dynamic_glass_aurora")
    val driftOne by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift_one"
    )
    val driftTwo by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift_two"
    )

    val veilBrush = remember(glass.isDark) {
        Brush.verticalGradient(
            colors = if (glass.isDark) {
                listOf(Color(0x2E070D1A), Color(0x260D1930), Color(0x47060B15))
            } else {
                listOf(Color(0x42FFFFFF), Color(0x26EAF4FF), Color(0x4DF3F8FF))
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AsyncImage(
            model = bgRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = if (glass.isDark) 0.88f else 0.90f,
            modifier = Modifier.fillMaxSize()
        )
        // Dynamic softly drifting pearlescent light orbs refracting through every frosted glass screen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orb1Color = if (glass.isDark) Color(0x3D60A5FA) else Color(0x6BFFFFFF)
            val orb2Color = if (glass.isDark) Color(0x3338BDF8) else Color(0x52BAE6FD)
            val orb3Color = if (glass.isDark) Color(0x29C084FC) else Color(0x45DBEAFE)

            val c1 = Offset(w * (0.18f + 0.14f * driftOne), h * (0.16f + 0.08f * driftTwo))
            val r1 = w * 0.72f
            drawCircle(
                brush = Brush.radialGradient(listOf(orb1Color, Color.Transparent), center = c1, radius = r1),
                radius = r1,
                center = c1
            )

            val c2 = Offset(w * (0.85f - 0.16f * driftTwo), h * (0.44f + 0.10f * driftOne))
            val r2 = w * 0.68f
            drawCircle(
                brush = Brush.radialGradient(listOf(orb2Color, Color.Transparent), center = c2, radius = r2),
                radius = r2,
                center = c2
            )

            val c3 = Offset(w * (0.35f + 0.22f * driftOne), h * (0.82f - 0.12f * driftTwo))
            val r3 = w * 0.75f
            drawCircle(
                brush = Brush.radialGradient(listOf(orb3Color, Color.Transparent), center = c3, radius = r3),
                radius = r3,
                center = c3
            )
        }
        // Soft water-like veil cached once per theme for crisp readability & minimal GPU overdraw
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(veilBrush)
        )
        content()
    }
}

/**
 * Signature soft white transparent dynamic glass card with specular rim highlight
 * and delicate top reflection, legible in both Light and Dark modes.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    strong: Boolean = false,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLumiGlass.current
    val fill = if (strong) glass.glassFillStrong else glass.glassFill
    val borderBrush = remember(glass.isDark, glass.borderTop, glass.borderBottom) {
        Brush.linearGradient(
            colors = if (glass.isDark) {
                listOf(glass.borderTop, Color(0x3DFFFFFF), glass.borderBottom)
            } else {
                listOf(glass.borderTop, Color(0xB8FFFFFF), glass.borderBottom)
            }
        )
    }
    val fillBrush = remember(fill, glass.isDark) {
        val endAlpha = if (glass.isDark) {
            (fill.alpha - 0.09f).coerceAtLeast(0.11f)
        } else {
            (fill.alpha - 0.14f).coerceAtLeast(0.42f)
        }
        Brush.verticalGradient(
            colors = listOf(fill, fill.copy(alpha = endAlpha))
        )
    }
    val darkReadabilityTint = remember(glass.isDark, strong) {
        if (glass.isDark) Color(if (strong) 0x520A1220 else 0x3A0A1220) else Color.Transparent
    }
    val sheenBrush = remember(glass.specularSheen) {
        Brush.verticalGradient(colors = listOf(glass.specularSheen, Color.Transparent))
    }
    val baseModifier = modifier
        .shadow(
            elevation = if (glass.isDark) 14.dp else 8.dp,
            shape = shape,
            ambientColor = if (glass.isDark) Color(0x5A000000) else Color(0x1E1D4E89),
            spotColor = if (glass.isDark) Color(0x33FFFFFF) else Color(0x181D4E89)
        )
        .clip(shape)
        .background(darkReadabilityTint)
        .background(brush = fillBrush)
        .border(width = 1.15.dp, brush = borderBrush, shape = shape)
        .let { m ->
            if (onClick != null) {
                m.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onClick
                )
            } else m
        }

    Box(modifier = baseModifier) {
        // Subtle specular reflection along the top edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(sheenBrush)
        )
        Box(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Restored original 3D Messages brand icon next to the 'Messages' title.
 */
@Composable
fun LumiBrandMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        LumiMessages3DLogo(size = size)
    }
}

/**
 * Frosted glass search field with clear button.
 */
@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    val glass = LocalLumiGlass.current
    val shape = RoundedCornerShape(24.dp)
    val searchFill = remember(glass.isDark, glass.glassFillStrong) {
        Brush.verticalGradient(
            colors = listOf(
                glass.glassFillStrong,
                glass.glassFillStrong.copy(alpha = if (glass.isDark) 0.16f else 0.58f)
            )
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .shadow(
                elevation = if (glass.isDark) 10.dp else 6.dp,
                shape = shape,
                ambientColor = if (glass.isDark) Color(0x44000000) else Color(0x1A1D4E89),
                spotColor = if (glass.isDark) Color(0x33FFFFFF) else Color(0x141D4E89)
            )
            .clip(shape)
            .background(if (glass.isDark) Color(0x400A1220) else Color.Transparent)
            .background(searchFill)
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(listOf(glass.borderTop, glass.borderBottom)),
                shape = shape
            )
            .padding(start = 16.dp, end = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = glass.mutedInk,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("${testTag}_clear")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = glass.mutedInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
    }
}

/**
 * Contact avatar displaying real photo URI via Coil or soft gradient initials circle.
 */
@Composable
fun ContactAvatar(
    displayName: String,
    photoUri: String? = null,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val initials = remember(displayName) { FormatUtils.extractInitials(displayName) }
    val tint = remember(displayName) {
        val idx = abs(displayName.hashCode()) % AvatarPalette.size
        AvatarPalette[idx]
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(tint.copy(alpha = 0.85f), tint.copy(alpha = 0.55f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

/**
 * Floating translucent Liquid Glass bottom dock with a transparent, bouncy, flexible,
 * stretchable water-droplet glass-jelly selector across the 4 tabs.
 */
@Composable
fun FloatingLiquidDock(
    selectedTab: AppTab,
    unreadInboxCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLumiGlass.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val coroutineScope = rememberCoroutineScope()

    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelectTab by rememberUpdatedState(onSelectTab)

    val shape = RoundedCornerShape(34.dp)
    val dockFillBrush = remember(glass.isDark) {
        if (glass.isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x42FFFFFF),
                    Color(0x28FFFFFF)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xBDFFFFFF),
                    Color(0x8EEDF4FF)
                )
            )
        }
    }
    // Clearly visible soft-glass border line around ALL edges of the dock in BOTH Light and Dark modes
    val dockBorderBrush = remember(glass.isDark) {
        if (glass.isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xF5FFFFFF),
                    Color(0xCC93C5FD),
                    Color(0xF5E0F2FE)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xEB5B7FA8),
                    Color(0xD9456B99),
                    Color(0xEB5B7FA8)
                )
            )
        }
    }
    val innerRimColor = if (glass.isDark) Color(0x66FFFFFF) else Color(0xD9FFFFFF)
    val dividerColor = if (glass.isDark) Color(0x4DFFFFFF) else Color(0x4D5477A1)

    // Two staggered edge springs create a genuine water-droplet stretch & bounce on tab switches
    val leadingEdge = remember { Animatable(selectedIndex.toFloat()) }
    val trailingEdge = remember { Animatable((selectedIndex + 1).toFloat()) }
    var previousIndex by remember { mutableIntStateOf(selectedIndex) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    var lastLiveTabIndex by remember { mutableIntStateOf(selectedIndex) }
    var jellyPulse by remember { mutableFloatStateOf(0f) }

    val pulseScale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = 300f
        ),
        label = "droplet_drag_scale"
    )

    LaunchedEffect(selectedIndex) {
        if (isDragging) return@LaunchedEffect
        val targetStart = selectedIndex.toFloat()
        val targetEnd = (selectedIndex + 1).toFloat()
        val movingRight = selectedIndex >= previousIndex
        previousIndex = selectedIndex

        // Fast snappy leading edge + softer bouncy trailing edge = stretchable glass-jelly droplet!
        val fastSpring = spring<Float>(dampingRatio = 0.56f, stiffness = 420f)
        val slowJellySpring = spring<Float>(dampingRatio = 0.46f, stiffness = 190f)

        launch {
            if (movingRight) {
                trailingEdge.animateTo(targetEnd, fastSpring)
            } else {
                leadingEdge.animateTo(targetStart, fastSpring)
            }
        }
        launch {
            if (movingRight) {
                leadingEdge.animateTo(targetStart, slowJellySpring)
            } else {
                trailingEdge.animateTo(targetEnd, slowJellySpring)
            }
        }
        jellyPulse = 1f
        kotlinx.coroutines.delay(90L)
        jellyPulse = 0f
    }

    val pulseBounce by animateFloatAsState(
        targetValue = jellyPulse,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 360f),
        label = "jelly_pulse_bounce"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .height(76.dp)
                .shadow(
                    elevation = if (glass.isDark) 20.dp else 14.dp,
                    shape = shape,
                    ambientColor = if (glass.isDark) Color(0xAA000000) else Color(0x2A1D6CE5),
                    spotColor = if (glass.isDark) Color(0x9938BDF8) else Color(0x2E38BDF8)
                )
                .clip(shape)
                .background(if (glass.isDark) Color(0x610A1220) else Color(0x28FFFFFF))
                .background(dockFillBrush)
                .border(
                    width = 1.8.dp,
                    brush = dockBorderBrush,
                    shape = shape
                )
                .padding(2.dp)
                .border(
                    width = 0.9.dp,
                    color = innerRimColor,
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(tabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                val tabW = size.width.toFloat() / tabs.size
                                val raw = (offset.x / tabW - 0.5f)
                                val clamped = raw.coerceIn(-0.18f, (tabs.size - 1) + 0.18f)
                                dragFraction = clamped
                                val startTarget = clamped.roundToInt().coerceIn(0, tabs.lastIndex)
                                lastLiveTabIndex = startTarget
                                coroutineScope.launch {
                                    leadingEdge.snapTo(dragFraction)
                                    trailingEdge.snapTo(dragFraction + 1f)
                                }
                                if (startTarget != currentSelectedIndex) {
                                    currentOnSelectTab(tabs[startTarget])
                                }
                            },
                            onDragEnd = {
                                val target = dragFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                                isDragging = false
                                previousIndex = target
                                lastLiveTabIndex = target
                                val tStart = target.toFloat()
                                val tEnd = (target + 1).toFloat()
                                coroutineScope.launch {
                                    launch {
                                        leadingEdge.animateTo(
                                            tStart,
                                            spring(dampingRatio = 0.44f, stiffness = 240f)
                                        )
                                    }
                                    launch {
                                        trailingEdge.animateTo(
                                            tEnd,
                                            spring(dampingRatio = 0.44f, stiffness = 240f)
                                        )
                                    }
                                }
                                if (target != currentSelectedIndex) {
                                    currentOnSelectTab(tabs[target])
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                                val tStart = currentSelectedIndex.toFloat()
                                val tEnd = (currentSelectedIndex + 1).toFloat()
                                lastLiveTabIndex = currentSelectedIndex
                                coroutineScope.launch {
                                    launch { leadingEdge.animateTo(tStart, spring(dampingRatio = 0.48f, stiffness = 280f)) }
                                    launch { trailingEdge.animateTo(tEnd, spring(dampingRatio = 0.48f, stiffness = 280f)) }
                                }
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val tabW = size.width.toFloat() / tabs.size
                                val raw = (change.position.x / tabW - 0.5f)
                                // Elastic rubber-band stretch at edges
                                val clamped = when {
                                    raw < 0f -> raw * 0.28f
                                    raw > tabs.lastIndex -> tabs.lastIndex + (raw - tabs.lastIndex) * 0.28f
                                    else -> raw
                                }
                                dragFraction = clamped
                                val hovered = clamped.roundToInt().coerceIn(0, tabs.lastIndex)
                                if (hovered != lastLiveTabIndex) {
                                    lastLiveTabIndex = hovered
                                    previousIndex = hovered
                                    currentOnSelectTab(tabs[hovered])
                                }
                                val velStretch = (abs(clamped - leadingEdge.value) * 0.35f).coerceIn(0f, 0.28f)
                                coroutineScope.launch {
                                    leadingEdge.snapTo(clamped - velStretch * 0.45f)
                                    trailingEdge.snapTo(clamped + 1f + velStretch * 0.55f)
                                }
                            }
                        )
                    }
            ) {
                // Transparent Water-Droplet Glass-Jelly Pill & subtle slot dividers rendered behind icons
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val slotW = size.width / tabs.size

                    // Clearly visible hairline border dividers between all 4 dock areas
                    val dividerInsetY = with(density) { 14.dp.toPx() }
                    val dividerStroke = with(density) { 1.dp.toPx() }
                    for (i in 1 until tabs.size) {
                        val x = slotW * i
                        drawLine(
                            color = dividerColor,
                            start = Offset(x, dividerInsetY),
                            end = Offset(x, size.height - dividerInsetY),
                            strokeWidth = dividerStroke
                        )
                    }
                    val rawLeft = min(leadingEdge.value, trailingEdge.value)
                    val rawRight = max(leadingEdge.value, trailingEdge.value)
                    val widthUnits = (rawRight - rawLeft).coerceAtLeast(0.75f)
                    val stretchAmount = (widthUnits - 1f).coerceAtLeast(0f)

                    // Volume-preserving squash & stretch
                    val padH = with(density) { 2.dp.toPx() }
                    val dropletLeft = (rawLeft * slotW + padH).coerceAtLeast(0f)
                    val dropletRight = (rawRight * slotW - padH).coerceAtMost(size.width)
                    val dropletWidth = (dropletRight - dropletLeft).coerceAtLeast(slotW * 0.55f)

                    val baseHeight = size.height - with(density) { 2.dp.toPx() }
                    val squashFactor = (1f - stretchAmount * 0.16f + pulseBounce * 0.05f) * pulseScale
                    val dropletHeight = (baseHeight * squashFactor).coerceIn(baseHeight * 0.72f, size.height)
                    val dropletTop = (size.height - dropletHeight) / 2f
                    val corner = CornerRadius(dropletHeight / 2f, dropletHeight / 2f)

                    // Subtle aqua-glass ambient aura underneath the droplet
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = if (glass.isDark) 0.34f else 0.22f),
                                LumiCyanHighlight.copy(alpha = if (glass.isDark) 0.16f else 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(dropletLeft + dropletWidth / 2f, dropletTop + dropletHeight * 0.65f),
                            radius = max(dropletWidth, dropletHeight) * 0.9f
                        ),
                        topLeft = Offset(dropletLeft - 6f, dropletTop - 2f),
                        size = Size(dropletWidth + 12f, dropletHeight + 6f),
                        cornerRadius = corner
                    )

                    // Translucent water-jelly droplet body
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (glass.isDark) {
                                listOf(
                                    Color(0x52FFFFFF),
                                    primaryColor.copy(alpha = 0.28f),
                                    Color(0x2856CCF2)
                                )
                            } else {
                                listOf(
                                    Color(0xD8FFFFFF),
                                    primaryColor.copy(alpha = 0.16f),
                                    LumiCyanHighlight.copy(alpha = 0.22f)
                                )
                            },
                            startY = dropletTop,
                            endY = dropletTop + dropletHeight
                        ),
                        topLeft = Offset(dropletLeft, dropletTop),
                        size = Size(dropletWidth, dropletHeight),
                        cornerRadius = corner
                    )

                    // Crisp refracted inner specular highlight crescent near top edge
                    val sheenInset = dropletWidth * 0.16f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (glass.isDark) 0.42f else 0.85f),
                                Color.Transparent
                            ),
                            startY = dropletTop + 2f,
                            endY = dropletTop + dropletHeight * 0.46f
                        ),
                        topLeft = Offset(dropletLeft + sheenInset, dropletTop + with(density) { 2.5.dp.toPx() }),
                        size = Size((dropletWidth - sheenInset * 2f).coerceAtLeast(12f), dropletHeight * 0.34f),
                        cornerRadius = CornerRadius(dropletHeight * 0.2f, dropletHeight * 0.2f)
                    )

                    // Clearly visible flexible glass rim outline around the water droplet
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = if (glass.isDark) {
                                listOf(
                                    Color(0xF5FFFFFF),
                                    Color(0xCC7CB8FF),
                                    Color(0xF5A5F3FC)
                                )
                            } else {
                                listOf(
                                    Color(0xD91D6CE5),
                                    Color(0xB30EA5E9),
                                    Color(0xD91D6CE5)
                                )
                            },
                            start = Offset(dropletLeft, dropletTop),
                            end = Offset(dropletRight, dropletTop + dropletHeight)
                        ),
                        topLeft = Offset(dropletLeft, dropletTop),
                        size = Size(dropletWidth, dropletHeight),
                        cornerRadius = corner,
                        style = Stroke(width = with(density) { 1.6.dp.toPx() })
                    )
                }

                // Foreground 4 interactive tab columns with restored original 3D dock icons
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == selectedTab
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                if (glass.isDark) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.primary
                            } else {
                                glass.mutedInk
                            },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dock_content"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(28.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onSelectTab(tab) }
                                )
                                .testTag("tab_${tab.route}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box {
                                    when (tab) {
                                        AppTab.INBOX -> DockIcon3DInbox(selected = isSelected, size = 28.dp)
                                        AppTab.CHATS -> DockIcon3DChats(selected = isSelected, size = 28.dp)
                                        AppTab.CONTACTS -> DockIcon3DContacts(selected = isSelected, size = 28.dp)
                                        AppTab.SETTINGS -> DockIcon3DSettings(selected = isSelected, size = 28.dp)
                                    }
                                    if (tab == AppTab.INBOX && unreadInboxCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFF3B30))
                                                .border(1.2.dp, Color.White, CircleShape)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = contentColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Soft banner shown whenever LUMI is not currently set as Android's default SMS app.
 */
@Composable
fun DefaultSmsBanner(
    onSetDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLumiGlass.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(glass.warning.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = glass.warning,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.default_sms_limited_banner),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            TextButton(
                onClick = onSetDefault,
                modifier = Modifier.testTag("banner_set_default_button")
            ) {
                Text(
                    text = "Set",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * Pre-role disclosure dialog matching exact requested Hindi & English copy.
 */
@Composable
fun DefaultSmsPromptDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            strong = true,
            shape = RoundedCornerShape(28.dp),
            padding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LumiBrandMark(size = 56.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.default_sms_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.default_sms_desc),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LocalLumiGlass.current.mutedInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("default_sms_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.default_sms_primary),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("default_sms_dismiss_button")
                ) {
                    Text(
                        text = stringResource(R.string.default_sms_secondary),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalLumiGlass.current.mutedInk
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateGlass(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        padding = PaddingValues(28.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalLumiGlass.current.mutedInk,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("empty_state_action_button")
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}
