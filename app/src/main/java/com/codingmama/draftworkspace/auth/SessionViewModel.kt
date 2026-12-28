package com.codingmama.draftworkspace.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionDefaults {
    const val DEFAULT_USER_ID = "00000000-0000-0000-0000-000000000001"
    const val DEFAULT_DISPLAY_NAME = "Local"
    const val DEFAULT_USERNAME = "demo"
    const val DEFAULT_SALT = "local_salt_v1"
    const val DEFAULT_PASSWORD = "demo"
}

data class ActiveSession(
    val userId: String = SessionDefaults.DEFAULT_USER_ID,
    val displayName: String = SessionDefaults.DEFAULT_DISPLAY_NAME,
    val sessionEpoch: Int = 1
)

class SessionViewModel(
    private val userDao: UserDao? = null
) : ViewModel() {

    private val _session = MutableStateFlow(ActiveSession())
    val session: StateFlow<ActiveSession> = _session.asStateFlow()

    fun logoutToDefaultUser() {
        val nextEpoch = _session.value.sessionEpoch + 1
        _session.value = ActiveSession(
            userId = SessionDefaults.DEFAULT_USER_ID,
            displayName = SessionDefaults.DEFAULT_DISPLAY_NAME,
            sessionEpoch = nextEpoch
        )
    }

    fun updateSession(userId: String, displayName: String) {
        if (userId.isBlank()) return
        val current = _session.value
        if (current.userId == userId && current.displayName == displayName) return
        _session.value = current.copy(
            userId = userId,
            displayName = displayName,
            sessionEpoch = current.sessionEpoch + 1
        )
    }
}

class SessionViewModelFactory(
    private val userDao: UserDao? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SessionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SessionViewModel(userDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

