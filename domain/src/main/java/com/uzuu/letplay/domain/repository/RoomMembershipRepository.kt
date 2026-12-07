package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.domain.model.RoomPreview
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.flow.Flow

interface RoomMembershipRepository {
    suspend fun createRoom(
        requestId: String,
        guestId: String,
        displayName: String,
        roomName: String,
        eventDate: String? = null,
        eventTime: String? = null,
        region: String? = null
    ): Result<Room>

    suspend fun getAccountRooms(): Result<List<AccountRoom>>
    suspend fun previewRoom(inviteCode: String): Result<RoomPreview>
    suspend fun joinRoom(guestId: String, displayName: String, inviteCode: String): Result<Room>
    suspend fun getMyRooms(): Result<List<MyRoom>>
    suspend fun getRoom(roomId: String): Result<Room>
    suspend fun claimRoom(roomId: String): Result<Unit>
    suspend fun leaveRoom(roomId: String): Result<Unit>
    suspend fun removeRoomMember(roomId: String, membershipId: String): Result<Unit>
    suspend fun endRoom(roomId: String): Result<Room>
    suspend fun reopenRoom(roomId: String): Result<Room>
    fun watchRoomEvents(roomId: String, lastKnownRevision: Long? = null): Flow<RoomEvent>
}
