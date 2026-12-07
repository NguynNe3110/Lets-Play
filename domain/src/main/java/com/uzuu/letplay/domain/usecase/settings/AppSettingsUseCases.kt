package com.uzuu.letplay.domain.usecase.settings

import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.domain.model.InitialAppRoute
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.shared.extension.asAppResult
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class GetAppSettingsOutput(val settings: AppSettings) : BaseOutput
data class LoadInitialRouteOutput(val route: InitialAppRoute) : BaseOutput
data class SaveBooleanFlagInput(val value: Boolean) : BaseInput
data class SaveAppLanguageInput(val language: AppLanguage) : BaseInput

class GetAppSettingsUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(): Result<GetAppSettingsOutput> = repository.getSettings().map(::GetAppSettingsOutput)
}

class ObserveAppSettingsUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    operator fun invoke(): Flow<Result<GetAppSettingsOutput>> = repository.observeSettings().map(::GetAppSettingsOutput).asAppResult()
}

class LoadInitialRouteUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(): Result<LoadInitialRouteOutput> = runCatchingApp {
        val isLoggedIn = repository.isLoggedIn().getOrThrow()
        val isFirstLaunchApp = repository.isFirstLaunchApp().getOrThrow()
        val route = when {
            isLoggedIn -> InitialAppRoute.MAIN
            isFirstLaunchApp -> InitialAppRoute.ONBOARDING
            else -> InitialAppRoute.LOGIN
        }
        LoadInitialRouteOutput(route)
    }
}

class SaveIsFirstLaunchAppUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(params: SaveBooleanFlagInput): Result<NoOutput> = invoke(params.value)

    suspend operator fun invoke(isFirstLaunch: Boolean): Result<NoOutput> = repository.saveIsFirstLaunchApp(isFirstLaunch).map { NoOutput }
}

class SaveIsFirstLoginUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(params: SaveBooleanFlagInput): Result<NoOutput> = invoke(params.value)

    suspend operator fun invoke(isFirstLogin: Boolean): Result<NoOutput> = repository.saveIsFirstLogin(isFirstLogin).map { NoOutput }
}

class SaveIsDarkModeUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(params: SaveBooleanFlagInput): Result<NoOutput> = invoke(params.value)

    suspend operator fun invoke(isDarkMode: Boolean): Result<NoOutput> = repository.saveIsDarkMode(isDarkMode).map { NoOutput }
}

class SaveAppLanguageUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(params: SaveAppLanguageInput): Result<NoOutput> = invoke(params.language)

    suspend operator fun invoke(language: AppLanguage): Result<NoOutput> = repository.saveLanguage(language).map { NoOutput }
}

class ClearCurrentUserDataUseCase @Inject constructor(private val repository: AppPreferencesRepository) {

    suspend operator fun invoke(): Result<NoOutput> = repository.clearCurrentUserData().map { NoOutput }
}
