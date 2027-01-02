package com.codingmama.draftworkspace.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.R
import com.codingmama.draftworkspace.calendar.year.YearPalette

@Composable
fun SettingsScreen(
    appVersion: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsContent(
        appVersion = appVersion,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    appVersion: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YearPalette.BgCream)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Coffee hero ────────────────────────────────────────
        Image(
            painter = painterResource(id = R.drawable.espresso_cup),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(120.dp)
                .padding(top = 8.dp)
        )

        Text(
            text = "TIMELOG",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = YearPalette.InkHeading
        )
        Text(
            text = "Log your hours, savor your time",
            style = MaterialTheme.typography.bodySmall,
            color = YearPalette.InkMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        // ── About card ─────────────────────────────────────────
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = YearPalette.SurfaceWarm,
            border = BorderStroke(1.dp, YearPalette.LineSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = YearPalette.InkHeading
                )
                HorizontalDivider(color = YearPalette.LineSubtle)

                SettingsRow(
                    icon = Icons.Outlined.Info,
                    label = "Version",
                    value = appVersion
                )
                SettingsRow(
                    icon = Icons.Outlined.Storage,
                    label = "Storage",
                    value = "Local device only"
                )
                SettingsRow(
                    icon = Icons.Outlined.Lock,
                    label = "Privacy",
                    value = "Data stays on this device"
                )
            }
        }

        // ── Placeholder for future backup/settings ─────────────
        /*
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = YearPalette.SurfaceWarm,
            border = BorderStroke(1.dp, YearPalette.LineSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Backup,
                    contentDescription = null,
                    tint = YearPalette.Mocha,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Backup & more options",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = YearPalette.InkHeading
                )
                Text(
                    text = "Coming soon. Your tasks stay safely on this device for now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = YearPalette.InkMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
        */
        
        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, YearPalette.LineStrong),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = YearPalette.InkHeading
            )
        ) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Back to Calendar")
        }
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = YearPalette.InkMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = YearPalette.InkBody
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = YearPalette.InkMuted,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen(
            appVersion = "1.0.0",
            onBack = {}
        )
    }
}