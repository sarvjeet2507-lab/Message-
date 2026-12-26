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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AppWallpaper
import com.example.data.model.WallpaperCategory
import com.example.ui.theme.LocalLumiGlass

@Composable
fun WallpaperGallerySection(
    selectedWallpaperId: String,
    onSelectWallpaper: (AppWallpaper) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLumiGlass.current
    var selectedCategory by rememberSaveable { mutableStateOf(WallpaperCategory.ALL) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == WallpaperCategory.ALL) {
            AppWallpaper.entries
        } else {
            AppWallpaper.entries.filter { it.category == selectedCategory }
        }
    }

    val rows = remember(filtered) { filtered.chunked(2) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal scrollable category chips (Nature, Space, Beaches, Oceans, Anime)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WallpaperCategory.entries.forEach { category ->
                val active = selectedCategory == category
                FilterChip(
                    selected = active,
                    onClick = { selectedCategory = category },
                    label = { Text(category.label) },
                    shape = RoundedCornerShape(16.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = glass.glassFill,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = if (glass.isDark) Color(0xFF262626) else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        selectedLabelColor = if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = glass.borderTop,
                        selectedBorderColor = if (glass.isDark) Color(0xFF525252) else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("wallpaper_filter_${category.name.lowercase()}")
                )
            }
        }

        // 2-column portrait preview gallery
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { pair ->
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
    val drawableRes = wallpaper.resolveDrawableRes()
    val previewPainter = if (LocalInspectionMode.current && drawableRes != null) {
        painterResource(drawableRes)
    } else {
        null
    }
    val shape = RoundedCornerShape(22.dp)
    val borderColor = when {
        selected && glass.isDark -> Color.White
        selected -> MaterialTheme.colorScheme.primary
        glass.isDark -> Color(0xFF282828)
        else -> glass.borderTop
    }

    Box(
        modifier = modifier
            .aspectRatio(9f / 14f)
            .clip(shape)
            .border(
                width = if (selected) 2.2.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${wallpaper.id}")
    ) {
        if (drawableRes != null) {
            AsyncImage(
                model = drawableRes,
                contentDescription = wallpaper.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Default Pure Glass (Light) / Ultra-Dark AMOLED (Dark) preview swatch
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (glass.isDark) {
                            Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF080808)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFFF5F9FF), Color(0xFFDCEBFF)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (glass.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    contentDescription = null,
                    tint = if (glass.isDark) Color(0xFF737373) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        // Bottom readable scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC000000))
                    )
                )
        )

        // Top badge
        if (drawableRes != null) {
            Text(
                text = "8K UHD",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x88000000))
                    .border(0.6.dp, Color(0x55FFFFFF), RoundedCornerShape(8.dp))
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
                    .background(if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected wallpaper",
                    tint = if (glass.isDark) Color.Black else Color.White,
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
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = wallpaper.category.label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD4D4D8),
                maxLines = 1
            )
        }
    }
}
