package com.uzuu.letplay.ui.onboarding

import com.uzuu.letplay.domain.usecase.settings.SaveIsFirstLaunchAppUseCase
import com.uzuu.letplay.resources.R
import com.uzuu.letplay.ui.base.BaseViewModel
import com.uzuu.letplay.ui.base.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OnboardingUiState(val busy: Boolean = false, val completed: Boolean = false, val error: UiText? = null)

@HiltViewModel
class OnboardingViewModel @Inject constructor(private val saveFirstLaunch: SaveIsFirstLaunchAppUseCase) : BaseViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()

    fun complete() {
        if (_uiState.value.busy || _uiState.value.completed) return
        _uiState.update { it.copy(busy = true, error = null) }
        launchOperation(
            key = null,
            showError = false,
            action = { saveFirstLaunch(false) },
            onSuccess = { _uiState.update { it.copy(busy = false, completed = true) } },
            onFailure = { _uiState.update { it.copy(busy = false, error = UiText.StringResource(R.string.onboarding_save_failed)) } }
        )
    }

    fun navigationHandled() {
        _uiState.update { it.copy(completed = false) }
    }
}
