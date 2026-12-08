package com.uzuu.letplay.data.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.dto.CreateRoomRequestDto
import com.uzuu.letplay.data.dto.JoinRoomRequestDto
import com.uzuu.letplay.data.dto.PreviewRoomRequestDto
import com.uzuu.letplay.data.dto.RoomResponseDto
import com.uzuu.letplay.data.keo.api.KeoRoomMembershipApi
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.sse.RoomSseClient
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.data.mapper.KeoRoomMapper
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.RoomPreview

class RoomMembershipRepositoryImpl(
    private val membershipApi: KeoRoomMembershipApi,
    private val authContext: KeoAuthContext,
    private val sseClient: RoomSseClient,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger,
) : RoomMembershipRepository {

    override suspend fun createRoom(
        requestId: String,
        guestId: String,
        displayName: String,
        roomName: String,
        eventDate: String?,
        eventTime: String?,
        region: String?
    ): Result<Room> = executeKeoCall(errorMapper, logger, "createRoom") {
        val accountToken = authContext.optionalAccountToken()

        val dto = membershipApi.createRoom(
            authorization = authContext.optionalBearerHeader(accountToken),
            body = CreateRoomRequestDto(
                requestId = requestId,
                guestId = guestId,
                displayName = displayName,
                roomName = roomName,
                eventDate = eventDate,
                eventTime = eventTime,
                region = region,
            )
        ).requireBody("POST /api/rooms")

        val roomId = authContext.requireValidId(dto.id)
        authContext.saveIssuedRoomToken(
            roomId,
            dto.accessToken,
            requireGuestToken = accountToken == null
        )

        mapValidatedRoom(dto)
    }

    override suspend fun getAccountRooms(): Result<List<AccountRoom>> =
        executeKeoCall(errorMapper, logger, "getAccountRooms") {
            val token = authContext.requireAccountToken()

            val items = membershipApi.getAccountRooms(
                authContext.bearerHeader(token)
            ).requireBody("GET /api/auth/rooms")

            items.map(KeoRoomMapper::mapAccountRoom)
        }

    override suspend fun previewRoom(inviteCode: String): Result<RoomPreview> =
        executeKeoCall(errorMapper, logger, "previewRoom") {
            val dto = membershipApi.previewRoom(
                PreviewRoomRequestDto(inviteCode = inviteCode)
            ).requireBody("POST /api/rooms/preview")

            authContext.requireValidId(dto.id)

            KeoRoomMapper.mapRoomPreview(dto)
        }

    override suspend fun joinRoom(
        guestId: String,
        displayName: String,
        inviteCode: String
    ): Result<Room> = executeKeoCall(errorMapper, logger, "joinRoom") {
        val accountToken = authContext.optionalAccountToken()

        val dto = membershipApi.joinRoom(
            authorization = authContext.optionalBearerHeader(accountToken),
            body = JoinRoomRequestDto(
                guestId = guestId,
                displayName = displayName,
                inviteCode = inviteCode
            )
        ).requireBody("POST /api/rooms/join")

        val roomId = authContext.requireValidId(dto.id)

        authContext.saveIssuedRoomToken(
            roomId,
            dto.accessToken,
            requireGuestToken = accountToken == null
        )

        mapValidatedRoom(dto)
    }

    override suspend fun getMyRooms(): Result<List<MyRoom>> =
        executeKeoCall(errorMapper, logger, "getMyRooms") {
            val accountToken = authContext.optionalAccountToken()
            val guestTokensHeader = authContext.guestTokensCsvHeader()

            if (accountToken == null && guestTokensHeader == null) {
                return@executeKeoCall emptyList()
            }

            val items = membershipApi.getMyRooms(
                authorization = authContext.optionalBearerHeader(accountToken),
                guestTokens = guestTokensHeader
            ).requireBody("GET /api/rooms/mine")

            items.map(KeoRoomMapper::mapMyRoom)
        }

    override suspend fun getRoom(roomId: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "getRoom") {
            val token = authContext.roomToken(roomId)

            val dto = membershipApi.getRoom(
                roomId,
                authContext.bearerHeader(token)
            ).requireBody("GET /api/rooms/$roomId")

            mapValidatedRoom(dto, expectedRoomId = roomId)
        }

    override suspend fun claimRoom(roomId: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "claimRoom") {
            val accountToken = authContext.requireAccountToken()
            val guestToken = authContext.requireGuestToken(roomId)

            membershipApi.claimRoom(
                roomId = roomId,
                authorization = authContext.bearerHeader(accountToken),
                guestToken = guestToken,
                guestAccessToken = guestToken
            ).requireSuccess()
        }

    override suspend fun leaveRoom(roomId: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "leaveRoom") {
            val token = authContext.roomToken(roomId)

            membershipApi.leaveRoom(
                roomId,
                authContext.bearerHeader(token)
            ).requireSuccess()
        }

    override suspend fun removeRoomMember(
        roomId: String,
        membershipId: String
    ): Result<Unit> = executeKeoCall(errorMapper, logger, "removeRoomMember") {
        val token = authContext.roomToken(roomId)

        membershipApi.removeRoomMember(
            roomId,
            membershipId,
            authContext.bearerHeader(token)
        ).requireSuccess()
    }

    override suspend fun endRoom(roomId: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "endRoom") {
            val token = authContext.roomToken(roomId)

            val dto = membershipApi.endRoom(
                roomId,
                authContext.bearerHeader(token)
            ).requireBody("POST /api/rooms/$roomId/end")

            mapValidatedRoom(dto, expectedRoomId = roomId)
        }

    override suspend fun reopenRoom(roomId: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "reopenRoom") {
            val token = authContext.roomToken(roomId)

            val dto = membershipApi.reopenRoom(
                roomId,
                authContext.bearerHeader(token)
            ).requireBody("POST /api/rooms/$roomId/reopen")

            mapValidatedRoom(dto, expectedRoomId = roomId)
        }

    override fun watchRoomEvents(
        roomId: String,
        lastKnownRevision: Long?
    ): Flow<RoomEvent> = flow {
        val token = authContext.roomToken(roomId)

        emitAll(
            sseClient.watch(
                roomId = roomId,
                accessToken = token,
                lastKnownRevision = lastKnownRevision
            )
        )
    }

    private fun mapValidatedRoom(
        dto: RoomResponseDto,
        expectedRoomId: String? = null
    ): Room {
        authContext.requireValidId(dto.id, expectedId = expectedRoomId)

        return KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
    }
}
