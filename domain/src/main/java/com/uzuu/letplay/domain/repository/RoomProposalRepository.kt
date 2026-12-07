package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.shared.result.Result

interface RoomProposalRepository {
    suspend fun createProposal(
        roomId: String,
        title: String,
        description: String? = null,
        scheduledTime: String? = null,
        location: String? = null,
        estimatedCostPerPerson: Long? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Result<Room>

    suspend fun updateProposal(
        roomId: String,
        proposalId: String,
        title: String,
        description: String? = null,
        scheduledTime: String? = null,
        location: String? = null,
        estimatedCostPerPerson: Long? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Result<Room>

    suspend fun deleteProposal(roomId: String, proposalId: String): Result<Room>
    suspend fun setMyProposalVote(roomId: String, proposalId: String, value: Int): Result<Room>
    suspend fun toggleProposalVote(roomId: String, proposalId: String): Result<Room>
    suspend fun addProposalComment(roomId: String, proposalId: String, content: String): Result<Room>
    suspend fun changeRoomPhase(roomId: String, phase: RoomPhase, selectedProposalId: String? = null): Result<Room>
    suspend fun updateItinerary(roomId: String, selectedProposalIds: List<String>): Result<Room>
    suspend fun updateProposalCompletion(
        roomId: String,
        proposalId: String,
        completed: Boolean? = null,
        skipped: Boolean? = null
    ): Result<Room>
}
