package com.uzuu.letplay.ui.onboarding

import androidx.lifecycle.ViewModelStore
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.usecase.settings.SaveIsFirstLaunchAppUseCase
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val repository = FakeAppPreferencesRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun createModel() = OnboardingViewModel(
        SaveIsFirstLaunchAppUseCase(repository, dispatcher)
    ).also { store.retainForCleanup("onboarding", it) }

    @Test
    fun `completion saves first launch state and waits for navigation handling`() = runTest(dispatcher) {
        val model = createModel()

        model.complete()
        assertTrue(model.uiState.value.busy)
        advanceUntilIdle()

        assertEquals(listOf(false), repository.savedFirstLaunchValues)
        assertTrue(model.uiState.value.completed)
        assertFalse(model.uiState.value.busy)

        model.complete()
        advanceUntilIdle()
        assertEquals(listOf(false), repository.savedFirstLaunchValues)

        model.navigationHandled()
        assertFalse(model.uiState.value.completed)
    }

    @Test
    fun `save failure clears busy state and exposes inline error`() = runTest(dispatcher) {
        repository.saveFailure = AppException.NetworkError()
        val model = createModel()

        model.complete()
        advanceUntilIdle()

        assertFalse(model.uiState.value.busy)
        assertFalse(model.uiState.value.completed)
        assertEquals(UiText.StringResource(R.string.onboarding_save_failed), model.uiState.value.error)
    }

    private class FakeAppPreferencesRepository : AppPreferencesRepository {
        val savedFirstLaunchValues = mutableListOf<Boolean>()
        var saveFailure: AppException? = null

        override fun observeSettings(): Flow<AppSettings> = flowOf(AppSettings())
        override suspend fun getSettings(): Result<AppSettings> = Result.Success(AppSettings())
        override suspend fun isLoggedIn(): Result<Boolean> = Result.Success(false)
        override suspend fun isFirstLaunchApp(): Result<Boolean> = Result.Success(true)
        override suspend fun isFirstLogin(): Result<Boolean> = Result.Success(true)
        override suspend fun isDarkMode(): Result<Boolean> = Result.Success(false)
        override suspend fun getLanguage(): Result<AppLanguage> = Result.Success(AppLanguage.EN)

        override suspend fun saveIsFirstLaunchApp(isFirstLaunch: Boolean): Result<Unit> {
            savedFirstLaunchValues += isFirstLaunch
            return saveFailure?.let { Result.Failure(it) } ?: Result.Success(Unit)
        }

        override suspend fun saveIsFirstLogin(isFirstLogin: Boolean): Result<Unit> = Result.Success(Unit)
        override suspend fun saveIsDarkMode(isDarkMode: Boolean): Result<Unit> = Result.Success(Unit)
        override suspend fun saveLanguage(language: AppLanguage): Result<Unit> = Result.Success(Unit)
        override suspend fun clearCurrentUserData(): Result<Unit> = Result.Success(Unit)
    }
}
