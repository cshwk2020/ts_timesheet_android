package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.codingmama.draftworkspace.calendar.day.CalendarDayModeScreen
import com.codingmama.draftworkspace.calendar.day.DayNavigationBar
import com.codingmama.draftworkspace.calendar.month.CalendarMonthModeScreen
import com.codingmama.draftworkspace.calendar.month.MonthNavigationBar
import com.codingmama.draftworkspace.calendar.week.CalendarWeekModeScreen
import com.codingmama.draftworkspace.calendar.week.WeekNavigationBar
import com.codingmama.draftworkspace.calendar.year.CalendarYearModeScreen
import com.codingmama.draftworkspace.calendar.year.YearNavigationBar
import com.codingmama.draftworkspace.calendar.year.YearStatsFilters
import com.codingmama.draftworkspace.calendar.year.YearStatsUiState
import com.codingmama.draftworkspace.common.CalendarMode
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.codingmama.draftworkspace.R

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