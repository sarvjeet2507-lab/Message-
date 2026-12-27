package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.MessageCategoryClassifier
import com.example.core.PhoneOriginLookup
import com.example.data.model.AppWallpaper
import com.example.data.model.ContactProfile
import com.example.data.model.Conversation
import com.example.ui.components.ChatWallpaperPickerDialog
import com.example.ui.components.ContactAvatar
import com.example.ui.components.ContactProfileGlassDialog
import com.example.ui.components.ConversationRowCard
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.FrostedActionItem
import com.example.ui.components.FrostedConfirmDialog
import com.example.ui.components.FrostedGlassActionMenuDialog
import com.example.ui.components.FrostedMultiSelectBar
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.frostedPanelBorderBrush
import com.example.ui.components.frostedPanelFillBrush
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
    val context = LocalContext.current
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val isLoaded by viewModel.isConversationsLoaded.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val query by viewModel.chatsQuery.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf(ChatsFilter.ALL) }
    val glass = LocalLumiGlass.current

    var profileTarget by remember { mutableStateOf<Conversation?>(null) }
    var actionMenuTarget by remember { mutableStateOf<Conversation?>(null) }
    var loadedProfile by remember { mutableStateOf<ContactProfile?>(null) }
    var isLoadingProfile by remember { mutableStateOf(false) }
    var wallpaperTarget by remember { mutableStateOf<Conversation?>(null) }
    var pendingBulkDelete by remember { mutableStateOf<List<String>?>(null) }
    var selectedThreadKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    val isSelectionMode = selectedThreadKeys.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedThreadKeys = emptySet()
    }

    LaunchedEffect(profileTarget?.address) {
        val target = profileTarget
        if (target != null) {
            isLoadingProfile = true
            loadedProfile = viewModel.loadContactProfile(target.address)
            isLoadingProfile = false
        } else {
            loadedProfile = null
        }
    }

    val filtered = remember(conversations, query, filter) {
        val trimmed = query.trim()
        buildList(conversations.size) {
            for (conv in conversations) {
                if (conv.isBlocked) continue
                // Separate banks, companies, telecom operators, OTPs & spam into Inbox
                if (MessageCategoryClassifier.isServiceInboxConversation(conv)) continue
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
    val allVisibleKeys = remember(filtered) { filtered.map { it.threadKey } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isSelectionMode) {
            item(key = "multi_select_bar") {
                FrostedMultiSelectBar(
                    selectedCount = selectedThreadKeys.size,
                    totalCount = allVisibleKeys.size,
                    onSelectAllToggle = {
                        selectedThreadKeys = if (selectedThreadKeys.size >= allVisibleKeys.size) {
                            emptySet()
                        } else {
                            allVisibleKeys.toSet()
                        }
                    },
                    onDeleteSelected = { pendingBulkDelete = selectedThreadKeys.toList() },
                    onCancel = { selectedThreadKeys = emptySet() },
                    testTag = "chats_multi_select_bar"
                )
            }
        }

        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.tab_chats),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!isSelectionMode && allVisibleKeys.isNotEmpty()) {
                    val pillFill = frostedPanelFillBrush()
                    val pillBorder = frostedPanelBorderBrush()
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillFill)
                            .border(1.dp, pillBorder, RoundedCornerShape(16.dp))
                            .clickable { selectedThreadKeys = allVisibleKeys.toSet() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("chats_select_all_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelectAll,
                            contentDescription = "Select all chats",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Select All",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Text(
                text = "Personal contacts & unknown numbers",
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
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = glass.borderTop.copy(alpha = if (glass.isDark) 0.9f else 0.72f),
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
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
                        ChatsFilter.ALL -> "No personal chats yet"
                    },
                    subtitle = when (filter) {
                        ChatsFilter.UNKNOWN -> "Personal messages from unsaved numbers appear here."
                        ChatsFilter.UNREAD -> "Unread personal messages will appear here."
                        ChatsFilter.PINNED -> "Tap the pin icon on any chat to keep it at the top."
                        ChatsFilter.ALL -> "Banks, OTPs & company alerts are neatly sorted in Inbox."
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
                val selected = selectedThreadKeys.contains(conv.threadKey)
                ConversationRowCard(
                    conversation = conv,
                    isSelectionMode = isSelectionMode,
                    isSelected = selected,
                    showOriginTag = true,
                    onOpen = {
                        if (isSelectionMode) {
                            selectedThreadKeys = if (selected) selectedThreadKeys - conv.threadKey else selectedThreadKeys + conv.threadKey
                        } else {
                            onOpenConversation(conv.address)
                        }
                    },
                    onLongPress = {
                        if (isSelectionMode) {
                            selectedThreadKeys = if (selected) selectedThreadKeys - conv.threadKey else selectedThreadKeys + conv.threadKey
                        } else {
                            actionMenuTarget = conv
                        }
                    },
                    onAvatarClick = { profileTarget = conv },
                    onTogglePin = { viewModel.togglePin(conv.threadKey) },
                    showSpamIndicator = false,
                    showOutgoingPrefix = true
                )
            }
        }
    }

    actionMenuTarget?.let { conv ->
        val origin = remember(conv.address, conv.displayName) {
            PhoneOriginLookup.lookup(conv.address, conv.displayName != conv.address)
        }
        FrostedGlassActionMenuDialog(
            title = conv.displayName,
            subtitle = if (conv.displayName == conv.address) origin.summaryLine else conv.address,
            headerLeading = {
                ContactAvatar(displayName = conv.displayName, photoUri = conv.photoUri, size = 40.dp)
            },
            items = listOf(
                FrostedActionItem(
                    id = "profile",
                    label = "View Full Profile",
                    subtitle = "Info, call, copy & share",
                    icon = Icons.Rounded.Person,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { profileTarget = conv }
                ),
                FrostedActionItem(
                    id = "edit",
                    label = if (conv.displayName != conv.address) "Edit Contact" else "Save to Contacts",
                    icon = Icons.Rounded.Edit,
                    tint = androidx.compose.ui.graphics.Color(0xFF8B5CF6),
                    onClick = { profileTarget = conv }
                ),
                FrostedActionItem(
                    id = "wallpaper",
                    label = "Chat Wallpaper",
                    subtitle = "Set a custom wallpaper for this chat",
                    icon = Icons.Rounded.Wallpaper,
                    tint = androidx.compose.ui.graphics.Color(0xFF0EA5E9),
                    onClick = { wallpaperTarget = conv }
                ),
                FrostedActionItem(
                    id = "select_multiple",
                    label = "Select Multiple",
                    subtitle = "Choose multiple chats to delete",
                    icon = Icons.Rounded.CheckBox,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { selectedThreadKeys = setOf(conv.threadKey) }
                ),
                FrostedActionItem(
                    id = "pin",
                    label = if (conv.isPinned) "Unpin" else "Pin to top",
                    icon = Icons.Rounded.PushPin,
                    tint = MaterialTheme.colorScheme.secondary,
                    onClick = { viewModel.togglePin(conv.threadKey) }
                ),
                FrostedActionItem(
                    id = "spam",
                    label = if (conv.isSpam) "Mark as not spam" else "Mark as spam",
                    icon = Icons.Rounded.WarningAmber,
                    tint = glass.warning,
                    onClick = { viewModel.setSpam(conv.threadKey, !conv.isSpam) }
                ),
                FrostedActionItem(
                    id = "block",
                    label = if (conv.isBlocked) "Unblock number" else "Block number",
                    icon = Icons.Rounded.Block,
                    tint = glass.danger,
                    isDestructive = true,
                    onClick = {
                        if (conv.isBlocked) viewModel.unblockNumber(conv.threadKey)
                        else viewModel.blockNumber(conv.address, conv.displayName.takeIf { it != conv.address })
                    }
                ),
                FrostedActionItem(
                    id = "delete",
                    label = "Delete",
                    subtitle = "Move to Recently Deleted (60 days)",
                    icon = Icons.Rounded.DeleteOutline,
                    tint = glass.danger,
                    isDestructive = true,
                    onClick = { pendingBulkDelete = listOf(conv.threadKey) }
                )
            ),
            onDismiss = { actionMenuTarget = null },
            testTag = "chats_action_menu"
        )
    }

    profileTarget?.let { target ->
        val latestConv = conversations.firstOrNull { it.threadKey == target.threadKey } ?: target
        val fallbackProfile = remember(latestConv) {
            ContactProfile(
                contactId = null,
                displayName = latestConv.displayName,
                primaryPhone = latestConv.address,
                phoneNumbers = listOf("Number" to latestConv.address),
                photoUri = latestConv.photoUri,
                isSavedContact = latestConv.displayName != latestConv.address
            )
        }
        val activeProfile = loadedProfile ?: fallbackProfile
        val chatWallpaperId = settings.chatWallpapers[latestConv.threadKey]
        val chatWallpaperLabel = chatWallpaperId?.let { AppWallpaper.fromId(it).title }

        ContactProfileGlassDialog(
            profile = activeProfile,
            isLoading = isLoadingProfile,
            isPinned = latestConv.isPinned,
            isSpam = latestConv.isSpam,
            isBlocked = latestConv.isBlocked,
            onDismiss = { profileTarget = null },
            onMessage = {
                profileTarget = null
                onOpenConversation(latestConv.address)
            },
            onCall = { number ->
                profileTarget = null
                viewModel.createDialIntent(number)?.let { intent ->
                    runCatching {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }.onFailure {
                        viewModel.emitMessage("No phone dialer available.")
                    }
                }
            },
            onEditContact = {
                val editIntent = viewModel.createEditContactIntent(activeProfile)
                runCatching {
                    editIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(editIntent)
                }.onFailure {
                    viewModel.emitMessage("No Contacts app available to edit this contact.")
                }
            },
            onShareContact = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "${activeProfile.displayName}\n${activeProfile.primaryPhone}")
                }
                runCatching {
                    context.startActivity(Intent.createChooser(shareIntent, "Share contact"))
                }.onFailure {
                    viewModel.emitMessage("Unable to share contact.")
                }
            },
            onCopyNumber = { textToCopy ->
                val cm = ContextCompat.getSystemService(context, ClipboardManager::class.java)
                cm?.setPrimaryClip(ClipData.newPlainText("Contact info", textToCopy))
                viewModel.emitMessage("Copied $textToCopy")
            },
            chatWallpaperLabel = chatWallpaperLabel,
            onPickChatWallpaper = {
                profileTarget = null
                wallpaperTarget = latestConv
            },
            onTogglePin = { viewModel.togglePin(latestConv.threadKey) },
            onToggleSpam = {
                viewModel.setSpam(latestConv.threadKey, !latestConv.isSpam)
                profileTarget = null
            },
            onToggleBlock = {
                if (latestConv.isBlocked) {
                    viewModel.unblockNumber(latestConv.threadKey)
                } else {
                    viewModel.blockNumber(latestConv.address, latestConv.displayName.takeIf { it != latestConv.address })
                }
                profileTarget = null
            },
            onDeleteConversation = {
                profileTarget = null
                pendingBulkDelete = listOf(latestConv.threadKey)
            }
        )
    }

    wallpaperTarget?.let { target ->
        ChatWallpaperPickerDialog(
            chatName = target.displayName,
            currentWallpaperId = settings.chatWallpapers[target.threadKey],
            onSelectWallpaper = { selectedId ->
                viewModel.setChatWallpaper(target.threadKey, selectedId)
            },
            onDismiss = { wallpaperTarget = null }
        )
    }

    pendingBulkDelete?.let { keys ->
        FrostedConfirmDialog(
            title = if (keys.size == 1) "Delete conversation?" else "Delete ${keys.size} conversations?",
            message = "Selected chats will move to Recently Deleted for 60 days before permanent removal.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteConversations(keys)
                pendingBulkDelete = null
                selectedThreadKeys = emptySet()
            },
            onDismiss = { pendingBulkDelete = null },
            testTag = "chats_delete_confirm_dialog"
        )
    }
}
