package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.dto.AccountRoomDto
import com.uzuu.letplay.data.dto.CreateRoomRequestDto
import com.uzuu.letplay.data.dto.JoinRoomRequestDto
import com.uzuu.letplay.data.dto.MyRoomDto
import com.uzuu.letplay.data.dto.PreviewRoomRequestDto
import com.uzuu.letplay.data.dto.RoomPreviewDto
import com.uzuu.letplay.data.dto.RoomResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface KeoRoomMembershipApi {

    @POST("api/rooms")
    suspend fun createRoom(
        @Header("Authorization") authorization: String? = null,
        @Body body: CreateRoomRequestDto
    ): Response<RoomResponseDto>

    @GET("api/auth/rooms")
    suspend fun getAccountRooms(
        @Header("Authorization") authorization: String
    ): Response<List<AccountRoomDto>>

    @POST("api/rooms/preview")
    suspend fun previewRoom(
        @Body body: PreviewRoomRequestDto
    ): Response<RoomPreviewDto>

    @POST("api/rooms/join")
    suspend fun joinRoom(
        @Header("Authorization") authorization: String? = null,
        @Body body: JoinRoomRequestDto
    ): Response<RoomResponseDto>

    @GET("api/rooms/mine")
    suspend fun getMyRooms(
        @Header("Authorization") authorization: String? = null,
        @Header("X-Guest-Token") guestToken: String? = null,
        @Header("X-Guest-Tokens") guestTokens: String? = null
    ): Response<List<MyRoomDto>>

    @GET("api/rooms/{roomId}")
    suspend fun getRoom(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/claim")
    suspend fun claimRoom(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Header("X-Guest-Token") guestToken: String,
        @Header("X-Guest-Access-Token") guestAccessToken: String
    ): Response<Unit>

    @POST("api/rooms/{roomId}/leave")
    suspend fun leaveRoom(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String
    ): Response<Unit>

    @DELETE("api/rooms/{roomId}/members/{membershipId}")
    suspend fun removeRoomMember(
        @Path("roomId") roomId: String,
        @Path("membershipId") membershipId: String,
        @Header("Authorization") authorization: String
    ): Response<Unit>

    @POST("api/rooms/{roomId}/end")
    suspend fun endRoom(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/reopen")
    suspend fun reopenRoom(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomResponseDto>
}
