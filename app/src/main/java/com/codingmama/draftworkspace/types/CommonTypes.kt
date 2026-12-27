package com.codingmama.draftworkspace.types

enum class TimeTarget { START, END }

enum class CalendarMode(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year")
}