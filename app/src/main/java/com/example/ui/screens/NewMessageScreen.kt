package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.FormatUtils
import com.example.core.PhoneNumberUtils
import com.example.ui.components.ContactAvatar
import com.example.ui.components.DefaultSmsBanner
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewMessageScreen(
    initialRecipient: String?,
    viewModel: LumiViewModel,
    onBack: () -> Unit,
    onOpenConversation: (String) -> Unit
) {
    val context = LocalContext.current
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    val recipients = remember {
        mutableStateListOf<String>().apply {
            if (!initialRecipient.isNullOrBlank()) add(initialRecipient)
        }
    }
    var recipientInput by rememberSaveable { mutableStateOf("") }
    var messageBody by rememberSaveable { mutableStateOf("") }
    var pendingMediaUri by remember { mutableStateOf<Uri?>(null) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pendingMediaUri = uri
    }

    val suggestions = remember(contacts, recipientInput, recipients.size) {
        val q = recipientInput.trim()
        contacts.filter { contact ->
            val alreadyAdded = recipients.any {
                PhoneNumberUtils.normalizeKey(it) == contact.normalizedKey
            }
            !alreadyAdded && (
                q.isEmpty() ||
                    contact.displayName.contains(q, ignoreCase = true) ||
                    contact.phoneNumber.contains(q, ignoreCase = true)
                )
        }.take(8)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // Header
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
                    modifier = Modifier.testTag("compose_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "New Message",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showScheduleDialog = true },
                    modifier = Modifier.testTag("compose_schedule_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = "Schedule SMS",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!permissions.isDefaultSmsApp) {
                DefaultSmsBanner(onSetDefault = { viewModel.openDefaultSmsPrompt() })
            }

            // Recipients card
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                padding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "To",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.mutedInk
                    )
                    if (recipients.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            recipients.forEach { number ->
                                InputChip(
                                    selected = true,
                                    onClick = { recipients.remove(number) },
                                    label = { Text(viewModel.resolveDisplayName(number)) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove recipient",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = recipientInput,
                            onValueChange = { recipientInput = it },
                            placeholder = { Text("Enter name or phone number") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("compose_recipient_input")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                val candidate = recipientInput.trim()
                                if (PhoneNumberUtils.isValidRecipient(candidate)) {
                                    if (recipients.none {
                                            PhoneNumberUtils.normalizeKey(it) == PhoneNumberUtils.normalizeKey(candidate)
                                        }
                                    ) {
                                        recipients.add(candidate)
                                    }
                                    recipientInput = ""
                                } else {
                                    viewModel.emitMessage("Enter a valid phone number.")
                                }
                            },
                            modifier = Modifier.testTag("compose_add_recipient_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add phone number",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Contact suggestions
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(suggestions, key = { it.normalizedKey }) { contact ->
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        onClick = {
                            recipients.add(contact.phoneNumber)
                            recipientInput = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ContactAvatar(
                                displayName = contact.displayName,
                                photoUri = contact.photoUri,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = contact.displayName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = contact.phoneNumber,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.mutedInk
                                )
                            }
                        }
                    }
                }
            }

            pendingMediaUri?.let { uri ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glass.glassFillStrong)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Selected attachment",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("MMS attachment ready", modifier = Modifier.weight(1f))
                    IconButton(onClick = { pendingMediaUri = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove attachment")
                    }
                }
            }

            // Message composer
            GlassCard(
                strong = true,
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = messageBody,
                        onValueChange = { messageBody = it },
                        placeholder = { Text("Write your message...") },
                        minLines = 2,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("compose_message_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            IconButton(
                                onClick = {
                                    mediaPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                                modifier = Modifier.testTag("compose_attach_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AttachFile,
                                    contentDescription = "Attach media",
                                    tint = glass.mutedInk
                                )
                            }
                            IconButton(
                                onClick = { showScheduleDialog = true }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = "Schedule message",
                                    tint = glass.mutedInk
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val effectiveRecipients = buildList {
                                    addAll(recipients)
                                    val typed = recipientInput.trim()
                                    if (PhoneNumberUtils.isValidRecipient(typed)) add(typed)
                                }.distinctBy { PhoneNumberUtils.normalizeKey(it) }

                                if (effectiveRecipients.isEmpty()) {
                                    viewModel.emitMessage("Add at least one valid phone number.")
                                    return@Button
                                }
                                val media = pendingMediaUri
                                if (media != null) {
                                    val intent = viewModel.createMmsHandoffIntent(
                                        effectiveRecipients,
                                        messageBody.trim(),
                                        media
                                    )
                                    runCatching {
                                        context.startActivity(Intent.createChooser(intent, "Send MMS"))
                                    }.onFailure {
                                        viewModel.emitMessage("MMS unsupported on this device.")
                                    }
                                    return@Button
                                }
                                if (messageBody.isBlank()) {
                                    viewModel.emitMessage("Please enter a message.")
                                    return@Button
                                }
                                if (effectiveRecipients.size == 1) {
                                    val target = effectiveRecipients.first()
                                    viewModel.sendSms(target, messageBody.trim(), settings.preferredSimId) { res ->
                                        if (res.isSuccess) onOpenConversation(target)
                                    }
                                } else {
                                    viewModel.sendToMultipleRecipients(
                                        effectiveRecipients,
                                        messageBody.trim(),
                                        settings.preferredSimId
                                    ) { sent, _ ->
                                        if (sent > 0) onBack()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            enabled = permissions.isDefaultSmsApp,
                            modifier = Modifier.testTag("compose_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send")
                        }
                    }
                }
            }
        }
    }

    if (showScheduleDialog) {
        var offsetIndex by remember { mutableIntStateOf(0) }
        val presets = listOf(
            "In 15 min" to 15L * 60_000L,
            "In 1 hour" to 60L * 60_000L,
            "In 3 hours" to 3L * 60L * 60_000L,
            "Tomorrow" to 24L * 60L * 60_000L
        )
        var targetMillis by remember { mutableLongStateOf(System.currentTimeMillis() + presets[0].second) }
        var requireConfirmation by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text("Schedule Local SMS") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Due to Android background & Doze restrictions, scheduled delivery may be slightly delayed and asks for confirmation by default before sending.",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.mutedInk
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.forEachIndexed { idx, (label, delta) ->
                            FilterChip(
                                selected = offsetIndex == idx,
                                onClick = {
                                    offsetIndex = idx
                                    targetMillis = System.currentTimeMillis() + delta
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Text(
                        text = "Planned: ${FormatUtils.formatScheduledTime(targetMillis)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Confirm before sending",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = requireConfirmation,
                            onCheckedChange = { requireConfirmation = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = recipients.firstOrNull() ?: recipientInput.trim()
                        if (!PhoneNumberUtils.isValidRecipient(target)) {
                            viewModel.emitMessage("Add a valid recipient first.")
                            return@Button
                        }
                        if (messageBody.isBlank()) {
                            viewModel.emitMessage("Enter a message to schedule.")
                            return@Button
                        }
                        viewModel.scheduleSms(
                            recipient = target,
                            body = messageBody.trim(),
                            scheduledAtMillis = targetMillis,
                            requireConfirmation = requireConfirmation
                        ) { res ->
                            if (res.isSuccess) {
                                showScheduleDialog = false
                                onBack()
                            }
                        }
                    }
                ) {
                    Text("Save Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
