package com.codingmama.draftworkspace.calendar.week

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import com.codingmama.draftworkspace.common.*


@Composable
fun WeekNavigationBar(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val sunday = remember(selectedDate) {
        selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    }
    val saturday = remember(sunday) { sunday.plusDays(6) }

    val startFormatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH) }
    val endFormatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH) }

    Surface(modifier = modifier.fillMaxWidth(), color = Color.White) {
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
                    onClick = { onSelectDate(selectedDate.minusWeeks(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous week", tint = PrevNextRed)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${sunday.format(startFormatter)} - ${saturday.format(endFormatter)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF3E2723)
                    )
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = PickerGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = { onSelectDate(selectedDate.plusWeeks(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next week", tint = PrevNextRed)
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFF7F5F3),
                border = BorderStroke(1.dp, Color(0xFFE6E0DA)),
                modifier = Modifier.clickable {
                    val today = LocalDate.now()
                    onSelectDate(today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)))
                }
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
}

