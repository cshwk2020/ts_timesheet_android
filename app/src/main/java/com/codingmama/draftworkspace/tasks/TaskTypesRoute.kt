package com.codingmama.draftworkspace.tasks

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.lifecycle.compose.*

@Composable
fun TaskTypesRoute(
    viewModel: TaskTypesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val msg = state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeError()
    }

    TaskTypesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onToggleShowArchived = viewModel::toggleShowArchived,
        onAddClick = viewModel::openCreate,
        onEditClick = viewModel::openEdit,
        onArchiveToggle = { item -> viewModel.setArchived(item, archived = !item.isDeleted) },
        onDismissEditor = viewModel::dismissEditor,
        onDraftNameChange = viewModel::onNameChange,
        onDraftColorSelect = viewModel::onColorSelect,
        onSaveDraft = viewModel::saveDraft,
        modifier = modifier
    )
}