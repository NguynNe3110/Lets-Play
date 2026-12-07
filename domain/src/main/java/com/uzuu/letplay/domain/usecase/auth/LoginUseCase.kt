package com.uzuu.letplay.domain.usecase.auth

import com.uzuu.letplay.domain.model.SessionInfo
import com.uzuu.letplay.domain.repository.AuthRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class LoginInput(val email: String, val password: String) : BaseInput

data class LoginOutput(val session: SessionInfo) : BaseOutput

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {

    suspend operator fun invoke(params: LoginInput): Result<LoginOutput> = invoke(params.email, params.password)

    suspend operator fun invoke(email: String, password: String): Result<LoginOutput> = runCatchingApp {
        val cleanEmail = requireNonBlank(email, field = "email", code = "INVALID_EMAIL", message = "Email cannot be blank")
        requireCondition(password.isNotBlank(), field = "password", code = "INVALID_PASSWORD", message = "Password cannot be blank")
        LoginOutput(repository.login(cleanEmail, password).getOrThrow())
    }
}
