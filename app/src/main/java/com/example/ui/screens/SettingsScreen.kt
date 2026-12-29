package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import android.os.Build
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.rounded.Wallpaper
import com.example.R
import com.example.sms.NotificationHelper
import com.example.data.model.AppWallpaper
import com.example.data.model.DarkModeLevel
import com.example.data.model.SwipeAction
import com.example.data.model.ThemeMode
import com.example.data.model.WallpaperCategory
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.SolidColor
import com.example.core.LookupSource
import com.example.core.NetworkStatus
import com.example.core.PhoneIntelligenceResult
import com.example.core.PhoneNumberUtils
import com.example.core.PhoneOriginLookup
import com.example.ui.components.GlassCard
import com.example.ui.components.LumiBrandMark
import com.example.ui.components.Settings3DAboutIcon
import com.example.ui.components.Settings3DAppearanceIcon
import com.example.ui.components.Settings3DDefaultSmsIcon
import com.example.ui.components.Settings3DMessagingIcon
import com.example.ui.components.Settings3DNotificationsIcon
import com.example.ui.components.Settings3DOriginLookupIcon
import com.example.ui.components.Settings3DPrivacyIcon
import com.example.ui.components.Settings3DStorageIcon
import com.example.ui.components.Settings3DThemesIcon
import com.example.ui.components.frostedPanelBorderBrush
import com.example.ui.components.frostedPanelFillBrush
import com.example.ui.components.wallpaperGalleryItems
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class SettingsCategory(val title: String) {
    MESSAGING("Messaging & SIM"),
    THEMES("Themes & Wallpapers"),
    APPEARANCE("Display & Icon"),
    NOTIFICATIONS("Notifications"),
    PRIVACY("Privacy & Safety"),
    STORAGE("Storage & Data")
}

@Composable
fun SettingsScreen(
    viewModel: LumiViewModel,
    onOpenSpamFolder: () -> Unit,
    onOpenBlockedNumbers: () -> Unit,
    onOpenScheduled: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenRecentlyDeleted: () -> Unit,
    onOpenArchived: () -> Unit,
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
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val glass = LocalLumiGlass.current

    var activeCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedWallpaperCategory by rememberSaveable { mutableStateOf(WallpaperCategory.ALL) }
    val activeCategory = activeCategoryName?.let { name ->
        runCatching { SettingsCategory.valueOf(name) }.getOrNull()
    }

    val spamCount = remember(conversations) { conversations.count { it.isSpam } }
    val archivedCount = remember(conversations) { conversations.count { it.isArchived && !it.isBlocked } }

    BackHandler(enabled = activeCategory != null) {
        activeCategoryName = null
    }

    AnimatedContent(
        targetState = activeCategory,
        transitionSpec = {
            if (targetState != null && initialState == null) {
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut())
            } else {
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        label = "settings_category_nav"
    ) { category ->
        if (category == null) {
            // Main Settings Category Hub
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "header") {
                        Text(
                            text = stringResource(R.string.tab_settings),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Text(
                            text = "Organized by category for quick control",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.mutedInk,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    // Default SMS App status banner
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
                                Settings3DDefaultSmsIcon(
                                    isDefault = permissions.isDefaultSmsApp,
                                    isDark = glass.isDark
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (permissions.isDefaultSmsApp) "Messages is your Default SMS App" else "Set as Default SMS App",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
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

                    // Category cards
                    item(key = "categories_group") {
                        SectionLabel("CATEGORIES")
                        GlassCard(
                            shape = RoundedCornerShape(26.dp),
                            padding = PaddingValues(0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                val simLabel = when {
                                    simCards.isEmpty() -> "No SIM detected"
                                    simCards.size == 1 -> simCards.first().displayName
                                    else -> "${simCards.size} SIMs"
                                }
                                SettingsNavRow(
                                    icon = Icons.Rounded.SimCard,
                                    tint = Color(0xFF2563EB),
                                    secondaryTint = Color(0xFF38BDF8),
                                    title = SettingsCategory.MESSAGING.title,
                                    subtitle = "$simLabel • ${scheduled.size} scheduled",
                                    onClick = { activeCategoryName = SettingsCategory.MESSAGING.name },
                                    testTag = "settings_category_messaging",
                                    leadingBadge = { Settings3DMessagingIcon(isDark = glass.isDark) }
                                )
                                GlassDivider()

                                val themeLabel = when (settings.themeMode) {
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.DARK -> "Dark • ${settings.darkModeLevel.label}"
                                    ThemeMode.SYSTEM -> "System"
                                }
                                val activeWallpaper = AppWallpaper.fromId(settings.wallpaperId)
                                SettingsNavRow(
                                    icon = Icons.Rounded.Wallpaper,
                                    tint = Color(0xFF7C3AED),
                                    secondaryTint = Color(0xFFEC4899),
                                    title = SettingsCategory.THEMES.title,
                                    subtitle = "$themeLabel • ${activeWallpaper.title} (${AppWallpaper.entries.size} themes)",
                                    onClick = { activeCategoryName = SettingsCategory.THEMES.name },
                                    testTag = "settings_category_themes",
                                    leadingBadge = { Settings3DThemesIcon(isDark = glass.isDark) }
                                )
                                GlassDivider()

                                SettingsNavRow(
                                    icon = Icons.Rounded.Palette,
                                    tint = Color(0xFF06B6D4),
                                    secondaryTint = Color(0xFF34D399),
                                    title = SettingsCategory.APPEARANCE.title,
                                    subtitle = "${displayStatus.currentTargetHz.toInt()} Hz target • Header icon",
                                    onClick = { activeCategoryName = SettingsCategory.APPEARANCE.name },
                                    testTag = "settings_category_appearance",
                                    leadingBadge = { Settings3DAppearanceIcon(isDark = glass.isDark) }
                                )
                                GlassDivider()

                                val notifSummary = when {
                                    !settings.notificationsEnabled -> "Muted"
                                    settings.hideNotificationPreviews -> "Alerts on • Previews hidden"
                                    settings.vibrationEnabled -> "Alerts on • Vibration on"
                                    else -> "Alerts on • Vibration off"
                                }
                                SettingsNavRow(
                                    icon = Icons.Rounded.Notifications,
                                    tint = Color(0xFFF97316),
                                    secondaryTint = Color(0xFFFACC15),
                                    title = SettingsCategory.NOTIFICATIONS.title,
                                    subtitle = notifSummary,
                                    onClick = { activeCategoryName = SettingsCategory.NOTIFICATIONS.name },
                                    testTag = "settings_category_notifications",
                                    leadingBadge = { Settings3DNotificationsIcon(isDark = glass.isDark) }
                                )
                                GlassDivider()

                                SettingsNavRow(
                                    icon = Icons.Rounded.Shield,
                                    tint = Color(0xFFE11D48),
                                    secondaryTint = Color(0xFFFB7185),
                                    title = SettingsCategory.PRIVACY.title,
                                    subtitle = "$spamCount spam • ${blocked.size} blocked",
                                    onClick = { activeCategoryName = SettingsCategory.PRIVACY.name },
                                    testTag = "settings_category_privacy",
                                    leadingBadge = { Settings3DPrivacyIcon(isDark = glass.isDark) }
                                )
                                GlassDivider()

                                SettingsNavRow(
                                    icon = Icons.Rounded.Storage,
                                    tint = Color(0xFF059669),
                                    secondaryTint = Color(0xFF2DD4BF),
                                    title = SettingsCategory.STORAGE.title,
                                    subtitle = "${recentlyDeleted.size} deleted • Backup & manual sync",
                                    onClick = { activeCategoryName = SettingsCategory.STORAGE.name },
                                    testTag = "settings_category_storage",
                                    leadingBadge = { Settings3DStorageIcon(isDark = glass.isDark) }
                                )
                            }
                        }
                    }

                    // About
                    item(key = "about_section") {
                        SectionLabel("APP")
                        GlassCard(
                            shape = RoundedCornerShape(24.dp),
                            padding = PaddingValues(0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SettingsNavRow(
                                icon = Icons.Rounded.Info,
                                tint = Color(0xFF6366F1),
                                secondaryTint = Color(0xFF38BDF8),
                                title = stringResource(R.string.about_app),
                                subtitle = "Version 1.0.0 • Zero ads • Zero analytics",
                                onClick = onOpenAbout,
                                testTag = "settings_about_row",
                                leadingBadge = { Settings3DAboutIcon(isDark = glass.isDark) }
                            )
                        }
                    }
                }
            }
        } else {
            // Dedicated Category Detail Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                GlassCard(
                    strong = true,
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    padding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { activeCategoryName = null },
                            modifier = Modifier.testTag("settings_category_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Settings",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 14.dp, bottom = 128.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (category) {
                            SettingsCategory.MESSAGING -> {
                                item(key = "cat_sim") {
                                    SectionLabel("SIM CARD PREFERENCE")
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
                                                    Text(
                                                        "No active SIM detected",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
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
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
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
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            containerColor = glass.glassFillSubtle,
                                                            labelColor = MaterialTheme.colorScheme.onSurface,
                                                            iconColor = glass.mutedInk,
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.16f),
                                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                                                        ),
                                                        border = FilterChipDefaults.filterChipBorder(
                                                            enabled = true,
                                                            selected = selected,
                                                            borderColor = glass.borderTop.copy(alpha = 0.65f),
                                                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                                        ),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "cat_scheduling") {
                                    SectionLabel("MESSAGING TOOLS")
                                    GlassCard(
                                        shape = RoundedCornerShape(24.dp),
                                        padding = PaddingValues(0.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            SettingsNavRow(
                                                icon = Icons.Rounded.Archive,
                                                tint = Color(0xFF14B8A6),
                                                title = "Archived Messages",
                                                subtitle = "$archivedCount archived conversation(s)",
                                                onClick = onOpenArchived,
                                                testTag = "settings_archived_row"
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

                                item(key = "cat_swipe_gestures") {
                                    SectionLabel("SWIPE GESTURES")
                                    val panelFill = frostedPanelFillBrush()
                                    val panelBorder = frostedPanelBorderBrush()
                                    val cardShape = RoundedCornerShape(24.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(cardShape)
                                            .background(panelFill)
                                            .border(1.1.dp, panelBorder, cardShape)
                                            .padding(16.dp)
                                            .testTag("settings_swipe_gestures_card")
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                SettingsIconBadge(
                                                    icon = Icons.Rounded.Swipe,
                                                    tint = Color(0xFF14B8A6)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "Swipe Left & Right Actions",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Choose what swiping a message or chat does",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = glass.mutedInk
                                                    )
                                                }
                                            }
                                            SwipeGesturePickerRow(
                                                title = "Swipe Left",
                                                selected = settings.swipeLeftAction,
                                                onSelect = viewModel::setSwipeLeftAction,
                                                testTagPrefix = "swipe_left"
                                            )
                                            GlassDivider()
                                            SwipeGesturePickerRow(
                                                title = "Swipe Right",
                                                selected = settings.swipeRightAction,
                                                onSelect = viewModel::setSwipeRightAction,
                                                testTagPrefix = "swipe_right"
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsCategory.THEMES -> {
                                item(key = "cat_themes_mode") {
                                    SectionLabel("THEME MODE")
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
                                                        Text(
                                                            "System Dark Mode",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            if (settings.themeMode == ThemeMode.DARK) {
                                                                "${settings.darkModeLevel.label} dark mode active"
                                                            } else {
                                                                "Follow Android display theme"
                                                            },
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
                                                    val bgColor = when {
                                                        selected && glass.isDark -> glass.glassFillStrong
                                                        selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                        else -> glass.glassFillSubtle
                                                    }
                                                    val borderColor = when {
                                                        selected && glass.isDark -> glass.borderTop
                                                        selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                                        else -> glass.borderTop.copy(alpha = 0.65f)
                                                    }
                                                    val contentColor = when {
                                                        selected && glass.isDark -> MaterialTheme.colorScheme.onSurface
                                                        selected -> MaterialTheme.colorScheme.primary
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                    Surface(
                                                        onClick = { viewModel.setThemeMode(mode) },
                                                        shape = RoundedCornerShape(16.dp),
                                                        color = bgColor,
                                                        border = BorderStroke(1.dp, borderColor),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("theme_mode_${mode.name.lowercase()}")
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = icon,
                                                                contentDescription = null,
                                                                tint = if (selected) contentColor else glass.mutedInk,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Text(
                                                                text = label,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = contentColor,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            if (settings.themeMode == ThemeMode.DARK) {
                                                GlassDivider()

                                                Column(
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.testTag("dark_mode_level_section")
                                                ) {
                                                    Text(
                                                        text = "DARK MODE LEVEL",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = glass.mutedInk
                                                    )
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        DarkModeLevel.entries.forEach { level ->
                                                            val selected = settings.darkModeLevel == level
                                                            val swatchColor = when (level) {
                                                                DarkModeLevel.LOW -> Color(0xFF181B22)
                                                                DarkModeLevel.MEDIUM -> Color(0xFF0E1014)
                                                                DarkModeLevel.HIGH -> Color(0xFF020203)
                                                            }
                                                            val bgColor = when {
                                                                selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                                                                else -> glass.glassFillSubtle
                                                            }
                                                            val borderColor = when {
                                                                selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                                                else -> glass.borderTop.copy(alpha = 0.65f)
                                                            }
                                                            val labelColor = if (selected) {
                                                                MaterialTheme.colorScheme.primary
                                                            } else {
                                                                MaterialTheme.colorScheme.onSurface
                                                            }
                                                            Surface(
                                                                onClick = { viewModel.setDarkModeLevel(level) },
                                                                shape = RoundedCornerShape(16.dp),
                                                                color = bgColor,
                                                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .heightIn(min = 48.dp)
                                                                    .testTag("dark_level_${level.name.lowercase()}")
                                                            ) {
                                                                Column(
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(18.dp)
                                                                            .clip(CircleShape)
                                                                            .background(swatchColor)
                                                                            .border(
                                                                                width = 1.dp,
                                                                                color = if (selected) {
                                                                                    MaterialTheme.colorScheme.primary
                                                                                } else {
                                                                                    Color(0xFF3E485E)
                                                                                },
                                                                                shape = CircleShape
                                                                            )
                                                                    )
                                                                    Text(
                                                                        text = "Level ${level.levelNumber}",
                                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                                            fontWeight = FontWeight.Bold
                                                                        ),
                                                                        color = labelColor,
                                                                        maxLines = 1
                                                                    )
                                                                    Text(
                                                                        text = level.shortLabel,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = if (selected) labelColor else glass.mutedInk,
                                                                        maxLines = 1
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                wallpaperGalleryItems(
                                    selectedCategory = selectedWallpaperCategory,
                                    onSelectCategory = { selectedWallpaperCategory = it },
                                    selectedWallpaperId = settings.wallpaperId,
                                    onSelectWallpaper = { wp ->
                                        viewModel.setWallpaper(wp.id)
                                    }
                                )
                            }

                            SettingsCategory.APPEARANCE -> {
                                item(key = "cat_display_perf") {
                                    SectionLabel("DISPLAY & PERFORMANCE")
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

                                item(key = "cat_header_icon") {
                                    SectionLabel("APP HEADER ICON")
                                    GlassCard(
                                        shape = RoundedCornerShape(24.dp),
                                        padding = PaddingValues(16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                LumiBrandMark(
                                                    size = 38.dp,
                                                    usePhoneDefaultIcon = settings.usePhoneDefaultHeaderIcon
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "Use phone default SMS icon",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Show your phone's default messaging app icon next to Messages",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = glass.mutedInk
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Switch(
                                                checked = settings.usePhoneDefaultHeaderIcon,
                                                onCheckedChange = viewModel::setUsePhoneDefaultHeaderIcon,
                                                modifier = Modifier.testTag("settings_phone_default_icon_toggle")
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsCategory.NOTIFICATIONS -> {
                                item(key = "cat_notif_ringtone") {
                                    val context = LocalContext.current
                                    var activePreviewRingtone by remember { mutableStateOf<Ringtone?>(null) }
                                    var isPlayingPreview by remember { mutableStateOf(false) }

                                    DisposableEffect(Unit) {
                                        onDispose {
                                            runCatching { activePreviewRingtone?.stop() }
                                            activePreviewRingtone = null
                                            isPlayingPreview = false
                                        }
                                    }

                                    val ringtonePickerLauncher = rememberLauncherForActivityResult(
                                        contract = ActivityResultContracts.StartActivityForResult()
                                    ) { result ->
                                        if (result.resultCode == Activity.RESULT_OK) {
                                            @Suppress("DEPRECATION")
                                            val pickedUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                result.data?.getParcelableExtra(
                                                    RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                                                    Uri::class.java
                                                )
                                            } else {
                                                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                                            }
                                            if (pickedUri == null) {
                                                viewModel.setNotificationRingtone(
                                                    NotificationHelper.RINGTONE_SILENT,
                                                    "Silent"
                                                )
                                            } else {
                                                val title = runCatching {
                                                    RingtoneManager.getRingtone(context, pickedUri)?.getTitle(context)
                                                }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Custom Ringtone"
                                                viewModel.setNotificationRingtone(pickedUri.toString(), title)
                                            }
                                        }
                                    }

                                    val isDefaultTone = settings.notificationRingtoneUri.isBlank()
                                    val isSystemTone = settings.notificationRingtoneUri == NotificationHelper.RINGTONE_SYSTEM_DEFAULT
                                    val isSilentTone = settings.notificationRingtoneUri == NotificationHelper.RINGTONE_SILENT

                                    val panelFill = frostedPanelFillBrush()
                                    val panelBorder = frostedPanelBorderBrush()
                                    val cardShape = RoundedCornerShape(24.dp)

                                    SectionLabel("NOTIFICATION RINGTONE")
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(
                                                elevation = if (glass.isDark) 10.dp else 8.dp,
                                                shape = cardShape,
                                                ambientColor = if (glass.isDark) Color(0x66000000) else Color(0x181D4E89),
                                                spotColor = if (glass.isDark) Color(0x44000000) else Color(0x141D4E89)
                                            )
                                            .clip(cardShape)
                                            .background(panelFill)
                                            .border(1.1.dp, panelBorder, cardShape)
                                            .padding(16.dp)
                                            .testTag("settings_ringtone_card")
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SettingsIconBadge(
                                                    icon = if (isSilentTone) Icons.Rounded.VolumeOff else Icons.Rounded.MusicNote,
                                                    tint = if (isSilentTone) glass.mutedInk else Color(0xFF0EA5E9),
                                                    secondaryTint = Color(0xFF6366F1)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = settings.notificationRingtoneName.ifBlank {
                                                            NotificationHelper.DEFAULT_RINGTONE_LABEL
                                                        },
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = when {
                                                            isDefaultTone -> "Default app notification tone"
                                                            isSystemTone -> "Phone default notification sound"
                                                            isSilentTone -> "Notifications play no sound"
                                                            else -> "Custom notification sound"
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = glass.mutedInk
                                                    )
                                                }
                                                if (!isSilentTone) {
                                                    IconButton(
                                                        onClick = {
                                                            if (isPlayingPreview) {
                                                                runCatching { activePreviewRingtone?.stop() }
                                                                activePreviewRingtone = null
                                                                isPlayingPreview = false
                                                            } else {
                                                                val uri = NotificationHelper.resolveRingtoneUri(
                                                                    context,
                                                                    settings.notificationRingtoneUri
                                                                )
                                                                if (uri != null) {
                                                                    runCatching {
                                                                        activePreviewRingtone?.stop()
                                                                        val ringtone = RingtoneManager.getRingtone(context, uri)
                                                                        if (ringtone != null) {
                                                                            ringtone.play()
                                                                            activePreviewRingtone = ringtone
                                                                            isPlayingPreview = true
                                                                        } else {
                                                                            isPlayingPreview = false
                                                                            viewModel.emitMessage("Unable to preview ringtone on this device.")
                                                                        }
                                                                    }.onFailure {
                                                                        isPlayingPreview = false
                                                                        viewModel.emitMessage("Unable to preview ringtone on this device.")
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.testTag("settings_ringtone_preview_button")
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(36.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.14f))
                                                                .border(
                                                                    1.dp,
                                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.48f),
                                                                    CircleShape
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = if (isPlayingPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                                contentDescription = if (isPlayingPreview) "Stop preview" else "Preview ringtone",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                val options = listOf(
                                                    Triple(
                                                        "",
                                                        NotificationHelper.DEFAULT_RINGTONE_LABEL,
                                                        isDefaultTone
                                                    ),
                                                    Triple(
                                                        NotificationHelper.RINGTONE_SYSTEM_DEFAULT,
                                                        "Phone Default",
                                                        isSystemTone
                                                    ),
                                                    Triple(
                                                        NotificationHelper.RINGTONE_SILENT,
                                                        "Silent",
                                                        isSilentTone
                                                    )
                                                )
                                                options.forEach { (uriVal, label, selected) ->
                                                    val accent = MaterialTheme.colorScheme.primary
                                                    Surface(
                                                        onClick = {
                                                            runCatching { activePreviewRingtone?.stop() }
                                                            isPlayingPreview = false
                                                            viewModel.setNotificationRingtone(uriVal, label)
                                                        },
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = if (selected) {
                                                            accent.copy(alpha = if (glass.isDark) 0.24f else 0.14f)
                                                        } else {
                                                            glass.glassFillSubtle
                                                        },
                                                        border = BorderStroke(
                                                            width = if (selected) 1.4.dp else 1.dp,
                                                            color = if (selected) accent.copy(alpha = 0.72f) else glass.borderTop.copy(alpha = 0.6f)
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag(
                                                                when (uriVal) {
                                                                    "" -> "ringtone_option_default"
                                                                    NotificationHelper.RINGTONE_SYSTEM_DEFAULT -> "ringtone_option_system"
                                                                    else -> "ringtone_option_silent"
                                                                }
                                                            )
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                                                        ) {
                                                            Text(
                                                                text = if (uriVal == "") "Default Tone" else label,
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                                ),
                                                                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Surface(
                                                onClick = {
                                                    runCatching { activePreviewRingtone?.stop() }
                                                    isPlayingPreview = false
                                                    val existingUri = NotificationHelper.resolveRingtoneUri(
                                                        context,
                                                        settings.notificationRingtoneUri
                                                    )
                                                    val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose Notification Ringtone")
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                                        putExtra(
                                                            RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,
                                                            NotificationHelper.getDefaultRingtoneUri(context)
                                                        )
                                                        if (existingUri != null) {
                                                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                                        }
                                                    }
                                                    runCatching {
                                                        ringtonePickerLauncher.launch(pickerIntent)
                                                    }.onFailure {
                                                        viewModel.emitMessage("No system ringtone picker available on this device.")
                                                    }
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = glass.glassFillSubtle,
                                                border = BorderStroke(1.dp, glass.borderTop.copy(alpha = 0.7f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("settings_ringtone_browse_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.MusicNote,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Choose Another Notification Sound",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "cat_notifs") {
                                    val context = LocalContext.current
                                    SectionLabel("ALERT PREFERENCES")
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
                                            GlassDivider()
                                            SettingsToggleRow(
                                                icon = Icons.Rounded.Lock,
                                                tint = MaterialTheme.colorScheme.primary,
                                                title = "Hide message previews",
                                                subtitle = "Show a clean \"New message\" card on lock screen",
                                                checked = settings.hideNotificationPreviews,
                                                onCheckedChange = viewModel::setHideNotificationPreviews,
                                                testTag = "settings_hide_preview_toggle"
                                            )
                                            GlassDivider()
                                            SettingsNavRow(
                                                icon = Icons.Rounded.Notifications,
                                                tint = glass.success,
                                                title = "Lock screen & banner settings",
                                                subtitle = "Configure pop-up banners, sound, badges & lock screen display",
                                                onClick = {
                                                    runCatching {
                                                        context.startActivity(
                                                            NotificationHelper.createAppNotificationSettingsIntent(context)
                                                        )
                                                    }.onFailure {
                                                        viewModel.emitMessage("Unable to open system notification settings.")
                                                    }
                                                },
                                                testTag = "settings_system_notifications_row"
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsCategory.PRIVACY -> {
                                item(key = "cat_safety") {
                                    SectionLabel("SPAM & BLOCKING")
                                    val panelFill = frostedPanelFillBrush()
                                    val panelBorder = frostedPanelBorderBrush()
                                    val shape = RoundedCornerShape(24.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(shape)
                                            .background(panelFill)
                                            .border(1.1.dp, panelBorder, shape)
                                    ) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .background(if (glass.isDark) Color(0x161E293B) else Color(0x22E0EEFF))
                                                    .blur(20.dp)
                                            )
                                        }
                                        Column {
                                            SettingsToggleRow(
                                                icon = Icons.Rounded.Shield,
                                                tint = glass.danger,
                                                title = "Spam Protector",
                                                subtitle = "Automatically detects phishing, .apk, remote-access, e-challan, task scams & 140-series spam",
                                                checked = settings.spamProtectorEnabled,
                                                onCheckedChange = viewModel::setSpamProtectorEnabled,
                                                testTag = "settings_spam_toggle"
                                            )
                                            GlassDivider()
                                            SettingsToggleRow(
                                                icon = Icons.Rounded.Block,
                                                tint = glass.danger,
                                                title = "Auto-Block Detected Spam",
                                                subtitle = if (settings.autoBlockSpamEnabled) {
                                                    "Active • Automatically blocks spam senders & silences alerts"
                                                } else {
                                                    "Off • Detected spam is moved to Inbox/Spam without blocking"
                                                },
                                                checked = settings.autoBlockSpamEnabled,
                                                onCheckedChange = viewModel::setAutoBlockSpamEnabled,
                                                testTag = "settings_auto_block_spam_toggle"
                                            )
                                            GlassDivider()
                                            SettingsToggleRow(
                                                icon = if (settings.showSpamMessages) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                tint = glass.warning,
                                                title = "Show spam SMS & messages",
                                                subtitle = if (settings.showSpamMessages) {
                                                    "Spam banner & filtered messages are visible in Inbox"
                                                } else {
                                                    "All detected spam SMS & alerts are hidden from Inbox"
                                                },
                                                checked = settings.showSpamMessages,
                                                onCheckedChange = viewModel::setShowSpamMessages,
                                                testTag = "settings_show_spam_toggle"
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
                                            GlassDivider()
                                            Text(
                                                text = "Note: On-device & online rules automatically catch and block known spam patterns immediately, while brand-new unknown scams can always be blocked manually.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = glass.mutedInk,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                            )
                                        }
                                    }
                                }

                                item(key = "cat_origin_lookup") {
                                    var lookupInput by rememberSaveable { mutableStateOf("") }
                                    val contactsList by viewModel.contacts.collectAsStateWithLifecycle()
                                    val scope = rememberCoroutineScope()
                                    var networkStatus by remember { mutableStateOf(viewModel.getNetworkStatus()) }
                                    var isCheckingOnline by remember { mutableStateOf(false) }
                                    var intelResult by remember { mutableStateOf<PhoneIntelligenceResult?>(null) }

                                    val savedMatch = remember(lookupInput, contactsList) {
                                        if (lookupInput.isBlank()) null
                                        else {
                                            val normalized = PhoneNumberUtils.normalizeKey(lookupInput)
                                            contactsList.firstOrNull { c -> c.normalizedKey == normalized }
                                        }
                                    }

                                    // Instant offline lookup + debounced online reputation check
                                    LaunchedEffect(lookupInput, savedMatch?.displayName) {
                                        networkStatus = viewModel.getNetworkStatus()
                                        if (lookupInput.isBlank()) {
                                            intelResult = null
                                            isCheckingOnline = false
                                            return@LaunchedEffect
                                        }
                                        val offlineOrigin = PhoneOriginLookup.lookup(lookupInput, savedMatch != null)
                                        val offlineSource = if (networkStatus == NetworkStatus.LIMITED) {
                                            LookupSource.LIMITED_FALLBACK
                                        } else {
                                            LookupSource.OFFLINE_RULES
                                        }
                                        intelResult = PhoneIntelligenceResult(
                                            query = lookupInput.trim(),
                                            origin = offlineOrigin,
                                            savedContactName = savedMatch?.displayName,
                                            isSpam = false,
                                            spamScore = 0,
                                            spamReasons = emptyList(),
                                            source = offlineSource,
                                            networkStatus = networkStatus,
                                            checkedAtMillis = System.currentTimeMillis()
                                        )
                                        delay(480L)
                                        isCheckingOnline = true
                                        val full = viewModel.lookupPhoneIntelligence(
                                            rawAddress = lookupInput,
                                            savedContactName = savedMatch?.displayName,
                                            forceRefresh = false
                                        )
                                        networkStatus = full.networkStatus
                                        intelResult = full
                                        isCheckingOnline = false
                                    }

                                    val statusColor = when (networkStatus) {
                                        NetworkStatus.ONLINE -> glass.success
                                        NetworkStatus.LIMITED -> glass.warning
                                        NetworkStatus.OFFLINE -> glass.mutedInk
                                    }

                                    SectionLabel("UNKNOWN NUMBER & SPAM DETECTION")
                                    val panelFill = frostedPanelFillBrush()
                                    val panelBorder = frostedPanelBorderBrush()
                                    val shape = RoundedCornerShape(24.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(shape)
                                            .background(panelFill)
                                            .border(1.1.dp, panelBorder, shape)
                                            .padding(16.dp)
                                            .testTag("settings_caller_origin_card")
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Settings3DOriginLookupIcon(isDark = glass.isDark)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Caller Origin & Spam Check",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Online reputation with cached & offline fallback",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = glass.mutedInk
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(statusColor.copy(alpha = if (glass.isDark) 0.22f else 0.14f))
                                                        .border(
                                                            1.dp,
                                                            statusColor.copy(alpha = 0.45f),
                                                            RoundedCornerShape(999.dp)
                                                        )
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (networkStatus == NetworkStatus.OFFLINE) {
                                                            Icons.Rounded.WifiOff
                                                        } else {
                                                            Icons.Rounded.Wifi
                                                        },
                                                        contentDescription = null,
                                                        tint = statusColor,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = networkStatus.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = statusColor
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(glass.glassFillSubtle)
                                                    .border(1.dp, glass.borderTop.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Search,
                                                    contentDescription = null,
                                                    tint = glass.mutedInk,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(modifier = Modifier.weight(1f)) {
                                                    if (lookupInput.isEmpty()) {
                                                        Text(
                                                            text = "Enter +91 22 4000 1234, +1 415..., VM-HDFCBK",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.mutedInk,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    BasicTextField(
                                                        value = lookupInput,
                                                        onValueChange = { lookupInput = it },
                                                        singleLine = true,
                                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        ),
                                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("caller_origin_input")
                                                    )
                                                }
                                                if (lookupInput.isNotBlank()) {
                                                    IconButton(
                                                        onClick = {
                                                            scope.launch {
                                                                isCheckingOnline = true
                                                                val refreshed = viewModel.lookupPhoneIntelligence(
                                                                    rawAddress = lookupInput,
                                                                    savedContactName = savedMatch?.displayName,
                                                                    forceRefresh = true
                                                                )
                                                                networkStatus = refreshed.networkStatus
                                                                intelResult = refreshed
                                                                isCheckingOnline = false
                                                            }
                                                        },
                                                        modifier = Modifier.testTag("caller_origin_verify_button")
                                                    ) {
                                                        if (isCheckingOnline) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(18.dp),
                                                                strokeWidth = 2.dp,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Refresh,
                                                                contentDescription = "Verify number online",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            intelResult?.let { result ->
                                                val info = result.origin
                                                val displayEntityName = result.savedContactName
                                                    ?: info.entityName
                                                    ?: info.senderKind
                                                val categoryLabel = when {
                                                    result.savedContactName != null -> "Saved Contact"
                                                    !info.entityCategory.isNullOrBlank() -> info.entityCategory
                                                    else -> info.senderKind
                                                }
                                                val accent = when {
                                                    result.isSpam -> glass.danger
                                                    result.source == LookupSource.ONLINE_VERIFIED -> glass.success
                                                    result.source == LookupSource.CACHED_OFFLINE -> Color(0xFF0EA5E9)
                                                    result.source == LookupSource.LIMITED_FALLBACK -> glass.warning
                                                    else -> MaterialTheme.colorScheme.primary
                                                }
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(accent.copy(alpha = if (glass.isDark) 0.16f else 0.09f))
                                                        .border(
                                                            1.dp,
                                                            accent.copy(alpha = 0.34f),
                                                            RoundedCornerShape(16.dp)
                                                        )
                                                        .padding(12.dp)
                                                        .testTag("caller_origin_result"),
                                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = "${info.flagEmoji}  $displayEntityName",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = when {
                                                                result.isSpam -> "Spam Reported"
                                                                result.savedContactName != null -> "Saved"
                                                                else -> "Not Reported"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = accent
                                                        )
                                                    }
                                                    Row(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(999.dp))
                                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.20f else 0.12f))
                                                            .border(
                                                                1.dp,
                                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.36f),
                                                                RoundedCornerShape(999.dp)
                                                            )
                                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Category: $categoryLabel",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                    if (result.savedContactName == null && info.entityName == null && categoryLabel == "Individual") {
                                                        Text(
                                                            text = "SIM Registered Owner: Not publicly accessible (protected by carrier KYC privacy).",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.warning
                                                        )
                                                        Text(
                                                            text = "No public business listing found for this personal number.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.mutedInk
                                                        )
                                                    } else if (result.savedContactName != null) {
                                                        Text(
                                                            text = "Saved Contact: ${result.savedContactName}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.success
                                                        )
                                                    } else if (!info.entityName.isNullOrBlank()) {
                                                        Text(
                                                            text = "Verified Business / Service: ${info.entityName}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.success
                                                        )
                                                    }
                                                    Text(
                                                        text = "Country: ${info.countryName}${info.callingCode?.let { " ($it)" }.orEmpty()}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (!info.stateOrRegion.isNullOrBlank()) {
                                                        Text(
                                                            text = "State / Region: ${info.stateOrRegion}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.mutedInk
                                                        )
                                                    }
                                                    Text(
                                                        text = "Source: ${result.source.label}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = accent
                                                    )
                                                    if (!result.onlineStatusDetail.isNullOrBlank()) {
                                                        Text(
                                                            text = result.onlineStatusDetail,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = glass.mutedInk
                                                        )
                                                    }
                                                    if (result.spamReasons.isNotEmpty()) {
                                                        result.spamReasons.forEach { reason ->
                                                            Text(
                                                                text = "• $reason",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = glass.danger
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = "Privacy: only digits checked online; SMS bodies never leave your device.",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = glass.mutedInk
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "cat_security_note") {
                                    SectionLabel("SECURITY NOTE")
                                    val panelFill = frostedPanelFillBrush()
                                    val panelBorder = frostedPanelBorderBrush()
                                    val shape = RoundedCornerShape(24.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(shape)
                                            .background(panelFill)
                                            .border(1.1.dp, panelBorder, shape)
                                            .padding(16.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "Local Keystore & SMS Security Note",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = stringResource(R.string.carrier_sms_disclaimer),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = glass.warning
                                            )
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

                            SettingsCategory.STORAGE -> {
                                item(key = "cat_storage") {
                                    SectionLabel("DATA & RECOVERY")
                                    GlassCard(
                                        shape = RoundedCornerShape(24.dp),
                                        padding = PaddingValues(0.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            SettingsNavRow(
                                                icon = Icons.Rounded.Archive,
                                                tint = Color(0xFF14B8A6),
                                                title = "Archived Messages",
                                                subtitle = "$archivedCount archived conversation(s)",
                                                onClick = onOpenArchived,
                                                testTag = "settings_storage_archived_row"
                                            )
                                            GlassDivider()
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
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(enabled = !isSyncing) {
                                                        viewModel.syncSmsFromProvider(
                                                            markInitialComplete = true,
                                                            showSuccessMessage = true
                                                        )
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                                    .testTag("settings_manual_sync_row"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SettingsIconBadge(
                                                    icon = Icons.Rounded.Sync,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Sync from Default SMS App",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = if (isSyncing) {
                                                            "Syncing messages now..."
                                                        } else {
                                                            "Manual only — never runs automatically on app open"
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = glass.mutedInk
                                                    )
                                                }
                                                if (isSyncing) {
                                                    CircularProgressIndicator(
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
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
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = LocalLumiGlass.current.mutedInk,
        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color,
    secondaryTint: Color = tint
) {
    val glass = LocalLumiGlass.current
    val shape = RoundedCornerShape(14.dp)
    val shadowElevation = when {
        glass.isHighDark -> 6.dp
        glass.isDark -> 8.dp
        else -> 9.dp
    }
    val glowAlpha = when {
        glass.isHighDark -> 0.50f
        glass.isDark -> 0.56f
        else -> 0.36f
    }
    // Deep extruded 3D base pedestal color
    val basePedestalColor = remember(tint) {
        Color(
            red = (tint.red * 0.45f).coerceIn(0f, 1f),
            green = (tint.green * 0.45f).coerceIn(0f, 1f),
            blue = (tint.blue * 0.52f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = tint.copy(alpha = glowAlpha),
                spotColor = secondaryTint.copy(alpha = glowAlpha)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Extruded 3D bottom lip for tangible physical thickness
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 3.dp)
                .clip(shape)
                .background(basePedestalColor)
        )

        // Elevated colorful 3D glass cushion face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 2.5.dp)
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            // Vibrant dual-color jewel gradient (richly saturated in both Dark & Light modes)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = if (secondaryTint != tint) {
                                listOf(secondaryTint, tint)
                            } else {
                                listOf(
                                    tint.copy(
                                        red = (tint.red + 0.20f).coerceAtMost(1f),
                                        green = (tint.green + 0.20f).coerceAtMost(1f),
                                        blue = (tint.blue + 0.20f).coerceAtMost(1f)
                                    ),
                                    tint
                                )
                            }
                        )
                    )
            )

            // Soft inner blurred luminous core (API 31+)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (glass.isDark) 0.34f else 0.42f),
                                secondaryTint.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(radius = 7.dp)
                        } else {
                            Modifier
                        }
                    )
            )

            // Top curved 3D glossy dome specular highlight
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(19.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (glass.isDark) 0.46f else 0.62f),
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Subtle lower internal bounce glow for realistic 3D glass thickness
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.22f)
                            )
                        )
                    )
            )

            // Crisp 3D diagonal bevel glass rim border
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.20f)
                            )
                        ),
                        shape = shape
                    )
            )

            // Recessed 3D drop shadow behind foreground white glyph
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.36f),
                modifier = Modifier
                    .size(21.dp)
                    .offset(x = 0.8.dp, y = 1.6.dp)
            )

            // High-contrast crisp white 3D glyph floating above the colorful glass cushion
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    secondaryTint: Color = tint,
    leadingBadge: (@Composable () -> Unit)? = null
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
        if (leadingBadge != null) {
            leadingBadge()
        } else {
            SettingsIconBadge(icon = icon, tint = tint, secondaryTint = secondaryTint)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glass.mutedInk
            )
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
    testTag: String,
    secondaryTint: Color = tint
) {
    val glass = LocalLumiGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon = icon, tint = tint, secondaryTint = secondaryTint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glass.mutedInk
            )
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

@Composable
private fun SwipeGesturePickerRow(
    title: String,
    selected: SwipeAction,
    onSelect: (SwipeAction) -> Unit,
    testTagPrefix: String
) {
    val glass = LocalLumiGlass.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = glass.mutedInk
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SwipeAction.entries.forEach { action ->
                val isSelected = selected == action
                val accentColor = when (action) {
                    SwipeAction.ARCHIVE -> Color(0xFF14B8A6)
                    SwipeAction.DELETE -> glass.danger
                    SwipeAction.NONE -> glass.mutedInk
                }
                val bgColor = if (isSelected) {
                    accentColor.copy(alpha = if (glass.isDark) 0.24f else 0.14f)
                } else {
                    glass.glassFillSubtle
                }
                val borderColor = if (isSelected) {
                    accentColor.copy(alpha = 0.72f)
                } else {
                    glass.borderTop.copy(alpha = 0.6f)
                }
                val textColor = when {
                    isSelected && glass.isDark -> lerp(accentColor, Color(0xFFE6EDF7), 0.22f)
                    isSelected -> lerp(accentColor, Color(0xFF0F172A), 0.20f)
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Surface(
                    onClick = { onSelect(action) },
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(if (isSelected) 1.4.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_${action.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = action.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
