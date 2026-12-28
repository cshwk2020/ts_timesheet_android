package com.codingmama.draftworkspace.common

import java.time.LocalDate

data class MonthDay(
    val date: LocalDate,
    val inMonth: Boolean
)

enum class TimeTarget { START, END }
val DayGridHours: List<Int> = (0..23).toList()
enum class CalendarMode(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year")
}