package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.base.BaseFlowUseCase
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class RemoveRoomMemberInput(val roomId: String, val membershipId: String) : BaseInput
data class WatchRoomEventsInput(val roomId: String, val lastKnownRevision: Long? = null) : BaseInput

class ClaimRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        repository.claimRoom(roomId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String): Result<NoOutput> = invoke(RoomIdInput(roomId))
}

class LeaveRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        repository.leaveRoom(roomId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String): Result<NoOutput> = invoke(RoomIdInput(roomId))
}

class RemoveRoomMemberUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RemoveRoomMemberInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RemoveRoomMemberInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val membershipId = requireNonBlank(params.membershipId, field = "membershipId")
        repository.removeRoomMember(roomId = roomId, membershipId = membershipId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String, membershipId: String): Result<NoOutput> =
        invoke(RemoveRoomMemberInput(roomId = roomId, membershipId = membershipId))
}

class EndRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return RoomOutput(repository.endRoom(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<RoomOutput> = invoke(RoomIdInput(roomId))
}

class ReopenRoomUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return RoomOutput(repository.reopenRoom(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<RoomOutput> = invoke(RoomIdInput(roomId))
}

class WatchRoomEventsUseCase(
    private val repository: RoomMembershipRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseFlowUseCase<WatchRoomEventsInput, RoomEventOutput>(dispatcher, logger, errorMapper) {

    override fun execute(params: WatchRoomEventsInput): Flow<RoomEventOutput> {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return repository.watchRoomEvents(roomId = roomId, lastKnownRevision = params.lastKnownRevision)
            .map { RoomEventOutput(it) }
    }

    operator fun invoke(roomId: String, lastKnownRevision: Long? = null): Flow<Result<RoomEventOutput>> =
        invoke(WatchRoomEventsInput(roomId = roomId, lastKnownRevision = lastKnownRevision))
}
