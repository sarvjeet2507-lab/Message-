package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.os.Build
import androidx.compose.material.icons.rounded.Public
import androidx.compose.ui.draw.blur
import com.example.core.PhoneOriginLookup
import com.example.data.model.ContactProfile
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.theme.LumiCyanHighlight

/**
 * Full-screen soft, transparent, glass-like contact/sender profile modal triggered
 * by tapping the avatar, name, or phone number in the chat top bar.
 */
@Composable
fun ContactProfileGlassDialog(
    profile: ContactProfile,
    isLoading: Boolean,
    isPinned: Boolean,
    isSpam: Boolean,
    isBlocked: Boolean,
    onDismiss: () -> Unit,
    onCall: (String) -> Unit,
    onCopyNumber: (String) -> Unit,
    onTogglePin: () -> Unit,
    onToggleSpam: () -> Unit,
    onToggleBlock: () -> Unit,
    onDeleteConversation: () -> Unit,
    onEditContact: (() -> Unit)? = null,
    onMessage: (() -> Unit)? = null,
    onShareContact: (() -> Unit)? = null,
    chatWallpaperLabel: String? = null,
    onPickChatWallpaper: (() -> Unit)? = null
) {
    val glass = LocalLumiGlass.current
    val scrollState = rememberScrollState()

    val outerScrim = frostedScrimColor()
    val heroCardBrush = frostedPanelFillBrush()
    val glassBorderBrush = frostedPanelBorderBrush()
    val originInfo = remember(profile.primaryPhone, profile.isSavedContact) {
        PhoneOriginLookup.lookup(profile.primaryPhone, profile.isSavedContact)
    }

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
                .background(outerScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
                    .verticalScroll(scrollState)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("contact_profile_glass_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Glass Card: Profile Picture, Name, Badge, Primary Number, Quick Actions
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (glass.isDark) 22.dp else 14.dp,
                            shape = RoundedCornerShape(32.dp),
                            ambientColor = if (glass.isDark) Color(0x88000000) else Color(0x281D6CE5),
                            spotColor = LumiCyanHighlight.copy(alpha = 0.25f)
                        )
                        .clip(RoundedCornerShape(32.dp))
                        .background(heroCardBrush)
                        .border(1.2.dp, glassBorderBrush, RoundedCornerShape(32.dp))
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(if (glass.isDark) Color(0x141E293B) else Color(0x1CE0EEFF))
                                .blur(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("profile_close_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(glass.glassFillSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close profile",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Soft translucent glass halo ring around profile avatar
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.26f),
                                            LumiCyanHighlight.copy(alpha = 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(1.5.dp, glassBorderBrush, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            ContactAvatar(
                                displayName = profile.displayName,
                                photoUri = profile.photoUri,
                                size = 94.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_display_name")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = profile.primaryPhone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.mutedInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("profile_primary_phone")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Saved / Unknown status badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (profile.isSavedContact) glass.success.copy(alpha = 0.18f)
                                    else glass.warning.copy(alpha = 0.18f)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (profile.isSavedContact) "Saved Contact" else "Unknown Sender",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (profile.isSavedContact) glass.success else glass.warning
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onMessage != null) {
                                ProfileActionOrb(
                                    icon = Icons.Rounded.ChatBubbleOutline,
                                    label = "Message",
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = onMessage,
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_message_action"
                                )
                            }
                            ProfileActionOrb(
                                icon = Icons.Rounded.Call,
                                label = "Call",
                                tint = glass.success,
                                onClick = { onCall(profile.primaryPhone) },
                                modifier = Modifier.weight(1f),
                                testTag = "profile_call_action"
                            )
                            if (onEditContact != null) {
                                ProfileActionOrb(
                                    icon = if (profile.isSavedContact) Icons.Rounded.Edit else Icons.Rounded.PersonAdd,
                                    label = if (profile.isSavedContact) "Edit" else "Save",
                                    tint = Color(0xFF8B5CF6),
                                    onClick = onEditContact,
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_edit_action"
                                )
                            }
                            ProfileActionOrb(
                                icon = Icons.Rounded.PushPin,
                                label = if (isPinned) "Unpin" else "Pin",
                                tint = MaterialTheme.colorScheme.secondary,
                                onClick = onTogglePin,
                                modifier = Modifier.weight(1f),
                                testTag = "profile_pin_action"
                            )
                        }

                        if (onShareContact != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileActionOrb(
                                    icon = Icons.Rounded.ContentCopy,
                                    label = "Copy Number",
                                    tint = MaterialTheme.colorScheme.primary,
                                    onClick = { onCopyNumber(profile.primaryPhone) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_copy_action"
                                )
                                ProfileActionOrb(
                                    icon = Icons.Rounded.Share,
                                    label = "Share",
                                    tint = Color(0xFF06B6D4),
                                    onClick = onShareContact,
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_share_action"
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            ProfileActionOrb(
                                icon = Icons.Rounded.ContentCopy,
                                label = "Copy Number",
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = { onCopyNumber(profile.primaryPhone) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "profile_copy_action"
                            )
                        }
                    }
                }

                // Details Glass Card: DOB, Phone numbers, Emails, Org, Address, Note
                GlassCard(
                    strong = true,
                    shape = RoundedCornerShape(28.dp),
                    padding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "PROFILE DETAILS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = glass.mutedInk
                            )
                            if (isLoading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        ProfileDetailRow(
                            icon = Icons.Rounded.Public,
                            tint = Color(0xFF0EA5E9),
                            label = "Origin Info (Offline)",
                            value = buildString {
                                append(originInfo.summaryLine)
                                append(" • ")
                                append(originInfo.senderKind)
                            },
                            testTag = "profile_origin_row"
                        )

                        HorizontalDivider(color = glass.borderBottom.copy(alpha = 0.45f))

                        ProfileDetailRow(
                            icon = Icons.Rounded.Cake,
                            tint = Color(0xFFF472B6),
                            label = "Date of Birth",
                            value = profile.birthday ?: if (profile.isSavedContact) "Not added in Contacts" else "Unavailable",
                            mutedValue = profile.birthday == null
                        )

                        profile.phoneNumbers.forEachIndexed { idx, (label, number) ->
                            HorizontalDivider(color = glass.borderBottom.copy(alpha = 0.45f))
                            ProfileDetailRow(
                                icon = Icons.Rounded.Phone,
                                tint = glass.success,
                                label = label,
                                value = number,
                                onClick = { onCall(number) },
                                trailingIcon = Icons.Rounded.ContentCopy,
                                onTrailingClick = { onCopyNumber(number) },
                                testTag = "profile_phone_row_$idx"
                            )
                        }

                        profile.emails.forEach { (label, email) ->
                            HorizontalDivider(color = glass.borderBottom.copy(alpha = 0.45f))
                            ProfileDetailRow(
                                icon = Icons.Rounded.Email,
                                tint = MaterialTheme.colorScheme.primary,
                                label = label,
                                value = email,
                                onClick = { onCopyNumber(email) }
                            )
                        }

                        if (!profile.organization.isNullOrBlank() || !profile.jobTitle.isNullOrBlank()) {
                            HorizontalDivider(color = glass.borderBottom.copy(alpha = 0.45f))
                            val orgLine = listOfNotNull(profile.jobTitle, profile.organization).joinToString(" • ")
                            ProfileDetailRow(
                                icon = Icons.Rounded.Business,
                                tint = MaterialTheme.colorScheme.secondary,
                                label = "Work",
                                value = orgLine
                            )
                        }

                        if (!profile.address.isNullOrBlank()) {
                            HorizontalDivider(color = glass.borderBottom.copy(alpha = 0.45f))
                            ProfileDetailRow(
                                icon = Icons.Rounded.LocationOn,
                                tint = glass.warning,
                                label = "Address",
                                value = profile.address
                            )
                        }

                        if (!profile.note.isNullOrBlank()) {
                            HorizontalDivider(color = glass.borderBottom.copy(alpha = 0.45f))
                            ProfileDetailRow(
                                icon = Icons.AutoMirrored.Rounded.Notes,
                                tint = glass.mutedInk,
                                label = "Notes",
                                value = profile.note
                            )
                        }
                    }
                }

                // Conversation Safety & Controls Card
                GlassCard(
                    strong = true,
                    shape = RoundedCornerShape(28.dp),
                    padding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onPickChatWallpaper != null) {
                            ProfileControlRow(
                                icon = Icons.Rounded.Wallpaper,
                                label = if (chatWallpaperLabel.isNullOrBlank()) {
                                    "Chat wallpaper • App default"
                                } else {
                                    "Chat wallpaper • $chatWallpaperLabel"
                                },
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = onPickChatWallpaper,
                                testTag = "profile_chat_wallpaper_button"
                            )
                        }
                        ProfileControlRow(
                            icon = Icons.Rounded.WarningAmber,
                            label = if (isSpam) "Mark as not spam" else "Mark as spam",
                            tint = glass.warning,
                            onClick = onToggleSpam,
                            testTag = "profile_spam_button"
                        )
                        ProfileControlRow(
                            icon = Icons.Rounded.Block,
                            label = if (isBlocked) "Unblock number" else "Block number",
                            tint = glass.danger,
                            onClick = onToggleBlock,
                            testTag = "profile_block_button"
                        )
                        ProfileControlRow(
                            icon = Icons.Rounded.DeleteOutline,
                            label = "Delete conversation",
                            tint = glass.danger,
                            onClick = onDeleteConversation,
                            testTag = "conversation_delete_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActionOrb(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val glass = LocalLumiGlass.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = glass.glassFillSubtle,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    mutedValue: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val glass = LocalLumiGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = glass.mutedInk
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (mutedValue) FontWeight.Normal else FontWeight.Medium
                ),
                color = if (mutedValue) glass.mutedInk else MaterialTheme.colorScheme.onSurface
            )
        }
        if (trailingIcon != null && onTrailingClick != null) {
            IconButton(onClick = onTrailingClick) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = "Copy $label",
                    tint = glass.mutedInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileControlRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint
            )
        }
    }
}
