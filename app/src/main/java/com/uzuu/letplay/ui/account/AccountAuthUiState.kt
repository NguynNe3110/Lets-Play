package com.uzuu.letplay.ui.account

import com.uzuu.letplay.resources.R
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.error.NetworkErrorKind
import com.uzuu.letplay.ui.base.UiText

data class AccountAuthUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val registering: Boolean = false,
    val passwordVisible: Boolean = false,
    val busy: Boolean = false,
    val googleBusy: Boolean = false,
    val authenticated: Boolean = false,
    val error: UiText? = null
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.isNotEmpty() && (!registering || displayName.isNotBlank())

    override fun toString(): String = "AccountAuthUiState(registering=$registering, busy=$busy, authenticated=$authenticated)"
}

internal fun accountAuthError(error: AppException, registering: Boolean): UiText {
    val resource = when (error) {
        is AppException.ValidationError -> when (error.field) {
            "email" -> R.string.auth_error_invalid_email
            "displayName" -> R.string.auth_error_name
            "password" -> if (registering) R.string.auth_error_password_length else R.string.auth_error_login_password
            else -> R.string.error_validation_generic
        }

        is AppException.NetworkError -> if (error.kind ==
            NetworkErrorKind.Timeout
        ) {
            R.string.error_network_timeout
        } else {
            R.string.error_network_connection
        }

        is AppException.ServerError -> when (error.httpCode) {
            401 -> R.string.auth_error_credentials
            409 -> R.string.auth_error_email_exists
            else -> R.string.error_server_generic
        }

        is AppException.ParseError -> R.string.error_parse

        else -> R.string.auth_error_generic
    }
    return UiText.StringResource(resource)
}
