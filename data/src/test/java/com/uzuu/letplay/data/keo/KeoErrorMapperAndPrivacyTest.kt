package com.uzuu.letplay.data.keo

import com.uzuu.letplay.data.keo.api.KeoAuthApi
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.repository.AccountAuthRepositoryImpl
import com.uzuu.letplay.data.keo.storage.InMemoryAccountSessionStorage
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.error.NetworkErrorKind
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.result.Result
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class KeoErrorMapperAndPrivacyTest {

    private lateinit var server: MockWebServer
    private lateinit var authApi: KeoAuthApi
    private val mapper = KeoErrorMapper()

    @BeforeTest
    fun setUp() {
        server = MockWebServer().apply { start() }
        authApi = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KeoAuthApi::class.java)
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun mapsCodeMessageHttpErrorsAndNetworkFailures() {
        val jsonMediaType = "application/json".toMediaType()
        val badRequest = mapper.map(
            HttpException(
                Response.error<Any>(
                    400,
                    """{"code":"ROOM_CLOSED","message":"Phòng đã kết thúc"}""".toResponseBody(jsonMediaType)
                )
            )
        )
        assertIs<AppException.ServerError>(badRequest)
        assertEquals(400, badRequest.httpCode)
        assertEquals("Phòng đã kết thúc", badRequest.message)
        assertFalse(badRequest.retryable)

        val validation = mapper.map(
            HttpException(
                Response.error<Any>(
                    422,
                    """{"code":"INVALID_INPUT","message":"Tên không hợp lệ","fieldErrors":{"roomName":["Quá ngắn"]}}"""
                        .toResponseBody(jsonMediaType)
                )
            )
        )
        assertIs<AppException.ValidationError>(validation)
        assertEquals("roomName", validation.field)
        assertEquals("INVALID_INPUT", validation.code)
        assertEquals("Tên không hợp lệ", validation.message)

        val rateLimited = mapper.map(HttpException(Response.error<Any>(429, "".toResponseBody(null))))
        assertIs<AppException.ServerError>(rateLimited)
        assertTrue(rateLimited.retryable)

        val timeout = mapper.map(SocketTimeoutException("timed out"))
        assertIs<AppException.NetworkError>(timeout)
        assertEquals(NetworkErrorKind.Timeout, timeout.kind)

        val io = mapper.map(IOException("reset"))
        assertIs<AppException.NetworkError>(io)
        assertEquals(NetworkErrorKind.Connection, io.kind)
    }

    @Test
    fun executeKeoCallPreservesCancellationException() = runTest {
        assertFailsWith<CancellationException> {
            executeKeoCall<Unit>(mapper, RecordingLogger(), "cancelledOp") {
                throw CancellationException("cancelled")
            }
        }
    }

    @Test
    fun repositoryNeverLogsSecretsOrUntrustedHttpReasonPhrases() = runTest {
        val secretEmail = "secret-user@example.test"
        val secretPassword = "super-secret-password"
        val secretToken = "secret-bearer-token-value"
        val logger = RecordingLogger()

        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""{"accessToken":"$secretToken","expiresAt":"2030-01-01T00:00:00Z","account":{"id":"u1"}}""")
        )
        server.enqueue(
            MockResponse()
                .setStatus("HTTP/1.1 500 $secretToken $secretPassword")
                .setHeader("Content-Type", "application/json")
                .setBody("""{"code":"ERR","message":"Server failure"}""")
        )

        val repo = AccountAuthRepositoryImpl(
            authApi = authApi,
            accountSessionStorage = InMemoryAccountSessionStorage(),
            errorMapper = mapper,
            logger = logger
        )

        assertIs<Result.Success<*>>(repo.login(secretEmail, secretPassword))
        assertIs<Result.Failure>(repo.login(secretEmail, secretPassword))

        val combinedLogs = logger.entries.joinToString("\n")
        assertFalse(combinedLogs.contains(secretEmail))
        assertFalse(combinedLogs.contains(secretPassword))
        assertFalse(combinedLogs.contains(secretToken))
    }

    private class RecordingLogger : AppLogger {
        val entries = mutableListOf<String>()

        override fun debug(message: String, metadata: Map<String, Any?>) {
            entries += "DEBUG $message $metadata"
        }

        override fun info(message: String, metadata: Map<String, Any?>) {
            entries += "INFO $message $metadata"
        }

        override fun warning(message: String, throwable: Throwable?) {
            entries += "WARN $message ${throwable?.message.orEmpty()}"
        }

        override fun error(message: String, throwable: Throwable?) {
            entries += "ERROR $message ${throwable?.message.orEmpty()}"
        }
    }
}
