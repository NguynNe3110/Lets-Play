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

data class RegisterInput(val email: String, val password: String, val name: String) : BaseInput

data class RegisterOutput(val session: SessionInfo) : BaseOutput

class RegisterUseCase @Inject constructor(private val repository: AuthRepository) {

    suspend operator fun invoke(params: RegisterInput): Result<RegisterOutput> = invoke(params.email, params.password, params.name)

    suspend operator fun invoke(email: String, password: String, name: String): Result<RegisterOutput> = runCatchingApp {
        val cleanEmail = requireNonBlank(email, field = "email", code = "INVALID_EMAIL", message = "Email cannot be blank")
        requireCondition(password.isNotBlank(), field = "password", code = "INVALID_PASSWORD", message = "Password cannot be blank")
        val cleanName = requireNonBlank(name, field = "name", code = "INVALID_NAME", message = "Name cannot be blank")
        RegisterOutput(repository.register(cleanEmail, password, cleanName).getOrThrow())
    }
}
