package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.calendar.*
import com.codingmama.draftworkspace.calendar.year.*
import com.codingmama.draftworkspace.tasks.TaskTypeOption

@Composable
fun YearMonthStatCard(month: MonthStatItem, currentYear: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE5DFD9), MaterialTheme.shapes.medium)
            .background(Color.White, MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "${month.monthName} $currentYear",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2B1E19)
        )
        HorizontalDivider(color = Color(0xFFEDE8E3))

        StatRow(icon = Icons.Outlined.Schedule, text = "${month.totalHours} hrs total")
        StatRow(icon = Icons.Outlined.CheckCircle, text = "Done: ${month.doneHours}h", tint = Color(0xFF2E7D32))
        StatRow(icon = Icons.Outlined.RadioButtonUnchecked, text = "Planned: ${month.plannedHours}h", tint = Color(0xFFD98A1C))
        StatRow(
            icon = Icons.Outlined.CalendarToday,
            text = "${month.avgHoursPerDay} hrs / day · ${Math.round(month.completionRate * 100)}%"
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFD98A1C), modifier = Modifier.size(14.dp))
            Text(
                if (month.avgDifficulty == 0.0) "—" else month.avgDifficulty.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B1E19)
            )
            if (month.avgDifficulty > 0.0) MicroStars(month.avgDifficulty)
        }

        if (month.weeks.isNotEmpty()) {
            HorizontalDivider(color = Color(0xFFEDE8E3))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                month.weeks.forEach { week -> WeekStatRow(week) }
            }
        } else {
            Text(
                "No data",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8C7E73),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
