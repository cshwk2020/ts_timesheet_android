package com.codingmama.draftworkspace.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.*

object SessionDefaults {
    const val DEFAULT_USER_ID = "local_default_user"
    const val DEFAULT_DISPLAY_NAME = "Default User"
}


data class ActiveSession(
    val userId: String = SessionDefaults.DEFAULT_USER_ID,
    val displayName: String = SessionDefaults.DEFAULT_DISPLAY_NAME,
    val sessionEpoch: Int = 1 // increments on "logout/reset" to prove state reset without logon screen
)

class SessionViewModel(
    private val userDao: UserDao? = null // optional while bypassing auth; wire Room later
) : ViewModel() {

    private val _session = MutableStateFlow(ActiveSession())
    val session: StateFlow<ActiveSession> = _session.asStateFlow()

    /**
     * Bypasses logon prompt: "logout" resets back to the default user session
     * instead of navigating to a login screen.
     */
    fun logoutToDefaultUser() {
        val nextEpoch = _session.value.sessionEpoch + 1
        _session.value = ActiveSession(
            userId = SessionDefaults.DEFAULT_USER_ID,
            displayName = SessionDefaults.DEFAULT_DISPLAY_NAME,
            sessionEpoch = nextEpoch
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


