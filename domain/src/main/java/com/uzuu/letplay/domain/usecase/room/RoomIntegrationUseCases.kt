package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

private const val MAX_CALENDAR_EVENT_ID_LENGTH = 255
private const val MAX_PUSH_ENDPOINT_LENGTH = 2000
private const val MAX_PUSH_KEY_LENGTH = 200

data class SaveCalendarLinkInput(val roomId: String, val eventId: String) : BaseInput

data class RegisterPushSubscriptionInput(val roomId: String, val endpoint: String, val p256dh: String, val auth: String) : BaseInput {
    override fun toString(): String = "RegisterPushSubscriptionInput(roomId=$roomId, endpoint=$endpoint, keys=[REDACTED])"
}

class GetCalendarLinkUseCase @Inject constructor(private val repository: RoomIntegrationRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<CalendarLinkOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<CalendarLinkOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        CalendarLinkOutput(repository.getCalendarLink(cleanRoomId).getOrThrow())
    }
}

class SaveCalendarLinkUseCase @Inject constructor(private val repository: RoomIntegrationRepository) {

    suspend operator fun invoke(params: SaveCalendarLinkInput): Result<NoOutput> = invoke(roomId = params.roomId, eventId = params.eventId)

    suspend operator fun invoke(roomId: String, eventId: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanEventId = requireMaxLength(
            requireNonBlank(eventId, field = "eventId"),
            max = MAX_CALENDAR_EVENT_ID_LENGTH,
            field = "eventId"
        )
        repository.saveCalendarLink(roomId = cleanRoomId, eventId = cleanEventId).getOrThrow()
        NoOutput
    }
}

class RegisterPushSubscriptionUseCase @Inject constructor(private val repository: RoomIntegrationRepository) {

    suspend operator fun invoke(params: RegisterPushSubscriptionInput): Result<NoOutput> = invoke(
        roomId = params.roomId,
        endpoint = params.endpoint,
        p256dh = params.p256dh,
        auth = params.auth
    )

    suspend operator fun invoke(roomId: String, endpoint: String, p256dh: String, auth: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanEndpoint = requireMaxLength(
            requireNonBlank(endpoint, field = "endpoint"),
            max = MAX_PUSH_ENDPOINT_LENGTH,
            field = "endpoint"
        )
        val cleanP256dh = requireMaxLength(
            requireNonBlank(p256dh, field = "p256dh"),
            max = MAX_PUSH_KEY_LENGTH,
            field = "p256dh"
        )
        val cleanAuth = requireMaxLength(
            requireNonBlank(auth, field = "auth"),
            max = MAX_PUSH_KEY_LENGTH,
            field = "auth"
        )
        repository.registerPushSubscription(
            roomId = cleanRoomId,
            endpoint = cleanEndpoint,
            p256dh = cleanP256dh,
            auth = cleanAuth
        ).getOrThrow()
        NoOutput
    }
}
