package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.*
import androidx.compose.foundation.shape.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*

import  com.codingmama.draftworkspace.types.*;
import com.codingmama.draftworkspace.utils.*
import java.time.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeRangeBlock(
    startZdt: java.time.ZonedDateTime,
    endZdt: java.time.ZonedDateTime,
    startTimestampMs: Long,
    endTimestampMs: Long,
    zoneId: ZoneId,
    activeTimeEditor: TimeTarget?,
    onSelectEditor: (TimeTarget?) -> Unit,
    onApplyTime: (target: TimeTarget, hour: Int, minute: Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimePill(
                label = "Start",
                dateLabel = startZdt.toLocalDate().toString(),
                timeLabel = formatTimeHHmm(startTimestampMs, zoneId),
                selected = activeTimeEditor == TimeTarget.START,
                onClick = { onSelectEditor(TimeTarget.START) },
                modifier = Modifier.weight(1f)
            )
            Text("→", style = MaterialTheme.typography.titleMedium)
            TimePill(
                label = "End",
                dateLabel = endZdt.toLocalDate().toString(),
                timeLabel = formatTimeHHmm(endTimestampMs, zoneId),
                selected = activeTimeEditor == TimeTarget.END,
                onClick = { onSelectEditor(TimeTarget.END) },
                modifier = Modifier.weight(1f)
            )
        }

        if (activeTimeEditor != null) {
            val currentZdt = if (activeTimeEditor == TimeTarget.START) startZdt else endZdt
            val pickerState = rememberTimePickerState(
                initialHour = currentZdt.hour,
                initialMinute = currentZdt.minute,
                is24Hour = true
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(state = pickerState)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = false,
                            onClick = { onSelectEditor(null) },
                            label = { Text("Cancel") }
                        )
                        FilterChip(
                            selected = true,
                            onClick = {
                                onApplyTime(activeTimeEditor, pickerState.hour, pickerState.minute)
                            },
                            label = { Text("Apply Time") }
                        )
                    }
                }
            }
        }
    }
}
