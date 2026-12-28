package com.codingmama.draftworkspace.calendar.day

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PrevNextRed = Color(0xFFD32F2F)
private val PickerGreen = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayNavigationBar(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    zoneId: ZoneId = ZoneId.systemDefault(),
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val formatter = remember {
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onSelectDate(selectedDate.minusDays(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronLeft,
                        contentDescription = "Previous day",
                        tint = PrevNextRed
                    )
                }

                Row(
                    modifier = Modifier
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = selectedDate.format(formatter),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF3E2723)
                    )
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Pick date",
                        tint = PickerGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = { onSelectDate(selectedDate.plusDays(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Next day",
                        tint = PrevNextRed
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFF7F5F3),
                border = BorderStroke(1.dp, Color(0xFFE6E0DA)),
                modifier = Modifier.clickable { onSelectDate(LocalDate.now(zoneId)) }
            ) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF3E2723),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        HorizontalDivider(color = Color(0xFFEDE8E3))
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDate, zoneId) {
            selectedDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
                            onSelectDate(picked)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}