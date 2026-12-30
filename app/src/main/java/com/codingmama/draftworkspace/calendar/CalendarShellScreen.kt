package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.codingmama.draftworkspace.calendar.day.*
import com.codingmama.draftworkspace.calendar.month.*
import com.codingmama.draftworkspace.calendar.week.*
import com.codingmama.draftworkspace.calendar.year.*
import com.codingmama.draftworkspace.tasks.*
import com.codingmama.draftworkspace.common.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.codingmama.draftworkspace.R
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarShellScreen(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    statsUiState: YearStatsUiState = YearStatsUiState(),
    onStatsFiltersChange: (YearStatsFilters) -> Unit = {},
    content: (@Composable (CalendarUiState, (CalendarUiEvent) -> Unit, Modifier) -> Unit)? = null
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val selectedDate: LocalDate = remember(uiState.selectedDate) {
        runCatching { LocalDate.parse(uiState.selectedDate.toString()) }
            .getOrElse { LocalDate.now() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFFFFFFFF),
                drawerContentColor = Color(0xFF2B1E19),
                windowInsets = WindowInsets.safeDrawing
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                        Text(
                            text = "Timesheet",
                            style = MaterialTheme.typography.titleLarge
                        )

                        if (false) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "User: ${uiState.userId}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,

                                )
                            Text(
                                text = "Session epoch: ${uiState.sessionEpoch}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(onClick = {
                                scope.launch { drawerState.close() }
                                onEvent(CalendarUiEvent.Logout)
                            }) {
                                Icon(
                                    imageVector = Icons.Outlined.RestartAlt,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reset to default user")
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE5DFD9))
                    Spacer(modifier = Modifier.height(8.dp))

                    CalendarMode.entries.forEach { mode ->
                        NavigationDrawerItem(
                            label = { Text(mode.label()) },
                            selected = mode == uiState.selectedMode,
                            icon = { Icon(imageVector = mode.icon(), contentDescription = null) },
                            onClick = {
                                scope.launch { drawerState.close() }
                                onEvent(CalendarUiEvent.SelectMode(mode))
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = Color(0xFFE5DFD9)
                    )

                    CalendarDrawerRoute.entries.forEach { route ->
                        NavigationDrawerItem(
                            label = { Text(route.label) },
                            selected = false,
                            icon = { Icon(imageVector = route.icon, contentDescription = null) },
                            onClick = {
                                scope.launch { drawerState.close() }
                                when (route) {
                                    CalendarDrawerRoute.TASK_TYPES -> onEvent(CalendarUiEvent.OpenTaskTypes)
                                    CalendarDrawerRoute.SETTINGS -> onEvent(CalendarUiEvent.OpenSettings)
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color(0xFFFFFFFF),
            topBar = {

                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            /*
                            Icon(
                                imageVector = Icons.Outlined.Coffee,
                                contentDescription = null,
                                tint = Color(0xFF4A2815),
                                modifier = Modifier.size(22.dp)
                            )

                             */
                            Image(
                                painter = painterResource(id = R.drawable.espresso_cup),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .align(Alignment.CenterVertically)
                            )

                            Text(
                                text = "Timesheet", // or "TIMELOG"
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2B1E19)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFFFFFFF),
                        titleContentColor = Color(0xFF2B1E19),
                        navigationIconContentColor = Color(0xFF2B1E19),
                        actionIconContentColor = Color(0xFF2B1E19)
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(imageVector = Icons.Outlined.Menu, contentDescription = "Open menu")
                        }
                    },
                    actions = {

                        /*
                        TextButton(onClick = { scope.launch { drawerState.open() } }) {
                            Text(uiState.userId, maxLines = 1, color = Color(0xFF2B1E19))
                        }
                        */


                    }
                )

            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFFFFFFFF),
                    contentColor = Color(0xFF2B1E19)
                ) {
                    CalendarMode.entries.forEach { mode ->
                        NavigationBarItem(
                            selected = mode == uiState.selectedMode,
                            onClick = { onEvent(CalendarUiEvent.SelectMode(mode)) },
                            icon = { Icon(imageVector = mode.icon(), contentDescription = null) },
                            label = { Text(mode.label()) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (uiState.selectedMode) {
                    CalendarMode.DAY -> {
                        DayNavigationBar(
                            selectedDate = selectedDate,
                            onSelectDate = { newDate ->
                                onEvent(CalendarUiEvent.SelectDate(newDate))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    CalendarMode.WEEK -> {
                        WeekNavigationBar(
                            selectedDate = selectedDate,
                            onSelectDate = { newDate ->
                                onEvent(CalendarUiEvent.SelectDate(newDate))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    CalendarMode.MONTH -> {
                        MonthNavigationBar(
                            selectedDate = selectedDate,
                            onSelectDate = { newDate ->
                                onEvent(CalendarUiEvent.SelectDate(newDate))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    CalendarMode.YEAR -> {
                        YearNavigationBar(
                            selectedDate = selectedDate,
                            onSelectDate = { newDate ->
                                onEvent(CalendarUiEvent.SelectDate(newDate))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    key(uiState.userId, uiState.sessionEpoch) {
                        val body = content
                        if (body != null) {
                            body(uiState, onEvent, Modifier.fillMaxSize())
                        } else {
                            when (uiState.selectedMode) {
                                CalendarMode.DAY -> CalendarDayModeScreen(
                                    uiState = uiState,
                                    onEvent = onEvent,
                                    modifier = Modifier.fillMaxSize()
                                )

                                CalendarMode.WEEK -> CalendarWeekModeScreen(
                                    uiState = uiState,
                                    onEvent = onEvent,
                                    modifier = Modifier.fillMaxSize()
                                )

                                CalendarMode.MONTH -> CalendarMonthModeScreen(
                                    uiState = uiState,
                                    onEvent = onEvent,
                                    modifier = Modifier.fillMaxSize()
                                )

                                CalendarMode.YEAR -> CalendarYearModeScreen(
                                    statsUiState = statsUiState,
                                    taskTypes = uiState.taskTypes,
                                    onFiltersChange = onStatsFiltersChange,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}




/* ============================================================
   Previews for CalendarShellScreen
   ============================================================ */

private fun previewShellTaskTypes(): List<TaskTypeOption> = listOf(
    TaskTypeOption(id = "t1", name = "Work", colorHex = "#6D4C41", isArchived = false),
    TaskTypeOption(id = "t2", name = "Study", colorHex = "#3F51B5", isArchived = false),
    TaskTypeOption(id = "t3", name = "Personal", colorHex = "#E91E63", isArchived = false)
)

private fun previewShellTasks(): List<TaskItem> {
    val date = LocalDate.of(2026, 12, 30)
    val zone = ZoneId.systemDefault()
    fun ms(hour: Int) = date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    return listOf(
        TaskItem(
            id = "task-1",
            taskDetails = "Morning Standup & Coffee",
            taskTypeId = "t1",
            fromTimestampMs = ms(9),
            toTimestampMs = ms(10),
            status = TaskStatus.DONE,
            difficultyLevel = 2.0
        ),
        TaskItem(
            id = "task-2",
            taskDetails = "Review Auth Gate Code",
            taskTypeId = "t2",
            fromTimestampMs = ms(10),
            toTimestampMs = ms(11),
            status = TaskStatus.PLANNED,
            difficultyLevel = 4.0
        )
    )
}

private fun previewShellUiState(mode: CalendarMode): CalendarUiState =
    CalendarUiState(
        userId = "00000000-0000-0000-0000-000000000001",
        sessionEpoch = 1L,
        selectedDate = LocalDate.of(2026, 12, 30),
        selectedMode = mode,
        tasks = previewShellTasks(),
        taskTypes = previewShellTaskTypes(),
        conflictError = null,
        taskSheetDraft = null,
        pendingDeleteTaskId = null,
        isSavingTask = false
    )

private fun previewShellYearStats(): YearStatsUiState =
    YearStatsUiState(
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
                weeks = listOf(
                    WeekStatItem(51, 1, 1.0, 1.0, 0.0, 1.0, 2.0),
                    WeekStatItem(52, 2, 2.0, 2.0, 0.0, 1.0, 0.0),
                    WeekStatItem(53, 2, 2.0, 2.0, 0.0, 1.0, 3.0)
                )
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
    )

@Preview(name = "Shell — Day", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarShellDayPreview() {
    MaterialTheme {
        CalendarShellScreen(
            uiState = previewShellUiState(CalendarMode.DAY),
            onEvent = {},
            statsUiState = previewShellYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Shell — Week", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarShellWeekPreview() {
    MaterialTheme {
        CalendarShellScreen(
            uiState = previewShellUiState(CalendarMode.WEEK),
            onEvent = {},
            statsUiState = previewShellYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Shell — Month", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarShellMonthPreview() {
    MaterialTheme {
        CalendarShellScreen(
            uiState = previewShellUiState(CalendarMode.MONTH),
            onEvent = {},
            statsUiState = previewShellYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Shell — Year", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarShellYearPreview() {
    MaterialTheme {
        CalendarShellScreen(
            uiState = previewShellUiState(CalendarMode.YEAR),
            onEvent = {},
            statsUiState = previewShellYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

