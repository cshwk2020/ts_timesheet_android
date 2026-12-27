package com.codingmama.draftworkspace.tasks

import androidx.lifecycle.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.codingmama.draftworkspace.calendar.*

@OptIn(ExperimentalCoroutinesApi::class)
class TaskTypesViewModel(
    private val userId: String,
    private val repository: TaskTypeRepository
) : ViewModel() {

    private val showArchived = MutableStateFlow(false)
    private val editorState = MutableStateFlow(EditorDraft())

    private data class EditorDraft(
        val editing: TaskTypeUiModel? = null,
        val isCreating: Boolean = false,
        val name: String = "",
        val colorHex: Long = TaskTypePalette.first(),
        val validationError: String? = null,
        val errorMessage: String? = null
    )

    val uiState: StateFlow<TaskTypesUiState> = combine(
        showArchived.flatMapLatest { includeArchived ->
            if (includeArchived) repository.observeAllTypes(userId)
            else repository.observeActiveTypes(userId)
        },
        showArchived,
        editorState
    ) { types, archivedVisible, draft ->
        TaskTypesUiState(
            types = types,
            showArchived = archivedVisible,
            isLoading = false,
            editorTarget = draft.editing,
            isCreating = draft.isCreating,
            draftName = draft.name,
            draftColorHex = draft.colorHex,
            validationError = draft.validationError,
            errorMessage = draft.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskTypesUiState()
    )

    fun toggleShowArchived() {
        showArchived.value = !showArchived.value
    }

    fun openCreate() {
        editorState.value = EditorDraft(
            editing = null,
            isCreating = true,
            name = "",
            colorHex = TaskTypePalette.first()
        )
    }

    fun openEdit(type: TaskTypeUiModel) {
        editorState.value = EditorDraft(
            editing = type,
            isCreating = false,
            name = type.name,
            colorHex = parseHexColorArgbOrNull(type.color) ?: TaskTypePalette.first()
        )
    }

    fun dismissEditor() {
        editorState.value = EditorDraft()
    }

    fun onNameChange(value: String) {
        editorState.value = editorState.value.copy(
            name = value,
            validationError = null
        )
    }

    fun onColorSelect(colorHex: Long) {
        editorState.value = editorState.value.copy(colorHex = colorHex)
    }

    fun saveDraft() {
        val current = editorState.value
        val trimmed = current.name.trim()
        if (trimmed.isEmpty()) {
            editorState.value = current.copy(validationError = "Name is required")
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.upsertType(
                    userId = userId,
                    id = current.editing?.id,
                    name = trimmed,
                    colorHex = current.colorHex
                )
            }.onSuccess {
                editorState.value = EditorDraft()
            }.onFailure { err ->
                editorState.value = current.copy(
                    errorMessage = err.message ?: "Failed to save task type"
                )
            }
        }
    }

    fun setArchived(type: TaskTypeUiModel, archived: Boolean) {
        viewModelScope.launch {
            runCatching {
                repository.setArchived(id = type.id, archived = archived)
            }.onFailure { err ->
                editorState.value = editorState.value.copy(
                    errorMessage = err.message ?: "Failed to update archive state"
                )
            }
        }
    }

    fun consumeError() {
        editorState.value = editorState.value.copy(errorMessage = null)
    }

    class Factory(
        private val userId: String,
        private val repository: TaskTypeRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TaskTypesViewModel::class.java))
            return TaskTypesViewModel(userId, repository) as T
        }
    }
}