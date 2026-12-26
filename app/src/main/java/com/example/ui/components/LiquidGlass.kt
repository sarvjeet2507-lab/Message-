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
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.Telephony
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.core.net.toUri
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
    // Hold State<Float> without delegation so orb drift updates only GPU graphicsLayer (zero recompositions)
    val driftOneState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift_one"
    )
    val driftTwoState = infiniteTransition.animateFloat(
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
                listOf(Color(0x52FFFFFF), Color(0x30ECF5FF), Color(0x5CF6FAFF))
            }
        )
    }

    val blurModifier = remember(glass.isDark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(
                radius = if (glass.isDark) 20.dp else 28.dp,
                edgeTreatment = BlurredEdgeTreatment.Rectangle
            )
        } else {
            Modifier
        }
    }

    val orb1Color = if (glass.isDark) Color(0x3D60A5FA) else Color(0x78FFFFFF)
    val orb2Color = if (glass.isDark) Color(0x3338BDF8) else Color(0x57BAE6FD)
    val orb3Color = if (glass.isDark) Color(0x29C084FC) else Color(0x4CDBCAFE)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Static GPU-cached blurred background image: zero per-frame blur cost while scrolling at 1–185 Hz
        AsyncImage(
            model = bgRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = if (glass.isDark) 0.88f else 0.84f,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer()
                .then(blurModifier)
        )
        // Cached pearlescent orbs translated purely on GPU RenderNodes (zero per-frame gradient allocations)
        DriftingGlowOrb(
            color = orb1Color,
            radiusFactor = 0.72f,
            baseX = 0.18f,
            baseY = 0.16f,
            translationProvider = { w, h ->
                Offset(
                    x = w * (0.14f * driftOneState.value),
                    y = h * (0.08f * driftTwoState.value)
                )
            }
        )
        DriftingGlowOrb(
            color = orb2Color,
            radiusFactor = 0.68f,
            baseX = 0.85f,
            baseY = 0.44f,
            translationProvider = { w, h ->
                Offset(
                    x = w * (-0.16f * driftTwoState.value),
                    y = h * (0.10f * driftOneState.value)
                )
            }
        )
        DriftingGlowOrb(
            color = orb3Color,
            radiusFactor = 0.75f,
            baseX = 0.35f,
            baseY = 0.82f,
            translationProvider = { w, h ->
                Offset(
                    x = w * (0.22f * driftOneState.value),
                    y = h * (-0.12f * driftTwoState.value)
                )
            }
        )
        // Soft white translucent veil cached once per theme for airy frosted depth & crisp readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(veilBrush)
        )
        content()
    }
}

@Composable
private fun DriftingGlowOrb(
    color: Color,
    radiusFactor: Float,
    baseX: Float,
    baseY: Float,
    translationProvider: (width: Float, height: Float) -> Offset
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val shift = translationProvider(size.width, size.height)
                translationX = shift.x
                translationY = shift.y
            }
            .drawWithCache {
                val radius = size.width * radiusFactor
                val center = Offset(size.width * baseX, size.height * baseY)
                val brush = Brush.radialGradient(
                    colors = listOf(color, Color.Transparent),
                    center = center,
                    radius = radius.coerceAtLeast(1f)
                )
                onDrawBehind {
                    drawCircle(brush = brush, radius = radius, center = center)
                }
            }
    )
}

/**
 * Signature soft white transparent dynamic glass card with specular rim highlight
 * and delicate top reflection, optimized for zero-lag 1–185 Hz scrolling.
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
                listOf(glass.borderTop, Color(0xCCFFFFFF), glass.borderBottom)
            }
        )
    }
    val outerHairlineColor = remember(glass.isDark) {
        if (glass.isDark) Color(0x22000000) else Color(0x161D4E89)
    }
    val fillBrush = remember(fill, glass.isDark) {
        val endAlpha = if (glass.isDark) {
            (fill.alpha - 0.09f).coerceAtLeast(0.11f)
        } else {
            (fill.alpha - 0.12f).coerceAtLeast(0.50f)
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
        .clip(shape)
        .border(width = 0.6.dp, color = outerHairlineColor, shape = shape)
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
 * Resolves the phone's default messaging app icon (without altering its original shape)
 * so the in-app header icon supports acting as a replacement for the phone's default SMS icon.
 * Returns null if unavailable or if no separate system messaging app icon is exposed.
 */
fun loadDefaultPhoneSmsIcon(context: Context): Drawable? {
    val pm = context.packageManager
    return runCatching {
        val defaultPkg = Telephony.Sms.getDefaultSmsPackage(context)
        if (!defaultPkg.isNullOrBlank() && defaultPkg != context.packageName) {
            return@runCatching pm.getApplicationIcon(defaultPkg)
        }
        val smsIntent = Intent(Intent.ACTION_SENDTO, "smsto:".toUri())
        val candidates = pm.queryIntentActivities(smsIntent, 0)
        val otherHandler = candidates.firstOrNull {
            it.activityInfo?.packageName != null && it.activityInfo.packageName != context.packageName
        }
        otherHandler?.loadIcon(pm)
    }.getOrNull()
}

/**
 * Brand icon shown next to the 'Messages' title.
 * Defaults to the original Messages icon (matching the app launcher icon), and supports
 * showing the phone's built-in default messaging app icon unmodified when enabled.
 */
@Composable
fun LumiBrandMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    usePhoneDefaultIcon: Boolean = false
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val phoneDefaultIcon = remember(usePhoneDefaultIcon, context, isPreview) {
        if (usePhoneDefaultIcon && !isPreview) loadDefaultPhoneSmsIcon(context) else null
    }
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (phoneDefaultIcon != null) {
            AsyncImage(
                model = phoneDefaultIcon,
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size)
            )
        } else {
            LumiMessages3DLogo(size = size)
        }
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
                glass.glassFillStrong.copy(alpha = if (glass.isDark) 0.16f else 0.64f)
            )
        )
    }
    val searchBorderBrush = remember(glass.borderTop, glass.borderBottom) {
        Brush.linearGradient(listOf(glass.borderTop, glass.borderBottom))
    }
    val searchOuterTint = remember(glass.isDark) {
        if (glass.isDark) Color(0x22000000) else Color(0x141D4E89)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .border(width = 0.6.dp, color = searchOuterTint, shape = shape)
            .background(if (glass.isDark) Color(0x400A1220) else Color.Transparent)
            .background(searchFill)
            .border(
                width = 1.15.dp,
                brush = searchBorderBrush,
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
    // Soft white transparent blurred-glass surface in BOTH Light and Dark modes
    val dockFillBrush = remember(glass.isDark) {
        if (glass.isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x47FFFFFF),
                    Color(0x2BFFFFFF)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xC8FFFFFF),
                    Color(0x96F2F7FF)
                )
            )
        }
    }
    // Single crisp outer glass border (no internal divider lines or extra inner contour rim)
    val dockBorderBrush = remember(glass.isDark) {
        if (glass.isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xE6FFFFFF),
                    Color(0xB393C5FD),
                    Color(0xE6E0F2FE)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xF5FFFFFF),
                    Color(0xCC6D90BA),
                    Color(0xE6FFFFFF)
                )
            )
        }
    }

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
    val padHPx = remember(density) { with(density) { 2.dp.toPx() } }
    val baseHeightTrimPx = remember(density) { with(density) { 2.dp.toPx() } }
    val sheenOffsetYPx = remember(density) { with(density) { 2.5.dp.toPx() } }
    val dropletStrokePx = remember(density) { with(density) { 1.6.dp.toPx() } }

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
                    elevation = if (glass.isDark) 16.dp else 10.dp,
                    shape = shape,
                    ambientColor = if (glass.isDark) Color(0x88000000) else Color(0x221D6CE5),
                    spotColor = if (glass.isDark) Color(0x6638BDF8) else Color(0x2438BDF8)
                )
                .clip(shape)
                .background(if (glass.isDark) Color(0x3D0A1220) else Color(0x2EFFFFFF))
                .background(dockFillBrush)
                .border(
                    width = 1.5.dp,
                    brush = dockBorderBrush,
                    shape = shape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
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
                // Transparent Water-Droplet Glass-Jelly Pill rendered behind icons (internal lines hidden)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val slotW = size.width / tabs.size
                    val rawLeft = min(leadingEdge.value, trailingEdge.value)
                    val rawRight = max(leadingEdge.value, trailingEdge.value)
                    val widthUnits = (rawRight - rawLeft).coerceAtLeast(0.75f)
                    val stretchAmount = (widthUnits - 1f).coerceAtLeast(0f)

                    // Volume-preserving squash & stretch
                    val dropletLeft = (rawLeft * slotW + padHPx).coerceAtLeast(0f)
                    val dropletRight = (rawRight * slotW - padHPx).coerceAtMost(size.width)
                    val dropletWidth = (dropletRight - dropletLeft).coerceAtLeast(slotW * 0.55f)

                    val baseHeight = size.height - baseHeightTrimPx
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
                        topLeft = Offset(dropletLeft + sheenInset, dropletTop + sheenOffsetYPx),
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
                        style = Stroke(width = dropletStrokePx)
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
