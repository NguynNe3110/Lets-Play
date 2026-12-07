package com.uzuu.letplay.domain.usecase.account

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.domain.model.InitialAppRoute
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.settings.ClearCurrentUserDataUseCase
import com.uzuu.letplay.domain.usecase.settings.GetAppSettingsOutput
import com.uzuu.letplay.domain.usecase.settings.GetAppSettingsUseCase
import com.uzuu.letplay.domain.usecase.settings.LoadInitialRouteOutput
import com.uzuu.letplay.domain.usecase.settings.LoadInitialRouteUseCase
import com.uzuu.letplay.domain.usecase.settings.ObserveAppSettingsUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveAppLanguageUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveIsDarkModeUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveIsFirstLaunchAppUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveIsFirstLoginUseCase
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.result.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class AccountAuthAndSettingsUseCasesTest {

    private class FakeAccountAuthRepository : AccountAuthRepository {
        var throwCancellation = false
        var logoutCalled = false
        val account = Account(id = "acc-1", email = "user@example.com", displayName = "Lan", userCode = "123456")
        val session = AccountSession(accessToken = "secret-token", expiresAt = "2027-01-01T00:00:00Z", account = account)

        override suspend fun getPublicConfig(): Result<PublicConfig> =
            Result.Success(PublicConfig(vapidPublicKey = "", googleClientId = "google-client"))

        override suspend fun getSystemHealth(): Result<SystemHealth> = Result.Success(SystemHealth(status = "UP", database = true))

        override suspend fun login(email: String, password: String): Result<AccountSession> {
            if (throwCancellation) throw CancellationException("cancelled")
            return Result.Success(session)
        }

        override suspend fun register(displayName: String, email: String, password: String): Result<AccountSession> =
            Result.Success(session.copy(account = account.copy(displayName = displayName, email = email)))

        override suspend fun loginWithGoogle(credential: String): Result<AccountSession> = Result.Success(session)

        override suspend fun logout(): Result<Unit> {
            logoutCalled = true
            return Result.Success(Unit)
        }

        override suspend fun getCurrentAccount(): Result<Account?> = Result.Success(account)
    }

    private class FakeAppPreferencesRepository : AppPreferencesRepository {
        private val flow = MutableStateFlow(AppSettings())
        var cleared = false

        override fun observeSettings(): Flow<AppSettings> = flow
        override suspend fun getSettings(): Result<AppSettings> = Result.Success(flow.value)
        override suspend fun isLoggedIn(): Result<Boolean> = Result.Success(flow.value.isLoggedIn)
        override suspend fun isFirstLaunchApp(): Result<Boolean> = Result.Success(flow.value.isFirstLaunchApp)
        override suspend fun isFirstLogin(): Result<Boolean> = Result.Success(flow.value.isFirstLogin)
        override suspend fun isDarkMode(): Result<Boolean> = Result.Success(flow.value.isDarkMode)
        override suspend fun getLanguage(): Result<AppLanguage> = Result.Success(flow.value.language)

        override suspend fun saveIsFirstLaunchApp(isFirstLaunch: Boolean): Result<Unit> {
            flow.value = flow.value.copy(isFirstLaunchApp = isFirstLaunch)
            return Result.Success(Unit)
        }

        override suspend fun saveIsFirstLogin(isFirstLogin: Boolean): Result<Unit> {
            flow.value = flow.value.copy(isFirstLogin = isFirstLogin)
            return Result.Success(Unit)
        }

        override suspend fun saveIsDarkMode(isDarkMode: Boolean): Result<Unit> {
            flow.value = flow.value.copy(isDarkMode = isDarkMode)
            return Result.Success(Unit)
        }

        override suspend fun saveLanguage(language: AppLanguage): Result<Unit> {
            flow.value = flow.value.copy(language = language)
            return Result.Success(Unit)
        }

        override suspend fun clearCurrentUserData(): Result<Unit> {
            cleared = true
            flow.value = flow.value.copy(isLoggedIn = false)
            return Result.Success(Unit)
        }

        fun setLoggedIn(loggedIn: Boolean) {
            flow.value = flow.value.copy(isLoggedIn = loggedIn)
        }
    }

    @Test
    fun accountAuthUseCasesValidateRedactAndPropagateCancellation() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = FakeAccountAuthRepository()

        val loginUseCase = AccountLoginUseCase(repo, dispatcher)
        val registerUseCase = AccountRegisterUseCase(repo, dispatcher)
        val googleUseCase = GoogleLoginUseCase(repo, dispatcher)
        val logoutUseCase = AccountLogoutUseCase(repo, dispatcher)
        val myAccountUseCase = GetMyAccountUseCase(repo, dispatcher)
        val publicConfigUseCase = GetPublicConfigUseCase(repo, dispatcher)
        val healthUseCase = GetSystemHealthUseCase(repo, dispatcher)

        assertFalse(AccountLoginInput("a@b.com", "secret123").toString().contains("secret123"))
        assertFalse(AccountRegisterInput("Lan", "a@b.com", "secret123").toString().contains("secret123"))
        assertFalse(GoogleLoginInput("id-token-xyz").toString().contains("id-token-xyz"))
        assertFalse(repo.session.toString().contains("secret-token"))

        val invalidEmail = loginUseCase("invalid-email", "password123")
        assertIs<Result.Failure>(invalidEmail)
        assertIs<AppException.ValidationError>(invalidEmail.exception)

        val shortPassword = registerUseCase("Lan", "lan@example.com", "short")
        assertIs<Result.Failure>(shortPassword)
        assertIs<AppException.ValidationError>(shortPassword.exception)

        val loginSuccess = loginUseCase(" user@example.com ", "password123")
        assertIs<Result.Success<AccountSessionOutput>>(loginSuccess)
        assertEquals("123456", loginSuccess.data.session.account.userCode)

        val regSuccess = registerUseCase(" Lan ", "lan@example.com", "password123")
        assertIs<Result.Success<AccountSessionOutput>>(regSuccess)
        assertEquals("Lan", regSuccess.data.session.account.displayName)

        assertIs<Result.Success<AccountSessionOutput>>(googleUseCase("google-id-token"))
        assertIs<Result.Success<NoOutput>>(logoutUseCase())
        assertTrue(repo.logoutCalled)
        assertEquals("acc-1", assertIs<Result.Success<GetMyAccountOutput>>(myAccountUseCase()).data.account?.id)
        assertEquals("google-client", assertIs<Result.Success<GetPublicConfigOutput>>(publicConfigUseCase()).data.config.googleClientId)
        assertTrue(assertIs<Result.Success<GetSystemHealthOutput>>(healthUseCase()).data.health.database)

        repo.throwCancellation = true
        assertFailsWith<CancellationException> { loginUseCase("user@example.com", "password123") }
    }

    @Test
    fun appSettingsUseCasesUpdateAndComputeInitialRoute() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = FakeAppPreferencesRepository()

        val getSettings = GetAppSettingsUseCase(repo, dispatcher)
        val observeSettings = ObserveAppSettingsUseCase(repo, dispatcher)
        val loadRoute = LoadInitialRouteUseCase(repo, dispatcher)
        val saveFirstLaunch = SaveIsFirstLaunchAppUseCase(repo, dispatcher)
        val saveFirstLogin = SaveIsFirstLoginUseCase(repo, dispatcher)
        val saveDarkMode = SaveIsDarkModeUseCase(repo, dispatcher)
        val saveLanguage = SaveAppLanguageUseCase(repo, dispatcher)
        val clearData = ClearCurrentUserDataUseCase(repo, dispatcher)

        assertEquals(InitialAppRoute.ONBOARDING, assertIs<Result.Success<LoadInitialRouteOutput>>(loadRoute()).data.route)

        assertIs<Result.Success<NoOutput>>(saveFirstLaunch(false))
        assertEquals(InitialAppRoute.LOGIN, assertIs<Result.Success<LoadInitialRouteOutput>>(loadRoute()).data.route)

        repo.setLoggedIn(true)
        assertEquals(InitialAppRoute.MAIN, assertIs<Result.Success<LoadInitialRouteOutput>>(loadRoute()).data.route)

        assertIs<Result.Success<NoOutput>>(saveFirstLogin(false))
        assertIs<Result.Success<NoOutput>>(saveDarkMode(true))
        assertIs<Result.Success<NoOutput>>(saveLanguage(AppLanguage.VI))

        val settings = assertIs<Result.Success<GetAppSettingsOutput>>(getSettings()).data.settings
        assertTrue(settings.isDarkMode)
        assertEquals(AppLanguage.VI, settings.language)

        val observed = observeSettings().first()
        assertIs<Result.Success<GetAppSettingsOutput>>(observed)
        assertEquals(AppLanguage.VI, observed.data.settings.language)

        assertIs<Result.Success<NoOutput>>(clearData())
        assertTrue(repo.cleared)
    }
}
