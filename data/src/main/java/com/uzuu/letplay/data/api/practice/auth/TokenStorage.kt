package com.uzuu.letplay.data.api.practice.auth

import com.uzuu.letplay.domain.model.AuthUser
import com.uzuu.letplay.domain.model.SessionInfo
import com.uzuu.letplay.domain.model.TokenPair
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Thread-safe token and session storage holding reactive [SessionInfo] state.
 */
class TokenStorage(initialSession: SessionInfo? = null) {
    private val sessionState = MutableStateFlow<SessionInfo?>(initialSession)
    val sessionFlow: StateFlow<SessionInfo?> = sessionState.asStateFlow()

    @Synchronized
    fun getSession(): SessionInfo? = sessionState.value

    @Synchronized
    fun getAccessToken(): String? = sessionState.value?.tokens?.accessToken

    @Synchronized
    fun getRefreshToken(): String? = sessionState.value?.tokens?.refreshToken

    @Synchronized
    fun saveSession(session: SessionInfo) {
        sessionState.value = session
    }

    @Synchronized
    fun updateTokens(tokens: TokenPair) {
        val current = sessionState.value
        if (current != null) {
            sessionState.value = current.copy(tokens = tokens)
        } else {
            sessionState.value = SessionInfo(
                user = AuthUser(id = "", email = "", name = "", role = ""),
                tokens = tokens
            )
        }
    }

    @Synchronized
    fun clearSession() {
        sessionState.value = null
    }
}
