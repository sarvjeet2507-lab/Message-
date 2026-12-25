package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ThemeMode
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

@Composable
fun SettingsScreen(
    viewModel: LumiViewModel,
    onOpenSpamFolder: () -> Unit,
    onOpenBlockedNumbers: () -> Unit,
    onOpenScheduled: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenRecentlyDeleted: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val conversations by viewModel.allConversations.collectAsStateWithLifecycle()
    val blocked by viewModel.blockedNumbers.collectAsStateWithLifecycle()
    val scheduled by viewModel.scheduledMessages.collectAsStateWithLifecycle()
    val recentlyDeleted by viewModel.recentlyDeleted.collectAsStateWithLifecycle()
    val simCards by viewModel.simCards.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val displayStatus by viewModel.displayStatus.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    val spamCount = conversations.count { it.isSpam }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Text(
                text = stringResource(R.string.tab_settings),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Default SMS status shortcut
        item(key = "default_sms_role") {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                padding = PaddingValues(14.dp),
                onClick = {
                    if (!permissions.isDefaultSmsApp) viewModel.openDefaultSmsPrompt()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(
                        icon = Icons.Rounded.Shield,
                        tint = if (permissions.isDefaultSmsApp) glass.success else glass.warning
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (permissions.isDefaultSmsApp) "Messages is your Default SMS App" else "Set as Default SMS App",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (permissions.isDefaultSmsApp) {
                                "Full SMS reading, sending, and delivery enabled."
                            } else {
                                stringResource(R.string.default_sms_limited_banner)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.mutedInk
                        )
                    }
                    if (!permissions.isDefaultSmsApp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = glass.mutedInk
                        )
                    }
                }
            }
        }

        // 1. Spam Protector & 2. Block Numbers
        item(key = "safety_section") {
            SectionLabel("SAFETY & FILTERING")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Shield,
                        tint = glass.danger,
                        title = "Spam Protector",
                        subtitle = "Transparent local rules detect phishing & prize lures",
                        checked = settings.spamProtectorEnabled,
                        onCheckedChange = viewModel::setSpamProtectorEnabled,
                        testTag = "settings_spam_toggle"
                    )
                    GlassDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Shield,
                        tint = glass.warning,
                        title = "Spam Folder",
                        subtitle = "$spamCount filtered conversation(s)",
                        onClick = onOpenSpamFolder,
                        testTag = "settings_spam_folder_row"
                    )
                    GlassDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Block,
                        tint = glass.danger,
                        title = "Block Numbers",
                        subtitle = "${blocked.size} blocked number(s)",
                        onClick = onOpenBlockedNumbers,
                        testTag = "settings_blocked_row"
                    )
                }
            }
        }

        // 3. Privacy & Security
        item(key = "privacy_section") {
            SectionLabel("PRIVACY & SECURITY")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Lock,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Hide message previews",
                        subtitle = "Keep SMS text hidden on lock screen notifications",
                        checked = settings.hideNotificationPreviews,
                        onCheckedChange = viewModel::setHideNotificationPreviews,
                        testTag = "settings_hide_preview_toggle"
                    )
                    GlassDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Local Keystore & SMS Security Note",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.carrier_sms_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.warning
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (viewModel.isKeystoreAvailable) {
                                "Android Keystore is available to protect local backup encryption keys."
                            } else {
                                "Hardware Keystore unavailable on this build; backups remain strictly local on-device."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.mutedInk
                        )
                    }
                }
            }
        }

        // 4. Appearance & Themes & 5. System Dark Mode
        item(key = "appearance_section") {
            SectionLabel("APPEARANCE & THEMES")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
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
                            SettingsIconBadge(
                                icon = Icons.Rounded.BrightnessAuto,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("System Dark Mode", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Follow Android display theme",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.mutedInk
                                )
                            }
                        }
                        Switch(
                            checked = settings.themeMode == ThemeMode.SYSTEM,
                            onCheckedChange = { followSystem ->
                                viewModel.setThemeMode(
                                    if (followSystem) ThemeMode.SYSTEM else ThemeMode.LIGHT
                                )
                            },
                            modifier = Modifier.testTag("settings_system_theme_toggle")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val choices = listOf(
                            Triple(ThemeMode.LIGHT, "Light", Icons.Rounded.LightMode),
                            Triple(ThemeMode.DARK, "Dark", Icons.Rounded.DarkMode),
                            Triple(ThemeMode.SYSTEM, "System", Icons.Rounded.BrightnessAuto)
                        )
                        choices.forEach { (mode, label, icon) ->
                            val selected = settings.themeMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setThemeMode(mode) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) },
                                shape = RoundedCornerShape(14.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // 6. Notification Settings
        item(key = "notifications_section") {
            SectionLabel("NOTIFICATION SETTINGS")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Notifications,
                        tint = MaterialTheme.colorScheme.secondary,
                        title = "Incoming SMS notifications",
                        subtitle = "Show alerts for new messages",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = viewModel::setNotificationsEnabled,
                        testTag = "settings_notifications_toggle"
                    )
                    GlassDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Notifications,
                        tint = glass.mutedInk,
                        title = "Notification vibration",
                        subtitle = "Vibrate gently on incoming messages",
                        checked = settings.vibrationEnabled,
                        onCheckedChange = viewModel::setVibrationEnabled,
                        testTag = "settings_vibration_toggle"
                    )
                }
            }
        }

        // 7. SIM Settings
        item(key = "sim_section") {
            SectionLabel("SIM SETTINGS")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (simCards.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(icon = Icons.Rounded.SimCard, tint = glass.mutedInk)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("No active SIM detected", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Insert a SIM card or grant Phone permission to choose a default sending SIM.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.mutedInk
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Preferred SIM for outgoing SMS",
                            style = MaterialTheme.typography.titleSmall
                        )
                        simCards.forEach { sim ->
                            val selected = settings.preferredSimId == sim.subscriptionId ||
                                (settings.preferredSimId == -1 && sim.slotIndex == 0)
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setPreferredSimId(sim.subscriptionId) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.SimCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text("${sim.displayName} • ${sim.carrierName}${sim.number?.let { " ($it)" }.orEmpty()}")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Performance, Adaptive 1-185Hz & Battery/Thermal Guard
        item(key = "performance_section") {
            SectionLabel("DISPLAY, BATTERY & PERFORMANCE")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Speed,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Adaptive 1–185 Hz refresh",
                        subtitle = "Panel: ${displayStatus.supportedModesSummary} • Target: ${displayStatus.currentTargetHz.toInt()} Hz",
                        checked = settings.adaptiveRefreshEnabled,
                        onCheckedChange = viewModel::setAdaptiveRefreshEnabled,
                        testTag = "settings_adaptive_refresh_toggle"
                    )
                    GlassDivider()
                    SettingsToggleRow(
                        icon = Icons.Rounded.Shield,
                        tint = glass.success,
                        title = "Thermal & battery guard",
                        subtitle = when {
                            displayStatus.isThermalThrottling -> "Device warm — capped at 60 Hz to prevent heating"
                            displayStatus.isBatterySaverActive -> "Battery Saver active — capped at 60 Hz"
                            else -> "Optimal • Zero background polling, idle drops to min Hz"
                        },
                        checked = settings.ecoThermalGuardEnabled,
                        onCheckedChange = viewModel::setEcoThermalGuardEnabled,
                        testTag = "settings_thermal_guard_toggle"
                    )
                }
            }
        }

        // 8. Backup & Restore, Scheduled SMS & Recently Deleted
        item(key = "storage_section") {
            SectionLabel("STORAGE, BACKUP & SCHEDULING")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Rounded.DeleteOutline,
                        tint = glass.danger,
                        title = stringResource(R.string.recently_deleted),
                        subtitle = "${recentlyDeleted.size} item(s) • Deleted after 60 days",
                        onClick = onOpenRecentlyDeleted,
                        testTag = "settings_recently_deleted_row"
                    )
                    GlassDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Backup,
                        tint = glass.success,
                        title = "Backup & Restore",
                        subtitle = "User-initiated encrypted backup",
                        onClick = onOpenBackupRestore,
                        testTag = "settings_backup_row"
                    )
                    GlassDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Schedule,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Scheduled Messages",
                        subtitle = "${scheduled.size} local task(s)",
                        onClick = onOpenScheduled,
                        testTag = "settings_scheduled_row"
                    )
                }
            }
        }

        // 9. About Messages
        item(key = "about_section") {
            SectionLabel("ABOUT")
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    tint = MaterialTheme.colorScheme.primary,
                    title = stringResource(R.string.about_app),
                    subtitle = "Version 1.0.0 • Zero ads • Zero analytics",
                    onClick = onOpenAbout,
                    testTag = "settings_about_row"
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = LocalLumiGlass.current.mutedInk,
        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val glass = LocalLumiGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon, tint = tint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = glass.mutedInk)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = glass.mutedInk
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val glass = LocalLumiGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon, tint = tint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = glass.mutedInk)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun GlassDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = LocalLumiGlass.current.borderBottom.copy(alpha = 0.55f)
    )
}
