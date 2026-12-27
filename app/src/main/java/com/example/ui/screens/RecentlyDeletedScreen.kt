package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.FormatUtils
import com.example.core.MessageCategoryClassifier
import com.example.data.model.Conversation
import com.example.data.model.SmsMessage
import com.example.data.repository.MessageRepository
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.FrostedConfirmDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.frostedPanelBorderBrush
import com.example.ui.components.frostedPanelFillBrush
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

enum class DeletedCategory(val label: String) {
    ALL("All"),
    INBOX("Inbox"),
    CHATS("Chats"),
    SPAM("Spam SMS"),
    MMS("MMS")
}

private fun classifyDeletedMessage(
    msg: SmsMessage,
    spamThreadKeys: Set<String>
): DeletedCategory {
    if (msg.isMms || !msg.mediaUri.isNullOrBlank()) return DeletedCategory.MMS
    if (msg.threadKey in spamThreadKeys) return DeletedCategory.SPAM
    val pseudoConv = Conversation(
        threadKey = msg.threadKey,
        address = msg.address,
        displayName = msg.address,
        lastMessagePreview = msg.body,
        lastTimestamp = msg.timestamp,
        isSpam = false,
        hasIncomingMessage = msg.isIncoming,
        lastIncomingPreview = if (msg.isIncoming) msg.body else "",
        lastIncomingTimestamp = if (msg.isIncoming) msg.timestamp else 0L
    )
    return if (MessageCategoryClassifier.isServiceInboxConversation(pseudoConv)) {
        DeletedCategory.INBOX
    } else {
        DeletedCategory.CHATS
    }
}

@Composable
fun RecentlyDeletedScreen(
    viewModel: LumiViewModel,
    onBack: () -> Unit
) {
    val deletedMessages by viewModel.recentlyDeleted.collectAsStateWithLifecycle()
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current
    var selectedCategory by rememberSaveable { mutableStateOf(DeletedCategory.ALL) }
    var showEmptyConfirm by remember { mutableStateOf(false) }
    var pendingPermanentDelete by remember { mutableStateOf<SmsMessage?>(null) }
    val nowMillis = remember(deletedMessages.size) { System.currentTimeMillis() }

    val spamThreadKeys = remember(conversations) {
        conversations.filter { it.isSpam }.map { it.threadKey }.toSet()
    }

    val categorized = remember(deletedMessages, spamThreadKeys) {
        deletedMessages.map { msg -> msg to classifyDeletedMessage(msg, spamThreadKeys) }
    }

    val countsByCategory = remember(categorized) {
        val map = mutableMapOf<DeletedCategory, Int>()
        map[DeletedCategory.ALL] = categorized.size
        DeletedCategory.entries.filter { it != DeletedCategory.ALL }.forEach { cat ->
            map[cat] = categorized.count { it.second == cat }
        }
        map
    }

    val visibleItems = remember(categorized, selectedCategory) {
        if (selectedCategory == DeletedCategory.ALL) categorized
        else categorized.filter { it.second == selectedCategory }
    }

    val primaryInk = MaterialTheme.colorScheme.onSurface
    val secondaryInk = glass.mutedInk
    val panelFill = frostedPanelFillBrush()
    val panelBorder = frostedPanelBorderBrush()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        GlassCard(
            strong = true,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            padding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("recently_deleted_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = primaryInk
                    )
                }
                Text(
                    text = stringResource(R.string.recently_deleted),
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryInk,
                    modifier = Modifier.weight(1f)
                )
                if (deletedMessages.isNotEmpty()) {
                    TextButton(
                        onClick = { showEmptyConfirm = true },
                        modifier = Modifier.testTag("recently_deleted_empty_button")
                    ) {
                        Text(
                            text = "Empty",
                            color = glass.danger,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "retention_info") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(panelFill)
                        .border(1.dp, panelBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Deleted items stay categorized here for 60 days so you can restore or permanently remove them.",
                        style = MaterialTheme.typography.bodySmall,
                        color = primaryInk
                    )
                }
            }

            // Frosted Glass Category Filter Bar (All / Inbox / Chats / Spam SMS / MMS)
            item(key = "category_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DeletedCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        val count = countsByCategory[cat] ?: 0
                        val accent = when (cat) {
                            DeletedCategory.ALL -> MaterialTheme.colorScheme.primary
                            DeletedCategory.INBOX -> Color(0xFF0EA5E9)
                            DeletedCategory.CHATS -> Color(0xFF10B981)
                            DeletedCategory.SPAM -> glass.danger
                            DeletedCategory.MMS -> Color(0xFF8B5CF6)
                        }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) accent.copy(alpha = if (glass.isDark) 0.28f else 0.16f)
                                    else glass.glassFill
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 1.dp,
                                    color = if (selected) accent.copy(alpha = 0.7f) else glass.borderTop.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("deleted_cat_${cat.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "${cat.label} ($count)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) accent else primaryInk
                            )
                        }
                    }
                }
            }

            if (visibleItems.isEmpty()) {
                item(key = "empty_state") {
                    EmptyStateGlass(
                        title = if (selectedCategory == DeletedCategory.ALL) {
                            "No recently deleted messages"
                        } else {
                            "No deleted ${selectedCategory.label}"
                        },
                        subtitle = "Deleted items stay here for 60 days so you can restore them anytime.",
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = secondaryInk,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    )
                }
            } else {
                items(visibleItems, key = { it.first.dedupKey }, contentType = { "deleted_msg" }) { (msg, category) ->
                    val displayName = remember(msg.address) {
                        viewModel.resolveDisplayName(msg.address)
                    }
                    val daysLeft = remember(msg.deletedAtMillis, nowMillis) {
                        val deletedAt = msg.deletedAtMillis ?: nowMillis
                        val remainingMs = (deletedAt + MessageRepository.RECENTLY_DELETED_RETENTION_MS) - nowMillis
                        (remainingMs / DAY_MILLIS).coerceAtLeast(0L)
                    }
                    val daysLabel = when (daysLeft) {
                        0L -> "Deletes today"
                        1L -> "1 day left"
                        else -> "$daysLeft days left"
                    }
                    val (catIcon, catTint) = when (category) {
                        DeletedCategory.INBOX -> Icons.Rounded.Inbox to Color(0xFF0EA5E9)
                        DeletedCategory.CHATS -> Icons.Rounded.ChatBubbleOutline to Color(0xFF10B981)
                        DeletedCategory.SPAM -> Icons.Rounded.Shield to glass.danger
                        DeletedCategory.MMS -> Icons.Rounded.Image to Color(0xFF8B5CF6)
                        DeletedCategory.ALL -> Icons.Rounded.DeleteOutline to MaterialTheme.colorScheme.primary
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(panelFill)
                            .border(1.1.dp, panelBorder, RoundedCornerShape(22.dp))
                            .padding(14.dp)
                            .testTag("deleted_message_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = primaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = daysLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (daysLeft <= 7L) glass.danger else glass.warning
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(catTint.copy(alpha = if (glass.isDark) 0.22f else 0.14f))
                                    .border(1.dp, catTint.copy(alpha = 0.42f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = catIcon,
                                    contentDescription = null,
                                    tint = catTint,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = catTint
                                )
                            }
                            Text(
                                text = msg.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryInk,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = FormatUtils.formatDateSeparator(msg.timestamp) +
                                    " • " + FormatUtils.formatMessageTime(msg.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = secondaryInk
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.restoreDeletedMessage(msg.dedupKey) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("restore_deleted_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestoreFromTrash,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Restore",
                                        color = primaryInk
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = { pendingPermanentDelete = msg },
                                    modifier = Modifier.testTag("permanent_delete_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteForever,
                                        contentDescription = "Delete permanently",
                                        tint = glass.danger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEmptyConfirm) {
        FrostedConfirmDialog(
            title = "Empty Recently Deleted?",
            message = "All ${deletedMessages.size} message(s) across Inbox, Chats, Spam SMS, and MMS will be permanently removed. This cannot be undone.",
            confirmLabel = "Delete All",
            isDestructive = true,
            onConfirm = {
                viewModel.emptyRecentlyDeleted()
                showEmptyConfirm = false
            },
            onDismiss = { showEmptyConfirm = false },
            testTag = "confirm_empty_deleted_button"
        )
    }

    pendingPermanentDelete?.let { msg ->
        FrostedConfirmDialog(
            title = "Delete permanently?",
            message = "This message will be permanently deleted and cannot be restored.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                viewModel.permanentlyDeleteMessage(msg.dedupKey)
                pendingPermanentDelete = null
            },
            onDismiss = { pendingPermanentDelete = null },
            testTag = "confirm_permanent_delete_button"
        )
    }
}

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
