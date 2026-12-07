package com.uzuu.letplay.domain.usecase.account

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseNoInputUseCase
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireEmail
import com.uzuu.letplay.domain.usecase.base.requireLengthRange
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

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

class AccountLoginUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AccountLoginInput, AccountSessionOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AccountLoginInput): AccountSessionOutput {
        val email = requireEmail(params.email)
        requireNonBlank(
            params.password,
            field = "password",
            code = "INVALID_PASSWORD",
            message = "Password cannot be blank"
        )
        requireMaxLength(
            params.password,
            max = MAX_PASSWORD_LENGTH,
            field = "password",
            code = "INVALID_PASSWORD",
            message = "Password must be at most $MAX_PASSWORD_LENGTH characters"
        )
        return AccountSessionOutput(repository.login(email, params.password).getOrThrow())
    }

    suspend operator fun invoke(email: String, password: String): Result<AccountSessionOutput> =
        invoke(AccountLoginInput(email = email, password = password))
}

class AccountRegisterUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AccountRegisterInput, AccountSessionOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AccountRegisterInput): AccountSessionOutput {
        val displayName = requireNonBlank(
            params.displayName,
            field = "displayName",
            code = "INVALID_DISPLAY_NAME",
            message = "Display name cannot be blank"
        )
        requireMaxLength(
            displayName,
            max = MAX_DISPLAY_NAME_LENGTH,
            field = "displayName",
            code = "INVALID_DISPLAY_NAME",
            message = "Display name must be at most $MAX_DISPLAY_NAME_LENGTH characters"
        )
        val email = requireEmail(params.email)
        requireLengthRange(
            params.password,
            min = MIN_PASSWORD_LENGTH,
            max = MAX_PASSWORD_LENGTH,
            field = "password",
            code = "INVALID_PASSWORD",
            message = "Password must be between $MIN_PASSWORD_LENGTH and $MAX_PASSWORD_LENGTH characters"
        )
        return AccountSessionOutput(repository.register(displayName, email, params.password).getOrThrow())
    }

    suspend operator fun invoke(displayName: String, email: String, password: String): Result<AccountSessionOutput> =
        invoke(AccountRegisterInput(displayName = displayName, email = email, password = password))
}

class GoogleLoginUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<GoogleLoginInput, AccountSessionOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: GoogleLoginInput): AccountSessionOutput {
        val credential = requireNonBlank(
            params.credential,
            field = "credential",
            code = "INVALID_CREDENTIAL",
            message = "Google credential cannot be blank"
        )
        return AccountSessionOutput(repository.loginWithGoogle(credential).getOrThrow())
    }

    suspend operator fun invoke(credential: String): Result<AccountSessionOutput> = invoke(GoogleLoginInput(credential))
}

class AccountLogoutUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: com.uzuu.letplay.domain.usecase.base.NoInput): NoOutput {
        repository.logout().getOrThrow()
        return NoOutput
    }
}

class GetMyAccountUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<GetMyAccountOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: com.uzuu.letplay.domain.usecase.base.NoInput): GetMyAccountOutput =
        GetMyAccountOutput(repository.getCurrentAccount().getOrThrow())
}

class GetPublicConfigUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<GetPublicConfigOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: com.uzuu.letplay.domain.usecase.base.NoInput): GetPublicConfigOutput =
        GetPublicConfigOutput(repository.getPublicConfig().getOrThrow())
}

class GetSystemHealthUseCase(
    private val repository: AccountAuthRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<GetSystemHealthOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: com.uzuu.letplay.domain.usecase.base.NoInput): GetSystemHealthOutput =
        GetSystemHealthOutput(repository.getSystemHealth().getOrThrow())
}
