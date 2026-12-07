package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.AddAvailabilitySlotsRequestDto
import com.uzuu.letplay.data.keo.dto.AvailabilityOptionsRequestDto
import com.uzuu.letplay.data.keo.dto.AvailabilityVotesRequestDto
import com.uzuu.letplay.data.keo.dto.ChangePhaseRequestDto
import com.uzuu.letplay.data.keo.dto.ProposalCompletionRequestDto
import com.uzuu.letplay.data.keo.dto.ProposalRequestDto
import com.uzuu.letplay.data.keo.dto.RoomCommentRequestDto
import com.uzuu.letplay.data.keo.dto.RoomResponseDto
import com.uzuu.letplay.data.keo.dto.UpdateItineraryRequestDto
import com.uzuu.letplay.data.keo.dto.VoteProposalRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface KeoRoomPlanningApi {

    @POST("api/rooms/{roomId}/proposals")
    suspend fun createProposal(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: ProposalRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/proposals/{proposalId}")
    suspend fun updateProposal(
        @Path("roomId") roomId: String,
        @Path("proposalId") proposalId: String,
        @Header("Authorization") authorization: String,
        @Body body: ProposalRequestDto
    ): Response<RoomResponseDto>

    @DELETE("api/rooms/{roomId}/proposals/{proposalId}")
    suspend fun deleteProposal(
        @Path("roomId") roomId: String,
        @Path("proposalId") proposalId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/proposals/{proposalId}/my-vote")
    suspend fun setMyProposalVote(
        @Path("roomId") roomId: String,
        @Path("proposalId") proposalId: String,
        @Header("Authorization") authorization: String,
        @Body body: VoteProposalRequestDto
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/proposals/{proposalId}/vote")
    suspend fun toggleProposalVote(
        @Path("roomId") roomId: String,
        @Path("proposalId") proposalId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/proposals/{proposalId}/comments")
    suspend fun addProposalComment(
        @Path("roomId") roomId: String,
        @Path("proposalId") proposalId: String,
        @Header("Authorization") authorization: String,
        @Body body: RoomCommentRequestDto
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/phase")
    suspend fun changeRoomPhase(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: ChangePhaseRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/itinerary")
    suspend fun updateItinerary(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: UpdateItineraryRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/proposals/{proposalId}/completion")
    suspend fun updateProposalCompletion(
        @Path("roomId") roomId: String,
        @Path("proposalId") proposalId: String,
        @Header("Authorization") authorization: String,
        @Body body: ProposalCompletionRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/availability/options")
    suspend fun updateAvailabilityOptions(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: AvailabilityOptionsRequestDto
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/availability/slots")
    suspend fun addAvailabilitySlots(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: AddAvailabilitySlotsRequestDto
    ): Response<RoomResponseDto>

    @PUT("api/rooms/{roomId}/availability")
    suspend fun updateMyAvailability(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: AvailabilityVotesRequestDto
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/availability/{slotId}/comments")
    suspend fun addAvailabilityComment(
        @Path("roomId") roomId: String,
        @Path("slotId") slotId: String,
        @Header("Authorization") authorization: String,
        @Body body: RoomCommentRequestDto
    ): Response<RoomResponseDto>

    @POST("api/rooms/{roomId}/availability/{slotId}/select")
    suspend fun selectAvailabilitySlot(
        @Path("roomId") roomId: String,
        @Path("slotId") slotId: String,
        @Header("Authorization") authorization: String
    ): Response<RoomResponseDto>
}
