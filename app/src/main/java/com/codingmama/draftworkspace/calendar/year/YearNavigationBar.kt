package com.codingmama.draftworkspace.calendar.year

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.common.PrevNextRed
import java.time.LocalDate



@Composable
fun YearNavigationBar(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxWidth(), color = Color.White) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onSelectDate(selectedDate.minusYears(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous year", tint = PrevNextRed)
                }

                Text(
                    text = selectedDate.year.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFF3E2723)
                )

                IconButton(
                    onClick = { onSelectDate(selectedDate.plusYears(1)) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next year", tint = PrevNextRed)
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFF7F5F3),
                border = BorderStroke(1.dp, Color(0xFFE6E0DA)),
                modifier = Modifier.clickable { onSelectDate(LocalDate.now()) }
            ) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF3E2723),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        HorizontalDivider(color = Color(0xFFEDE8E3))
    }
}

