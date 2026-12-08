// This boundary maps arbitrary failures; cancellation is rethrown before error mapping.
@file:Suppress("TooGenericExceptionCaught")

package com.uzuu.letplay.data.keo.error

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import com.uzuu.letplay.data.api.base.ApiErrorParser
import com.uzuu.letplay.data.api.base.EmptyResponseBodyException
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.error.NetworkErrorKind
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.result.Result
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import retrofit2.Response

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_FORBIDDEN = 403
private const val HTTP_NOT_FOUND = 404
private const val HTTP_REQUEST_TIMEOUT = 408
private const val HTTP_CONFLICT = 409
private const val HTTP_UNPROCESSABLE_ENTITY = 422
private const val HTTP_TOO_MANY_REQUESTS = 429
private const val HTTP_SERVER_ERROR_START = 500

/**
 * Maps Kèo REST `{code, message}` responses and transport failures to [AppException].
 */
class KeoErrorMapper(private val errorParser: ApiErrorParser = ApiErrorParser(Gson())) : ErrorMapper {

    override fun map(throwable: Throwable): AppException = when (throwable) {
        is AppException -> throwable

        is HttpException -> mapHttpException(throwable)

        is EmptyResponseBodyException -> AppException.ParseError(
            message = throwable.message ?: "Response body was empty.",
            cause = throwable
        )

        is JsonParseException, is MalformedJsonException, is IllegalStateException, is IllegalArgumentException ->
            AppException.ParseError(
                message = throwable.localizedMessage ?: "Invalid response data format.",
                cause = throwable
            )

        is SocketTimeoutException -> AppException.NetworkError(
            message = "Network timeout.",
            kind = NetworkErrorKind.Timeout,
            cause = throwable
        )

        is IOException -> AppException.NetworkError(
            message = "Network connection error.",
            kind = NetworkErrorKind.Connection,
            cause = throwable
        )

        else -> AppException.from(throwable)
    }

    private fun mapHttpException(exception: HttpException): AppException {
        val statusCode = exception.code()
        val parsedError = errorParser.parse(exception.response()?.errorBody())

        if (statusCode == HTTP_UNPROCESSABLE_ENTITY) {
            val primaryField = parsedError?.fieldErrors?.keys?.firstOrNull()
            val primaryMessage = parsedError?.message
                ?: primaryField?.let { parsedError.fieldErrors[it]?.firstOrNull() }
                ?: "Validation failed."
            return AppException.ValidationError(
                field = primaryField,
                code = parsedError?.code ?: "VALIDATION_FAILED",
                params = parsedError?.fieldErrors.orEmpty(),
                message = primaryMessage,
                cause = exception
            )
        }

        val resolvedMessage = parsedError?.message
            ?: parsedError?.code
            ?: defaultHttpMessage(statusCode)

        val retryable = statusCode == HTTP_REQUEST_TIMEOUT ||
            statusCode == HTTP_TOO_MANY_REQUESTS ||
            statusCode >= HTTP_SERVER_ERROR_START

        return AppException.ServerError(
            httpCode = statusCode,
            message = resolvedMessage,
            canRetry = retryable,
            cause = exception
        )
    }

    private fun defaultHttpMessage(statusCode: Int): String = when (statusCode) {
        HTTP_UNAUTHORIZED -> "Phiên đăng nhập đã hết hạn."

        HTTP_FORBIDDEN -> "Không có quyền truy cập."

        HTTP_NOT_FOUND -> "Không tìm thấy dữ liệu yêu cầu."

        HTTP_CONFLICT -> "Dữ liệu bị xung đột."

        HTTP_TOO_MANY_REQUESTS -> "Quá nhiều yêu cầu. Vui lòng thử lại sau."

        else -> if (statusCode >= HTTP_SERVER_ERROR_START) {
            "Máy chủ tạm thời không khả dụng."
        } else {
            "Yêu cầu không hợp lệ ($statusCode)."
        }
    }
}

internal fun Response<Unit>.requireSuccess() {
    if (!isSuccessful) {
        throw HttpException(this)
    }
}

internal suspend fun <T> executeKeoCall(
    errorMapper: KeoErrorMapper,
    logger: AppLogger,
    operation: String,
    block: suspend () -> T
): Result<T> {
    logger.info("Executing $operation")
    return try {
        Result.Success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        // Never pass raw HttpException or untrusted payloads to logger: they may expose tokens/credentials.
        logger.error("Failed $operation")
        Result.Failure(errorMapper.map(throwable))
    }
}
