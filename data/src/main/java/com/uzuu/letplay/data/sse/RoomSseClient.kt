package com.uzuu.letplay.data.keo.sse

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.uzuu.letplay.data.keo.dto.RoomPresenceEventDto
import com.uzuu.letplay.data.keo.dto.RoomProposalCreatedEventDto
import com.uzuu.letplay.data.keo.dto.RoomReadyEventDto
import com.uzuu.letplay.data.keo.dto.RoomUpdatedEventDto
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

private const val MIN_RETRY_DELAY_MS = 1_000L
private const val MAX_RETRY_DELAY_MS = 30_000L
private const val DEFAULT_RETRY_DELAY_MS = 3_000L
private const val HTTP_CLIENT_ERROR_MIN = 400
private const val HTTP_CLIENT_ERROR_MAX = 499
private const val HTTP_REQUEST_TIMEOUT = 408
private const val HTTP_TOO_MANY_REQUESTS = 429
private const val UTF8_BOM = '\uFEFF'

data class RoomSseMessage(val type: String, val data: String, val id: String? = null)

/**
 * Stateful SSE line parser matching RFC/WHATWG EventSource semantics and Flutter's `RoomSseParser`.
 */
class RoomSseParser(initialLastEventId: String? = null) {

    private var eventType: String = DEFAULT_EVENT_TYPE
    private var lastEventId: String? = initialLastEventId
    private val dataLines = mutableListOf<String>()
    private var firstLine = true

    var retryMilliseconds: Long? = null
        private set

    fun addLine(rawLine: String): RoomSseMessage? {
        val line = stripBomIfFirstLine(rawLine)
        if (line.isEmpty()) {
            return dispatchPendingMessage()
        }
        if (line.startsWith(':')) {
            return null
        }
        val separator = line.indexOf(':')
        val field = if (separator < 0) line else line.substring(0, separator)
        val rawValue = if (separator < 0) "" else line.substring(separator + 1)
        val value = if (rawValue.startsWith(' ')) rawValue.substring(1) else rawValue
        applyField(field, value)
        return null
    }

    private fun stripBomIfFirstLine(rawLine: String): String {
        if (!firstLine) return rawLine
        firstLine = false
        return if (rawLine.startsWith(UTF8_BOM)) rawLine.substring(1) else rawLine
    }

    private fun dispatchPendingMessage(): RoomSseMessage? {
        val message = if (dataLines.isEmpty()) {
            null
        } else {
            RoomSseMessage(
                type = eventType,
                data = dataLines.joinToString("\n"),
                id = lastEventId
            )
        }
        eventType = DEFAULT_EVENT_TYPE
        dataLines.clear()
        return message
    }

    private fun applyField(field: String, value: String) {
        when (field) {
            "event" -> eventType = value.ifEmpty { DEFAULT_EVENT_TYPE }

            "data" -> dataLines.add(value)

            "id" -> if (!value.contains('\u0000')) {
                lastEventId = value
            }

            "retry" -> if (RETRY_DIGITS_REGEX.matches(value)) {
                retryMilliseconds = value.toLongOrNull()
            }
        }
    }

    companion object {
        private const val DEFAULT_EVENT_TYPE = "message"
        private val RETRY_DIGITS_REGEX = Regex("^\\d+$")
    }
}

internal object RoomSseEventMapper {

    private val supportedTypes = setOf("ready", "room.updated", "room.presence", "room.proposal-created")

    fun isSupportedType(type: String): Boolean = type in supportedTypes

    @Suppress("TooGenericExceptionCaught")
    fun parse(message: RoomSseMessage, gson: Gson): RoomEvent = try {
        val root = JsonParser.parseString(message.data)
        if (!root.isJsonObject) {
            throw AppException.ParseError("SSE payload must be a JSON object.")
        }
        when (message.type) {
            "ready" -> {
                val dto = gson.fromJson(root, RoomReadyEventDto::class.java)
                RoomEvent.Ready(roomId = dto.roomId.orEmpty(), revision = dto.revision ?: 0L)
            }

            "room.updated" -> {
                val dto = gson.fromJson(root, RoomUpdatedEventDto::class.java)
                RoomEvent.Updated(
                    roomId = dto.roomId.orEmpty(),
                    revision = dto.revision ?: 0L,
                    changedAt = dto.changedAt
                )
            }

            "room.presence" -> {
                val dto = gson.fromJson(root, RoomPresenceEventDto::class.java)
                RoomEvent.Presence(
                    roomId = dto.roomId.orEmpty(),
                    membershipId = dto.membershipId.orEmpty(),
                    online = dto.online ?: false,
                    onlineMembershipIds = dto.onlineMembershipIds.orEmpty(),
                    revision = dto.revision ?: 0L,
                    changedAt = dto.changedAt
                )
            }

            "room.proposal-created" -> {
                val dto = gson.fromJson(root, RoomProposalCreatedEventDto::class.java)
                RoomEvent.ProposalCreated(
                    roomId = dto.roomId.orEmpty(),
                    proposalId = dto.proposalId.orEmpty(),
                    title = dto.title.orEmpty(),
                    createdAt = dto.createdAt
                )
            }

            else -> throw AppException.ParseError("Unsupported SSE event type: ${message.type}")
        }
    } catch (appException: AppException) {
        throw appException
    } catch (throwable: Throwable) {
        throw AppException.ParseError(
            message = "Failed to decode SSE event '${message.type}'.",
            cause = throwable
        )
    }
}

/**
 * OkHttp `ResponseBody.source()` SSE client for `GET /api/rooms/{roomId}/events`.
 * Retries transient network/5xx disconnects with backoff clamped to 1s..30s and
 * stops on terminal 4xx or decode errors while preserving [CancellationException].
 */
class RoomSseClient(
    okHttpClient: OkHttpClient,
    private val baseUrl: String,
    private val gson: Gson = Gson(),
    private val logger: AppLogger = NoOpLogger,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    defaultReconnectDelayMs: Long = DEFAULT_RETRY_DELAY_MS
) {
    private val sseClient: OkHttpClient = okHttpClient.newBuilder()
        .readTimeout(0L, TimeUnit.MILLISECONDS)
        .build()

    private val initialReconnectDelayMs: Long = defaultReconnectDelayMs.coerceIn(MIN_RETRY_DELAY_MS, MAX_RETRY_DELAY_MS)

    fun watch(roomId: String, accessToken: String, lastKnownRevision: Long? = null): Flow<RoomEvent> = flow {
        val url = buildEventsUrl(roomId)
        var lastEventId: String? = lastKnownRevision?.toString()
        var reconnectDelayMs = initialReconnectDelayMs

        while (currentCoroutineContext().isActive) {
            val shouldRetry = try {
                consumeOnce(
                    url = url,
                    accessToken = accessToken,
                    initialLastEventId = lastEventId,
                    onEventId = { lastEventId = it },
                    onRetryDelay = { reconnectDelayMs = it },
                    onEvent = { emit(it) }
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (ioException: IOException) {
                currentCoroutineContext().ensureActive()
                logger.warning("SSE connection interrupted; scheduling reconnect", ioException)
                true
            }

            if (!shouldRetry || !currentCoroutineContext().isActive) {
                break
            }
            delay(reconnectDelayMs)
        }
    }.flowOn(ioDispatcher)

    private suspend fun consumeOnce(
        url: String,
        accessToken: String,
        initialLastEventId: String?,
        onEventId: (String?) -> Unit,
        onRetryDelay: (Long) -> Unit,
        onEvent: suspend (RoomEvent) -> Unit
    ): Boolean {
        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .header("Accept", "text/event-stream")
            .apply {
                val eventId = initialLastEventId?.takeIf { it.isNotBlank() }
                if (eventId != null) {
                    header("Last-Event-ID", eventId)
                }
            }
            .get()
            .build()

        val call = sseClient.newCall(request)
        val completionHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { call.cancel() }
        val response = try {
            awaitResponse(call)
        } catch (cancellation: CancellationException) {
            completionHandle?.dispose()
            throw cancellation
        }

        return response.use { resp ->
            try {
                handleResponse(
                    response = resp,
                    initialLastEventId = initialLastEventId,
                    onEventId = onEventId,
                    onRetryDelay = onRetryDelay,
                    onEvent = onEvent
                )
            } finally {
                completionHandle?.dispose()
            }
        }
    }

    private suspend fun handleResponse(
        response: Response,
        initialLastEventId: String?,
        onEventId: (String?) -> Unit,
        onRetryDelay: (Long) -> Unit,
        onEvent: suspend (RoomEvent) -> Unit
    ): Boolean {
        if (!response.isSuccessful) {
            val status = response.code
            val terminal = status in HTTP_CLIENT_ERROR_MIN..HTTP_CLIENT_ERROR_MAX &&
                status != HTTP_REQUEST_TIMEOUT &&
                status != HTTP_TOO_MANY_REQUESTS
            if (terminal) {
                throw AppException.ServerError(httpCode = status, canRetry = false)
            }
            return true
        }

        val contentType = response.header("Content-Type")
        val body = response.body
        if (body == null || contentType == null || !contentType.lowercase().startsWith("text/event-stream")) {
            throw AppException.ParseError("Invalid SSE Content-Type.")
        }

        val parser = RoomSseParser(initialLastEventId = initialLastEventId)
        val source = body.source()
        while (currentCoroutineContext().isActive) {
            val line = source.readUtf8Line() ?: break
            val message = parser.addLine(line)
            parser.retryMilliseconds?.let { retry ->
                onRetryDelay(retry.coerceIn(MIN_RETRY_DELAY_MS, MAX_RETRY_DELAY_MS))
            }
            if (message != null) {
                onEventId(message.id)
                if (RoomSseEventMapper.isSupportedType(message.type)) {
                    onEvent(RoomSseEventMapper.parse(message, gson))
                }
            }
        }
        return currentCoroutineContext().isActive
    }

    private suspend fun awaitResponse(call: Call): Response = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(
            object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isActive) {
                        continuation.resume(response)
                    } else {
                        response.close()
                    }
                }
            }
        )
    }

    private fun buildEventsUrl(roomId: String): String = baseUrl.toHttpUrl()
        .newBuilder()
        .addPathSegments("api/rooms")
        .addPathSegment(roomId)
        .addPathSegment("events")
        .build()
        .toString()
}
