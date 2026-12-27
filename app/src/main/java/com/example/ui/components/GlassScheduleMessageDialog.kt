package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.FormatUtils
import com.example.ui.theme.LocalLumiGlass
import java.util.Calendar

/**
 * Frosted glass Schedule Message dialog (opened by long-pressing the Send button).
 * Uses zero pure-white chrome in Dark Mode while preserving soft pearlescent glass in Light Mode.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassScheduleMessageDialog(
    recipientLabel: String,
    messagePreview: String,
    onDismiss: () -> Unit,
    onConfirm: (scheduledAtMillis: Long, requireConfirmation: Boolean) -> Unit
) {
    val context = LocalContext.current
    val glass = LocalLumiGlass.current

    val presets = remember {
        listOf(
            "In 15 min" to 15L * 60_000L,
            "In 1 hour" to 60L * 60_000L,
            "In 3 hours" to 3L * 60L * 60_000L,
            "Tomorrow" to 24L * 60L * 60_000L
        )
    }

    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var targetMillis by remember { mutableLongStateOf(System.currentTimeMillis() + presets[0].second) }
    var requireConfirmation by remember { mutableStateOf(true) }

    val glassFillBrush = frostedPanelFillBrush()
    val glassBorderBrush = frostedPanelBorderBrush()
    val scrim = frostedScrimColor()
    val innerBg = glass.glassFillSubtle
    val innerBorder = if (glass.isDark) Color(0xFF2E3545) else Color.White.copy(alpha = 0.85f)
    val primaryInk = MaterialTheme.colorScheme.onSurface
    val secondaryInk = glass.mutedInk
    val cardShape = RoundedCornerShape(30.dp)

    val openDatePicker = {
        val cal = Calendar.getInstance().apply { timeInMillis = targetMillis }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = targetMillis
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                }
                selectedPresetIdx = -1
                targetMillis = updated.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val openTimePicker = {
        val cal = Calendar.getInstance().apply { timeInMillis = targetMillis }
        TimePickerDialog(
            context,
            { _, hour, minute ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = targetMillis
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                selectedPresetIdx = -1
                targetMillis = updated.timeInMillis
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            false
        ).show()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (glass.isDark) 24.dp else 16.dp,
                        shape = cardShape,
                        ambientColor = if (glass.isDark) Color(0xAA000000) else Color(0x281D4E89),
                        spotColor = if (glass.isDark) Color(0x66000000) else Color(0x241D4E89)
                    )
                    .clip(cardShape)
                    .background(glassFillBrush)
                    .border(1.2.dp, glassBorderBrush, cardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("glass_schedule_dialog")
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(if (glass.isDark) Color(0x161E293B) else Color(0x22E0EEFF))
                            .blur(radius = 22.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.14f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Schedule message",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Schedule Message",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = primaryInk
                            )
                            Text(
                                text = "To: $recipientLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = secondaryInk
                            )
                        }
                    }

                    if (messagePreview.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(innerBg)
                                .border(0.9.dp, innerBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = messagePreview,
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEachIndexed { idx, (label, delta) ->
                            val selected = selectedPresetIdx == idx
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.18f)
                                        } else {
                                            innerBg
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                        } else {
                                            innerBorder
                                        },
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        selectedPresetIdx = idx
                                        targetMillis = System.currentTimeMillis() + delta
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else primaryInk
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(innerBg)
                                .border(1.dp, innerBorder, RoundedCornerShape(16.dp))
                                .clickable(onClick = openDatePicker)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = "Pick date",
                                    tint = primaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Pick Date", style = MaterialTheme.typography.labelMedium, color = primaryInk)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(innerBg)
                                .border(1.dp, innerBorder, RoundedCornerShape(16.dp))
                                .clickable(onClick = openTimePicker)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccessTime,
                                    contentDescription = "Pick time",
                                    tint = primaryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Pick Time", style = MaterialTheme.typography.labelMedium, color = primaryInk)
                            }
                        }
                    }

                    Text(
                        text = "Planned: ${FormatUtils.formatScheduledTime(targetMillis)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = primaryInk
                    )
                    Text(
                        text = "Delivery may vary slightly with Android battery saving.",
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryInk
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Confirm before sending",
                            style = MaterialTheme.typography.bodyMedium,
                            color = primaryInk
                        )
                        Switch(
                            checked = requireConfirmation,
                            onCheckedChange = { requireConfirmation = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = secondaryInk)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = { onConfirm(targetMillis, requireConfirmation) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.24f else 0.94f),
                                contentColor = if (glass.isDark) MaterialTheme.colorScheme.primary else Color.White
                            ),
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .testTag("schedule_confirm_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Schedule", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
