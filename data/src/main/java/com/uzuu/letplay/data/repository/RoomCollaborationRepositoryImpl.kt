package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoRoomCollaborationApi
import com.uzuu.letplay.data.keo.dto.AttendanceRequestDto
import com.uzuu.letplay.data.keo.dto.MeetupPointRequestDto
import com.uzuu.letplay.data.keo.dto.PreferencesRequestDto
import com.uzuu.letplay.data.keo.dto.RideRequestDto
import com.uzuu.letplay.data.keo.dto.RoomPlanRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoRoomCollaborationMapper
import com.uzuu.letplay.data.keo.mapper.KeoRoomMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomCollaboration
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class RoomCollaborationRepositoryImpl(
    private val collaborationApi: KeoRoomCollaborationApi,
    private val authContext: KeoAuthContext,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : RoomCollaborationRepository {

    override suspend fun updateRoomPlan(
        roomId: String,
        name: String?,
        eventDate: String?,
        eventTime: String?,
        region: String?,
        notes: String?,
        latitude: Double?,
        longitude: Double?,
        weatherFallback: String?,
        cancelled: Boolean?
    ): Result<Room> = executeKeoCall(errorMapper, logger, "updateRoomPlan") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = collaborationApi.updateRoomPlan(
            roomId = roomId,
            authorization = header,
            body = RoomPlanRequestDto(
                name = name,
                eventDate = eventDate,
                eventTime = eventTime,
                region = region,
                notes = notes,
                latitude = latitude,
                longitude = longitude,
                weatherFallback = weatherFallback,
                cancelled = cancelled
            )
        ).requireBody("PUT /api/rooms/$roomId/plan")
        authContext.requireValidId(dto.id, expectedId = roomId)
        KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
    }

    override suspend fun updateAttendance(roomId: String, status: AttendanceStatus): Result<Room> =
        executeKeoCall(errorMapper, logger, "updateAttendance") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = collaborationApi.updateAttendance(roomId, header, AttendanceRequestDto(status.serverValue))
                .requireBody("PUT /api/rooms/$roomId/attendance")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun updateMeetupPoint(roomId: String, latitude: Double, longitude: Double): Result<Unit> =
        executeKeoCall(errorMapper, logger, "updateMeetupPoint") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            collaborationApi.updateMeetupPoint(roomId, header, MeetupPointRequestDto(latitude, longitude))
                .requireSuccess()
        }

    override suspend fun updatePreferences(roomId: String, preferences: String?, budgetMin: Long?, budgetMax: Long?): Result<Unit> =
        executeKeoCall(errorMapper, logger, "updatePreferences") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            collaborationApi.updatePreferences(roomId, header, PreferencesRequestDto(preferences, budgetMin, budgetMax))
                .requireSuccess()
        }

    override suspend fun updateRide(
        roomId: String,
        hasVehicle: Boolean,
        seatsAvailable: Int,
        pickupArea: String?,
        note: String?
    ): Result<Unit> = executeKeoCall(errorMapper, logger, "updateRide") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        collaborationApi.updateRide(roomId, header, RideRequestDto(hasVehicle, seatsAvailable, pickupArea, note))
            .requireSuccess()
    }

    override suspend fun getRoomCollaboration(roomId: String): Result<RoomCollaboration> =
        executeKeoCall(errorMapper, logger, "getRoomCollaboration") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = collaborationApi.getRoomCollaboration(roomId, header)
                .requireBody("GET /api/rooms/$roomId/collaboration")
            KeoRoomCollaborationMapper.mapCollaboration(dto)
        }
}
