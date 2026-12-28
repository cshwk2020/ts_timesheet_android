package com.codingmama.draftworkspace.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val userDao: UserDao) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private var autoLoginAttempted = false

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val defaultUser = runCatching {
                userDao.findById(SessionDefaults.DEFAULT_USER_ID)
            }.getOrNull()

            if (defaultUser != null) {
                _state.update {
                    it.copy(
                        user = defaultUser,
                        isAuthenticated = true,
                        isLoading = false,
                        error = null
                    )
                }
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
            val existing = runCatching {
                userDao.findByUsername(SessionDefaults.DEFAULT_USERNAME)
            }.getOrNull()

            if (existing == null) {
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
                runCatching<Unit> {
                    userDao.insertUser(toInsert)
                }
            }
            login(
                usernameInput = SessionDefaults.DEFAULT_USERNAME,
                passwordInput = SessionDefaults.DEFAULT_PASSWORD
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