package com.codingmama.draftworkspace.common

import java.time.LocalDate

data class SessionDateKey(
    val userId: String,
    val sessionEpoch: Long,
    val date: LocalDate,
    val mode: CalendarMode
)