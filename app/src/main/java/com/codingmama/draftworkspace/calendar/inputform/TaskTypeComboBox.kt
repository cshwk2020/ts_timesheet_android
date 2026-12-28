package com.codingmama.draftworkspace.calendar.inputform

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codingmama.draftworkspace.tasks.TaskTypeOption
import kotlin.collections.forEach


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTypeComboBox(
    selectedType: TaskTypeOption?,
    selectableTypes: List<TaskTypeOption>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelectType: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange
    ) {
        OutlinedTextField(
            value = selectedType?.let {
                if (it.isArchived) "${it.name} (Archived)" else it.name
            } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Task Type") },
            placeholder = { Text("Select task type") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = true
                )
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            if (selectableTypes.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No task types found") },
                    enabled = false,
                    onClick = {}
                )
            } else {
                selectableTypes.forEach { type ->
                    DropdownMenuItem(
                        text = {
                            Text(if (type.isArchived) "${type.name} (Archived)" else type.name)
                        },
                        onClick = { onSelectType(type.id) }
                    )
                }
            }
        }
    }
}