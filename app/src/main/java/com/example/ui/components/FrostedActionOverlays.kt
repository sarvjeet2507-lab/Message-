package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DarkModeLevel
import com.example.ui.theme.LocalLumiGlass

/**
 * Shared frosted glass palette helpers guaranteeing ZERO pure-white UI dots or borders
 * in Dark Mode (all 3 levels) while preserving soft pearlescent white glass in Light Mode.
 */
data class FrostedActionItem(
    val id: String,
    val label: String,
    val subtitle: String? = null,
    val icon: ImageVector,
    val tint: Color,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun frostedPanelFillBrush(): Brush {
    val glass = LocalLumiGlass.current
    return remember(glass.isDark, glass.darkLevel) {
        when {
            glass.isDark && glass.darkLevel == DarkModeLevel.HIGH -> Brush.verticalGradient(
                listOf(Color(0xF50A0C10), Color(0xFA040507))
            )
            glass.isDark && glass.darkLevel == DarkModeLevel.MEDIUM -> Brush.verticalGradient(
                listOf(Color(0xEE141820), Color(0xF20D1016))
            )
            glass.isDark -> Brush.verticalGradient(
                listOf(Color(0xE81C222E), Color(0xEE141822))
            )
            else -> Brush.verticalGradient(
                listOf(Color(0xECFFFFFF), Color(0xD4EFF5FF))
            )
        }
    }
}

@Composable
fun frostedPanelBorderBrush(): Brush {
    val glass = LocalLumiGlass.current
    return remember(glass.isDark, glass.darkLevel) {
        when {
            glass.isDark && glass.darkLevel == DarkModeLevel.HIGH -> Brush.linearGradient(
                listOf(Color(0xFF202530), Color(0xFF14171F), Color(0xFF202530))
            )
            glass.isDark && glass.darkLevel == DarkModeLevel.MEDIUM -> Brush.linearGradient(
                listOf(Color(0xFF2E3545), Color(0xFF1E232E), Color(0xFF2E3545))
            )
            glass.isDark -> Brush.linearGradient(
                listOf(Color(0xFF3E485E), Color(0xFF282F3E), Color(0xFF3E485E))
            )
            else -> Brush.linearGradient(
                listOf(Color(0xFFFFFFFF), Color(0x9994B4D8), Color(0xFFFFFFFF))
            )
        }
    }
}

@Composable
fun frostedScrimColor(): Color {
    val glass = LocalLumiGlass.current
    return remember(glass.isDark, glass.darkLevel) {
        when {
            glass.isDark && glass.darkLevel == DarkModeLevel.HIGH -> Color(0xD9010203)
            glass.isDark && glass.darkLevel == DarkModeLevel.MEDIUM -> Color(0xC205070B)
            glass.isDark -> Color(0xAD0A0E16)
            else -> Color(0x70DCE8F7)
        }
    }
}

/**
 * Full-screen blurred frosted glass dialog container with smooth scrim dismissal.
 */
@Composable
fun FrostedGlassActionMenuDialog(
    title: String,
    subtitle: String? = null,
    headerLeading: (@Composable () -> Unit)? = null,
    items: List<FrostedActionItem>,
    onDismiss: () -> Unit,
    testTag: String = "frosted_action_menu"
) {
    val glass = LocalLumiGlass.current
    val fillBrush = frostedPanelFillBrush()
    val borderBrush = frostedPanelBorderBrush()
    val scrim = frostedScrimColor()
    val cardShape = RoundedCornerShape(28.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            // Soft blurred ambient sheen layer behind the glass card (zero blur on text/icons)
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (glass.isDark) 24.dp else 16.dp,
                        shape = cardShape,
                        ambientColor = if (glass.isDark) Color(0xAA000000) else Color(0x281D4E89),
                        spotColor = if (glass.isDark) Color(0x66000000) else Color(0x241D4E89)
                    )
                    .clip(cardShape)
                    .background(fillBrush)
                    .border(1.1.dp, borderBrush, cardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag(testTag)
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                if (glass.isDark) Color(0x181E293B) else Color(0x22E0EEFF)
                            )
                            .blur(radius = 22.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 8.dp, top = 2.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (headerLeading != null) {
                            headerLeading()
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.mutedInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("${testTag}_close")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close menu",
                                tint = glass.mutedInk
                            )
                        }
                    }

                    HorizontalDivider(
                        color = if (glass.isDark) Color(0xFF1F2430) else glass.borderBottom.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    items.forEachIndexed { idx, action ->
                        val rowTint = if (action.isDestructive) glass.danger else action.tint
                        val labelColor = if (action.isDestructive) glass.danger else MaterialTheme.colorScheme.onSurface
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable {
                                    onDismiss()
                                    action.onClick()
                                }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                                .testTag("${testTag}_item_${action.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(rowTint.copy(alpha = if (glass.isDark) 0.18f else 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = action.label,
                                    tint = rowTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = action.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = labelColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!action.subtitle.isNullOrBlank()) {
                                    Text(
                                        text = action.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.mutedInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (idx < items.lastIndex && action.isDestructive != items[idx + 1].isDestructive) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                                color = if (glass.isDark) Color(0xFF1F2430) else glass.borderBottom.copy(alpha = 0.45f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable frosted glass confirmation dialog (e.g. single or bulk Delete)
 * strictly adhering to dark-mode rules (zero pure-white dots or borders).
 */
@Composable
fun FrostedConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    testTag: String = "frosted_confirm_dialog"
) {
    val glass = LocalLumiGlass.current
    val fillBrush = frostedPanelFillBrush()
    val borderBrush = frostedPanelBorderBrush()
    val scrim = frostedScrimColor()
    val shape = RoundedCornerShape(26.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(fillBrush)
                    .border(1.1.dp, borderBrush, shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(20.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.mutedInk
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("${testTag}_cancel")
                    ) {
                        Text("Cancel", color = glass.mutedInk)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    TextButton(
                        onClick = onConfirm,
                        modifier = Modifier.testTag("${testTag}_confirm")
                    ) {
                        Text(
                            text = confirmLabel,
                            color = if (isDestructive) glass.danger else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable frosted glass multi-select action bar for Inbox, Chats, and Conversation screens.
 */
@Composable
fun FrostedMultiSelectBar(
    selectedCount: Int,
    totalCount: Int,
    onSelectAllToggle: () -> Unit,
    onDeleteSelected: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    testTag: String = "multi_select_bar"
) {
    val glass = LocalLumiGlass.current
    val fillBrush = frostedPanelFillBrush()
    val borderBrush = frostedPanelBorderBrush()
    val allSelected = totalCount > 0 && selectedCount >= totalCount

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (glass.isDark) 14.dp else 10.dp,
                shape = shape,
                ambientColor = if (glass.isDark) Color(0x88000000) else Color(0x221D4E89)
            )
            .clip(shape)
            .background(fillBrush)
            .border(1.1.dp, borderBrush, shape)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onCancel,
            modifier = Modifier.testTag("${testTag}_cancel")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Exit selection",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = "$selectedCount selected",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        // Separate frosted glass Select All pill button
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (allSelected) MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.28f else 0.16f)
                    else glass.glassFillSubtle
                )
                .border(
                    1.dp,
                    if (allSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                    else glass.borderTop.copy(alpha = 0.72f),
                    RoundedCornerShape(16.dp)
                )
                .clickable(onClick = onSelectAllToggle)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("${testTag}_select_all"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SelectAll,
                contentDescription = if (allSelected) "Deselect all" else "Select all",
                tint = if (allSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (allSelected) "Clear" else "Select All",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (allSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        // Separate frosted glass Delete pill button
        val deleteEnabled = selectedCount > 0
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (deleteEnabled) glass.danger.copy(alpha = if (glass.isDark) 0.24f else 0.14f)
                    else glass.glassFillSubtle.copy(alpha = 0.55f)
                )
                .border(
                    1.dp,
                    if (deleteEnabled) glass.danger.copy(alpha = 0.58f)
                    else glass.borderBottom.copy(alpha = 0.4f),
                    RoundedCornerShape(16.dp)
                )
                .clickable(enabled = deleteEnabled, onClick = onDeleteSelected)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("${testTag}_delete"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete selected",
                tint = if (deleteEnabled) glass.danger else glass.mutedInk.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Delete",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (deleteEnabled) glass.danger else glass.mutedInk.copy(alpha = 0.45f)
            )
        }
    }
}

/**
 * Reusable subtle frosted glass container card for nested modals/sheets.
 */
@Composable
fun FrostedModalCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(18.dp),
    shape: Shape = RoundedCornerShape(28.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val fillBrush = frostedPanelFillBrush()
    val borderBrush = frostedPanelBorderBrush()
    Column(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(1.1.dp, borderBrush, shape)
            .padding(padding),
        content = content
    )
}
