package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.FormatUtils
import com.example.data.model.SmsMessage
import com.example.data.repository.MessageRepository
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@Composable
fun RecentlyDeletedScreen(
    viewModel: LumiViewModel,
    onBack: () -> Unit
) {
    val deletedMessages by viewModel.recentlyDeleted.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current
    var showEmptyConfirm by remember { mutableStateOf(false) }
    var pendingPermanentDelete by remember { mutableStateOf<SmsMessage?>(null) }
    val nowMillis = remember(deletedMessages.size) { System.currentTimeMillis() }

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
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = stringResource(R.string.recently_deleted),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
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
                            style = MaterialTheme.typography.labelLarge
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
                Text(
                    text = "Messages here are kept for 60 days, then permanently deleted automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.mutedInk,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (deletedMessages.isEmpty()) {
                item(key = "empty_state") {
                    EmptyStateGlass(
                        title = "No recently deleted messages",
                        subtitle = "Deleted messages stay here for 60 days so you can restore them anytime.",
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = glass.mutedInk,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    )
                }
            } else {
                items(deletedMessages, key = { it.dedupKey }, contentType = { "deleted_msg" }) { msg ->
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

                    GlassCard(
                        shape = RoundedCornerShape(22.dp),
                        padding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deleted_message_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleSmall,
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
                            Text(
                                text = msg.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.mutedInk,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = FormatUtils.formatDateSeparator(msg.timestamp) +
                                    " • " + FormatUtils.formatMessageTime(msg.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.mutedInk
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Restore")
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
        AlertDialog(
            onDismissRequest = { showEmptyConfirm = false },
            title = { Text("Empty Recently Deleted?") },
            text = {
                Text("All ${deletedMessages.size} message(s) in Recently Deleted will be permanently removed. This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.emptyRecentlyDeleted()
                        showEmptyConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_empty_deleted_button")
                ) {
                    Text("Delete All", color = glass.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    pendingPermanentDelete?.let { msg ->
        AlertDialog(
            onDismissRequest = { pendingPermanentDelete = null },
            title = { Text("Delete permanently?") },
            text = {
                Text("This message will be permanently deleted and cannot be restored.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.permanentlyDeleteMessage(msg.dedupKey)
                        pendingPermanentDelete = null
                    },
                    modifier = Modifier.testTag("confirm_permanent_delete_button")
                ) {
                    Text("Delete", color = glass.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPermanentDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
