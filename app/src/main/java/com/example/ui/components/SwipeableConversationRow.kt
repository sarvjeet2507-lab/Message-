package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SwipeAction
import com.example.ui.theme.LocalLumiGlass

/**
 * Wraps a conversation card with configurable left/right frosted glass swipe actions
 * (Archive/Unarchive, Delete, or Off).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableConversationRow(
    swipeLeftAction: SwipeAction,
    swipeRightAction: SwipeAction,
    isSelectionMode: Boolean,
    onSwipeAction: (SwipeAction) -> Unit,
    modifier: Modifier = Modifier,
    isArchivedScreen: Boolean = false,
    content: @Composable () -> Unit
) {
    val glass = LocalLumiGlass.current
    val allowRight = !isSelectionMode && swipeRightAction != SwipeAction.NONE
    val allowLeft = !isSelectionMode && swipeLeftAction != SwipeAction.NONE

    if (!allowRight && !allowLeft) {
        Box(modifier = modifier.fillMaxWidth()) {
            content()
        }
        return
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    if (allowRight) {
                        onSwipeAction(swipeRightAction)
                    }
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    if (allowLeft) {
                        onSwipeAction(swipeLeftAction)
                    }
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        enableDismissFromStartToEnd = allowRight,
        enableDismissFromEndToStart = allowLeft,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val activeAction = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> swipeRightAction
                SwipeToDismissBoxValue.EndToStart -> swipeLeftAction
                SwipeToDismissBoxValue.Settled -> SwipeAction.NONE
            }
            val isTriggered = dismissState.targetValue != SwipeToDismissBoxValue.Settled
            val shape = RoundedCornerShape(22.dp)

            val accentColor = when (activeAction) {
                SwipeAction.ARCHIVE -> if (isArchivedScreen) Color(0xFF0EA5E9) else Color(0xFF14B8A6)
                SwipeAction.DELETE -> glass.danger
                SwipeAction.NONE -> Color.Transparent
            }
            val bgColor by animateColorAsState(
                targetValue = when {
                    activeAction == SwipeAction.NONE -> Color.Transparent
                    isTriggered && glass.isDark -> accentColor.copy(alpha = 0.34f)
                    isTriggered -> accentColor.copy(alpha = 0.24f)
                    glass.isDark -> accentColor.copy(alpha = 0.16f)
                    else -> accentColor.copy(alpha = 0.12f)
                },
                label = "swipe_bg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (activeAction == SwipeAction.NONE) {
                    Color.Transparent
                } else {
                    accentColor.copy(alpha = if (isTriggered) 0.72f else 0.32f)
                },
                label = "swipe_border"
            )
            val iconScale by animateFloatAsState(
                targetValue = if (isTriggered) 1.12f else 0.92f,
                label = "swipe_scale"
            )

            val arrangement = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Arrangement.Start
                SwipeToDismissBoxValue.EndToStart -> Arrangement.End
                SwipeToDismissBoxValue.Settled -> Arrangement.Center
            }

            if (activeAction != SwipeAction.NONE) {
                val label = when (activeAction) {
                    SwipeAction.ARCHIVE -> if (isArchivedScreen) "Unarchive" else "Archive"
                    SwipeAction.DELETE -> "Delete"
                    SwipeAction.NONE -> ""
                }
                val icon = when (activeAction) {
                    SwipeAction.ARCHIVE -> if (isArchivedScreen) Icons.Rounded.Unarchive else Icons.Rounded.Archive
                    SwipeAction.DELETE -> Icons.Rounded.DeleteOutline
                    SwipeAction.NONE -> Icons.Rounded.Archive
                }
                val inkColor = if (glass.isDark) {
                    lerp(accentColor, Color(0xFFE6EDF7), 0.25f)
                } else {
                    lerp(accentColor, Color(0xFF0F172A), 0.22f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = if (isTriggered) (if (glass.isDark) 8.dp else 6.dp) else 0.dp,
                            shape = shape,
                            ambientColor = accentColor.copy(alpha = 0.22f),
                            spotColor = accentColor.copy(alpha = 0.18f)
                        )
                        .clip(shape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    bgColor,
                                    bgColor.copy(alpha = (bgColor.alpha * 0.75f).coerceAtLeast(0f))
                                )
                            )
                        )
                        .border(1.1.dp, borderColor, shape)
                        .padding(horizontal = 20.dp),
                    contentAlignment = if (direction == SwipeToDismissBoxValue.StartToEnd) {
                        Alignment.CenterStart
                    } else {
                        Alignment.CenterEnd
                    }
                ) {
                    Row(
                        horizontalArrangement = arrangement,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.scale(iconScale)
                    ) {
                        if (direction == SwipeToDismissBoxValue.EndToStart) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = inkColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = inkColor,
                            modifier = Modifier.size(22.dp)
                        )
                        if (direction == SwipeToDismissBoxValue.StartToEnd) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = inkColor
                            )
                        }
                    }
                }
            }
        },
        content = { content() }
    )
}
