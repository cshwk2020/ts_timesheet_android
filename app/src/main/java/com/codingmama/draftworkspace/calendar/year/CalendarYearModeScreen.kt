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
fun CalendarYearModeScreen(
    statsUiState: YearStatsUiState,
    taskTypes: List<TaskTypeOption>,
    onFiltersChange: (YearStatsFilters) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPanelOpen by remember { mutableStateOf(false) }
    val filters = statsUiState.filters
    val selectedIds = filters.taskTypeIds
    val allTypes = filters.allTaskTypes
    val selectedCount = if (allTypes) taskTypes.size else selectedIds.size

    val isDefault = filters.includeZeroDifficulty && filters.allTaskTypes && selectedIds.isEmpty()
    val summaryText = buildString {
        append(if (filters.includeZeroDifficulty) "0-difficulty included" else "0-difficulty excluded")
        append(" · ")
        when {
            filters.allTaskTypes -> append("Types: All (${taskTypes.size})")
            selectedIds.isEmpty() -> append("Types: None")
            else -> append(
                "Types: " + taskTypes.filter { selectedIds.contains(it.id) }.joinToString(", ") { it.name }
            )
        }
    }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFFF6F2EC))) {
        // Sticky collapsible filter area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF6F2EC))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE5DFD9), MaterialTheme.shapes.medium)
                    .background(Color.White, MaterialTheme.shapes.medium)
                    .clickable { isPanelOpen = !isPanelOpen }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                .background(Color(0xFF6D4C41), MaterialTheme.shapes.small)
                        )
                    }
                    Text(
                        text = "Filters: $summaryText",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2B1E19),
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isDefault) {
                        TextButton(
                            onClick = { onFiltersChange(YearStatsFilters()) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Reset", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Icon(
                        imageVector = if (isPanelOpen) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = if (isPanelOpen) "Collapse filters" else "Expand filters",
                        tint = Color(0xFF5C534C)
                    )
                }
            }

            if (isPanelOpen) {
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE5DFD9), MaterialTheme.shapes.medium)
                        .background(Color.White, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = filters.includeZeroDifficulty,
                            onCheckedChange = { checked ->
                                onFiltersChange(filters.copy(includeZeroDifficulty = checked))
                            }
                        )
                        Text("Include 0-difficulty tasks", style = MaterialTheme.typography.bodySmall)
                    }

                    HorizontalDivider(color = Color(0xFFEDE8E3))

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
                                color = Color(0xFF5C534C)
                            )
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = Color(0xFFF6F2EC),
                                border = BorderStroke(1.dp, Color(0xFFE5DFD9))
                            ) {
                                Text(
                                    "$selectedCount/${taskTypes.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = Color(0xFF5C534C)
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
                                            taskTypeIds = if (checked) emptyList() else emptyList()
                                        )
                                    )
                                }
                            )
                            Text("All Task Types", style = MaterialTheme.typography.bodySmall)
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
                                Checkbox(checked = checked, onCheckedChange = null)
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(
                                            parseCssOrHexColorOrNull(t.colorHex ?: "") ?: Color(0xFF4A2815),
                                            MaterialTheme.shapes.small
                                        )
                                )
                                Text(
                                    text = t.name + if (t.isArchived) " (Archived)" else "",
                                    style = MaterialTheme.typography.bodySmall,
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41))
                        ) {
                            Text("Clear Filters")
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFFE5DFD9))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (statsUiState.isLoading && statsUiState.months.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading Year Statistics...", color = Color(0xFF5C534C))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 220.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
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
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5DFD9)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        Text(
                            "Updating...",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}


