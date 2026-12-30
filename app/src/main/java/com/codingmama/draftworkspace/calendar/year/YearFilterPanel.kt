package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.calendar.parseCssOrHexColorOrNull
import com.codingmama.draftworkspace.tasks.TaskTypeOption
import androidx.compose.ui.tooling.preview.Preview

/**
 * Renders ONLY the expanded filter body (checkboxes + task types + Clear button).
 * The collapsible header ("Filters: ..." + chevron) lives in CalendarYearModeContent.
 */
@Composable
fun YearFilterPanel(
    filters: YearStatsFilters,
    taskTypes: List<TaskTypeOption>,
    onFiltersChange: (YearStatsFilters) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIds = filters.taskTypeIds
    val allTypes = filters.allTaskTypes
    val selectedCount = if (allTypes) taskTypes.size else selectedIds.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 8.dp)
            .border(1.dp, YearPalette.LineSubtle, MaterialTheme.shapes.medium)
            .background(YearPalette.SurfaceWarm, MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = filters.includeZeroDifficulty,
                onCheckedChange = { checked ->
                    onFiltersChange(filters.copy(includeZeroDifficulty = checked))
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = YearPalette.Mocha,
                    uncheckedColor = YearPalette.InkMuted,
                    checkmarkColor = Color.White
                )
            )
            Text(
                "Include 0-difficulty tasks",
                style = MaterialTheme.typography.bodySmall,
                color = YearPalette.InkHeading
            )
        }

        HorizontalDivider(color = YearPalette.LineSubtle)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Task Types",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = YearPalette.InkBody
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = YearPalette.SurfaceMuted,
                    border = BorderStroke(1.dp, YearPalette.LineSubtle)
                ) {
                    Text(
                        "$selectedCount/${taskTypes.size}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        color = YearPalette.InkBody
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = allTypes,
                    onCheckedChange = { checked ->
                        onFiltersChange(
                            filters.copy(
                                allTaskTypes = checked,
                                taskTypeIds = emptyList()
                            )
                        )
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = YearPalette.Mocha,
                        uncheckedColor = YearPalette.InkMuted,
                        checkmarkColor = Color.White
                    )
                )
                Text(
                    "All Task Types",
                    style = MaterialTheme.typography.bodySmall,
                    color = YearPalette.InkHeading
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 176.dp)
                .verticalScroll(rememberScrollState())
        ) {
            taskTypes.forEach { t ->
                val checked = allTypes || selectedIds.contains(t.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (allTypes) {
                                onFiltersChange(
                                    filters.copy(
                                        allTaskTypes = false,
                                        taskTypeIds = listOf(t.id)
                                    )
                                )
                            } else {
                                val exists = selectedIds.contains(t.id)
                                val next = if (exists) selectedIds.filter { it != t.id } else selectedIds + t.id
                                if (next.isEmpty()) {
                                    onFiltersChange(
                                        filters.copy(
                                            allTaskTypes = true,
                                            taskTypeIds = emptyList()
                                        )
                                    )
                                } else {
                                    onFiltersChange(
                                        filters.copy(
                                            allTaskTypes = false,
                                            taskTypeIds = next
                                        )
                                    )
                                }
                            }
                        }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(
                            checkedColor = YearPalette.Mocha,
                            uncheckedColor = YearPalette.InkMuted,
                            checkmarkColor = Color.White
                        )
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                parseCssOrHexColorOrNull(t.colorHex ?: "") ?: YearPalette.Espresso,
                                MaterialTheme.shapes.small
                            )
                    )
                    Text(
                        text = t.name + if (t.isArchived) " (Archived)" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = YearPalette.InkHeading,
                        maxLines = 1
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { onFiltersChange(YearStatsFilters()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = YearPalette.Mocha,
                    contentColor = Color.White
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Clear Filters")
            }
        }
    }
}


@Preview(showBackground = true, widthDp = 390, heightDp = 500)
@Composable
private fun YearFilterPanelPreview() {
    MaterialTheme {
        val sampleTypes = listOf(
            TaskTypeOption(id = "t1", name = "test", colorHex = "#E91E63", isArchived = false),
            TaskTypeOption(id = "t2", name = "Work", colorHex = "#6D4C41", isArchived = false),
            TaskTypeOption(id = "t3", name = "Study", colorHex = "#3F51B5", isArchived = true)
        )
        var filters by remember {
            mutableStateOf(
                YearStatsFilters(
                    includeZeroDifficulty = true,
                    allTaskTypes = true,
                    taskTypeIds = emptyList()
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(YearPalette.BgCream)
                .padding(12.dp)
        ) {
            YearFilterPanel(
                filters = filters,
                taskTypes = sampleTypes,
                onFiltersChange = { filters = it }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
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

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun YearMonthStatCardEmptyPreview() {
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