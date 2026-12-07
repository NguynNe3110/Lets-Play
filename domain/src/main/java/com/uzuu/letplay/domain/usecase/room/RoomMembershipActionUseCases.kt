package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.extension.asAppResult
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

data class RemoveRoomMemberInput(val roomId: String, val membershipId: String) : BaseInput
data class WatchRoomEventsInput(val roomId: String, val lastKnownRevision: Long? = null) : BaseInput

class ClaimRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<NoOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        repository.claimRoom(cleanRoomId).getOrThrow()
        NoOutput
    }
}

class LeaveRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<NoOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        repository.leaveRoom(cleanRoomId).getOrThrow()
        NoOutput
    }
}

class RemoveRoomMemberUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: RemoveRoomMemberInput): Result<NoOutput> =
        invoke(roomId = params.roomId, membershipId = params.membershipId)

    suspend operator fun invoke(roomId: String, membershipId: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanMembershipId = requireNonBlank(membershipId, field = "membershipId")
        repository.removeRoomMember(roomId = cleanRoomId, membershipId = cleanMembershipId).getOrThrow()
        NoOutput
    }
}

class EndRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<RoomOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        RoomOutput(repository.endRoom(cleanRoomId).getOrThrow())
    }
}

class ReopenRoomUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<RoomOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        RoomOutput(repository.reopenRoom(cleanRoomId).getOrThrow())
    }
}

class WatchRoomEventsUseCase @Inject constructor(private val repository: RoomMembershipRepository) {

    operator fun invoke(params: WatchRoomEventsInput): Flow<Result<RoomEventOutput>> =
        invoke(roomId = params.roomId, lastKnownRevision = params.lastKnownRevision)

    operator fun invoke(roomId: String, lastKnownRevision: Long? = null): Flow<Result<RoomEventOutput>> = flow {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        emitAll(
            repository.watchRoomEvents(roomId = cleanRoomId, lastKnownRevision = lastKnownRevision)
                .map(::RoomEventOutput)
        )
    }.asAppResult()
}
