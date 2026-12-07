package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseNoInputUseCase
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoInput
import com.uzuu.letplay.domain.usecase.base.requireLengthRange
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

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

class CreateRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<CreateRoomInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: CreateRoomInput): RoomOutput {
        val requestId = requireNonBlank(params.requestId, field = "requestId")
        val guestId = requireNonBlank(params.guestId, field = "guestId")
        val displayName = requireMaxLength(
            requireNonBlank(params.displayName, field = "displayName"),
            max = MAX_DISPLAY_NAME_LENGTH,
            field = "displayName"
        )
        val roomName = requireMaxLength(
            requireNonBlank(params.roomName, field = "roomName"),
            max = MAX_ROOM_NAME_LENGTH,
            field = "roomName"
        )
        val region = requireOptionalTrimmedMax(params.region, max = MAX_REGION_LENGTH, field = "region")
        val room = repository.createRoom(
            requestId = requestId,
            guestId = guestId,
            displayName = displayName,
            roomName = roomName,
            eventDate = params.eventDate?.trim()?.takeIf { it.isNotEmpty() },
            eventTime = params.eventTime?.trim()?.takeIf { it.isNotEmpty() },
            region = region
        ).getOrThrow()
        return RoomOutput(room)
    }

    suspend operator fun invoke(
        requestId: String,
        guestId: String,
        displayName: String,
        roomName: String,
        eventDate: String? = null,
        eventTime: String? = null,
        region: String? = null
    ): Result<RoomOutput> = invoke(
        CreateRoomInput(
            requestId = requestId,
            guestId = guestId,
            displayName = displayName,
            roomName = roomName,
            eventDate = eventDate,
            eventTime = eventTime,
            region = region
        )
    )
}

class GetAccountRoomsUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<AccountRoomsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): AccountRoomsOutput = AccountRoomsOutput(repository.getAccountRooms().getOrThrow())
}

class GetMyRoomsUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<MyRoomsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): MyRoomsOutput = MyRoomsOutput(repository.getMyRooms().getOrThrow())
}

class PreviewRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<PreviewRoomInput, RoomPreviewOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: PreviewRoomInput): RoomPreviewOutput {
        val inviteCode = requireLengthRange(
            requireNonBlank(params.inviteCode, field = "inviteCode"),
            min = MIN_INVITE_CODE_LENGTH,
            max = MAX_INVITE_CODE_LENGTH,
            field = "inviteCode"
        )
        return RoomPreviewOutput(repository.previewRoom(inviteCode).getOrThrow())
    }

    suspend operator fun invoke(inviteCode: String): Result<RoomPreviewOutput> = invoke(PreviewRoomInput(inviteCode))
}

class JoinRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<JoinRoomInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: JoinRoomInput): RoomOutput {
        val guestId = requireNonBlank(params.guestId, field = "guestId")
        val displayName = requireMaxLength(
            requireNonBlank(params.displayName, field = "displayName"),
            max = MAX_DISPLAY_NAME_LENGTH,
            field = "displayName"
        )
        val inviteCode = requireLengthRange(
            requireNonBlank(params.inviteCode, field = "inviteCode"),
            min = MIN_INVITE_CODE_LENGTH,
            max = MAX_INVITE_CODE_LENGTH,
            field = "inviteCode"
        )
        return RoomOutput(repository.joinRoom(guestId = guestId, displayName = displayName, inviteCode = inviteCode).getOrThrow())
    }

    suspend operator fun invoke(guestId: String, displayName: String, inviteCode: String): Result<RoomOutput> =
        invoke(JoinRoomInput(guestId = guestId, displayName = displayName, inviteCode = inviteCode))
}

class GetRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return RoomOutput(repository.getRoom(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<RoomOutput> = invoke(RoomIdInput(roomId))
}
