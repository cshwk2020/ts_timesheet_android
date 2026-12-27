package com.codingmama.draftworkspace.tasks

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codingmama.draftworkspace.calendar.parseHexColorArgbOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTypesScreen(
    state: TaskTypesUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onToggleShowArchived: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (TaskTypeUiModel) -> Unit,
    onArchiveToggle: (TaskTypeUiModel) -> Unit,
    onDismissEditor: () -> Unit,
    onDraftNameChange: (String) -> Unit,
    onDraftColorSelect: (Long) -> Unit,
    onSaveDraft: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Task Types") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onToggleShowArchived) {
                        Text(if (state.showArchived) "Hide Archived" else "Show Archived")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add task type")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            items(state.types, key = { it.id }) { item ->

                val swatchColor = parseHexColorArgbOrNull(item.color)?.let(::Color)
                    ?: MaterialTheme.colorScheme.primary

                ListItem(
                    headlineContent = { Text(item.name) },
                    supportingContent = {
                        if (item.isDeleted) Text("Archived (hidden in picker)")
                    },
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                        )
                    },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { onEditClick(item) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { onArchiveToggle(item) }) {
                                Icon(
                                    imageVector = if (item.isDeleted) {
                                        Icons.Default.Unarchive
                                    } else {
                                        Icons.Default.Archive
                                    },
                                    contentDescription = if (item.isDeleted) "Restore" else "Archive"
                                )
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }

        if (state.isCreating || state.editorTarget != null) {
            ModalBottomSheet(onDismissRequest = onDismissEditor) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (state.editorTarget == null) "New Task Type" else "Edit Task Type",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.draftName,
                        onValueChange = onDraftNameChange,
                        label = { Text("Name") },
                        singleLine = true,
                        isError = state.validationError != null,
                        supportingText = state.validationError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaskTypePalette.swatches.forEach { swatch ->
                            val selected = swatch == state.draftColorHex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatch))
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                width = 2.5.dp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                shape = CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onDraftColorSelect(swatch) }
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismissEditor) { Text("Cancel") }
                        Spacer(Modifier.size(8.dp))
                        Button(onClick = onSaveDraft) { Text("Save") }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}