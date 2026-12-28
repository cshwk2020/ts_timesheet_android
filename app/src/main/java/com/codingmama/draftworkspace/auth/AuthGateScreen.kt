package com.codingmama.draftworkspace.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

/**
 * Hidden auto-login landing.
 * - Shows coffee image while attempting automatic sign-in with default credentials.
 * - If auto-login fails (e.g., DB missing seeded user), shows "Proceed" to retry.
 * - Hidden input fields remain prefilled for structural parity with real login.
 */
@Composable
fun AuthGateScreen(viewModel: AuthViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Prefilled hidden credentials (same values used by viewModel.autoLogin()).
    var username by remember { mutableStateOf(SessionDefaults.DEFAULT_USERNAME) }
    var password by remember { mutableStateOf(SessionDefaults.DEFAULT_PASSWORD) }

    // Prevent auto-login re-trigger on recomposition.
    var attemptedAuto by remember { mutableStateOf(false) }

    // First appearance: if not already authenticated and not loading, try auto login after brief splash.
    LaunchedEffect(Unit) {
        if (!attemptedAuto && !state.isAuthenticated && !state.isLoading) {
            attemptedAuto = true
            delay(400)
            viewModel.autoLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Coffee-themed visual (fallback to icon if drawable missing)
            // Replace R.drawable.coffee_cup_icon with your actual resource name if available.
            // For safety, using Material Coffee icon here.
            Icon(
                imageVector = Icons.Outlined.Coffee,
                contentDescription = "Loading",
                tint = Color(0xFF4A2815),
                modifier = Modifier.size(96.dp)
            )

            when {
                state.isLoading -> {
                    CircularProgressIndicator(color = Color(0xFF4A2815))
                    Text(
                        "Preparing your timesheet...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4A2815)
                    )
                }

                state.isAuthenticated -> {
                    Text(
                        "Ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2B1E19)
                    )
                    // Parent observes authState and switches to CALENDAR screen.
                }

                attemptedAuto -> {
                    Text(
                        "Auto sign-in failed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    state.error?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = {
                            viewModel.consumeError()
                            viewModel.autoLogin()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6D4C41)
                        )
                    ) {
                        Text("Proceed")
                    }
                }

                else -> {
                    Text(
                        "Preparing...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4A2815)
                    )
                }
            }

            // Hidden inputs retained structurally for future real login.
            // Zero-size container so they are not rendered visibly.
            Box(modifier = Modifier.size(0.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it }
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    visualTransformation = PasswordVisualTransformation()
                )
            }
        }
    }
}