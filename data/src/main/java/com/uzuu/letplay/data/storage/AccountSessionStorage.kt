package com.uzuu.letplay.data.keo.storage

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * SPI for storing and observing the authenticated Kèo account session.
 * Implementations in `:app` / `:composition` can back this with encrypted DataStore.
 */
interface AccountSessionStorage {
    fun observeSession(): Flow<AccountSession?>
    suspend fun getSession(): AccountSession?
    suspend fun getAccessToken(): String?
    suspend fun saveSession(session: AccountSession)
    suspend fun updateAccount(account: Account)
    suspend fun clearSession()
}

/**
 * Thread-safe in-memory [AccountSessionStorage] that automatically invalidates expired sessions.
 */
class InMemoryAccountSessionStorage(initialSession: AccountSession? = null, private val clock: Clock = Clock.systemUTC()) :
    AccountSessionStorage {

    private val mutex = Mutex()
    private val sessionState = MutableStateFlow(initialSession?.takeUnless(::isExpired))

    override fun observeSession(): Flow<AccountSession?> = sessionState.asStateFlow()

    override suspend fun getSession(): AccountSession? = mutex.withLock {
        val current = sessionState.value ?: return@withLock null
        if (isExpired(current)) {
            sessionState.value = null
            null
        } else {
            current
        }
    }

    override suspend fun getAccessToken(): String? = getSession()?.accessToken?.trim()?.takeIf { it.isNotEmpty() }

    override suspend fun saveSession(session: AccountSession) {
        mutex.withLock {
            sessionState.value = if (isExpired(session)) null else session
        }
    }

    override suspend fun updateAccount(account: Account) {
        mutex.withLock {
            val current = sessionState.value ?: return@withLock
            if (isExpired(current)) {
                sessionState.value = null
            } else {
                sessionState.value = current.copy(account = account)
            }
        }
    }

    override suspend fun clearSession() {
        mutex.withLock {
            sessionState.value = null
        }
    }

    private fun isExpired(session: AccountSession): Boolean {
        val rawExpiresAt = session.expiresAt?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        val parsed = runCatching { Instant.parse(rawExpiresAt) }.getOrNull() ?: return false
        return !parsed.isAfter(clock.instant())
    }
}
