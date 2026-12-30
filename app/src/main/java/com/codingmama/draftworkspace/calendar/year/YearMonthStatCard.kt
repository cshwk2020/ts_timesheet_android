package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.common.*

@Composable
fun YearMonthStatCard(month: MonthStatItem, currentYear: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, YearPalette.LineSubtle, MaterialTheme.shapes.medium)
            .background(SlotBackgroundColor, MaterialTheme.shapes.medium) // warm cream, not white
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "${month.monthName} $currentYear",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = YearPalette.InkHeading
        )
        HorizontalDivider(color = YearPalette.LineSubtle)

        StatRow(icon = Icons.Outlined.Schedule, text = "${month.totalHours} hrs total")
        StatRow(icon = Icons.Outlined.CheckCircle, text = "Done: ${month.doneHours}h", tint = YearPalette.DoneGreen)
        StatRow(icon = Icons.Outlined.RadioButtonUnchecked, text = "Planned: ${month.plannedHours}h", tint = YearPalette.PlannedAmber)
        StatRow(
            icon = Icons.Outlined.CalendarToday,
            text = "${month.avgHoursPerDay} hrs / day · ${Math.round(month.completionRate * 100)}%"
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = YearPalette.PlannedAmber,
                modifier = Modifier.size(14.dp)
            )
            Text(
                if (month.avgDifficulty == 0.0) "—" else month.avgDifficulty.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = YearPalette.InkHeading
            )
            if (month.avgDifficulty > 0.0) MicroStars(month.avgDifficulty)
        }

        if (month.weeks.isNotEmpty()) {
            HorizontalDivider(color = YearPalette.LineSubtle)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                month.weeks.forEach { week ->
                    WeekStatRow(week = week)
                }
            }
        } else {
            Text(
                "No data",
                style = MaterialTheme.typography.bodySmall,
                color = YearPalette.InkMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

/* ============================================================
   Previews
   ============================================================ */

@Preview(showBackground = true, widthDp = 390, heightDp = 420)
@Composable
private fun YearMonthStatCardWithDataPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .background(YearPalette.BgCream)
                .padding(12.dp)
        ) {
            YearMonthStatCard(
                month = MonthStatItem(
                    monthName = "December",
                    monthNumber = 12,
                    totalHours = 5.0,
                    doneHours = 5.0,
                    plannedHours = 0.0,
                    completionRate = 1.0,
                    avgHoursPerDay = 1.0,
                    avgDifficulty = 1.0,
                    weeks = listOf(
                        WeekStatItem(
                            weekNumber = 51,
                            daysActive = 1,
                            totalHours = 1.0,
                            doneHours = 1.0,
                            plannedHours = 0.0,
                            completionRate = 1.0,
                            avgDifficulty = 2.0
                        ),
                        WeekStatItem(
                            weekNumber = 52,
                            daysActive = 2,
                            totalHours = 2.0,
                            doneHours = 2.0,
                            plannedHours = 0.0,
                            completionRate = 1.0,
                            avgDifficulty = 0.0
                        ),
                        WeekStatItem(
                            weekNumber = 53,
                            daysActive = 2,
                            totalHours = 2.0,
                            doneHours = 2.0,
                            plannedHours = 0.0,
                            completionRate = 1.0,
                            avgDifficulty = 3.0
                        )
                    )
                ),
                currentYear = 2026
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 320)
@Composable
private fun YearMonthStatCardNoDataPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .background(YearPalette.BgCream)
                .padding(12.dp)
        ) {
            YearMonthStatCard(
                month = MonthStatItem(
                    monthName = "January",
                    monthNumber = 1,
                    totalHours = 0.0,
                    doneHours = 0.0,
                    plannedHours = 0.0,
                    completionRate = 0.0,
                    avgHoursPerDay = 0.0,
                    avgDifficulty = 0.0,
                    weeks = emptyList()
                ),
                currentYear = 2026
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 360)
@Composable
private fun YearMonthStatCardPartialDataPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .background(YearPalette.BgCream)
                .padding(12.dp)
        ) {
            YearMonthStatCard(
                month = MonthStatItem(
                    monthName = "February",
                    monthNumber = 2,
                    totalHours = 24.5,
                    doneHours = 18.0,
                    plannedHours = 6.5,
                    completionRate = 18.0 / 24.5,
                    avgHoursPerDay = 0.8,
                    avgDifficulty = 2.5,
                    weeks = listOf(
                        WeekStatItem(
                            weekNumber = 5,
                            daysActive = 3,
                            totalHours = 6.0,
                            doneHours = 4.0,
                            plannedHours = 2.0,
                            completionRate = 0.67,
                            avgDifficulty = 2.0
                        ),
                        WeekStatItem(
                            weekNumber = 6,
                            daysActive = 4,
                            totalHours = 9.5,
                            doneHours = 7.0,
                            plannedHours = 2.5,
                            completionRate = 0.74,
                            avgDifficulty = 3.0
                        ),
                        WeekStatItem(
                            weekNumber = 7,
                            daysActive = 4,
                            totalHours = 9.0,
                            doneHours = 7.0,
                            plannedHours = 2.0,
                            completionRate = 0.78,
                            avgDifficulty = 2.0
                        )
                    )
                ),
                currentYear = 2026
            )
        }
    }
}