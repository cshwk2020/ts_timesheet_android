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

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val defaultUser = userDao.findById(SessionDefaults.DEFAULT_USER_ID)
            _state.update {
                it.copy(
                    user = defaultUser,
                    isAuthenticated = defaultUser != null,
                    isLoading = false,
                    error = null
                )
            }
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
            val user = userDao.findByUsername(cleanName)
            if (user != null && PasswordHasher.verify(passwordInput, user)) {
                _state.update {
                    it.copy(user = user, isAuthenticated = true, isLoading = false)
                }
            } else {
                _state.update {
                    it.copy(isLoading = false, error = "Invalid username or password")
                }
            }
        }
    }

    fun logout() {
        _state.update {
            AuthUiState(user = null, isAuthenticated = false, isLoading = false, error = null)
        }
    }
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