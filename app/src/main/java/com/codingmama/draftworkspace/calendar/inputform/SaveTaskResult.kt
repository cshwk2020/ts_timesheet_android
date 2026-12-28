package com.codingmama.draftworkspace.calendar.inputform

sealed interface SaveTaskResult {
    data object Success : SaveTaskResult
    data class Conflict(val message: String) : SaveTaskResult
    data class Error(val message: String) : SaveTaskResult
}

