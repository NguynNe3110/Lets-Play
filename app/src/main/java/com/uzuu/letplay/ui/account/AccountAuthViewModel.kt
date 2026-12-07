package com.uzuu.letplay.ui.account

import androidx.lifecycle.viewModelScope
import com.uzuu.letplay.config.AppConfig
import com.uzuu.letplay.domain.usecase.account.AccountLoginUseCase
import com.uzuu.letplay.domain.usecase.account.AccountRegisterUseCase
import com.uzuu.letplay.domain.usecase.account.GetPublicConfigUseCase
import com.uzuu.letplay.domain.usecase.account.GoogleLoginUseCase
import com.uzuu.letplay.resources.R
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.ui.base.BaseViewModel
import com.uzuu.letplay.ui.base.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AccountAuthViewModel @Inject constructor(
    private val login: AccountLoginUseCase,
    private val register: AccountRegisterUseCase,
    private val googleLogin: GoogleLoginUseCase,
    private val publicConfig: GetPublicConfigUseCase,
    private val config: AppConfig
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(AccountAuthUiState())
    val uiState = _uiState.asStateFlow()

    fun emailChanged(value: String) = edit { copy(email = value.take(254)) }
    fun passwordChanged(value: String) = edit { copy(password = value.take(72)) }
    fun nameChanged(value: String) = edit { copy(displayName = value.take(60)) }
    fun togglePassword() = edit { copy(passwordVisible = !passwordVisible) }
    fun toggleMode() = edit { copy(registering = !registering) }

    private fun edit(transform: AccountAuthUiState.() -> AccountAuthUiState) {
        if (!_uiState.value.busy) _uiState.update { it.transform().copy(error = null) }
    }

    fun submit() {
        val snapshot = _uiState.value
        if (snapshot.busy || snapshot.authenticated || !snapshot.canSubmit) return
        _uiState.update { it.copy(busy = true, error = null) }
        viewModelScope.launch {
            try {
                actionRunner.execute(
                    key = null,
                    action = {
                        if (snapshot.registering) {
                            register(snapshot.displayName, snapshot.email, snapshot.password)
                        } else {
                            login(snapshot.email, snapshot.password)
                        }
                    },
                    onSuccess = { authenticated() },
                    onFailure = { error -> _uiState.update { it.copy(error = accountAuthError(error, snapshot.registering)) } }
                )
            } finally {
                _uiState.update { it.copy(busy = false) }
            }
        }
    }

    // Called from the screen's coroutine scope: Activity-bound credential UI is cancelled when its screen leaves composition.
    suspend fun signInWithGoogle(requestCredential: suspend (String) -> String?) {
        if (_uiState.value.busy || _uiState.value.authenticated) return
        _uiState.update { it.copy(busy = true, googleBusy = true, error = null) }
        try {
            actionRunner.executeThrowing(
                key = null,
                action = {
                    val clientId = config.googleServerClientId.trim().ifEmpty {
                        publicConfig().getOrThrow().config.googleClientId.orEmpty().trim()
                    }
                    if (clientId.isEmpty()) {
                        _uiState.update { it.copy(error = UiText.StringResource(R.string.auth_google_unavailable)) }
                        false
                    } else {
                        val credential = requestCredential(clientId) ?: return@executeThrowing false
                        googleLogin(credential).getOrThrow()
                        true
                    }
                },
                onSuccess = { signedIn -> if (signedIn) authenticated() },
                onFailure = { error -> _uiState.update { it.copy(error = accountAuthError(error, it.registering)) } }
            )
        } finally {
            _uiState.update { it.copy(busy = false, googleBusy = false) }
        }
    }

    private fun authenticated() {
        _uiState.update { it.copy(password = "", passwordVisible = false, authenticated = true, error = null) }
    }

    fun navigationHandled() {
        _uiState.update { it.copy(authenticated = false) }
    }
}
