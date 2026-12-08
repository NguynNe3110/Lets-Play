package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoRoomPlanningApi
import com.uzuu.letplay.data.keo.dto.ChangePhaseRequestDto
import com.uzuu.letplay.data.keo.dto.ProposalCompletionRequestDto
import com.uzuu.letplay.data.keo.dto.ProposalRequestDto
import com.uzuu.letplay.data.keo.dto.RoomCommentRequestDto
import com.uzuu.letplay.data.keo.dto.UpdateItineraryRequestDto
import com.uzuu.letplay.data.keo.dto.VoteProposalRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.mapper.KeoRoomMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class RoomProposalRepositoryImpl(
    private val planningApi: KeoRoomPlanningApi,
    private val authContext: KeoAuthContext,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : RoomProposalRepository {

    override suspend fun createProposal(
        roomId: String,
        title: String,
        description: String?,
        scheduledTime: String?,
        location: String?,
        estimatedCostPerPerson: Long?,
        latitude: Double?,
        longitude: Double?
    ): Result<Room> = executeKeoCall(errorMapper, logger, "createProposal") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = planningApi.createProposal(
            roomId = roomId,
            authorization = header,
            body = ProposalRequestDto(
                title = title,
                description = description,
                scheduledTime = scheduledTime,
                location = location,
                estimatedCostPerPerson = estimatedCostPerPerson,
                latitude = latitude,
                longitude = longitude
            )
        ).requireBody("POST /api/rooms/$roomId/proposals")
        authContext.requireValidId(dto.id, expectedId = roomId)
        KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
    }

    override suspend fun updateProposal(
        roomId: String,
        proposalId: String,
        title: String,
        description: String?,
        scheduledTime: String?,
        location: String?,
        estimatedCostPerPerson: Long?,
        latitude: Double?,
        longitude: Double?
    ): Result<Room> = executeKeoCall(errorMapper, logger, "updateProposal") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = planningApi.updateProposal(
            roomId = roomId,
            proposalId = proposalId,
            authorization = header,
            body = ProposalRequestDto(
                title = title,
                description = description,
                scheduledTime = scheduledTime,
                location = location,
                estimatedCostPerPerson = estimatedCostPerPerson,
                latitude = latitude,
                longitude = longitude
            )
        ).requireBody("PUT /api/rooms/$roomId/proposals/$proposalId")
        authContext.requireValidId(dto.id, expectedId = roomId)
        KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
    }

    override suspend fun deleteProposal(roomId: String, proposalId: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "deleteProposal") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.deleteProposal(roomId, proposalId, header)
                .requireBody("DELETE /api/rooms/$roomId/proposals/$proposalId")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun setMyProposalVote(roomId: String, proposalId: String, value: Int): Result<Room> =
        executeKeoCall(errorMapper, logger, "setMyProposalVote") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.setMyProposalVote(roomId, proposalId, header, VoteProposalRequestDto(value))
                .requireBody("PUT /api/rooms/$roomId/proposals/$proposalId/my-vote")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun toggleProposalVote(roomId: String, proposalId: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "toggleProposalVote") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.toggleProposalVote(roomId, proposalId, header)
                .requireBody("POST /api/rooms/$roomId/proposals/$proposalId/vote")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun addProposalComment(roomId: String, proposalId: String, content: String): Result<Room> =
        executeKeoCall(errorMapper, logger, "addProposalComment") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.addProposalComment(roomId, proposalId, header, RoomCommentRequestDto(content))
                .requireBody("POST /api/rooms/$roomId/proposals/$proposalId/comments")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun changeRoomPhase(roomId: String, phase: RoomPhase, selectedProposalId: String?): Result<Room> =
        executeKeoCall(errorMapper, logger, "changeRoomPhase") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.changeRoomPhase(
                roomId = roomId,
                authorization = header,
                body = ChangePhaseRequestDto(
                    phase = phase.normalizedForChange().serverValue,
                    selectedProposalId = selectedProposalId
                )
            ).requireBody("POST /api/rooms/$roomId/phase")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun updateItinerary(roomId: String, selectedProposalIds: List<String>): Result<Room> =
        executeKeoCall(errorMapper, logger, "updateItinerary") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = planningApi.updateItinerary(roomId, header, UpdateItineraryRequestDto(selectedProposalIds))
                .requireBody("PUT /api/rooms/$roomId/itinerary")
            authContext.requireValidId(dto.id, expectedId = roomId)
            KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
        }

    override suspend fun updateProposalCompletion(
        roomId: String,
        proposalId: String,
        completed: Boolean?,
        skipped: Boolean?
    ): Result<Room> = executeKeoCall(errorMapper, logger, "updateProposalCompletion") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = planningApi.updateProposalCompletion(
            roomId = roomId,
            proposalId = proposalId,
            authorization = header,
            body = ProposalCompletionRequestDto(completed = completed, skipped = skipped)
        ).requireBody("PUT /api/rooms/$roomId/proposals/$proposalId/completion")
        authContext.requireValidId(dto.id, expectedId = roomId)
        KeoRoomMapper.mapRoom(dto, stripAccessToken = true)
    }
}
