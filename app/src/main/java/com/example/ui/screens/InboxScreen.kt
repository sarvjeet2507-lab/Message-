package com.example.ui.screens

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.MessageCategoryClassifier
import com.example.ui.components.ConversationRowCard
import com.example.ui.components.DefaultSmsBanner
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.LumiBrandMark
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@Composable
fun InboxScreen(
    viewModel: LumiViewModel,
    onOpenConversation: (String) -> Unit,
    onComposeNew: () -> Unit,
    onOpenSpamFolder: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onRequestPermissions: () -> Unit
) {
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val isLoaded by viewModel.isConversationsLoaded.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val query by viewModel.inboxQuery.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    val inboxUi = remember(conversations, query) {
        val trimmedQuery = query.trim()
        val incoming = ArrayList<com.example.data.model.Conversation>()
        var spam = 0
        for (conv in conversations) {
            if (conv.isBlocked || !conv.hasIncomingMessage) continue
            if (conv.isSpam) {
                spam++
                continue
            }
            if (!MessageCategoryClassifier.isServiceInboxConversation(conv)) continue
            val projected = conv.copy(
                lastMessagePreview = conv.lastIncomingPreview,
                lastTimestamp = conv.lastIncomingTimestamp,
                isMmsLast = conv.isMmsLastIncoming,
                isLastOutgoing = false
            )
            if (trimmedQuery.isEmpty() ||
                projected.displayName.contains(trimmedQuery, ignoreCase = true) ||
                projected.address.contains(trimmedQuery, ignoreCase = true) ||
                projected.lastMessagePreview.contains(trimmedQuery, ignoreCase = true)
            ) {
                incoming.add(projected)
            }
        }
        incoming.sortWith(
            compareByDescending<com.example.data.model.Conversation> { it.isPinned }
                .thenByDescending { it.lastTimestamp }
        )
        val pinnedList = ArrayList<com.example.data.model.Conversation>()
        val regularList = ArrayList<com.example.data.model.Conversation>()
        for (conv in incoming) {
            if (conv.isPinned) pinnedList.add(conv) else regularList.add(conv)
        }
        Triple(spam, pinnedList, regularList)
    }
    val spamCount = inboxUi.first
    val pinned = inboxUi.second
    val regular = inboxUi.third

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LUMI Header with logo, app title, refresh & profile icon
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LumiBrandMark(
                            size = 38.dp,
                            usePhoneDefaultIcon = settings.usePhoneDefaultHeaderIcon
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onOpenPrivacy,
                        modifier = Modifier.testTag("inbox_profile_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(glass.glassFillStrong)
                                .border(1.dp, glass.borderTop.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Local profile and privacy",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            item(key = "inbox_title") {
                Text(
                    text = stringResource(R.string.tab_inbox),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            item(key = "search_bar") {
                GlassSearchBar(
                    query = query,
                    onQueryChange = { viewModel.inboxQuery.value = it },
                    placeholder = stringResource(R.string.search_messages),
                    testTag = "inbox_search_input"
                )
            }

            if (!permissions.isDefaultSmsApp) {
                item(key = "default_sms_banner") {
                    DefaultSmsBanner(
                        onSetDefault = { viewModel.openDefaultSmsPrompt() }
                    )
                }
            }

            if (spamCount > 0) {
                item(key = "spam_shortcut") {
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = onOpenSpamFolder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inbox_spam_shortcut")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = glass.danger,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Spam Protector filtered $spamCount suspicious thread(s)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Review",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (!permissions.hasReadSms) {
                item(key = "permission_state") {
                    Spacer(modifier = Modifier.height(10.dp))
                    EmptyStateGlass(
                        title = "SMS access needed",
                        subtitle = stringResource(R.string.permission_sms_needed),
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Inbox,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        actionLabel = stringResource(R.string.grant_permission),
                        onAction = onRequestPermissions
                    )
                }
            } else if (isLoaded && pinned.isEmpty() && regular.isEmpty()) {
                item(key = "empty_state") {
                    Spacer(modifier = Modifier.height(12.dp))
                    EmptyStateGlass(
                        title = if (query.isBlank()) stringResource(R.string.no_messages_yet) else "No matching messages",
                        subtitle = if (query.isBlank()) {
                            "Messages from banks, companies, telecom operators, OTPs & spam appear here."
                        } else {
                            "Try searching by sender, keyword, or OTP."
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Inbox,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        actionLabel = if (query.isBlank()) stringResource(R.string.new_message) else null,
                        onAction = if (query.isBlank()) onComposeNew else null
                    )
                }
            } else {
                if (pinned.isNotEmpty()) {
                    item(key = "pinned_header") {
                        Text(
                            text = stringResource(R.string.pinned).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = glass.mutedInk,
                            modifier = Modifier.padding(start = 6.dp, top = 6.dp)
                        )
                    }
                    items(pinned, key = { "pin_${it.threadKey}" }, contentType = { "conversation" }) { conv ->
                        ConversationRowCard(
                            conversation = conv,
                            onOpen = { onOpenConversation(conv.address) },
                            onTogglePin = { viewModel.togglePin(conv.threadKey) }
                        )
                    }
                }
                if (regular.isNotEmpty()) {
                    item(key = "recent_header") {
                        Text(
                            text = "INCOMING",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = glass.mutedInk,
                            modifier = Modifier.padding(start = 6.dp, top = 6.dp)
                        )
                    }
                    items(regular, key = { "reg_${it.threadKey}" }, contentType = { "conversation" }) { conv ->
                        ConversationRowCard(
                            conversation = conv,
                            onOpen = { onOpenConversation(conv.address) },
                            onTogglePin = { viewModel.togglePin(conv.threadKey) }
                        )
                    }
                }
            }
        }

        // Soft white transparent dynamic glass New Message floating button
        val isHighDark = glass.isHighDark
        val fabFill = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.glassFillStrong) {
            when {
                isHighDark -> Brush.verticalGradient(listOf(Color(0xFF141418), Color(0xFF0A0A0D)))
                glass.isDark && !glass.hasCustomWallpaper -> Brush.verticalGradient(
                    listOf(glass.glassFillStrong, glass.glassFill)
                )
                glass.isDark -> Brush.verticalGradient(listOf(Color(0xB816161C), Color(0xCF08080C)))
                else -> Brush.verticalGradient(listOf(Color(0xEBFFFFFF), Color(0xBDEDF5FF)))
            }
        }
        val fabBorder = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.borderTop, glass.borderBottom) {
            Brush.linearGradient(
                when {
                    isHighDark -> listOf(Color(0xFF33333B), Color(0xFF1F1F25), Color(0xFF33333B))
                    glass.isDark -> listOf(glass.borderTop, glass.borderBottom, glass.borderTop)
                    else -> listOf(Color.White, Color(0xB39AB8DB), Color.White)
                }
            )
        }
        val fabInk = if (glass.isDark) Color(0xFFE4E4E7) else MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 104.dp)
                .height(52.dp)
                .shadow(
                    elevation = if (isHighDark) 8.dp else if (glass.isDark) 14.dp else 12.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = if (glass.isDark) Color(0x66000000) else Color(0x241D4E89),
                    spotColor = if (glass.isDark) Color.Transparent else Color(0x221D4E89)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(if (glass.isDark) glass.glassFill.copy(alpha = if (isHighDark) 1f else 0.55f) else Color.Transparent)
                .background(fabFill)
                .border(1.3.dp, fabBorder, RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onComposeNew
                )
                .padding(horizontal = 18.dp)
                .testTag("inbox_new_message_fab"),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.new_message),
                    tint = fabInk,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "New",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = fabInk
                )
            }
        }
    }
}
