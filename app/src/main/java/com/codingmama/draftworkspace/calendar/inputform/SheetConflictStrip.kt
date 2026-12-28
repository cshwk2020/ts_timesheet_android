package com.codingmama.draftworkspace.calendar.inputform

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp

// Inside TaskEditorBottomSheet.kt (directly below drag handle, above "Add Task" / "Edit Task")
@Composable
fun SheetConflictStrip(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember(message) { mutableStateOf(false) }
    var hasOverflow by remember(message) { mutableStateOf(false) }

    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        val text = message.orEmpty()
        Surface(
            color = Color(0xFFF3E2E0),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .animateContentSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = hasOverflow || expanded) { expanded = !expanded }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    color = Color(0xFF6E231D),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = if (expanded) 6 else 1,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result ->
                        if (!expanded) {
                            hasOverflow = result.hasVisualOverflow
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss conflict",
                        tint = Color(0xFF6E231D),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}