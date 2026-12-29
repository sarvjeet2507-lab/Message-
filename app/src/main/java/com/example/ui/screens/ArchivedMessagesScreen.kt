package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Conversation
import com.example.data.model.SwipeAction
import com.example.ui.components.ConversationRowCard
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.FrostedActionItem
import com.example.ui.components.FrostedConfirmDialog
import com.example.ui.components.FrostedGlassActionMenuDialog
import com.example.ui.components.FrostedMultiSelectBar
import com.example.ui.components.SwipeableConversationRow
import com.example.ui.components.frostedPanelBorderBrush
import com.example.ui.components.frostedPanelFillBrush
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@Composable
fun ArchivedMessagesScreen(
    viewModel: LumiViewModel,
    onOpenConversation: (String) -> Unit,
    onBack: () -> Unit
) {
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    var actionMenuTarget by remember { mutableStateOf<Conversation?>(null) }
    var selectedThreadKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingBulkDelete by remember { mutableStateOf<List<String>?>(null) }
    val isSelectionMode = selectedThreadKeys.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedThreadKeys = emptySet()
    }

    val archivedList = remember(conversations) {
        conversations
            .filter { it.isArchived && !it.isBlocked }
            .sortedWith(
                compareByDescending<Conversation> { it.isPinned }
                    .thenByDescending { it.lastTimestamp }
            )
    }
    val allVisibleKeys = remember(archivedList) { archivedList.map { it.threadKey } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Frosted glass top bar with depth lift
        val headerFill = frostedPanelFillBrush()
        val headerBorder = frostedPanelBorderBrush()
        val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (glass.isDark) 14.dp else 10.dp,
                    shape = headerShape,
                    ambientColor = if (glass.isDark) Color(0x88000000) else Color(0x1E1D4E89),
                    spotColor = if (glass.isDark) Color(0x55000000) else Color(0x1A1D4E89)
                )
                .clip(headerShape)
                .background(headerFill)
                .border(1.dp, headerBorder, headerShape)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = {
                        if (isSelectionMode) selectedThreadKeys = emptySet() else onBack()
                    },
                    modifier = Modifier.testTag("archived_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF14B8A6).copy(alpha = if (glass.isDark) 0.24f else 0.14f))
                        .border(
                            1.dp,
                            Color(0xFF14B8A6).copy(alpha = 0.42f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Archive,
                        contentDescription = null,
                        tint = if (glass.isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Archived Messages",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (archivedList.isEmpty()) {
                            "No archived chats"
                        } else {
                            "${archivedList.size} archived conversation(s) • Swipe to unarchive or delete"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.mutedInk
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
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
                            testTag = "archived_multi_select_bar"
                        )
                    }
                }

                if (archivedList.isEmpty()) {
                    item(key = "empty") {
                        Spacer(modifier = Modifier.height(24.dp))
                        EmptyStateGlass(
                            title = "No archived conversations",
                            subtitle = "Swipe left or right on any message or chat to archive it neatly out of the way.",
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Archive,
                                    contentDescription = null,
                                    tint = if (glass.isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        )
                    }
                } else {
                    items(archivedList, key = { it.threadKey }, contentType = { "conversation" }) { conv ->
                        val selected = selectedThreadKeys.contains(conv.threadKey)
                        SwipeableConversationRow(
                            swipeLeftAction = settings.swipeLeftAction,
                            swipeRightAction = settings.swipeRightAction,
                            isSelectionMode = isSelectionMode,
                            isArchivedScreen = true,
                            onSwipeAction = { action ->
                                when (action) {
                                    SwipeAction.ARCHIVE -> viewModel.setArchived(conv.threadKey, false)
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
                                        selectedThreadKeys = if (selected) {
                                            selectedThreadKeys - conv.threadKey
                                        } else {
                                            selectedThreadKeys + conv.threadKey
                                        }
                                    } else {
                                        onOpenConversation(conv.address)
                                    }
                                },
                                onLongPress = {
                                    if (isSelectionMode) {
                                        selectedThreadKeys = if (selected) {
                                            selectedThreadKeys - conv.threadKey
                                        } else {
                                            selectedThreadKeys + conv.threadKey
                                        }
                                    } else {
                                        actionMenuTarget = conv
                                    }
                                },
                                onTogglePin = { viewModel.togglePin(conv.threadKey) },
                                showOutgoingPrefix = true
                            )
                        }
                    }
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
                    id = "unarchive",
                    label = "Unarchive",
                    subtitle = "Move back to Inbox or Chats",
                    icon = Icons.Rounded.Unarchive,
                    tint = Color(0xFF0EA5E9),
                    onClick = { viewModel.setArchived(conv.threadKey, false) }
                ),
                FrostedActionItem(
                    id = "select_all",
                    label = "Select All",
                    subtitle = "Select all ${allVisibleKeys.size} archived conversation(s)",
                    icon = Icons.Rounded.SelectAll,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { selectedThreadKeys = allVisibleKeys.toSet() }
                ),
                FrostedActionItem(
                    id = "select_multiple",
                    label = "Select Multiple",
                    subtitle = "Choose multiple conversations",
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
            testTag = "archived_action_menu"
        )
    }

    pendingBulkDelete?.let { keys ->
        FrostedConfirmDialog(
            title = if (keys.size == 1) "Delete conversation?" else "Delete ${keys.size} conversations?",
            message = "Selected archived messages will move to Recently Deleted for 60 days before permanent removal.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteConversations(keys)
                pendingBulkDelete = null
                selectedThreadKeys = emptySet()
            },
            onDismiss = { pendingBulkDelete = null },
            testTag = "archived_delete_confirm_dialog"
        )
    }
}
