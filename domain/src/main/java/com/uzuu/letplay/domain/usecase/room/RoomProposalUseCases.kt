package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireLatitude
import com.uzuu.letplay.domain.usecase.base.requireLongitude
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.domain.usecase.base.requireRange
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

private const val MAX_PROPOSAL_TITLE_LENGTH = 120
private const val MAX_PROPOSAL_DESC_LENGTH = 500
private const val MAX_PROPOSAL_LOCATION_LENGTH = 200
private const val MAX_COMMENT_LENGTH = 500

data class CreateProposalInput(
    val roomId: String,
    val title: String,
    val description: String? = null,
    val scheduledTime: String? = null,
    val location: String? = null,
    val estimatedCostPerPerson: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) : BaseInput

data class UpdateProposalInput(
    val roomId: String,
    val proposalId: String,
    val title: String,
    val description: String? = null,
    val scheduledTime: String? = null,
    val location: String? = null,
    val estimatedCostPerPerson: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) : BaseInput

data class ProposalIdInput(val roomId: String, val proposalId: String) : BaseInput
data class SetMyProposalVoteInput(val roomId: String, val proposalId: String, val value: Int) : BaseInput
data class AddProposalCommentInput(val roomId: String, val proposalId: String, val content: String) : BaseInput
data class ChangeRoomPhaseInput(val roomId: String, val phase: RoomPhase, val selectedProposalId: String? = null) : BaseInput
data class UpdateItineraryInput(val roomId: String, val selectedProposalIds: List<String>) : BaseInput
data class UpdateProposalCompletionInput(
    val roomId: String,
    val proposalId: String,
    val completed: Boolean? = null,
    val skipped: Boolean? = null
) : BaseInput

private fun validateProposalFields(
    title: String,
    description: String?,
    location: String?,
    estimatedCostPerPerson: Long?,
    latitude: Double?,
    longitude: Double?
): Triple<String, String?, String?> {
    val cleanTitle = requireMaxLength(
        requireNonBlank(title, field = "title"),
        max = MAX_PROPOSAL_TITLE_LENGTH,
        field = "title"
    )
    val cleanDescription = requireOptionalTrimmedMax(description, max = MAX_PROPOSAL_DESC_LENGTH, field = "description")
    val cleanLocation = requireOptionalTrimmedMax(location, max = MAX_PROPOSAL_LOCATION_LENGTH, field = "location")
    estimatedCostPerPerson?.let { requireNonNegative(it, field = "estimatedCostPerPerson") }
    latitude?.let { requireLatitude(it) }
    longitude?.let { requireLongitude(it) }
    return Triple(cleanTitle, cleanDescription, cleanLocation)
}

class CreateProposalUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: CreateProposalInput): Result<RoomOutput> = invoke(
        roomId = params.roomId,
        title = params.title,
        description = params.description,
        scheduledTime = params.scheduledTime,
        location = params.location,
        estimatedCostPerPerson = params.estimatedCostPerPerson,
        latitude = params.latitude,
        longitude = params.longitude
    )

    suspend operator fun invoke(
        roomId: String,
        title: String,
        description: String? = null,
        scheduledTime: String? = null,
        location: String? = null,
        estimatedCostPerPerson: Long? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val (cleanTitle, cleanDescription, cleanLocation) = validateProposalFields(
            title = title,
            description = description,
            location = location,
            estimatedCostPerPerson = estimatedCostPerPerson,
            latitude = latitude,
            longitude = longitude
        )
        val room = repository.createProposal(
            roomId = cleanRoomId,
            title = cleanTitle,
            description = cleanDescription,
            scheduledTime = scheduledTime?.trim()?.takeIf { it.isNotEmpty() },
            location = cleanLocation,
            estimatedCostPerPerson = estimatedCostPerPerson,
            latitude = latitude,
            longitude = longitude
        ).getOrThrow()
        RoomOutput(room)
    }
}

class UpdateProposalUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: UpdateProposalInput): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(params.roomId, field = "roomId")
        val cleanProposalId = requireNonBlank(params.proposalId, field = "proposalId")
        val (cleanTitle, cleanDescription, cleanLocation) = validateProposalFields(
            title = params.title,
            description = params.description,
            location = params.location,
            estimatedCostPerPerson = params.estimatedCostPerPerson,
            latitude = params.latitude,
            longitude = params.longitude
        )
        val room = repository.updateProposal(
            roomId = cleanRoomId,
            proposalId = cleanProposalId,
            title = cleanTitle,
            description = cleanDescription,
            scheduledTime = params.scheduledTime?.trim()?.takeIf { it.isNotEmpty() },
            location = cleanLocation,
            estimatedCostPerPerson = params.estimatedCostPerPerson,
            latitude = params.latitude,
            longitude = params.longitude
        ).getOrThrow()
        RoomOutput(room)
    }
}

class DeleteProposalUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: ProposalIdInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, proposalId = params.proposalId)

    suspend operator fun invoke(roomId: String, proposalId: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanProposalId = requireNonBlank(proposalId, field = "proposalId")
        RoomOutput(repository.deleteProposal(roomId = cleanRoomId, proposalId = cleanProposalId).getOrThrow())
    }
}

class SetMyProposalVoteUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: SetMyProposalVoteInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, proposalId = params.proposalId, value = params.value)

    suspend operator fun invoke(roomId: String, proposalId: String, value: Int): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanProposalId = requireNonBlank(proposalId, field = "proposalId")
        requireRange(value, range = 0..2, field = "value", code = "INVALID_VOTE_VALUE")
        RoomOutput(
            repository.setMyProposalVote(roomId = cleanRoomId, proposalId = cleanProposalId, value = value).getOrThrow()
        )
    }
}

class ToggleProposalVoteUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: ProposalIdInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, proposalId = params.proposalId)

    suspend operator fun invoke(roomId: String, proposalId: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanProposalId = requireNonBlank(proposalId, field = "proposalId")
        RoomOutput(repository.toggleProposalVote(roomId = cleanRoomId, proposalId = cleanProposalId).getOrThrow())
    }
}

class AddProposalCommentUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: AddProposalCommentInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, proposalId = params.proposalId, content = params.content)

    suspend operator fun invoke(roomId: String, proposalId: String, content: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanProposalId = requireNonBlank(proposalId, field = "proposalId")
        val cleanContent = requireMaxLength(
            requireNonBlank(content, field = "content"),
            max = MAX_COMMENT_LENGTH,
            field = "content"
        )
        RoomOutput(
            repository.addProposalComment(roomId = cleanRoomId, proposalId = cleanProposalId, content = cleanContent).getOrThrow()
        )
    }
}

class ChangeRoomPhaseUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: ChangeRoomPhaseInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, phase = params.phase, selectedProposalId = params.selectedProposalId)

    suspend operator fun invoke(roomId: String, phase: RoomPhase, selectedProposalId: String? = null): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        requireCondition(
            phase != RoomPhase.UNKNOWN,
            field = "phase",
            code = "INVALID_PHASE",
            message = "Room phase must not be UNKNOWN"
        )
        val normalizedPhase = phase.normalizedForChange()
        val cleanSelectedProposalId = selectedProposalId?.trim()?.takeIf { it.isNotEmpty() }
        RoomOutput(
            repository.changeRoomPhase(
                roomId = cleanRoomId,
                phase = normalizedPhase,
                selectedProposalId = cleanSelectedProposalId
            ).getOrThrow()
        )
    }
}

class UpdateItineraryUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: UpdateItineraryInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, selectedProposalIds = params.selectedProposalIds)

    suspend operator fun invoke(roomId: String, selectedProposalIds: List<String>): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val ids = selectedProposalIds.map { it.trim() }.filter { it.isNotEmpty() }
        RoomOutput(repository.updateItinerary(roomId = cleanRoomId, selectedProposalIds = ids).getOrThrow())
    }
}

class UpdateProposalCompletionUseCase @Inject constructor(private val repository: RoomProposalRepository) {

    suspend operator fun invoke(params: UpdateProposalCompletionInput): Result<RoomOutput> = invoke(
        roomId = params.roomId,
        proposalId = params.proposalId,
        completed = params.completed,
        skipped = params.skipped
    )

    suspend operator fun invoke(
        roomId: String,
        proposalId: String,
        completed: Boolean? = null,
        skipped: Boolean? = null
    ): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanProposalId = requireNonBlank(proposalId, field = "proposalId")
        requireCondition(
            completed != null || skipped != null,
            field = "completion",
            code = "MISSING_COMPLETION_FLAG",
            message = "Either completed or skipped must be provided"
        )
        RoomOutput(
            repository.updateProposalCompletion(
                roomId = cleanRoomId,
                proposalId = cleanProposalId,
                completed = completed,
                skipped = skipped
            ).getOrThrow()
        )
    }
}
