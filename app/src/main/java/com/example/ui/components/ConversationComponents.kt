package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.core.PhoneOriginLookup
import com.example.data.model.Conversation
import com.example.ui.theme.LocalLumiGlass

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationRowCard(
    conversation: Conversation,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier,
    showSpamIndicator: Boolean = true,
    showOutgoingPrefix: Boolean = false,
    showOriginTag: Boolean = false,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onLongPress: (() -> Unit)? = null,
    onAvatarClick: (() -> Unit)? = null
) {
    val glass = LocalLumiGlass.current
    val shape = RoundedCornerShape(22.dp)
    val isUnknown = conversation.displayName == conversation.address
    val originInfo = remember(conversation.address, isUnknown, showOriginTag) {
        if (showOriginTag && isUnknown) PhoneOriginLookup.lookup(conversation.address, isSavedContact = false)
        else null
    }
    val cardFill = if (isSelected) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.16f),
                MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.14f else 0.08f)
            )
        )
    } else {
        val fill = glass.glassFill
        val endAlpha = when {
            glass.isHighDark -> fill.alpha
            glass.isDark -> (fill.alpha - 0.06f).coerceAtLeast(0.45f)
            else -> (fill.alpha - 0.12f).coerceAtLeast(0.50f)
        }
        Brush.verticalGradient(listOf(fill, fill.copy(alpha = endAlpha)))
    }
    val cardBorder = if (isSelected) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            )
        )
    } else {
        Brush.linearGradient(
            when {
                glass.isHighDark -> listOf(glass.borderTop, Color(0xFF1A1A20), glass.borderBottom)
                glass.isDark -> listOf(glass.borderTop, Color(0xFF232836), glass.borderBottom)
                else -> listOf(glass.borderTop, Color(0xCCFFFFFF), glass.borderBottom)
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardFill)
            .border(width = if (isSelected) 1.4.dp else 1.05.dp, brush = cardBorder, shape = shape)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onOpen,
                onLongClick = onLongPress
            )
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("conversation_row_${conversation.threadKey}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                        .border(
                            width = 1.6.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else glass.mutedInk,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = if (glass.isDark) Color(0xFF0A0D12) else Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            if (onAvatarClick != null && !isSelectionMode) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = onAvatarClick
                        )
                        .semantics { contentDescription = "Open profile for ${conversation.displayName}" }
                        .testTag("conversation_avatar_${conversation.threadKey}"),
                    contentAlignment = Alignment.Center
                ) {
                    ContactAvatar(
                        displayName = conversation.displayName,
                        photoUri = conversation.photoUri,
                        size = 50.dp
                    )
                }
            } else {
                ContactAvatar(
                    displayName = conversation.displayName,
                    photoUri = conversation.photoUri,
                    size = 50.dp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = conversation.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (conversation.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (conversation.isPinned) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val timeLabel = remember(conversation.lastTimestamp) {
                        FormatUtils.formatConversationTime(conversation.lastTimestamp)
                    }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (conversation.unreadCount > 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            glass.mutedInk
                        }
                    )
                }

                if (!isUnknown) {
                    Text(
                        text = conversation.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = originInfo?.summaryLine ?: "Unknown number",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (conversation.isMmsLast) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = "MMS attachment",
                            tint = glass.mutedInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    val previewText = if (showOutgoingPrefix && conversation.isLastOutgoing) {
                        "You: ${conversation.lastMessagePreview}"
                    } else {
                        conversation.lastMessagePreview
                    }
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (conversation.unreadCount > 0) FontWeight.Medium else FontWeight.Normal
                        ),
                        color = if (conversation.unreadCount > 0) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            glass.mutedInk
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (showSpamIndicator && conversation.isSpam) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(glass.danger.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Spam indicator",
                                tint = glass.danger,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "Spam",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.danger
                            )
                        }
                    }
                    if (conversation.unreadCount > 0 && !isSelectionMode) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (conversation.unreadCount > 99) "99+" else "${conversation.unreadCount}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (glass.isDark) Color(0xFF0A0D12) else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
            if (!isSelectionMode) {
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("pin_button_${conversation.threadKey}")
                ) {
                    Icon(
                        imageVector = if (conversation.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (conversation.isPinned) "Unpin conversation" else "Pin conversation",
                        tint = if (conversation.isPinned) MaterialTheme.colorScheme.primary else glass.mutedInk.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}
