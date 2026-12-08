package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.AttendanceRequestDto
import com.uzuu.letplay.data.keo.dto.CalendarLinkRequestDto
import com.uzuu.letplay.data.keo.dto.MeetupPointRequestDto
import com.uzuu.letplay.data.keo.dto.PreferencesRequestDto
import com.uzuu.letplay.data.keo.dto.PushSubscriptionRequestDto
import com.uzuu.letplay.data.keo.dto.RideRequestDto
import com.uzuu.letplay.data.keo.dto.RoomCollaborationDto
import com.uzuu.letplay.data.keo.dto.RoomPlanRequestDto
import com.uzuu.letplay.data.keo.dto.RoomResponseDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface KeoRoomCollaborationApi {

    @PUT("api/rooms/{roomId}/plan")
    suspend fun updateRoomPlan(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: RoomPlanRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/attendance")
    suspend fun updateAttendance(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: AttendanceRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/meetup-point")
    suspend fun updateMeetupPoint(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: MeetupPointRequestDto
    ): Response<Unit>

    @PUT("api/rooms/{roomId}/preferences")
    suspend fun updatePreferences(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: PreferencesRequestDto
    ): Response<Unit>

    @PUT("api/rooms/{roomId}/ride")
    suspend fun updateRide(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: RideRequestDto
    ): Response<Unit>

    @GET("api/rooms/{roomId}/collaboration")
    suspend fun getRoomCollaboration(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomCollaborationDto>

    @POST("api/rooms/{roomId}/push-subscriptions")
    suspend fun registerPushSubscription(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: PushSubscriptionRequestDto
    ): Response<Unit>

    @POST("api/rooms/{roomId}/notifications/read")
    suspend fun markRoomNotificationsRead(@Path("roomId") roomId: String, @Header("Authorization") authorization: String): Response<Unit>

    @GET("api/rooms/{roomId}/calendar-link")
    suspend fun getCalendarLink(@Path("roomId") roomId: String, @Header("Authorization") authorization: String): Response<ResponseBody>

    @PUT("api/rooms/{roomId}/calendar-link")
    suspend fun saveCalendarLink(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: CalendarLinkRequestDto
    ): Response<Unit>
}
