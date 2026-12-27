package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.data.model.Conversation
import com.example.ui.theme.LocalLumiGlass

@Composable
fun ConversationRowCard(
    conversation: Conversation,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier,
    showSpamIndicator: Boolean = true,
    showOutgoingPrefix: Boolean = false,
    onAvatarClick: (() -> Unit)? = null
) {
    val glass = LocalLumiGlass.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("conversation_row_${conversation.threadKey}"),
        shape = RoundedCornerShape(22.dp),
        padding = PaddingValues(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onAvatarClick != null) {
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

                if (conversation.displayName != conversation.address) {
                    Text(
                        text = conversation.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Unknown number",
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
                    if (conversation.unreadCount > 0) {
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
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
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
        }
    }
}
