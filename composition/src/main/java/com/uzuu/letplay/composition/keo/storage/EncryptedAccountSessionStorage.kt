// Corrupt JSON payloads in local storage are safely discarded and treated as signed out.
@file:Suppress("TooGenericExceptionCaught")

package com.uzuu.letplay.composition.keo.storage

import android.content.SharedPreferences
import com.google.gson.Gson
import com.uzuu.letplay.data.keo.storage.AccountSessionStorage
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Android persistent [AccountSessionStorage] backed by [SharedPreferences] (encrypted in production)
 * with lazy hydration on [ioDispatcher] and automatic ISO `expiresAt` expiry clearing.
 */
class EncryptedAccountSessionStorage(
    private val gson: Gson,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.systemUTC(),
    private val prefsProvider: () -> SharedPreferences
) : AccountSessionStorage {

    private val mutex = Mutex()
    private val sessionState = MutableStateFlow<AccountSession?>(null)
    private var hydrated = false
    private val prefs: SharedPreferences by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { prefsProvider() }

    override fun observeSession(): Flow<AccountSession?> = flow {
        ensureHydrated()
        emitAll(sessionState)
    }

    override suspend fun getSession(): AccountSession? = mutex.withLock {
        val current = hydrateLocked() ?: return@withLock null
        if (isExpired(current)) {
            writeSessionLocked(null)
            sessionState.value = null
            null
        } else {
            current
        }
    }

    override suspend fun getAccessToken(): String? = getSession()?.accessToken?.trim()?.takeIf { it.isNotEmpty() }

    override suspend fun saveSession(session: AccountSession) {
        mutex.withLock {
            hydrateLocked()
            val validSession = session.takeUnless(::isExpired)
            writeSessionLocked(validSession)
            sessionState.value = validSession
        }
    }

    override suspend fun updateAccount(account: Account) {
        mutex.withLock {
            val current = hydrateLocked() ?: return@withLock
            if (isExpired(current)) {
                writeSessionLocked(null)
                sessionState.value = null
            } else {
                val updated = current.copy(account = account)
                writeSessionLocked(updated)
                sessionState.value = updated
            }
        }
    }

    override suspend fun clearSession() {
        mutex.withLock {
            hydrated = true
            writeSessionLocked(null)
            sessionState.value = null
        }
    }

    private suspend fun ensureHydrated() {
        mutex.withLock {
            hydrateLocked()
        }
    }

    private suspend fun hydrateLocked(): AccountSession? {
        if (hydrated) {
            return sessionState.value
        }
        val loaded = withContext(ioDispatcher) {
            readSessionFromPrefs()
        }
        val valid = loaded?.takeUnless(::isExpired)
        if (loaded != null && valid == null) {
            writeSessionLocked(null)
        }
        sessionState.value = valid
        hydrated = true
        return valid
    }

    private fun readSessionFromPrefs(): AccountSession? {
        val raw = prefs.getString(KEY_ACCOUNT_SESSION, null)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return try {
            gson.fromJson(raw, AccountSession::class.java)
        } catch (_: RuntimeException) {
            prefs.edit().remove(KEY_ACCOUNT_SESSION).apply()
            null
        }
    }

    private suspend fun writeSessionLocked(session: AccountSession?) {
        withContext(ioDispatcher) {
            val editor = prefs.edit()
            if (session == null) {
                editor.remove(KEY_ACCOUNT_SESSION)
            } else {
                editor.putString(KEY_ACCOUNT_SESSION, gson.toJson(session))
            }
            editor.commit()
        }
    }

    private fun isExpired(session: AccountSession): Boolean {
        val rawExpiresAt = session.expiresAt?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        val parsed = runCatching { Instant.parse(rawExpiresAt) }.getOrNull() ?: return false
        return !parsed.isAfter(clock.instant())
    }

    companion object {
        const val PREFS_FILE_NAME = "keo_secure_session_prefs"
        private const val KEY_ACCOUNT_SESSION = "keo_account_session"
    }
}
