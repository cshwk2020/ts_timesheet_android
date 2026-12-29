package com.codingmama.draftworkspace.auth

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AuthGateScreen(viewModel: AuthViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var attemptedAuto by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoading, state.isAuthenticated, attemptedAuto) {
        if (!attemptedAuto && !state.isAuthenticated && !state.isLoading) {
            attemptedAuto = true
            viewModel.autoLogin()
        }
    }

    AuthGateContent(
        isLoading = state.isLoading,
        isAuthenticated = state.isAuthenticated,
        attemptedAuto = attemptedAuto,
        error = state.error,
        onRetryAutoLogin = {
            viewModel.consumeError()
            viewModel.autoLogin()
        }
    )
}