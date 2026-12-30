package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable/**
 * Aligned week stat row:
 *  Col 1: W51 (1d)      — weight 1.2f, start aligned
 *  Col 2: 1.0h          — weight 0.9f, end aligned
 *  Col 3: D:1.0 P:0.0   — weight 1.6f, end aligned
 *  Col 4: ★★★☆☆ / —    — fixed 72dp, end aligned
 */
fun WeekStatRow(week: WeekStatItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Col 1 — week label
        Text(
            text = "W${week.weekNumber} (${week.daysActive}d)",
            style = MaterialTheme.typography.bodySmall,
            color = YearPalette.InkHeading,
            maxLines = 1,
            modifier = Modifier.weight(1.2f)
        )

        // Col 2 — total hours
        Text(
            text = "${week.totalHours}h",
            style = MaterialTheme.typography.bodySmall,
            color = YearPalette.InkHeading,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.9f)
        )

        // Col 3 — Done / Planned
        Text(
            text = "D:${week.doneHours} P:${week.plannedHours}",
            style = MaterialTheme.typography.bodySmall,
            color = YearPalette.InkHeading,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.6f)
        )

        // Col 4 — stars (fixed width slot so all rows share the same right edge)
        Box(
            modifier = Modifier.width(76.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (week.avgDifficulty > 0.0) {
                MicroStars(week.avgDifficulty)
            } else {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodySmall,
                    color = YearPalette.InkMuted
                )
            }
        }
    }
}



@Preview(showBackground = true, widthDp = 360)
@Composable
private fun WeekStatRowPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(YearPalette.BgCream)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WeekStatRow(
                week = WeekStatItem(
                    weekNumber = 51,
                    daysActive = 1,
                    totalHours = 1.0,
                    doneHours = 1.0,
                    plannedHours = 0.0,
                    completionRate = 1.0,
                    avgDifficulty = 2.0
                ),

            )
            WeekStatRow(
                week = WeekStatItem(
                    weekNumber = 52,
                    daysActive = 2,
                    totalHours = 2.0,
                    doneHours = 2.0,
                    plannedHours = 0.0,
                    completionRate = 1.0,
                    avgDifficulty = 0.0
                ),

            )
            WeekStatRow(
                week = WeekStatItem(
                    weekNumber = 53,
                    daysActive = 2,
                    totalHours = 2.0,
                    doneHours = 2.0,
                    plannedHours = 0.0,
                    completionRate = 1.0,
                    avgDifficulty = 3.0
                )
            )
        }
    }
}

