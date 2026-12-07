package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.requireLengthRange
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

private const val MAX_DISPLAY_NAME_LENGTH = 60
private const val MAX_ROOM_NAME_LENGTH = 100
private const val MAX_REGION_LENGTH = 120
private const val MIN_INVITE_CODE_LENGTH = 6
private const val MAX_INVITE_CODE_LENGTH = 8

data class CreateRoomInput(
    val requestId: String,
    val guestId: String,
    val displayName: String,
    val roomName: String,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val region: String? = null
) : BaseInput

data class PreviewRoomInput(val inviteCode: String) : BaseInput
data class JoinRoomInput(val guestId: String, val displayName: String, val inviteCode: String) : BaseInput

class CreateRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: CreateRoomInput): Result<RoomOutput> = invoke(
        requestId = params.requestId,
        guestId = params.guestId,
        displayName = params.displayName,
        roomName = params.roomName,
        eventDate = params.eventDate,
        eventTime = params.eventTime,
        region = params.region
    )

    suspend operator fun invoke(
        requestId: String,
        guestId: String,
        displayName: String,
        roomName: String,
        eventDate: String? = null,
        eventTime: String? = null,
        region: String? = null
    ): Result<RoomOutput> = runCatchingApp {
        val cleanRequestId = requireNonBlank(requestId, field = "requestId")
        val cleanGuestId = requireNonBlank(guestId, field = "guestId")
        val cleanDisplayName = requireMaxLength(
            requireNonBlank(displayName, field = "displayName"),
            max = MAX_DISPLAY_NAME_LENGTH,
            field = "displayName"
        )
        val cleanRoomName = requireMaxLength(
            requireNonBlank(roomName, field = "roomName"),
            max = MAX_ROOM_NAME_LENGTH,
            field = "roomName"
        )
        val cleanRegion = requireOptionalTrimmedMax(region, max = MAX_REGION_LENGTH, field = "region")
        val room = repository.createRoom(
            requestId = cleanRequestId,
            guestId = cleanGuestId,
            displayName = cleanDisplayName,
            roomName = cleanRoomName,
            eventDate = eventDate?.trim()?.takeIf { it.isNotEmpty() },
            eventTime = eventTime?.trim()?.takeIf { it.isNotEmpty() },
            region = cleanRegion
        ).getOrThrow()
        RoomOutput(room)
    }
}

class GetAccountRoomsUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(): Result<AccountRoomsOutput> = repository.getAccountRooms().map(::AccountRoomsOutput)
}

class GetMyRoomsUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(): Result<MyRoomsOutput> = repository.getMyRooms().map(::MyRoomsOutput)
}

class PreviewRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: PreviewRoomInput): Result<RoomPreviewOutput> = invoke(params.inviteCode)

    suspend operator fun invoke(inviteCode: String): Result<RoomPreviewOutput> = runCatchingApp {
        val cleanInviteCode = requireLengthRange(
            requireNonBlank(inviteCode, field = "inviteCode"),
            min = MIN_INVITE_CODE_LENGTH,
            max = MAX_INVITE_CODE_LENGTH,
            field = "inviteCode"
        )
        RoomPreviewOutput(repository.previewRoom(cleanInviteCode).getOrThrow())
    }
}

class JoinRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: JoinRoomInput): Result<RoomOutput> =
        invoke(guestId = params.guestId, displayName = params.displayName, inviteCode = params.inviteCode)

    suspend operator fun invoke(guestId: String, displayName: String, inviteCode: String): Result<RoomOutput> = runCatchingApp {
        val cleanGuestId = requireNonBlank(guestId, field = "guestId")
        val cleanDisplayName = requireMaxLength(
            requireNonBlank(displayName, field = "displayName"),
            max = MAX_DISPLAY_NAME_LENGTH,
            field = "displayName"
        )
        val cleanInviteCode = requireLengthRange(
            requireNonBlank(inviteCode, field = "inviteCode"),
            min = MIN_INVITE_CODE_LENGTH,
            max = MAX_INVITE_CODE_LENGTH,
            field = "inviteCode"
        )
        RoomOutput(repository.joinRoom(guestId = cleanGuestId, displayName = cleanDisplayName, inviteCode = cleanInviteCode).getOrThrow())
    }
}

class GetRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<RoomOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        RoomOutput(repository.getRoom(cleanRoomId).getOrThrow())
    }
}
