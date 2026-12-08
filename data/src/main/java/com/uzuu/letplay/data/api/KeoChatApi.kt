package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.ConversationDto
import com.uzuu.letplay.data.keo.dto.DirectConversationRequestDto
import com.uzuu.letplay.data.keo.dto.DirectMessageDto
import com.uzuu.letplay.data.keo.dto.ReadWatermarkRequestDto
import com.uzuu.letplay.data.keo.dto.SendMessageRequestDto
import com.uzuu.letplay.data.keo.dto.UnreadSummaryDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface KeoChatApi {

    @POST("api/conversations/direct")
    suspend fun openDirectConversation(
        @Header("Authorization") authorization: String,
        @Body body: DirectConversationRequestDto
    ): Response<ConversationDto>

    @GET("api/conversations")
    suspend fun getConversations(@Header("Authorization") authorization: String): Response<List<ConversationDto>>

    @GET("api/conversations/{conversationId}/messages")
    suspend fun getConversationMessages(
        @Path("conversationId") conversationId: String,
        @Header("Authorization") authorization: String
    ): Response<List<DirectMessageDto>>

    @POST("api/conversations/{conversationId}/messages")
    suspend fun sendMessage(
        @Path("conversationId") conversationId: String,
        @Header("Authorization") authorization: String,
        @Body body: SendMessageRequestDto
    ): Response<DirectMessageDto>

    @PUT("api/conversations/{conversationId}/read-watermark")
    suspend fun updateReadWatermark(
        @Path("conversationId") conversationId: String,
        @Header("Authorization") authorization: String,
        @Body body: ReadWatermarkRequestDto
    ): Response<Unit>

    @POST("api/messages/{messageId}/recall")
    suspend fun recallMessage(@Path("messageId") messageId: String, @Header("Authorization") authorization: String): Response<Unit>

    @GET("api/me/unread-summary")
    suspend fun getUnreadSummary(@Header("Authorization") authorization: String): Response<UnreadSummaryDto>
}
