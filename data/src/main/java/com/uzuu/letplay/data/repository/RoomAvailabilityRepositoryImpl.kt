package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoRoomPlanningApi
import com.uzuu.letplay.data.keo.dto.AddAvailabilitySlotsRequestDto
import com.uzuu.letplay.data.keo.dto.AvailabilityOptionsRequestDto
import com.uzuu.letplay.data.keo.dto.AvailabilityVotesRequestDto
import com.uzuu.letplay.data.keo.dto.RoomCommentRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.mapper.KeoRoomMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class RoomAvailabilityRepositoryImpl(
    private val planningApi: KeoRoomPlanningApi,
    private val authContext: KeoAuthContext,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : RoomAvailabilityRepository {

    override suspend fun updateAvailabilityOptions(roomId: String, startsAt: List<String>, title: String?): Result<Room> =
        executeKeoCall(errorMapper, logger, "updateAvailabilityOptions") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.updateAvailabilityOptions(
                roomId = roomId,
                authorization = header,
                body = AvailabilityOptionsRequestDto(startsAt = startsAt, title = title)
            ).requireBody("PUT /api/rooms/$roomId/availability/options")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun addAvailabilitySlots(roomId: String, startsAt: List<String>): Result<Room> =
        executeKeoCall(errorMapper, logger, "addAvailabilitySlots") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.addAvailabilitySlots(
                roomId = roomId,
                authorization = header,
                body = AddAvailabilitySlotsRequestDto(startsAt = startsAt)
            ).requireBody("POST /api/rooms/$roomId/availability/slots")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun updateMyAvailability(roomId: String, slotIds: List<String>): Result<Room> =
        executeKeoCall(errorMapper, logger, "updateMyAvailability") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.updateMyAvailability(
                roomId = roomId,
                authorization = header,
                body = AvailabilityVotesRequestDto(slotIds = slotIds)
            ).requireBody("PUT /api/rooms/$roomId/availability")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun addAvailabilityComment(roomId: String, slotId: String, content: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "addAvailabilityComment") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.addAvailabilityComment(
                roomId = roomId,
                slotId = slotId,
                authorization = header,
                body = RoomCommentRequestDto(content = content)
            ).requireBody("POST /api/rooms/$roomId/availability/$slotId/comments")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun selectAvailabilitySlot(roomId: String, slotId: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "selectAvailabilitySlot") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.selectAvailabilitySlot(roomId, slotId, header)
                .requireBody("POST /api/rooms/$roomId/availability/$slotId/select")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }
}
