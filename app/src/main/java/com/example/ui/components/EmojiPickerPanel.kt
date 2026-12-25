package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLumiGlass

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

    GlassCard(
        strong = true,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        padding = PaddingValues(top = 8.dp, bottom = 6.dp, start = 8.dp, end = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .testTag("emoji_picker_panel")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    else glass.glassFillSubtle.copy(alpha = 0.0f)
                                )
                                .clickable { selectedCategoryIdx = idx }
                                .testTag("emoji_tab_${category.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = category.icon, fontSize = 20.sp)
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

            Text(
                text = activeCategory.title,
                style = MaterialTheme.typography.labelSmall,
                color = glass.mutedInk,
                modifier = Modifier.padding(start = 10.dp, bottom = 4.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(4.dp)
            ) {
                items(activeCategory.emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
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
