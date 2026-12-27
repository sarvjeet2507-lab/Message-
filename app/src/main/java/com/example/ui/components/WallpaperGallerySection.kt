package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppWallpaper
import com.example.data.model.WallpaperBaseArt
import com.example.data.model.WallpaperCategory
import com.example.ui.theme.LocalLumiGlass

/**
 * Virtualized LazyListScope items for the 161-entry wallpaper & theme gallery
 * so scrolling stays silky-smooth at 1Hz–185Hz with zero eager grid composition.
 */
fun LazyListScope.wallpaperGalleryItems(
    selectedCategory: WallpaperCategory,
    onSelectCategory: (WallpaperCategory) -> Unit,
    selectedWallpaperId: String,
    onSelectWallpaper: (AppWallpaper) -> Unit
) {
    item(key = "wallpaper_filter_bar", contentType = "wallpaper_filter") {
        WallpaperCategoryFilterBar(
            selectedCategory = selectedCategory,
            onSelectCategory = onSelectCategory
        )
    }

    val filtered = AppWallpaper.listForCategory(selectedCategory)
    val rows = filtered.chunked(2)

    item(key = "wallpaper_count_header", contentType = "wallpaper_header") {
        val glass = LocalLumiGlass.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedCategory == WallpaperCategory.ALL) {
                    "ALL 8K WALLPAPERS & THEMES"
                } else {
                    "${selectedCategory.label.uppercase()} COLLECTION"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.mutedInk
            )
            Text(
                text = "${filtered.size} themes",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    items(
        items = rows,
        key = { pair -> "wp_row_${selectedCategory.name}_${pair.first().id}" },
        contentType = { "wallpaper_pair_row" }
    ) { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            pair.forEach { wallpaper ->
                WallpaperPreviewCard(
                    wallpaper = wallpaper,
                    selected = wallpaper.id == selectedWallpaperId,
                    onClick = { onSelectWallpaper(wallpaper) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WallpaperCategoryFilterBar(
    selectedCategory: WallpaperCategory,
    onSelectCategory: (WallpaperCategory) -> Unit
) {
    val glass = LocalLumiGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WallpaperCategory.entries.forEach { category ->
            val active = selectedCategory == category
            val count = remember(category) { AppWallpaper.countForCategory(category) }
            val chipLabel = if (category == WallpaperCategory.DEFAULT) {
                category.label
            } else {
                "${category.label} · $count"
            }
            FilterChip(
                selected = active,
                onClick = { onSelectCategory(category) },
                label = {
                    Text(
                        text = chipLabel,
                        maxLines = 1
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = glass.glassFill,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(
                        alpha = if (glass.isDark) 0.28f else 0.16f
                    ),
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = active,
                    borderColor = glass.borderTop,
                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(
                        alpha = if (glass.isDark) 0.72f else 0.62f
                    )
                ),
                modifier = Modifier.testTag("wallpaper_filter_${category.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun WallpaperPreviewCard(
    wallpaper: AppWallpaper,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLumiGlass.current
    val accent = remember(wallpaper.id) { Color(wallpaper.accentHex) }
    val secondary = remember(wallpaper.id) { Color(wallpaper.secondaryAccentHex) }
    val hasArt = wallpaper.baseArt != WallpaperBaseArt.NONE
    val shape = RoundedCornerShape(22.dp)
    val borderColor = when {
        selected -> accent
        glass.isDark -> glass.borderTop
        else -> glass.borderTop
    }

    Box(
        modifier = modifier
            .aspectRatio(9f / 14f)
            .clip(shape)
            .border(
                width = if (selected) 2.4.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${wallpaper.id}")
    ) {
        if (hasArt) {
            WallpaperArtwork(
                wallpaper = wallpaper,
                isThumbnail = true,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Default Pure Frosted Glass preview swatch
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (glass.isDark) {
                            Brush.verticalGradient(listOf(glass.glassFillStrong, glass.glassFill))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFFF5F9FF), Color(0xFFDCEBFF)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (glass.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    contentDescription = null,
                    tint = if (glass.isDark) Color(0xFFA8B0C0) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        // Bottom readable scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xD9000000))
                    )
                )
        )

        // Top badge
        if (hasArt) {
            Text(
                text = "8K UHD",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (glass.isDark) Color(0xFFCBD5E1) else Color(0xFFF1F5F9),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x99000000))
                    .border(0.7.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .border(1.2.dp, if (glass.isDark) Color(0xFF0A0D14) else Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected wallpaper",
                    tint = Color(0xFF07101C),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = wallpaper.title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFDCE3EE),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Theme color pair swatch dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(accent, secondary))
                        )
                        .border(0.6.dp, accent.copy(alpha = 0.6f), CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = wallpaper.category.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA8B3C5),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Full-screen frosted-glass picker allowing users to assign a custom 8K wallpaper
 * to an individual chat (or reset back to the global app wallpaper).
 */
@Composable
fun ChatWallpaperPickerDialog(
    chatName: String,
    currentWallpaperId: String?,
    onSelectWallpaper: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalLumiGlass.current
    var selectedCategory by rememberSaveable { mutableStateOf(WallpaperCategory.ALL) }
    val effectiveSelectedId = currentWallpaperId ?: AppWallpaper.DEFAULT.id
    val backdropColor = when {
        glass.isHighDark -> Color(0xF5020203)
        glass.isDark -> Color(0xEE0C0F16)
        else -> Color(0xF0F4F8FF)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backdropColor)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("chat_wallpaper_picker_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close wallpaper picker",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chat Wallpaper",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = chatName,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!currentWallpaperId.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            onSelectWallpaper(null)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("chat_wallpaper_reset_default")
                    ) {
                        Text("Use Default")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                wallpaperGalleryItems(
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    selectedWallpaperId = effectiveSelectedId,
                    onSelectWallpaper = { wp ->
                        onSelectWallpaper(if (wp.id == AppWallpaper.DEFAULT.id) null else wp.id)
                        onDismiss()
                    }
                )
            }
        }
    }
}
