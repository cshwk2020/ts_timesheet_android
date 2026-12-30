package com.codingmama.draftworkspace.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Minimum time the auto-login screen stays visible before authentication completes. */
public const val AUTOLOGON_MIN_DISPLAY_MS = 1_000L

class AuthViewModel(private val userDao: UserDao) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private var autoLoginAttempted = false

    /** Timestamp when the current auto-login hold started; null when no hold is active. */
    private var autoLogonHoldStartMs: Long? = null

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val defaultUser = runCatching {
                userDao.findById(SessionDefaults.DEFAULT_USER_ID)
            }.getOrNull()

            if (defaultUser != null) {
                // Apply the 2s minimum hold so AuthGateScreen does not flash by.
                holdThenAuthenticate(defaultUser)
            } else {
                _state.update {
                    it.copy(
                        user = null,
                        isAuthenticated = false,
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }

    fun autoLogin() {
        autoLoginAttempted = true
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val existing = runCatching {
                userDao.findByUsername(SessionDefaults.DEFAULT_USERNAME)
            }.getOrNull()

            val user = if (existing == null) {
                val salt = SessionDefaults.DEFAULT_SALT
                val hash = PasswordHasher.hash(SessionDefaults.DEFAULT_PASSWORD, salt)
                val toInsert = AuthUserEntity(
                    userId = SessionDefaults.DEFAULT_USER_ID,
                    username = SessionDefaults.DEFAULT_USERNAME,
                    passwordHash = hash,
                    passwordSalt = salt,
                    jwtTtlHours = null,
                    deletedAt = null
                )
                runCatching<Unit> { userDao.insertUser(toInsert) }
                runCatching { userDao.findByUsername(SessionDefaults.DEFAULT_USERNAME) }.getOrNull()
            } else {
                existing
            }

            if (user != null) {
                holdThenAuthenticate(user)
            } else {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        error = "Auto sign-in failed"
                    )
                }
            }
        }
    }

    /**
     * Enforces the minimum landing-page display, then marks the session authenticated.
     * The timer starts once (shared between checkSession and autoLogin) and is not reset
     * by repeated calls, so the screen always shows for at least 2 seconds total.
     */
    private suspend fun holdThenAuthenticate(user: AuthUserEntity) {
        _state.update { it.copy(isLoading = true, error = null) }

        val startMs = autoLogonHoldStartMs ?: System.currentTimeMillis().also {
            autoLogonHoldStartMs = it
        }

        val elapsed = System.currentTimeMillis() - startMs
        val remaining = (AUTOLOGON_MIN_DISPLAY_MS - elapsed).coerceAtLeast(0L)
        if (remaining > 0L) {
            delay(remaining)
        }

        autoLogonHoldStartMs = null
        _state.update {
            it.copy(
                user = user,
                isAuthenticated = true,
                isLoading = false,
                error = null
            )
        }
    }

    fun login(usernameInput: String, passwordInput: String) {
        val cleanName = usernameInput.trim()
        if (cleanName.isEmpty() || passwordInput.isEmpty()) {
            _state.update { it.copy(error = "Username and password are required") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val user = runCatching { userDao.findByUsername(cleanName) }.getOrNull()
            if (user != null && PasswordHasher.verify(passwordInput, user)) {
                _state.update {
                    it.copy(user = user, isAuthenticated = true, isLoading = false, error = null)
                }
            } else {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        error = "Invalid username or password"
                    )
                }
            }
        }
    }

    fun logout() {
        autoLogonHoldStartMs = null
        _state.update {
            AuthUiState(user = null, isAuthenticated = false, isLoading = false, error = null)
        }
    }

    fun consumeError() {
        _state.update { it.copy(error = null) }
    }

    class AuthViewModelFactory(private val userDao: UserDao) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(userDao) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}