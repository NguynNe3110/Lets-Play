package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.BlockedUserDto
import com.uzuu.letplay.data.keo.dto.FriendDto
import com.uzuu.letplay.data.keo.dto.FriendRequestByCodeCreateDto
import com.uzuu.letplay.data.keo.dto.FriendRequestCreateDto
import com.uzuu.letplay.data.keo.dto.FriendRequestDto
import com.uzuu.letplay.data.keo.dto.FriendRequestsDto
import com.uzuu.letplay.data.keo.dto.MyFriendCodeDto
import com.uzuu.letplay.data.keo.dto.UserLookupDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface KeoFriendsApi {

    @GET("api/friends")
    suspend fun getFriends(@Header("Authorization") authorization: String): Response<List<FriendDto>>

    @GET("api/friends/my-code")
    suspend fun getMyFriendCode(@Header("Authorization") authorization: String): Response<MyFriendCodeDto>

    @GET("api/friends/lookup")
    suspend fun lookupUserByCode(
        @Header("Authorization") authorization: String,
        @Query("userCode") userCode: String
    ): Response<UserLookupDto>

    @GET("api/friends/requests")
    suspend fun getFriendRequests(@Header("Authorization") authorization: String): Response<FriendRequestsDto>

    @POST("api/friends/requests")
    suspend fun sendFriendRequest(
        @Header("Authorization") authorization: String,
        @Body body: FriendRequestCreateDto
    ): Response<FriendRequestDto>

    @POST("api/friends/requests/by-code")
    suspend fun sendFriendRequestByCode(
        @Header("Authorization") authorization: String,
        @Body body: FriendRequestByCodeCreateDto
    ): Response<FriendRequestDto>

    @DELETE("api/friends/requests/{requestId}")
    suspend fun cancelFriendRequest(@Path("requestId") requestId: String, @Header("Authorization") authorization: String): Response<Unit>

    @PUT("api/friends/requests/{requestId}/accept")
    suspend fun acceptFriendRequest(@Path("requestId") requestId: String, @Header("Authorization") authorization: String): Response<Unit>

    @PUT("api/friends/requests/{requestId}/reject")
    suspend fun rejectFriendRequest(@Path("requestId") requestId: String, @Header("Authorization") authorization: String): Response<Unit>

    @GET("api/users/blocked")
    suspend fun getBlockedUsers(@Header("Authorization") authorization: String): Response<List<BlockedUserDto>>

    @POST("api/users/{userId}/block")
    suspend fun blockUser(@Path("userId") userId: String, @Header("Authorization") authorization: String): Response<Unit>

    @DELETE("api/users/{userId}/block")
    suspend fun unblockUser(@Path("userId") userId: String, @Header("Authorization") authorization: String): Response<Unit>
}
