package com.uzuu.letplay.domain.usecase.settings

import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.domain.model.InitialAppRoute
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseNoInputFlowUseCase
import com.uzuu.letplay.domain.usecase.base.BaseNoInputUseCase
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class GetAppSettingsOutput(val settings: AppSettings) : BaseOutput
data class LoadInitialRouteOutput(val route: InitialAppRoute) : BaseOutput
data class SaveBooleanFlagInput(val value: Boolean) : BaseInput
data class SaveAppLanguageInput(val language: AppLanguage) : BaseInput

class GetAppSettingsUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<GetAppSettingsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): GetAppSettingsOutput = GetAppSettingsOutput(repository.getSettings().getOrThrow())
}

class ObserveAppSettingsUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputFlowUseCase<GetAppSettingsOutput>(dispatcher, logger, errorMapper) {

    override fun execute(params: NoInput): Flow<GetAppSettingsOutput> = repository.observeSettings().map { GetAppSettingsOutput(it) }
}

class LoadInitialRouteUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<LoadInitialRouteOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): LoadInitialRouteOutput {
        val isLoggedIn = repository.isLoggedIn().getOrThrow()
        val isFirstLaunchApp = repository.isFirstLaunchApp().getOrThrow()
        val route = when {
            isLoggedIn -> InitialAppRoute.MAIN
            isFirstLaunchApp -> InitialAppRoute.ONBOARDING
            else -> InitialAppRoute.LOGIN
        }
        return LoadInitialRouteOutput(route)
    }
}

class SaveIsFirstLaunchAppUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SaveBooleanFlagInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SaveBooleanFlagInput): NoOutput {
        repository.saveIsFirstLaunchApp(params.value).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(isFirstLaunch: Boolean): Result<NoOutput> = invoke(SaveBooleanFlagInput(isFirstLaunch))
}

class SaveIsFirstLoginUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SaveBooleanFlagInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SaveBooleanFlagInput): NoOutput {
        repository.saveIsFirstLogin(params.value).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(isFirstLogin: Boolean): Result<NoOutput> = invoke(SaveBooleanFlagInput(isFirstLogin))
}

class SaveIsDarkModeUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SaveBooleanFlagInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SaveBooleanFlagInput): NoOutput {
        repository.saveIsDarkMode(params.value).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(isDarkMode: Boolean): Result<NoOutput> = invoke(SaveBooleanFlagInput(isDarkMode))
}

class SaveAppLanguageUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SaveAppLanguageInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SaveAppLanguageInput): NoOutput {
        repository.saveLanguage(params.language).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(language: AppLanguage): Result<NoOutput> = invoke(SaveAppLanguageInput(language))
}

class ClearCurrentUserDataUseCase(
    private val repository: AppPreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): NoOutput {
        repository.clearCurrentUserData().getOrThrow()
        return NoOutput
    }
}
