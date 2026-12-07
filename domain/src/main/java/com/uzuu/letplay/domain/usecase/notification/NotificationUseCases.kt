package com.uzuu.letplay.domain.usecase.notification

import com.uzuu.letplay.domain.model.AggregatedNotification
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.parseIsoTimestampMillis
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.room.RoomIdInput
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

data class AggregatedNotificationsOutput(val notifications: List<AggregatedNotification>) : BaseOutput

private data class RoomRef(val id: String, val name: String)

class GetAggregatedNotificationsUseCase @Inject constructor(
    private val roomMembershipRepository: RoomMembershipRepository,
    private val roomCollaborationRepository: RoomCollaborationRepository
) {

    suspend operator fun invoke(): Result<AggregatedNotificationsOutput> = runCatchingApp {
        coroutineScope {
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

            AggregatedNotificationsOutput(items.sortedByDescending { parseIsoTimestampMillis(it.createdAt) })
        }
    }
}

class MarkRoomNotificationsReadUseCase @Inject constructor(private val repository: RoomIntegrationRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<NoOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        repository.markRoomNotificationsRead(cleanRoomId).getOrThrow()
        NoOutput
    }
}
