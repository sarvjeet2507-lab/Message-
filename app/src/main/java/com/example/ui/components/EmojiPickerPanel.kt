package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLumiGlass

/**
 * Frosted glass Unicode emoji picker featuring glossy 3D-styled emoji tiles.
 * Emits standard Unicode sequences so recipients on both iPhone & Android see them natively.
 * Strictly zero pure-white dots or borders in Dark Mode.
 */
@Composable
fun EmojiPickerPanel(
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLumiGlass.current
    var selectedCategoryIdx by remember { mutableIntStateOf(0) }
    val activeCategory = EmojiCatalog.categories[selectedCategoryIdx]

    val panelShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val panelFill = frostedPanelFillBrush()
    val panelBorder = frostedPanelBorderBrush()
    val tileBrush = remember(glass.isDark, glass.isHighDark) {
        when {
            glass.isHighDark -> Brush.verticalGradient(
                listOf(Color(0xFF141821), Color(0xFF0A0C11))
            )
            glass.isDark -> Brush.verticalGradient(
                listOf(Color(0xFF222938), Color(0xFF151923))
            )
            else -> Brush.verticalGradient(
                listOf(Color(0xEEFFFFFF), Color(0xD8E9F2FF))
            )
        }
    }
    val tileBorder = remember(glass.isDark, glass.isHighDark) {
        when {
            glass.isHighDark -> Color(0xFF1E2430)
            glass.isDark -> Color(0xFF313A4D)
            else -> Color(0xCCFFFFFF)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(286.dp)
            .clip(panelShape)
            .background(panelFill)
            .border(1.1.dp, panelBorder, panelShape)
            .testTag("emoji_picker_panel")
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (glass.isDark) Color(0x161E293B) else Color(0x22E0EEFF))
                    .blur(22.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp, bottom = 6.dp, start = 8.dp, end = 8.dp)
        ) {
            // Category Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(EmojiCatalog.categories) { idx, category ->
                        val selected = idx == selectedCategoryIdx
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.16f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedCategoryIdx = idx }
                                .testTag("emoji_tab_${category.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = category.icon, fontSize = 21.sp)
                        }
                    }
                }
                IconButton(
                    onClick = onBackspace,
                    modifier = Modifier.testTag("emoji_backspace_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Delete character",
                        tint = glass.mutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("emoji_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close emoji picker",
                        tint = glass.mutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activeCategory.title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "3D Unicode • iPhone & Android",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.mutedInk
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(activeCategory.emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(tileBrush)
                            .border(0.8.dp, tileBorder, RoundedCornerShape(14.dp))
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}
