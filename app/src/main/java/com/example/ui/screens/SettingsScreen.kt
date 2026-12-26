package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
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
import com.example.data.model.ThemeMode
import com.example.data.model.WallpaperCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.LumiBrandMark
import com.example.ui.components.wallpaperGalleryItems
import com.example.ui.theme.LocalLumiGlass
import com.example.ui.viewmodel.LumiViewModel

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
                                SettingsIconBadge(
                                    icon = Icons.Rounded.Shield,
                                    tint = if (permissions.isDefaultSmsApp) glass.success else glass.warning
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
                                    testTag = "settings_category_messaging"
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
                                    testTag = "settings_category_themes"
                                )
                                GlassDivider()

                                SettingsNavRow(
                                    icon = Icons.Rounded.Palette,
                                    tint = Color(0xFF06B6D4),
                                    secondaryTint = Color(0xFF34D399),
                                    title = SettingsCategory.APPEARANCE.title,
                                    subtitle = "${displayStatus.currentTargetHz.toInt()} Hz target • Header icon",
                                    onClick = { activeCategoryName = SettingsCategory.APPEARANCE.name },
                                    testTag = "settings_category_appearance"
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
                                    testTag = "settings_category_notifications"
                                )
                                GlassDivider()

                                SettingsNavRow(
                                    icon = Icons.Rounded.Shield,
                                    tint = Color(0xFFE11D48),
                                    secondaryTint = Color(0xFFFB7185),
                                    title = SettingsCategory.PRIVACY.title,
                                    subtitle = "$spamCount spam • ${blocked.size} blocked",
                                    onClick = { activeCategoryName = SettingsCategory.PRIVACY.name },
                                    testTag = "settings_category_privacy"
                                )
                                GlassDivider()

                                SettingsNavRow(
                                    icon = Icons.Rounded.Storage,
                                    tint = Color(0xFF059669),
                                    secondaryTint = Color(0xFF2DD4BF),
                                    title = SettingsCategory.STORAGE.title,
                                    subtitle = "${recentlyDeleted.size} deleted • Backup & manual sync",
                                    onClick = { activeCategoryName = SettingsCategory.STORAGE.name },
                                    testTag = "settings_category_storage"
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
                                                            selectedContainerColor = if (glass.isDark) Color(0x47FFFFFF) else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                                            selectedLabelColor = if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary,
                                                            selectedLeadingIconColor = if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary
                                                        ),
                                                        border = FilterChipDefaults.filterChipBorder(
                                                            enabled = true,
                                                            selected = selected,
                                                            borderColor = glass.borderTop.copy(alpha = 0.65f),
                                                            selectedBorderColor = if (glass.isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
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
                                                            if (glass.isDark) {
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

                                            GlassDivider()

                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                                            selected && glass.isDark -> glass.glassFillStrong
                                                            selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                            else -> glass.glassFillSubtle
                                                        }
                                                        val borderColor = when {
                                                            selected && glass.isDark -> glass.borderTop
                                                            selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                                            else -> glass.borderTop.copy(alpha = 0.55f)
                                                        }
                                                        val labelColor = when {
                                                            selected && glass.isDark -> MaterialTheme.colorScheme.onSurface
                                                            selected -> MaterialTheme.colorScheme.primary
                                                            else -> MaterialTheme.colorScheme.onSurface
                                                        }
                                                        Surface(
                                                            onClick = {
                                                                viewModel.setDarkModeLevel(level)
                                                                if (settings.themeMode == ThemeMode.LIGHT) {
                                                                    viewModel.setThemeMode(ThemeMode.DARK)
                                                                }
                                                            },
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
                                                                                Color.White.copy(alpha = 0.35f)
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

                                item(key = "cat_security_note") {
                                    SectionLabel("SECURITY NOTE")
                                    GlassCard(
                                        shape = RoundedCornerShape(24.dp),
                                        padding = PaddingValues(16.dp),
                                        modifier = Modifier.fillMaxWidth()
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
    secondaryTint: Color = tint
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
