package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.storage.AccountSessionStorage
import com.uzuu.letplay.data.keo.storage.AppSettingsStorage
import com.uzuu.letplay.data.keo.storage.InMemoryAccountSessionStorage
import com.uzuu.letplay.data.keo.storage.InMemoryRoomTokenStorage
import com.uzuu.letplay.data.keo.storage.RoomTokenStorage
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.flow.Flow

class AppPreferencesRepositoryImpl(
    private val appSettingsStorage: AppSettingsStorage,
    private val accountSessionStorage: AccountSessionStorage = InMemoryAccountSessionStorage(),
    private val roomTokenStorage: RoomTokenStorage = InMemoryRoomTokenStorage(),
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : AppPreferencesRepository {

    override fun observeSettings(): Flow<AppSettings> = appSettingsStorage.observeSettings()

    override suspend fun getSettings(): Result<AppSettings> = executeKeoCall(errorMapper, logger, "getSettings") {
        appSettingsStorage.getSettings()
    }

    override suspend fun isLoggedIn(): Result<Boolean> = executeKeoCall(errorMapper, logger, "isLoggedIn") {
        appSettingsStorage.getSettings().isLoggedIn
    }

    override suspend fun isFirstLaunchApp(): Result<Boolean> = executeKeoCall(errorMapper, logger, "isFirstLaunchApp") {
        appSettingsStorage.getSettings().isFirstLaunchApp
    }

    override suspend fun isFirstLogin(): Result<Boolean> = executeKeoCall(errorMapper, logger, "isFirstLogin") {
        appSettingsStorage.getSettings().isFirstLogin
    }

    override suspend fun isDarkMode(): Result<Boolean> = executeKeoCall(errorMapper, logger, "isDarkMode") {
        appSettingsStorage.getSettings().isDarkMode
    }

    override suspend fun getLanguage(): Result<AppLanguage> = executeKeoCall(errorMapper, logger, "getLanguage") {
        appSettingsStorage.getSettings().language
    }

    override suspend fun saveIsFirstLaunchApp(isFirstLaunch: Boolean): Result<Unit> =
        executeKeoCall(errorMapper, logger, "saveIsFirstLaunchApp") {
            appSettingsStorage.updateSettings { it.copy(isFirstLaunchApp = isFirstLaunch) }
        }

    override suspend fun saveIsFirstLogin(isFirstLogin: Boolean): Result<Unit> = executeKeoCall(errorMapper, logger, "saveIsFirstLogin") {
        appSettingsStorage.updateSettings { it.copy(isFirstLogin = isFirstLogin) }
    }

    override suspend fun saveIsDarkMode(isDarkMode: Boolean): Result<Unit> = executeKeoCall(errorMapper, logger, "saveIsDarkMode") {
        appSettingsStorage.updateSettings { it.copy(isDarkMode = isDarkMode) }
    }

    override suspend fun saveLanguage(language: AppLanguage): Result<Unit> = executeKeoCall(errorMapper, logger, "saveLanguage") {
        appSettingsStorage.updateSettings { it.copy(language = language) }
    }

    override suspend fun clearCurrentUserData(): Result<Unit> = executeKeoCall(errorMapper, logger, "clearCurrentUserData") {
        accountSessionStorage.clearSession()
        roomTokenStorage.clear()
        appSettingsStorage.clearUserSettings()
    }
}
