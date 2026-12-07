package com.uzuu.letplay.composition.keo.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.uzuu.letplay.data.keo.storage.AppSettingsStorage
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal val Context.keoAppSettingsDataStore by preferencesDataStore(name = "keo_app_settings")

/**
 * Android persistent [AppSettingsStorage] backed by Jetpack Preferences [DataStore].
 */
class DataStoreAppSettingsStorage(
    private val dataStore: DataStore<Preferences>,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AppSettingsStorage {

    private val mutex = Mutex()

    override fun observeSettings(): Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences -> preferences.toAppSettings() }
        .distinctUntilChanged()
        .flowOn(ioDispatcher)

    override suspend fun getSettings(): AppSettings = observeSettings().first()

    override suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        mutex.withLock {
            withContext(ioDispatcher) {
                dataStore.edit { preferences ->
                    val updated = transform(preferences.toAppSettings())
                    preferences[IS_LOGGED_IN] = updated.isLoggedIn
                    preferences[IS_FIRST_LAUNCH_APP] = updated.isFirstLaunchApp
                    preferences[IS_FIRST_LOGIN] = updated.isFirstLogin
                    preferences[IS_DARK_MODE] = updated.isDarkMode
                    preferences[LANGUAGE] = updated.language.localeCode
                }
            }
        }
    }

    override suspend fun clearUserSettings() {
        updateSettings { current ->
            current.copy(
                isLoggedIn = false,
                isFirstLogin = true
            )
        }
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        isLoggedIn = this[IS_LOGGED_IN] ?: false,
        isFirstLaunchApp = this[IS_FIRST_LAUNCH_APP] ?: true,
        isFirstLogin = this[IS_FIRST_LOGIN] ?: true,
        isDarkMode = this[IS_DARK_MODE] ?: false,
        language = AppLanguage.fromCode(this[LANGUAGE])
    )

    private companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_FIRST_LAUNCH_APP = booleanPreferencesKey("is_first_launch_app")
        val IS_FIRST_LOGIN = booleanPreferencesKey("is_first_login")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }
}
