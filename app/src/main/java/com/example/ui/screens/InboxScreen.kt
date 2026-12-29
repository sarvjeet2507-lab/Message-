package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.Conversation
import com.example.data.model.SwipeAction
import com.example.ui.components.ConversationRowCard
import com.example.ui.components.DefaultSmsBanner
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.FrostedActionItem
import com.example.ui.components.FrostedConfirmDialog
import com.example.ui.components.FrostedGlassActionMenuDialog
import com.example.ui.components.FrostedMultiSelectBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.LumiBrandMark
import com.example.ui.components.SwipeableConversationRow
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

    var actionMenuTarget by remember { mutableStateOf<Conversation?>(null) }
    var selectedThreadKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingBulkDelete by remember { mutableStateOf<List<String>?>(null) }
    val isSelectionMode = selectedThreadKeys.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedThreadKeys = emptySet()
    }

    val inboxUi = remember(conversations, query, settings.showSpamMessages) {
        val trimmedQuery = query.trim()
        val incoming = ArrayList<Conversation>()
        var spam = 0
        for (conv in conversations) {
            if (conv.isBlocked || conv.isArchived || !conv.hasIncomingMessage) continue
            if (conv.isSpam) {
                spam++
                if (!settings.showSpamMessages) continue
            } else if (!MessageCategoryClassifier.isServiceInboxConversation(conv)) {
                continue
            }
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
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { it.lastTimestamp }
        )
        val pinnedList = ArrayList<Conversation>()
        val regularList = ArrayList<Conversation>()
        for (conv in incoming) {
            if (conv.isPinned) pinnedList.add(conv) else regularList.add(conv)
        }
        Triple(spam, pinnedList, regularList)
    }
    val spamCount = inboxUi.first
    val pinned = inboxUi.second
    val regular = inboxUi.third
    val allVisibleKeys = remember(pinned, regular) { (pinned + regular).map { it.threadKey } }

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
                        onDeleteSelected = {
                            pendingBulkDelete = selectedThreadKeys.toList()
                        },
                        onCancel = { selectedThreadKeys = emptySet() },
                        testTag = "inbox_multi_select_bar"
                    )
                }
            } else {
                // LUMI Header with logo, app title, & profile icon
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

            if (settings.showSpamMessages && spamCount > 0) {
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
                            "Messages from banks, companies, telecom operators & OTPs appear here."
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
                        val selected = selectedThreadKeys.contains(conv.threadKey)
                        SwipeableConversationRow(
                            swipeLeftAction = settings.swipeLeftAction,
                            swipeRightAction = settings.swipeRightAction,
                            isSelectionMode = isSelectionMode,
                            onSwipeAction = { action ->
                                when (action) {
                                    SwipeAction.ARCHIVE -> viewModel.setArchived(conv.threadKey, true)
                                    SwipeAction.DELETE -> pendingBulkDelete = listOf(conv.threadKey)
                                    SwipeAction.NONE -> Unit
                                }
                            }
                        ) {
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
                                onTogglePin = { viewModel.togglePin(conv.threadKey) }
                            )
                        }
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
                        val selected = selectedThreadKeys.contains(conv.threadKey)
                        SwipeableConversationRow(
                            swipeLeftAction = settings.swipeLeftAction,
                            swipeRightAction = settings.swipeRightAction,
                            isSelectionMode = isSelectionMode,
                            onSwipeAction = { action ->
                                when (action) {
                                    SwipeAction.ARCHIVE -> viewModel.setArchived(conv.threadKey, true)
                                    SwipeAction.DELETE -> pendingBulkDelete = listOf(conv.threadKey)
                                    SwipeAction.NONE -> Unit
                                }
                            }
                        ) {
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
                                onTogglePin = { viewModel.togglePin(conv.threadKey) }
                            )
                        }
                    }
                }
            }
        }

        // Frosted floating New Message button (hidden during multi-select)
        if (!isSelectionMode) {
            val isHighDark = glass.isHighDark
            val fabFill = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.glassFillStrong) {
                when {
                    isHighDark -> Brush.verticalGradient(listOf(Color(0xFF141418), Color(0xFF0A0A0D)))
                    glass.isDark && !glass.hasCustomWallpaper -> Brush.verticalGradient(
                        listOf(glass.glassFillStrong, glass.glassFill)
                    )
                    glass.isDark -> Brush.verticalGradient(listOf(Color(0xB8161A24), Color(0xCF0A0C12)))
                    else -> Brush.verticalGradient(listOf(Color(0xEBFFFFFF), Color(0xBDEDF5FF)))
                }
            }
            val fabBorder = remember(glass.isDark, glass.darkLevel, glass.hasCustomWallpaper, glass.borderTop, glass.borderBottom) {
                Brush.linearGradient(
                    when {
                        isHighDark -> listOf(Color(0xFF202530), Color(0xFF14171F), Color(0xFF202530))
                        glass.isDark -> listOf(glass.borderTop, glass.borderBottom, glass.borderTop)
                        else -> listOf(Color.White, Color(0xB39AB8DB), Color.White)
                    }
                )
            }
            val fabInk = MaterialTheme.colorScheme.primary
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

    actionMenuTarget?.let { conv ->
        FrostedGlassActionMenuDialog(
            title = conv.displayName,
            subtitle = conv.lastMessagePreview,
            items = listOf(
                FrostedActionItem(
                    id = "select_all",
                    label = "Select All",
                    subtitle = "Select all ${allVisibleKeys.size} inbox message(s)",
                    icon = Icons.Rounded.SelectAll,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { selectedThreadKeys = allVisibleKeys.toSet() }
                ),
                FrostedActionItem(
                    id = "select_multiple",
                    label = "Select Multiple",
                    subtitle = "Choose multiple messages to delete",
                    icon = Icons.Rounded.CheckBox,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { selectedThreadKeys = setOf(conv.threadKey) }
                ),
                FrostedActionItem(
                    id = "archive",
                    label = "Archive",
                    subtitle = "Hide from Inbox into Archived",
                    icon = Icons.Rounded.Archive,
                    tint = Color(0xFF14B8A6),
                    onClick = { viewModel.setArchived(conv.threadKey, true) }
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
            testTag = "inbox_message_action_menu"
        )
    }

    pendingBulkDelete?.let { keys ->
        FrostedConfirmDialog(
            title = if (keys.size == 1) "Delete message thread?" else "Delete ${keys.size} conversations?",
            message = "Selected messages will move to Recently Deleted for 60 days before permanent removal.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteConversations(keys)
                pendingBulkDelete = null
                selectedThreadKeys = emptySet()
            },
            onDismiss = { pendingBulkDelete = null },
            testTag = "inbox_delete_confirm_dialog"
        )
    }
}
