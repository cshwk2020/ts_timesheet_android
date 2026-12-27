package com.codingmama.draftworkspace.types

import java.time.LocalDate

data class SessionDateKey(
    val userId: String,
    val sessionEpoch: Long,
    val date: LocalDate
)