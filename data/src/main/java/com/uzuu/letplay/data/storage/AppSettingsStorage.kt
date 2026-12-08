package com.uzuu.letplay.data.keo.storage

import com.uzuu.letplay.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * SPI for storing and observing application UI/onboarding/session flags.
 */
interface AppSettingsStorage {
    fun observeSettings(): Flow<AppSettings>
    suspend fun getSettings(): AppSettings
    suspend fun updateSettings(transform: (AppSettings) -> AppSettings)
    suspend fun clearUserSettings()
}

/**
 * Thread-safe in-memory [AppSettingsStorage].
 */
class InMemoryAppSettingsStorage(initialSettings: AppSettings = AppSettings()) : AppSettingsStorage {

    private val mutex = Mutex()
    private val settingsState = MutableStateFlow(initialSettings)

    override fun observeSettings(): Flow<AppSettings> = settingsState.asStateFlow()

    override suspend fun getSettings(): AppSettings = mutex.withLock {
        settingsState.value
    }

    override suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        mutex.withLock {
            settingsState.value = transform(settingsState.value)
        }
    }

    override suspend fun clearUserSettings() {
        mutex.withLock {
            settingsState.value = settingsState.value.copy(
                isLoggedIn = false,
                isFirstLogin = true
            )
        }
    }
}
