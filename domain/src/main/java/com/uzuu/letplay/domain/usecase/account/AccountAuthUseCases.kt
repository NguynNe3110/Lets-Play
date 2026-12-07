package com.uzuu.letplay.domain.usecase.account

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireEmail
import com.uzuu.letplay.domain.usecase.base.requireLengthRange
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

private const val MAX_PASSWORD_LENGTH = 72
private const val MIN_PASSWORD_LENGTH = 8
private const val MAX_DISPLAY_NAME_LENGTH = 60

data class AccountLoginInput(val email: String, val password: String) : BaseInput {
    override fun toString(): String = "AccountLoginInput(email=$email, password=[REDACTED])"
}

data class AccountRegisterInput(val displayName: String, val email: String, val password: String) : BaseInput {
    override fun toString(): String = "AccountRegisterInput(displayName=$displayName, email=$email, password=[REDACTED])"
}

data class GoogleLoginInput(val credential: String) : BaseInput {
    override fun toString(): String = "GoogleLoginInput(credential=[REDACTED])"
}

data class AccountSessionOutput(val session: AccountSession) : BaseOutput
data class GetMyAccountOutput(val account: Account?) : BaseOutput
data class GetPublicConfigOutput(val config: PublicConfig) : BaseOutput
data class GetSystemHealthOutput(val health: SystemHealth) : BaseOutput

class AccountLoginUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(params: AccountLoginInput): Result<AccountSessionOutput> =
        invoke(email = params.email, password = params.password)

    suspend operator fun invoke(email: String, password: String): Result<AccountSessionOutput> = runCatchingApp {
        val cleanEmail = requireEmail(email)
        requireNonBlank(
            password,
            field = "password",
            code = "INVALID_PASSWORD",
            message = "Password cannot be blank"
        )
        requireMaxLength(
            password,
            max = MAX_PASSWORD_LENGTH,
            field = "password",
            code = "INVALID_PASSWORD",
            message = "Password must be at most $MAX_PASSWORD_LENGTH characters"
        )
        AccountSessionOutput(repository.login(cleanEmail, password).getOrThrow())
    }
}

class AccountRegisterUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(params: AccountRegisterInput): Result<AccountSessionOutput> =
        invoke(displayName = params.displayName, email = params.email, password = params.password)

    suspend operator fun invoke(displayName: String, email: String, password: String): Result<AccountSessionOutput> = runCatchingApp {
        val cleanDisplayName = requireNonBlank(
            displayName,
            field = "displayName",
            code = "INVALID_DISPLAY_NAME",
            message = "Display name cannot be blank"
        )
        requireMaxLength(
            cleanDisplayName,
            max = MAX_DISPLAY_NAME_LENGTH,
            field = "displayName",
            code = "INVALID_DISPLAY_NAME",
            message = "Display name must be at most $MAX_DISPLAY_NAME_LENGTH characters"
        )
        val cleanEmail = requireEmail(email)
        requireLengthRange(
            password,
            min = MIN_PASSWORD_LENGTH,
            max = MAX_PASSWORD_LENGTH,
            field = "password",
            code = "INVALID_PASSWORD",
            message = "Password must be between $MIN_PASSWORD_LENGTH and $MAX_PASSWORD_LENGTH characters"
        )
        AccountSessionOutput(repository.register(cleanDisplayName, cleanEmail, password).getOrThrow())
    }
}

class GoogleLoginUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(params: GoogleLoginInput): Result<AccountSessionOutput> = invoke(params.credential)

    suspend operator fun invoke(credential: String): Result<AccountSessionOutput> = runCatchingApp {
        val cleanCredential = requireNonBlank(
            credential,
            field = "credential",
            code = "INVALID_CREDENTIAL",
            message = "Google credential cannot be blank"
        )
        AccountSessionOutput(repository.loginWithGoogle(cleanCredential).getOrThrow())
    }
}

class AccountLogoutUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(): Result<NoOutput> = repository.logout().map { NoOutput }
}

class GetMyAccountUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(): Result<GetMyAccountOutput> = repository.getCurrentAccount().map(::GetMyAccountOutput)
}

class GetPublicConfigUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(): Result<GetPublicConfigOutput> = repository.getPublicConfig().map(::GetPublicConfigOutput)
}

class GetSystemHealthUseCase @Inject constructor(private val repository: AccountAuthRepository) {

    suspend operator fun invoke(): Result<GetSystemHealthOutput> = repository.getSystemHealth().map(::GetSystemHealthOutput)
}
