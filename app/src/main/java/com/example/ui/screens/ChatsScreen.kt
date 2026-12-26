package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ConversationRowCard
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.GlassSearchBar
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

private enum class ChatsFilter(val label: String) {
    ALL("All"),
    UNKNOWN("Unknown"),
    UNREAD("Unread"),
    PINNED("Pinned")
}

@Composable
fun ChatsScreen(
    viewModel: LumiViewModel,
    onOpenConversation: (String) -> Unit
) {
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val isLoaded by viewModel.isConversationsLoaded.collectAsStateWithLifecycle()
    val query by viewModel.chatsQuery.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf(ChatsFilter.ALL) }
    val glass = LocalLumiGlass.current

    val filtered = remember(conversations, query, filter) {
        val trimmed = query.trim()
        buildList(conversations.size) {
            for (conv in conversations) {
                if (conv.isBlocked) continue
                val matchesFilter = when (filter) {
                    ChatsFilter.ALL -> true
                    ChatsFilter.UNKNOWN -> conv.displayName == conv.address
                    ChatsFilter.UNREAD -> conv.unreadCount > 0
                    ChatsFilter.PINNED -> conv.isPinned
                }
                if (!matchesFilter) continue
                if (trimmed.isEmpty() ||
                    conv.displayName.contains(trimmed, ignoreCase = true) ||
                    conv.address.contains(trimmed, ignoreCase = true) ||
                    conv.lastMessagePreview.contains(trimmed, ignoreCase = true)
                ) {
                    add(conv)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "title") {
            Text(
                text = stringResource(R.string.tab_chats),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Known contacts & unknown numbers",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.mutedInk,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )
        }

        item(key = "search") {
            GlassSearchBar(
                query = query,
                onQueryChange = { viewModel.chatsQuery.value = it },
                placeholder = stringResource(R.string.search_conversations),
                testTag = "chats_search_input"
            )
        }

        item(key = "filters") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChatsFilter.entries.forEach { option ->
                    val selected = filter == option
                    FilterChip(
                        selected = selected,
                        onClick = { filter = option },
                        label = {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = glass.glassFill,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            iconColor = glass.mutedInk,
                            selectedContainerColor = if (glass.isDark) {
                                androidx.compose.ui.graphics.Color(0xFF262626)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            },
                            selectedLabelColor = if (glass.isDark) androidx.compose.ui.graphics.Color(0xFFE4E4E7) else MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = if (glass.isDark) androidx.compose.ui.graphics.Color(0xFFE4E4E7) else MaterialTheme.colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = glass.borderTop.copy(alpha = if (glass.isDark) 0.9f else 0.72f),
                            selectedBorderColor = if (glass.isDark) {
                                androidx.compose.ui.graphics.Color(0xFF525252)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier.testTag("chats_filter_${option.name.lowercase()}")
                    )
                }
            }
        }

        if (isLoaded && filtered.isEmpty()) {
            item(key = "empty") {
                Spacer(modifier = Modifier.height(16.dp))
                EmptyStateGlass(
                    title = when (filter) {
                        ChatsFilter.UNKNOWN -> "No unknown chats"
                        ChatsFilter.UNREAD -> "All caught up"
                        ChatsFilter.PINNED -> "No pinned chats"
                        ChatsFilter.ALL -> "No conversations found"
                    },
                    subtitle = when (filter) {
                        ChatsFilter.UNKNOWN -> "Messages from unsaved numbers will appear here."
                        ChatsFilter.UNREAD -> "Unread SMS messages will appear here."
                        ChatsFilter.PINNED -> "Tap the pin icon on any conversation to keep it at the top."
                        ChatsFilter.ALL -> "Start a new conversation from Inbox or Contacts."
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                )
            }
        } else {
            items(filtered, key = { it.threadKey }, contentType = { "conversation" }) { conv ->
                ConversationRowCard(
                    conversation = conv,
                    onOpen = { onOpenConversation(conv.address) },
                    onTogglePin = { viewModel.togglePin(conv.threadKey) },
                    showSpamIndicator = true,
                    showOutgoingPrefix = true
                )
            }
        }
    }
}
