package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*

@Composable
fun DayHourSlotRow(
    hourLabel: String,
    modifier: Modifier = Modifier,
    dividerColor: Color = Color(0xFF2B1E19).copy(alpha = 0.18f),
    content: @Composable BoxScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = dividerColor,
                    start = Offset(0f, size.height - strokeWidth / 2f),
                    end = Offset(size.width, size.height - strokeWidth / 2f),
                    strokeWidth = strokeWidth
                )
            },
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = hourLabel,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF5C4B42),
            modifier = Modifier
                .width(76.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp, horizontal = 8.dp),
            content = content
        )
    }
}