package com.codingmama.draftworkspace.calendar.inputform

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.common.StarGoldColor

@Composable
fun StatusAndDifficultyRow(
    isDone: Boolean,
    difficultyLevel: Double,
    onToggleDone: () -> Unit,
    onDifficultyChange: (Double) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onToggleDone),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null
            )
            Text("Completed", style = MaterialTheme.typography.bodyMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            (1..5).forEach { star ->
                val fullValue = star.toDouble()
                val halfValue = star - 0.5

                IconButton(
                    onClick = {
                        val next: Double = when {
                            difficultyLevel == fullValue -> halfValue
                            difficultyLevel == halfValue -> 0.0
                            else -> fullValue
                        }
                        onDifficultyChange(next)
                    }
                ) {
                    Icon(
                        imageVector = when {
                            difficultyLevel >= fullValue -> Icons.Outlined.Star
                            difficultyLevel >= halfValue -> Icons.Outlined.StarHalf
                            else -> Icons.Outlined.StarBorder
                        },
                        contentDescription = "Difficulty $star",
                        tint = if (difficultyLevel >= halfValue) StarGoldColor else MaterialTheme.colorScheme.outlineVariant
                    )

                }
            }
        }
    }
}