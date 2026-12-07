package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.shared.result.Result

interface RoomAvailabilityRepository {
    suspend fun updateAvailabilityOptions(roomId: String, startsAt: List<String>, title: String? = null): Result<Room>
    suspend fun addAvailabilitySlots(roomId: String, startsAt: List<String>): Result<Room>
    suspend fun updateMyAvailability(roomId: String, slotIds: List<String>): Result<Room>
    suspend fun addAvailabilityComment(roomId: String, slotId: String, content: String): Result<Room>
    suspend fun selectAvailabilitySlot(roomId: String, slotId: String): Result<Room>
}
