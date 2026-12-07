package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.flow.Flow

interface AppPreferencesRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun getSettings(): Result<AppSettings>
    suspend fun isLoggedIn(): Result<Boolean>
    suspend fun isFirstLaunchApp(): Result<Boolean>
    suspend fun isFirstLogin(): Result<Boolean>
    suspend fun isDarkMode(): Result<Boolean>
    suspend fun getLanguage(): Result<AppLanguage>
    suspend fun saveIsFirstLaunchApp(isFirstLaunch: Boolean): Result<Unit>
    suspend fun saveIsFirstLogin(isFirstLogin: Boolean): Result<Unit>
    suspend fun saveIsDarkMode(isDarkMode: Boolean): Result<Unit>
    suspend fun saveLanguage(language: AppLanguage): Result<Unit>
    suspend fun clearCurrentUserData(): Result<Unit>
}
