package com.codingmama.draftworkspace.auth

data class AuthUiState(
    val user: AuthUserEntity? = null,
    val isAuthenticated: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)