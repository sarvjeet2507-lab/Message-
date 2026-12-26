package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ContactInfo
import com.example.ui.components.ContactAvatar
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSearchBar
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@Composable
fun ContactsScreen(
    viewModel: LumiViewModel,
    onOpenConversation: (String) -> Unit,
    onRequestContactsPermission: () -> Unit
) {
    val context = LocalContext.current
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val contactsError by viewModel.contactsError.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val query by viewModel.contactsQuery.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    val filtered = remember(contacts, query) {
        if (query.isBlank()) contacts
        else contacts.filter {
            it.displayName.contains(query, ignoreCase = true) ||
                it.phoneNumber.contains(query, ignoreCase = true)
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
        item(key = "header") {
            Text(
                text = stringResource(R.string.tab_contacts),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Tap Chat to text or Call via phone dialer",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.mutedInk,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )
        }

        item(key = "search") {
            GlassSearchBar(
                query = query,
                onQueryChange = { viewModel.contactsQuery.value = it },
                placeholder = stringResource(R.string.search_contacts),
                testTag = "contacts_search_input"
            )
        }

        if (!permissions.hasContacts) {
            item(key = "permission") {
                Spacer(modifier = Modifier.height(12.dp))
                EmptyStateGlass(
                    title = "Contacts permission required",
                    subtitle = stringResource(R.string.permission_contacts_needed),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    },
                    actionLabel = stringResource(R.string.grant_permission),
                    onAction = onRequestContactsPermission
                )
            }
        } else if (contactsError != null && contacts.isEmpty()) {
            item(key = "error") {
                Spacer(modifier = Modifier.height(12.dp))
                EmptyStateGlass(
                    title = "Couldn't load contacts",
                    subtitle = contactsError.orEmpty(),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = null,
                            tint = glass.danger,
                            modifier = Modifier.size(28.dp)
                        )
                    },
                    actionLabel = stringResource(R.string.retry),
                    onAction = { viewModel.loadContacts() }
                )
            }
        } else if (filtered.isEmpty()) {
            item(key = "empty") {
                Spacer(modifier = Modifier.height(12.dp))
                EmptyStateGlass(
                    title = stringResource(R.string.no_contacts_yet),
                    subtitle = "Contacts saved on this device will show up here cleanly.",
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                )
            }
        } else {
            items(filtered, key = { it.normalizedKey }, contentType = { "contact" }) { contact ->
                ContactRow(
                    contact = contact,
                    onChat = { onOpenConversation(contact.phoneNumber) },
                    onCall = {
                        val dialIntent = viewModel.createDialIntent(contact.phoneNumber)
                        if (dialIntent != null) {
                            runCatching {
                                dialIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(dialIntent)
                            }.onFailure {
                                viewModel.emitMessage("No phone dialer available on this device.")
                            }
                        } else {
                            viewModel.emitMessage("Invalid phone number.")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ContactRow(
    contact: ContactInfo,
    onChat: () -> Unit,
    onCall: () -> Unit
) {
    val glass = LocalLumiGlass.current
    GlassCard(
        shape = RoundedCornerShape(22.dp),
        padding = PaddingValues(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        onClick = onChat,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_row_${contact.normalizedKey}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(
                displayName = contact.displayName,
                photoUri = contact.photoUri,
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Chat button (soft white transparent glass circle)
            IconButton(
                onClick = onChat,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = glass.glassFillStrong,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .border(1.dp, glass.borderTop.copy(alpha = 0.78f), CircleShape)
                    .testTag("contact_chat_${contact.normalizedKey}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Chat with ${contact.displayName}",
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            // Call button (soft white transparent glass circle)
            IconButton(
                onClick = onCall,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = glass.glassFillStrong,
                    contentColor = glass.success
                ),
                modifier = Modifier
                    .border(1.dp, glass.borderTop.copy(alpha = 0.78f), CircleShape)
                    .testTag("contact_call_${contact.normalizedKey}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "Call ${contact.displayName}",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
