package com.codingmama.draftworkspace.calendar.year

import com.codingmama.draftworkspace.tasks.TaskDao
import com.codingmama.draftworkspace.tasks.TaskEntity
import com.codingmama.draftworkspace.tasks.TaskStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters
import java.util.Locale

class RoomStatsRepository(
    private val taskDao: TaskDao,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : StatsRepository {

    override fun observeYearStats(
        userId: String,
        year: Int,
        includeZeroDifficulty: Boolean,
        taskTypeIds: List<String>
    ): Flow<List<MonthStatItem>> {
        val startDate = LocalDate.of(year, 1, 1)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val endDate = LocalDate.of(year, 12, 31)
            .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

        val startMs = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endMs = endDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

        return taskDao.observeTasksForYearRange(userId, startMs, endMs)
            .map { allTasks ->
                val filtered = allTasks.filter { task ->
                    val difficultyOk = includeZeroDifficulty || (task.difficultyLevel ?: 0.0) > 0.0
                    val typeOk = taskTypeIds.isEmpty() || taskTypeIds.contains(task.taskTypeId)
                    difficultyOk && typeOk
                }
                computeYearStats(year, filtered)
            }
            .flowOn(ioDispatcher)
    }

    private fun computeYearStats(year: Int, tasks: List<TaskEntity>): List<MonthStatItem> {
        val toSeconds = { ts: Long -> (ts / 1000).toInt() }

        fun calcHours(task: TaskEntity): Double {
            val from = toSeconds(task.fromTimestamp).toDouble()
            val to = toSeconds(task.toTimestamp).toDouble()
            return maxOf(0.0, (to - from) / 3600.0)
        }

        fun metrics(taskList: List<TaskEntity>): Metrics {
            val total = taskList.sumOf { calcHours(it) }
            val done = taskList.filter { it.status == TaskStatus.DONE }.sumOf { calcHours(it) }
            val planned = taskList.filter { it.status == TaskStatus.PLANNED }.sumOf { calcHours(it) }
            val completion = if (total > 0) done / total else 0.0
            return Metrics(total, done, planned, completion)
        }


        fun dateOf(task: TaskEntity): LocalDate =
            Instant.ofEpochMilli(task.fromTimestamp).atZone(zoneId).toLocalDate()

        val allWeeks: Map<Int, List<TaskEntity>> = tasks.groupBy { task ->
            val d = dateOf(task)
            d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        }.toSortedMap()

        val weekStats: Map<Int, WeekStatItem> = allWeeks.mapValues { (weekNumber, weekTasks) ->
            val daysActive = weekTasks.map { dateOf(it).toString() }.distinct().size
            val m = metrics(weekTasks)
            val avgDiff = weekTasks.mapNotNull { it.difficultyLevel }.takeIf { it.isNotEmpty() }
                ?.average() ?: 0.0
            WeekStatItem(
                weekNumber = weekNumber,
                daysActive = daysActive,
                totalHours = round1(m.total),
                doneHours = round1(m.done),
                plannedHours = round1(m.planned),
                completionRate = round2(m.completion),
                avgDifficulty = round1(avgDiff)
            )
        }

        val months = mutableListOf<MonthStatItem>()
        for (month in 1..12) {
            val firstOfMonth = LocalDate.of(year, month, 1)
            val lastOfMonth = firstOfMonth.with(TemporalAdjusters.lastDayOfMonth())

            val monthTasks = tasks.filter { task ->
                val d = dateOf(task)
                d.year == year && d.monthValue == month
            }

            val weeksInMonth = weekStats.filterValues { ws ->
                val weekStart = LocalDate.of(year, 1, 4)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    .plusWeeks((ws.weekNumber - 1).toLong())
                val weekEnd = weekStart.plusDays(6)
                weekStart <= lastOfMonth && weekEnd >= firstOfMonth
            }.values.sortedBy { it.weekNumber }.toList()


            val m = metrics(monthTasks)
            val workingDays = monthTasks.map { dateOf(it).toString() }.distinct().size
            val avgHoursPerDay = if (workingDays > 0) round1(m.total / workingDays) else 0.0
            val avgDifficulty = monthTasks.mapNotNull { it.difficultyLevel }.takeIf { it.isNotEmpty() }?.average() ?: 0.0

            months.add(
                MonthStatItem(
                    monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                    monthNumber = month,
                    totalHours = round1(m.total),
                    doneHours = round1(m.done),
                    plannedHours = round1(m.planned),
                    completionRate = round2(m.completion),
                    avgHoursPerDay = avgHoursPerDay,
                    avgDifficulty = round1(avgDifficulty),
                    weeks = weeksInMonth
                )
            )
        }
        return months
    }

    private fun round1(v: Double) = kotlin.math.round(v * 10) / 10.0
    private fun round2(v: Double) = kotlin.math.round(v * 100) / 100.0
}



