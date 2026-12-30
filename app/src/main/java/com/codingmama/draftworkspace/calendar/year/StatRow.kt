package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun StatRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color = YearPalette.InkBody
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = YearPalette.InkHeading)
    }
}



@Preview(showBackground = true, widthDp = 280)
@Composable
private fun StatRowPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(YearPalette.BgCream)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatRow(
                icon = Icons.Outlined.Schedule,
                text = "5.0 hrs total",
                tint = YearPalette.InkBody
            )
            StatRow(
                icon = Icons.Outlined.CheckCircle,
                text = "Done: 5.0h",
                tint = YearPalette.InkBody
            )
            StatRow(
                icon = Icons.Outlined.RadioButtonUnchecked,
                text = "Planned: 0.0h",
                tint = YearPalette.InkBody
            )
            StatRow(
                icon = Icons.Outlined.CalendarToday,
                text = "1.0 hrs / day · 100%",
                tint = YearPalette.InkBody
            )
        }
    }
}


