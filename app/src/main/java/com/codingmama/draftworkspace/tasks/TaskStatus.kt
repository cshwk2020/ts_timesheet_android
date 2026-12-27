package com.codingmama.draftworkspace.tasks

enum class TaskStatus(val dbValue: String) {
    PLANNED("planned"),
    DONE("done");

    companion object {
        fun fromDbValue(value: String): TaskStatus =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown task status: $value")
    }
}
