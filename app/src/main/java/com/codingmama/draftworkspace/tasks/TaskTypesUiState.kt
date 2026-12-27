package com.codingmama.draftworkspace.tasks

data class TaskTypesUiState(
    val types: List<TaskTypeUiModel> = emptyList(),
    val showArchived: Boolean = false,
    val isLoading: Boolean = true,
    val editorTarget: TaskTypeUiModel? = null, // null = closed; non-null = editing
    val isCreating: Boolean = false,
    val draftName: String = "",
    val draftColorHex: Long = TaskTypePalette.first(),
    val validationError: String? = null,
    val errorMessage: String? = null
)