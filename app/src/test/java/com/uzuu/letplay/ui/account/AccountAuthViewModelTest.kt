package com.uzuu.letplay.ui.account

import androidx.lifecycle.ViewModelStore
import com.uzuu.letplay.config.AppConfig
import com.uzuu.letplay.config.AppEnvironment
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.usecase.account.AccountLoginUseCase
import com.uzuu.letplay.domain.usecase.account.AccountRegisterUseCase
import com.uzuu.letplay.domain.usecase.account.GetPublicConfigUseCase
import com.uzuu.letplay.domain.usecase.account.GoogleLoginUseCase
import com.uzuu.letplay.resources.R
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.result.Result
import com.uzuu.letplay.testing.retainForCleanup
import com.uzuu.letplay.ui.base.UiText
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AccountAuthViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val repository = FakeAccountAuthRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun createModel() = AccountAuthViewModel(
        login = AccountLoginUseCase(repository, dispatcher),
        register = AccountRegisterUseCase(repository, dispatcher),
        googleLogin = GoogleLoginUseCase(repository, dispatcher),
        publicConfig = GetPublicConfigUseCase(repository, dispatcher),
        config = AppConfig(AppEnvironment.DEV, "https://api.example.test/")
    ).also { store.retainForCleanup("accountAuth", it) }

    @Test
    fun `invalid form does not call account login`() = runTest(dispatcher) {
        val model = createModel()

        model.submit()
        advanceUntilIdle()

        assertTrue(repository.loginCalls.isEmpty())
        assertFalse(model.uiState.value.busy)
        assertFalse(model.uiState.value.authenticated)
    }

    @Test
    fun `successful login clears password and awaits navigation handling`() = runTest(dispatcher) {
        val model = createModel()
        model.emailChanged(" person@example.com ")
        model.passwordChanged("password123")

        model.submit()
        assertTrue(model.uiState.value.busy)
        advanceUntilIdle()

        assertEquals(listOf("person@example.com" to "password123"), repository.loginCalls)
        assertTrue(model.uiState.value.authenticated)
        assertEquals("", model.uiState.value.password)
        assertFalse(model.uiState.value.busy)

        model.navigationHandled()
        assertFalse(model.uiState.value.authenticated)
    }

    @Test
    fun `login failure exposes the mapped inline error`() = runTest(dispatcher) {
        repository.loginResult = Result.Failure(AppException.ServerError(httpCode = 401))
        val model = createModel()
        model.emailChanged("person@example.com")
        model.passwordChanged("wrong-password")

        model.submit()
        advanceUntilIdle()

        assertFalse(model.uiState.value.authenticated)
        assertEquals(UiText.StringResource(R.string.auth_error_credentials), model.uiState.value.error)
    }

    private class FakeAccountAuthRepository : AccountAuthRepository {
        val loginCalls = mutableListOf<Pair<String, String>>()
        var loginResult: Result<AccountSession> = Result.Success(AccountSession())

        override suspend fun getPublicConfig(): Result<PublicConfig> = Result.Success(PublicConfig())
        override suspend fun getSystemHealth(): Result<SystemHealth> = Result.Success(SystemHealth())

        override suspend fun login(email: String, password: String): Result<AccountSession> {
            loginCalls += email to password
            return loginResult
        }

        override suspend fun register(displayName: String, email: String, password: String): Result<AccountSession> =
            Result.Success(AccountSession(account = Account(email = email, displayName = displayName)))

        override suspend fun loginWithGoogle(credential: String): Result<AccountSession> = Result.Success(AccountSession())
        override suspend fun logout(): Result<Unit> = Result.Success(Unit)
        override suspend fun getCurrentAccount(): Result<Account?> = Result.Success(null)
    }
}
