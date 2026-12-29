package com.codingmama.draftworkspace.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.R

@Composable
fun AuthGateContent(
    isLoading: Boolean,
    isAuthenticated: Boolean,
    attemptedAuto: Boolean,
    error: String?,
    onRetryAutoLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9F7F5))
    ) {
        // Centered Branding
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "TIMELOG",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3B2314)
            )
            Text(
                text = "Log your hours, savor your time",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6D4C41)
            )
            Image(
                painter = painterResource(id = R.drawable.espresso_cup),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        // Loading / status area
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(min = 140.dp)
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF4A2815),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Logging in...",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4A2815)
                        )
                    }
                }
                isAuthenticated -> {
                    Text(
                        text = "Ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2B1E19)
                    )
                }
                attemptedAuto -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Auto sign-in failed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        error?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = onRetryAutoLogin,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6D4C41)
                            )
                        ) {
                            Text("Proceed")
                        }
                    }
                }
                else -> {
                    Text(
                        text = "Preparing...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4A2815)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AuthGateLoadingPreview() {
    MaterialTheme {
        AuthGateContent(
            isLoading = true,
            isAuthenticated = false,
            attemptedAuto = false,
            error = null,
            onRetryAutoLogin = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AuthGateErrorPreview() {
    MaterialTheme {
        AuthGateContent(
            isLoading = false,
            isAuthenticated = false,
            attemptedAuto = true,
            error = "Token expired",
            onRetryAutoLogin = {}
        )
    }
}