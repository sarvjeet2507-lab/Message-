package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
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
import kotlin.math.abs

/**
 * Full-bleed luminous optical backdrop behind all Liquid Glass surfaces.
 */
@Composable
fun LiquidBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLumiGlass.current
    val bgRes = if (glass.isDark) R.drawable.img_glass_bg_dark else R.drawable.img_glass_bg_light
    val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

    val veilBrush = remember(glass.isDark) {
        Brush.verticalGradient(
            colors = if (glass.isDark) {
                listOf(Color(0x280A0F1A), Color(0x360E1729), Color(0x52090D16))
            } else {
                listOf(Color(0x26FFFFFF), Color(0x1EEAF4FF), Color(0x40F4F8FD))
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
            alpha = if (glass.isDark) 0.92f else 0.95f,
            modifier = Modifier.fillMaxSize()
        )
        // Soft water-like veil cached once per theme for minimal GPU overdraw
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(veilBrush)
        )
        content()
    }
}

/**
 * Signature translucent Liquid Glass card with specular rim highlight and subtle top reflection.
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
    val borderBrush = remember(glass.borderTop, glass.borderBottom) {
        Brush.linearGradient(colors = listOf(glass.borderTop, glass.borderBottom))
    }
    val fillBrush = remember(fill) {
        Brush.verticalGradient(
            colors = listOf(fill, fill.copy(alpha = (fill.alpha - 0.08f).coerceAtLeast(0.45f)))
        )
    }
    val sheenBrush = remember(glass.specularSheen) {
        Brush.verticalGradient(colors = listOf(glass.specularSheen, Color.Transparent))
    }
    val baseModifier = modifier
        .shadow(
            elevation = if (glass.isDark) 10.dp else 6.dp,
            shape = shape,
            ambientColor = if (glass.isDark) Color(0x44000000) else Color(0x1A1D4E89),
            spotColor = if (glass.isDark) Color(0x44000000) else Color(0x141D4E89)
        )
        .clip(shape)
        .background(brush = fillBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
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
                .height(26.dp)
                .background(sheenBrush)
        )
        Box(modifier = Modifier.padding(padding), content = content)
    }
}

/**
 * Compact LUMI Messages 3D emerald-green speech-bubble brand mark resembling classic SMS icons.
 */
@Composable
fun LumiBrandMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    LumiMessages3DLogo(size = size, modifier = modifier)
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
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(glass.glassFillStrong)
            .border(
                width = 1.dp,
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
 * Floating translucent Liquid Glass bottom dock with exactly 4 tabs:
 * Inbox, Chats, Contacts, Settings.
 */
@Composable
fun FloatingLiquidDock(
    selectedTab: AppTab,
    unreadInboxCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLumiGlass.current
    val shape = RoundedCornerShape(32.dp)
    val dockFillBrush = remember(glass.glassFillStrong) {
        Brush.verticalGradient(
            colors = listOf(
                glass.glassFillStrong,
                glass.glassFillStrong.copy(alpha = (glass.glassFillStrong.alpha - 0.08f).coerceAtLeast(0.62f))
            )
        )
    }
    val dockBorderBrush = remember(glass.borderTop, glass.borderBottom) {
        Brush.linearGradient(listOf(glass.borderTop, glass.borderBottom))
    }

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
                .height(74.dp)
                .shadow(
                    elevation = if (glass.isDark) 18.dp else 14.dp,
                    shape = shape,
                    ambientColor = if (glass.isDark) Color(0x88000000) else Color(0x281D4E89),
                    spotColor = if (glass.isDark) Color(0x88000000) else Color(0x201D4E89)
                )
                .clip(shape)
                .background(dockFillBrush)
                .border(
                    width = 1.1.dp,
                    brush = dockBorderBrush,
                    shape = shape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) glass.dockActivePill else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dock_pill"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            glass.mutedInk
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dock_content"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dock_3d_scale"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag("tab_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(modifier = Modifier.scale(iconScale)) {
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
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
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
                        containerColor = MaterialTheme.colorScheme.primary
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
