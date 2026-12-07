package com.uzuu.letplay.domain.usecase.auth

import com.uzuu.letplay.domain.repository.AuthRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class ChangePasswordInput(val currentPassword: String, val newPassword: String) : BaseInput

data class ChangePasswordOutput(val success: Boolean = true) : BaseOutput

class ChangePasswordUseCase @Inject constructor(private val repository: AuthRepository) {

    suspend operator fun invoke(params: ChangePasswordInput): Result<ChangePasswordOutput> =
        invoke(params.currentPassword, params.newPassword)

    suspend operator fun invoke(currentPassword: String, newPassword: String): Result<ChangePasswordOutput> = runCatchingApp {
        requireCondition(
            currentPassword.isNotBlank(),
            field = "currentPassword",
            code = "INVALID_PASSWORD",
            message = "Current password cannot be blank"
        )
        requireCondition(
            newPassword.isNotBlank(),
            field = "newPassword",
            code = "INVALID_PASSWORD",
            message = "New password cannot be blank"
        )
        repository.changePassword(currentPassword, newPassword).getOrThrow()
        ChangePasswordOutput(success = true)
    }
}
