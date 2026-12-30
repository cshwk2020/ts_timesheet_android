package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.tasks.TaskTypeOption

@Composable
fun CalendarYearModeScreen(
    statsUiState: YearStatsUiState,
    taskTypes: List<TaskTypeOption>,
    onFiltersChange: (YearStatsFilters) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPanelOpen by remember { mutableStateOf(false) }
    val filters = statsUiState.filters

    val isDefault = filters.includeZeroDifficulty &&
            filters.allTaskTypes &&
            filters.taskTypeIds.isEmpty()

    val summaryText = buildString {
        append(if (filters.includeZeroDifficulty) "0-difficulty included" else "0-difficulty excluded")
        append(" · ")
        when {
            filters.allTaskTypes -> append("Types: All (${taskTypes.size})")
            filters.taskTypeIds.isEmpty() -> append("Types: None")
            else -> append(
                "Types: " + taskTypes
                    .filter { filters.taskTypeIds.contains(it.id) }
                    .joinToString(", ") { it.name }
            )
        }
    }

    CalendarYearModeContent(
        statsUiState = statsUiState,
        taskTypes = taskTypes,
        filters = filters,
        isPanelOpen = isPanelOpen,
        onTogglePanel = { isPanelOpen = !isPanelOpen },
        onFiltersChange = onFiltersChange,
        summaryText = summaryText,
        isDefault = isDefault,
        modifier = modifier
    )
}

/* ============================================================
   Stateless content — previewable
   ============================================================ */
@Composable
fun CalendarYearModeContent(
    statsUiState: YearStatsUiState,
    taskTypes: List<TaskTypeOption>,
    filters: YearStatsFilters,
    isPanelOpen: Boolean,
    onTogglePanel: () -> Unit,
    onFiltersChange: (YearStatsFilters) -> Unit,
    summaryText: String,
    isDefault: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(YearPalette.BgCream)) {
        // ── SINGLE collapsible filter header (fixed height — no jump) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(52.dp)                                  // ✅ fixed height
                .border(1.dp, YearPalette.LineSubtle, MaterialTheme.shapes.medium)
                .background(YearPalette.RailBackground, MaterialTheme.shapes.medium)
                .clickable(onClick = onTogglePanel)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isDefault) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(YearPalette.InkBody, MaterialTheme.shapes.small)
                    )
                }
                Text(
                    text = "Filters: $summaryText",
                    style = MaterialTheme.typography.bodySmall,
                    color = YearPalette.InkHeading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,           // ✅ prevents width reflow
                    modifier = Modifier.weight(1f)
                )
            }

            // Fixed-height right slot so Reset appearing doesn't shift the row
            Row(
                modifier = Modifier.height(32.dp),              // ✅ fixed slot
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isDefault) {
                    TextButton(
                        onClick = { onFiltersChange(YearStatsFilters()) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Reset", style = MaterialTheme.typography.labelSmall, color = YearPalette.Mocha)
                    }
                }
                Icon(
                    imageVector = if (isPanelOpen) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                    contentDescription = if (isPanelOpen) "Collapse filters" else "Expand filters",
                    tint = YearPalette.InkBody
                )
            }
        }

        if (isPanelOpen) {
            YearFilterPanel(
                filters = filters,
                taskTypes = taskTypes,
                onFiltersChange = onFiltersChange,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        HorizontalDivider(color = YearPalette.LineSubtle)

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (statsUiState.isLoading && statsUiState.months.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading Year Statistics...", color = YearPalette.InkBody)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 220.dp),
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(statsUiState.months, key = { it.monthNumber }) { month ->
                        YearMonthStatCard(month = month, currentYear = statsUiState.year)
                    }
                }
                if (statsUiState.isRefreshing && statsUiState.months.isNotEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = YearPalette.SurfaceWarm,
                        border = BorderStroke(1.dp, YearPalette.LineStrong),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                    ) {
                        Text(
                            "Updating...",
                            style = MaterialTheme.typography.labelSmall,
                            color = YearPalette.InkBody,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun sampleWeekStats(): List<WeekStatItem> = listOf(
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

private fun sampleTaskTypes(): List<TaskTypeOption> = listOf(
    TaskTypeOption(id = "t1", name = "test", colorHex = "#E91E63", isArchived = false),
    TaskTypeOption(id = "t2", name = "Work", colorHex = "#6D4C41", isArchived = false),
    TaskTypeOption(id = "t3", name = "Study", colorHex = "#3F51B5", isArchived = true)
)

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarYearModeScreenWithDataPreview() {
    MaterialTheme {
        CalendarYearModeScreen(
            statsUiState = YearStatsUiState(
                year = 2026,
                isLoading = false,
                isRefreshing = false,
                filters = YearStatsFilters(
                    includeZeroDifficulty = true,
                    allTaskTypes = true,
                    taskTypeIds = emptyList()
                ),
                errorMessage = null,
                months = listOf(
                    MonthStatItem(
                        monthName = "December",
                        monthNumber = 12,
                        totalHours = 5.0,
                        doneHours = 5.0,
                        plannedHours = 0.0,
                        completionRate = 1.0,
                        avgHoursPerDay = 1.0,
                        avgDifficulty = 1.0,
                        weeks = sampleWeekStats()
                    ),
                    MonthStatItem(
                        monthName = "January",
                        monthNumber = 1,
                        totalHours = 0.0,
                        doneHours = 0.0,
                        plannedHours = 0.0,
                        completionRate = 0.0,
                        avgHoursPerDay = 0.0,
                        avgDifficulty = 0.0,
                        weeks = emptyList()
                    )
                )
            ),
            taskTypes = sampleTaskTypes(),
            onFiltersChange = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarYearModeScreenLoadingPreview() {
    MaterialTheme {
        CalendarYearModeScreen(
            statsUiState = YearStatsUiState(
                year = 2026,
                isLoading = true,
                isRefreshing = false,
                filters = YearStatsFilters(
                    includeZeroDifficulty = false,
                    allTaskTypes = false,
                    taskTypeIds = listOf("t1")
                ),
                errorMessage = null,
                months = emptyList()
            ),
            taskTypes = sampleTaskTypes(),
            onFiltersChange = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarYearModeScreenRefreshingPreview() {
    MaterialTheme {
        CalendarYearModeScreen(
            statsUiState = YearStatsUiState(
                year = 2026,
                isLoading = false,
                isRefreshing = true,
                filters = YearStatsFilters(),
                errorMessage = null,
                months = listOf(
                    MonthStatItem(
                        monthName = "December",
                        monthNumber = 12,
                        totalHours = 5.0,
                        doneHours = 5.0,
                        plannedHours = 0.0,
                        completionRate = 1.0,
                        avgHoursPerDay = 1.0,
                        avgDifficulty = 1.0,
                        weeks = sampleWeekStats()
                    )
                )
            ),
            taskTypes = sampleTaskTypes(),
            onFiltersChange = {}
        )
    }
}