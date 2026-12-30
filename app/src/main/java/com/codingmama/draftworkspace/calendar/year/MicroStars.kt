package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.codingmama.draftworkspace.common.StarGoldColor

@Composable
fun MicroStars(rating: Double) {
    val emptyTint = Color(0xFFC8BEB3)
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        for (star in 1..5) {
            val fill = (rating - (star - 1)).coerceIn(0.0, 1.0)
            when {
                fill >= 1.0 -> Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarGoldColor,
                    modifier = Modifier.size(10.dp)
                )
                fill > 0.0 -> Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarGoldColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(10.dp)
                )
                else -> Icon(
                    Icons.Outlined.StarBorder,
                    contentDescription = null,
                    tint = emptyTint,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}