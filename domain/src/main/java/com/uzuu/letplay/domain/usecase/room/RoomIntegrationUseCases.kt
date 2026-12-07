package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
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

private const val MAX_CALENDAR_EVENT_ID_LENGTH = 255
private const val MAX_PUSH_ENDPOINT_LENGTH = 2000
private const val MAX_PUSH_KEY_LENGTH = 200

data class SaveCalendarLinkInput(val roomId: String, val eventId: String) : BaseInput

data class RegisterPushSubscriptionInput(val roomId: String, val endpoint: String, val p256dh: String, val auth: String) : BaseInput {
    override fun toString(): String = "RegisterPushSubscriptionInput(roomId=$roomId, endpoint=$endpoint, keys=[REDACTED])"
}

class GetCalendarLinkUseCase(
    private val repository: RoomIntegrationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, CalendarLinkOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): CalendarLinkOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return CalendarLinkOutput(repository.getCalendarLink(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<CalendarLinkOutput> = invoke(RoomIdInput(roomId))
}

class SaveCalendarLinkUseCase(
    private val repository: RoomIntegrationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SaveCalendarLinkInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SaveCalendarLinkInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val eventId = requireMaxLength(
            requireNonBlank(params.eventId, field = "eventId"),
            max = MAX_CALENDAR_EVENT_ID_LENGTH,
            field = "eventId"
        )
        repository.saveCalendarLink(roomId = roomId, eventId = eventId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String, eventId: String): Result<NoOutput> =
        invoke(SaveCalendarLinkInput(roomId = roomId, eventId = eventId))
}

class RegisterPushSubscriptionUseCase(
    private val repository: RoomIntegrationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RegisterPushSubscriptionInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RegisterPushSubscriptionInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val endpoint = requireMaxLength(
            requireNonBlank(params.endpoint, field = "endpoint"),
            max = MAX_PUSH_ENDPOINT_LENGTH,
            field = "endpoint"
        )
        val p256dh = requireMaxLength(
            requireNonBlank(params.p256dh, field = "p256dh"),
            max = MAX_PUSH_KEY_LENGTH,
            field = "p256dh"
        )
        val auth = requireMaxLength(
            requireNonBlank(params.auth, field = "auth"),
            max = MAX_PUSH_KEY_LENGTH,
            field = "auth"
        )
        repository.registerPushSubscription(roomId = roomId, endpoint = endpoint, p256dh = p256dh, auth = auth).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String, endpoint: String, p256dh: String, auth: String): Result<NoOutput> =
        invoke(RegisterPushSubscriptionInput(roomId = roomId, endpoint = endpoint, p256dh = p256dh, auth = auth))
}
