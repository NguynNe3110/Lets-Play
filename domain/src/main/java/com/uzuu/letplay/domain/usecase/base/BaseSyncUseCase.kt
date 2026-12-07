// This boundary maps arbitrary failures; cancellation is rethrown before error mapping.
@file:Suppress("TooGenericExceptionCaught")

package com.uzuu.letplay.domain.usecase.base

import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CancellationException

abstract class BaseSyncUseCase<in I : BaseInput, out O : BaseOutput>(
    private val logger: AppLogger = NoOpLogger,
    private val errorMapper: ErrorMapper = DefaultErrorMapper
) {
    operator fun invoke(params: I): Result<O> = try {
        Result.Success(execute(params))
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        logger.error("Sync use case failed", throwable)
        Result.Failure(errorMapper.map(throwable))
    }

    protected abstract fun execute(params: I): O
}

abstract class BaseNoInputSyncUseCase<out O : BaseOutput>(logger: AppLogger = NoOpLogger, errorMapper: ErrorMapper = DefaultErrorMapper) :
    BaseSyncUseCase<NoInput, O>(logger, errorMapper) {
    operator fun invoke(): Result<O> = invoke(NoInput)
}
