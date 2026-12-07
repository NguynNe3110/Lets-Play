package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireLatitude
import com.uzuu.letplay.domain.usecase.base.requireLongitude
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.domain.usecase.base.requireRange
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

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

class CreateProposalUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<CreateProposalInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: CreateProposalInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val (title, description, location) = validateProposalFields(
            title = params.title,
            description = params.description,
            location = params.location,
            estimatedCostPerPerson = params.estimatedCostPerPerson,
            latitude = params.latitude,
            longitude = params.longitude
        )
        val room = repository.createProposal(
            roomId = roomId,
            title = title,
            description = description,
            scheduledTime = params.scheduledTime?.trim()?.takeIf { it.isNotEmpty() },
            location = location,
            estimatedCostPerPerson = params.estimatedCostPerPerson,
            latitude = params.latitude,
            longitude = params.longitude
        ).getOrThrow()
        return RoomOutput(room)
    }

    suspend operator fun invoke(
        roomId: String,
        title: String,
        description: String? = null,
        scheduledTime: String? = null,
        location: String? = null,
        estimatedCostPerPerson: Long? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): Result<RoomOutput> = invoke(
        CreateProposalInput(
            roomId = roomId,
            title = title,
            description = description,
            scheduledTime = scheduledTime,
            location = location,
            estimatedCostPerPerson = estimatedCostPerPerson,
            latitude = latitude,
            longitude = longitude
        )
    )
}

class UpdateProposalUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateProposalInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateProposalInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val proposalId = requireNonBlank(params.proposalId, field = "proposalId")
        val (title, description, location) = validateProposalFields(
            title = params.title,
            description = params.description,
            location = params.location,
            estimatedCostPerPerson = params.estimatedCostPerPerson,
            latitude = params.latitude,
            longitude = params.longitude
        )
        val room = repository.updateProposal(
            roomId = roomId,
            proposalId = proposalId,
            title = title,
            description = description,
            scheduledTime = params.scheduledTime?.trim()?.takeIf { it.isNotEmpty() },
            location = location,
            estimatedCostPerPerson = params.estimatedCostPerPerson,
            latitude = params.latitude,
            longitude = params.longitude
        ).getOrThrow()
        return RoomOutput(room)
    }
}

class DeleteProposalUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<ProposalIdInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: ProposalIdInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val proposalId = requireNonBlank(params.proposalId, field = "proposalId")
        return RoomOutput(repository.deleteProposal(roomId = roomId, proposalId = proposalId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, proposalId: String): Result<RoomOutput> =
        invoke(ProposalIdInput(roomId = roomId, proposalId = proposalId))
}

class SetMyProposalVoteUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SetMyProposalVoteInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SetMyProposalVoteInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val proposalId = requireNonBlank(params.proposalId, field = "proposalId")
        requireRange(params.value, range = 0..2, field = "value", code = "INVALID_VOTE_VALUE")
        return RoomOutput(
            repository.setMyProposalVote(roomId = roomId, proposalId = proposalId, value = params.value).getOrThrow()
        )
    }

    suspend operator fun invoke(roomId: String, proposalId: String, value: Int): Result<RoomOutput> =
        invoke(SetMyProposalVoteInput(roomId = roomId, proposalId = proposalId, value = value))
}

class ToggleProposalVoteUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<ProposalIdInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: ProposalIdInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val proposalId = requireNonBlank(params.proposalId, field = "proposalId")
        return RoomOutput(repository.toggleProposalVote(roomId = roomId, proposalId = proposalId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, proposalId: String): Result<RoomOutput> =
        invoke(ProposalIdInput(roomId = roomId, proposalId = proposalId))
}

class AddProposalCommentUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AddProposalCommentInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AddProposalCommentInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val proposalId = requireNonBlank(params.proposalId, field = "proposalId")
        val content = requireMaxLength(
            requireNonBlank(params.content, field = "content"),
            max = MAX_COMMENT_LENGTH,
            field = "content"
        )
        return RoomOutput(
            repository.addProposalComment(roomId = roomId, proposalId = proposalId, content = content).getOrThrow()
        )
    }

    suspend operator fun invoke(roomId: String, proposalId: String, content: String): Result<RoomOutput> =
        invoke(AddProposalCommentInput(roomId = roomId, proposalId = proposalId, content = content))
}

class ChangeRoomPhaseUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<ChangeRoomPhaseInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: ChangeRoomPhaseInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        requireCondition(
            params.phase != RoomPhase.UNKNOWN,
            field = "phase",
            code = "INVALID_PHASE",
            message = "Room phase must not be UNKNOWN"
        )
        val normalizedPhase = params.phase.normalizedForChange()
        val selectedProposalId = params.selectedProposalId?.trim()?.takeIf { it.isNotEmpty() }
        return RoomOutput(
            repository.changeRoomPhase(roomId = roomId, phase = normalizedPhase, selectedProposalId = selectedProposalId).getOrThrow()
        )
    }

    suspend operator fun invoke(roomId: String, phase: RoomPhase, selectedProposalId: String? = null): Result<RoomOutput> =
        invoke(ChangeRoomPhaseInput(roomId = roomId, phase = phase, selectedProposalId = selectedProposalId))
}

class UpdateItineraryUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateItineraryInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateItineraryInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val ids = params.selectedProposalIds.map { it.trim() }.filter { it.isNotEmpty() }
        return RoomOutput(repository.updateItinerary(roomId = roomId, selectedProposalIds = ids).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, selectedProposalIds: List<String>): Result<RoomOutput> =
        invoke(UpdateItineraryInput(roomId = roomId, selectedProposalIds = selectedProposalIds))
}

class UpdateProposalCompletionUseCase(
    private val repository: RoomProposalRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateProposalCompletionInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateProposalCompletionInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val proposalId = requireNonBlank(params.proposalId, field = "proposalId")
        requireCondition(
            params.completed != null || params.skipped != null,
            field = "completion",
            code = "MISSING_COMPLETION_FLAG",
            message = "Either completed or skipped must be provided"
        )
        return RoomOutput(
            repository.updateProposalCompletion(
                roomId = roomId,
                proposalId = proposalId,
                completed = params.completed,
                skipped = params.skipped
            ).getOrThrow()
        )
    }

    suspend operator fun invoke(
        roomId: String,
        proposalId: String,
        completed: Boolean? = null,
        skipped: Boolean? = null
    ): Result<RoomOutput> = invoke(
        UpdateProposalCompletionInput(roomId = roomId, proposalId = proposalId, completed = completed, skipped = skipped)
    )
}
