package com.uzuu.letplay.data.keo.repository

import com.google.gson.Gson
import com.uzuu.letplay.data.keo.api.KeoRoomCollaborationApi
import com.uzuu.letplay.data.keo.dto.CalendarLinkDto
import com.uzuu.letplay.data.keo.dto.CalendarLinkRequestDto
import com.uzuu.letplay.data.keo.dto.PushSubscriptionKeysDto
import com.uzuu.letplay.data.keo.dto.PushSubscriptionRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoRoomCollaborationMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.CalendarLink
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import retrofit2.HttpException

private const val HTTP_NO_CONTENT = 204

class RoomIntegrationRepositoryImpl(
    private val collaborationApi: KeoRoomCollaborationApi,
    private val authContext: KeoAuthContext,
    private val gson: Gson = Gson(),
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : RoomIntegrationRepository {

    override suspend fun registerPushSubscription(roomId: String, endpoint: String, p256dh: String, auth: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "registerPushSubscription") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            collaborationApi.registerPushSubscription(
                roomId = roomId,
                authorization = header,
                body = PushSubscriptionRequestDto(
                    endpoint = endpoint,
                    keys = PushSubscriptionKeysDto(p256dh = p256dh, auth = auth)
                )
            ).requireSuccess()
        }

    override suspend fun markRoomNotificationsRead(roomId: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "markRoomNotificationsRead") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            collaborationApi.markRoomNotificationsRead(roomId, header).requireSuccess()
        }

    override suspend fun getCalendarLink(roomId: String): Result<CalendarLink?> = executeKeoCall(errorMapper, logger, "getCalendarLink") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val response = collaborationApi.getCalendarLink(roomId, header)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        if (response.code() == HTTP_NO_CONTENT) {
            return@executeKeoCall null
        }
        val rawBody = response.body()?.string()?.trim().orEmpty()
        if (rawBody.isEmpty() || rawBody == "null") {
            return@executeKeoCall null
        }
        val dto = gson.fromJson(rawBody, CalendarLinkDto::class.java) ?: return@executeKeoCall null
        KeoRoomCollaborationMapper.mapCalendarLink(dto)
    }

    override suspend fun saveCalendarLink(roomId: String, eventId: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "saveCalendarLink") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            collaborationApi.saveCalendarLink(roomId, header, CalendarLinkRequestDto(eventId = eventId))
                .requireSuccess()
        }
}
