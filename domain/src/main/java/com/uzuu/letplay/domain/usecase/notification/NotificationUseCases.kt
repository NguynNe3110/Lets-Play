package com.uzuu.letplay.domain.usecase.notification

import com.uzuu.letplay.domain.model.AggregatedNotification
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.base.BaseNoInputUseCase
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.parseIsoTimestampMillis
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.room.RoomIdInput
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

data class AggregatedNotificationsOutput(val notifications: List<AggregatedNotification>) : BaseOutput

private data class RoomRef(val id: String, val name: String)

class GetAggregatedNotificationsUseCase(
    private val roomMembershipRepository: RoomMembershipRepository,
    private val roomCollaborationRepository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<AggregatedNotificationsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): AggregatedNotificationsOutput = coroutineScope {
        val rooms = when (val myRoomsResult = roomMembershipRepository.getMyRooms()) {
            is Result.Success -> myRoomsResult.data.map { RoomRef(id = it.roomId, name = it.name) }

            is Result.Failure -> roomMembershipRepository.getAccountRooms().getOrThrow().map {
                RoomRef(id = it.id, name = it.name)
            }
        }
        val items = rooms.map { room ->
            async {
                val collaboration = roomCollaborationRepository.getRoomCollaboration(room.id).getOrNull()
                    ?: return@async emptyList()
                collaboration.notifications.map { notification ->
                    AggregatedNotification(
                        id = notification.id,
                        roomId = room.id,
                        roomName = room.name,
                        type = notification.type,
                        title = notification.title,
                        body = notification.body,
                        createdAt = notification.createdAt,
                        read = notification.read
                    )
                }
            }
        }.awaitAll().flatten()

        val sorted = items.sortedByDescending { parseIsoTimestampMillis(it.createdAt) }
        AggregatedNotificationsOutput(sorted)
    }
}

class MarkRoomNotificationsReadUseCase(
    private val repository: RoomIntegrationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        repository.markRoomNotificationsRead(roomId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String): Result<NoOutput> = invoke(RoomIdInput(roomId))
}
