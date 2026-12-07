package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomCollaboration
import com.uzuu.letplay.shared.result.Result

interface RoomCollaborationRepository {
    suspend fun updateRoomPlan(
        roomId: String,
        name: String? = null,
        eventDate: String? = null,
        eventTime: String? = null,
        region: String? = null,
        notes: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        weatherFallback: String? = null,
        cancelled: Boolean? = null
    ): Result<Room>

    suspend fun updateAttendance(roomId: String, status: AttendanceStatus): Result<Room>
    suspend fun updateMeetupPoint(roomId: String, latitude: Double, longitude: Double): Result<Unit>
    suspend fun updatePreferences(
        roomId: String,
        preferences: String? = null,
        budgetMin: Long? = null,
        budgetMax: Long? = null
    ): Result<Unit>

    suspend fun updateRide(
        roomId: String,
        hasVehicle: Boolean,
        seatsAvailable: Int,
        pickupArea: String? = null,
        note: String? = null
    ): Result<Unit>

    suspend fun getRoomCollaboration(roomId: String): Result<RoomCollaboration>
}
