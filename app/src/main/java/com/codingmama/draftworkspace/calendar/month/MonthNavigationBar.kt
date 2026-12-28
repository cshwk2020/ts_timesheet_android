package com.codingmama.draftworkspace.calendar.month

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
import com.codingmama.draftworkspace.common.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale



@Composable
fun MonthNavigationBar(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH) }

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
                    onClick = { onSelectDate(selectedDate.minusMonths(1).withDayOfMonth(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month", tint = PrevNextRed)
                }

                Text(
                    text = selectedDate.format(formatter),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFF3E2723)
                )

                IconButton(
                    onClick = { onSelectDate(selectedDate.plusMonths(1).withDayOfMonth(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month", tint = PrevNextRed)
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFF7F5F3),
                border = BorderStroke(1.dp, Color(0xFFE6E0DA)),
                modifier = Modifier.clickable {
                    onSelectDate(LocalDate.now().withDayOfMonth(1))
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


