package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.CalendarLink
import com.uzuu.letplay.shared.result.Result

interface RoomIntegrationRepository {
    suspend fun registerPushSubscription(roomId: String, endpoint: String, p256dh: String, auth: String): Result<Unit>
    suspend fun markRoomNotificationsRead(roomId: String): Result<Unit>
    suspend fun getCalendarLink(roomId: String): Result<CalendarLink?>
    suspend fun saveCalendarLink(roomId: String, eventId: String): Result<Unit>
}
