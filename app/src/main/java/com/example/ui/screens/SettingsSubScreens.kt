package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.FormatUtils
import com.example.ui.components.EmptyStateGlass
import com.example.ui.components.GlassCard
import com.example.ui.components.LumiBrandMark
import com.example.ui.components.Settings3DAboutIcon
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit) {
    GlassCard(
        strong = true,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        padding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SpamFolderScreen(
    viewModel: LumiViewModel,
    onOpenConversation: (String) -> Unit,
    onBack: () -> Unit
) {
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val spamList = remember(conversations) { conversations.filter { it.isSpam } }
    val glass = LocalLumiGlass.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        SubScreenTopBar("Spam Folder", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (spamList.isEmpty()) {
                item {
                    EmptyStateGlass(
                        title = "No spam detected",
                        subtitle = "Suspicious SMS messages caught by local rules will appear here with transparent reasons.",
                        icon = { Icon(Icons.Rounded.Shield, contentDescription = null, tint = glass.success, modifier = Modifier.size(28.dp)) }
                    )
                }
            } else {
                items(spamList, key = { it.threadKey }) { conv ->
                    GlassCard(
                        shape = RoundedCornerShape(22.dp),
                        padding = PaddingValues(14.dp),
                        onClick = { onOpenConversation(conv.address) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(conv.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(conv.lastMessagePreview, style = MaterialTheme.typography.bodyMedium, color = glass.mutedInk, maxLines = 2)
                            if (conv.spamReasons.isNotEmpty()) {
                                Text(
                                    text = "Why flagged: ${conv.spamReasons.joinToString(" • ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.danger
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.setSpam(conv.threadKey, isSpam = false) }
                                ) {
                                    Text(stringResource(R.string.unmark_spam))
                                }
                                TextButton(
                                    onClick = { viewModel.blockNumber(conv.address, conv.displayName) }
                                ) {
                                    Text(stringResource(R.string.block_number), color = glass.danger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BlockedNumbersScreen(
    viewModel: LumiViewModel,
    onBack: () -> Unit
) {
    val blocked by viewModel.blockedNumbers.collectAsStateWithLifecycle()
    var inputNumber by remember { mutableStateOf("") }
    val glass = LocalLumiGlass.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        SubScreenTopBar("Block Numbers", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(shape = RoundedCornerShape(22.dp), padding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Block a phone number", style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = inputNumber,
                            onValueChange = { inputNumber = it },
                            placeholder = { Text("+91 98765 43210") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("block_number_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (inputNumber.isNotBlank()) {
                                    viewModel.blockNumber(inputNumber.trim())
                                    inputNumber = ""
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("block_number_add_button")
                        ) {
                            Text("Block")
                        }
                    }
                    Text(
                        text = "Incoming SMS from blocked numbers are silenced and hidden from Inbox while remaining safely archived locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.mutedInk
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (blocked.isEmpty()) {
                    item {
                        EmptyStateGlass(
                            title = "No blocked numbers",
                            subtitle = "Add a number above or block a sender from any conversation's details sheet.",
                            icon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = glass.mutedInk, modifier = Modifier.size(28.dp)) }
                        )
                    }
                } else {
                    items(blocked, key = { it.normalizedKey }) { entry ->
                        GlassCard(shape = RoundedCornerShape(18.dp), padding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.displayNumber, style = MaterialTheme.typography.titleSmall)
                                    entry.label?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = glass.mutedInk)
                                    }
                                }
                                TextButton(onClick = { viewModel.unblockNumber(entry.normalizedKey) }) {
                                    Text(stringResource(R.string.unblock))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduledMessagesScreen(
    viewModel: LumiViewModel,
    onBack: () -> Unit
) {
    val scheduled by viewModel.scheduledMessages.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        SubScreenTopBar("Scheduled Messages", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (scheduled.isEmpty()) {
                item {
                    EmptyStateGlass(
                        title = "No scheduled SMS",
                        subtitle = "Schedule a message from the New Message screen using the clock button.",
                        icon = { Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp)) }
                    )
                }
            } else {
                items(scheduled, key = { it.id }) { item ->
                    GlassCard(shape = RoundedCornerShape(20.dp), padding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.displayName, style = MaterialTheme.typography.titleSmall)
                                Text(item.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(item.body, style = MaterialTheme.typography.bodyMedium, color = glass.mutedInk)
                            Text(
                                text = FormatUtils.formatScheduledTime(item.scheduledAtMillis),
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.mutedInk
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.status != "SENT") {
                                    Button(onClick = { viewModel.sendScheduledNow(item.id) }) {
                                        Text("Send now")
                                    }
                                }
                                IconButton(onClick = { viewModel.cancelScheduledSms(item.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Cancel scheduled message", tint = glass.danger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BackupRestoreScreen(
    viewModel: LumiViewModel,
    onBack: () -> Unit
) {
    val glass = LocalLumiGlass.current
    var encryptBackup by remember { mutableStateOf(viewModel.isKeystoreAvailable) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri, encryptBackup)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        SubScreenTopBar("Backup & Restore", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(shape = RoundedCornerShape(24.dp), padding = PaddingValues(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = glass.success)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Encrypt with Android Keystore", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Protects exported backup using AES-256-GCM key bound to this device.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.mutedInk
                                    )
                                }
                            }
                            Switch(
                                checked = encryptBackup,
                                onCheckedChange = { encryptBackup = it },
                                enabled = viewModel.isKeystoreAvailable
                            )
                        }

                        Button(
                            onClick = { exportLauncher.launch("messages_backup.json") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_export_button")
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Local Backup")
                        }

                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_import_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Restore from Local Backup")
                        }
                    }
                }
            }

            item {
                GlassCard(shape = RoundedCornerShape(24.dp), padding = PaddingValues(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Where Your Data Lives", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "• Android Shared SMS Provider: Stores carrier SMS/MMS messages so Android and any default SMS app can access them. Messages never deletes existing messages during import.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.mutedInk
                        )
                        Text(
                            text = "• App Storage: Stores pinned states, spam rules/overrides, blocked list, preferences, scheduled tasks, and deduplicated cache inside this app on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.mutedInk
                        )
                        Text(
                            text = stringResource(R.string.carrier_sms_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.warning
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutLumiScreen(onBack: () -> Unit) {
    val glass = LocalLumiGlass.current
    val primaryInk = MaterialTheme.colorScheme.onSurface
    val secondaryInk = glass.mutedInk
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
    ) {
        SubScreenTopBar(stringResource(R.string.about_app), onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(shape = RoundedCornerShape(28.dp), padding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LumiBrandMark(size = 64.dp)
                            Settings3DAboutIcon(size = 54.dp, isDark = glass.isDark)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Messages",
                            style = MaterialTheme.typography.headlineMedium,
                            color = primaryInk
                        )
                        Text(
                            text = "Version 1.0.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryInk
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "A fast, clean Android SMS & MMS messenger designed with translucent Liquid Glass surfaces.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = secondaryInk
                        )
                    }
                }
            }
            item {
                GlassCard(shape = RoundedCornerShape(24.dp), padding = PaddingValues(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Privacy Guarantees",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = primaryInk
                        )
                        listOf(
                            "Optional online spam & link checks send only digits or domain names",
                            "SMS message bodies and contacts never leave your device",
                            "Full offline & limited-network spam protection with local caching",
                            "No cloud database, remote sync, or account registration",
                            "No advertising SDKs or analytics trackers"
                        ).forEach { line ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = glass.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = primaryInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
