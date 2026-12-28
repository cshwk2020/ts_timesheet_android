package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WeekStatRow(week: WeekStatItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "W${week.weekNumber} (${week.daysActive}d)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF2B1E19)
        )
        Text(
            "${week.totalHours}h",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6D4C41)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("D:${week.doneHours}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32))
            Text("P:${week.plannedHours}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD98A1C))
        }
        if (week.avgDifficulty == 0.0) {
            Text("—", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8C7E73))
        } else {
            MicroStars(week.avgDifficulty)
        }
    }
}