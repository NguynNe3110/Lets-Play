package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

private const val MAX_AVAILABILITY_SLOTS = 30
private const val MAX_AVAILABILITY_TITLE_LENGTH = 100
private const val MAX_SLOT_COMMENT_LENGTH = 500

data class UpdateAvailabilityOptionsInput(val roomId: String, val startsAt: List<String>, val title: String? = null) : BaseInput

data class AddAvailabilitySlotsInput(val roomId: String, val startsAt: List<String>) : BaseInput
data class UpdateMyAvailabilityInput(val roomId: String, val slotIds: List<String>) : BaseInput
data class AddAvailabilityCommentInput(val roomId: String, val slotId: String, val content: String) : BaseInput
data class SelectAvailabilitySlotInput(val roomId: String, val slotId: String) : BaseInput

private fun normalizeStartsAt(startsAt: List<String>): List<String> {
    val clean = startsAt.map { it.trim() }.filter { it.isNotEmpty() }
    requireCondition(
        clean.size in 1..MAX_AVAILABILITY_SLOTS,
        field = "startsAt",
        code = "INVALID_AVAILABILITY_SLOTS",
        message = "startsAt must contain between 1 and $MAX_AVAILABILITY_SLOTS slots"
    )
    return clean
}

class UpdateAvailabilityOptionsUseCase(
    private val repository: RoomAvailabilityRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateAvailabilityOptionsInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateAvailabilityOptionsInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val startsAt = normalizeStartsAt(params.startsAt)
        val title = requireOptionalTrimmedMax(params.title, max = MAX_AVAILABILITY_TITLE_LENGTH, field = "title")
        return RoomOutput(repository.updateAvailabilityOptions(roomId = roomId, startsAt = startsAt, title = title).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, startsAt: List<String>, title: String? = null): Result<RoomOutput> =
        invoke(UpdateAvailabilityOptionsInput(roomId = roomId, startsAt = startsAt, title = title))
}

class AddAvailabilitySlotsUseCase(
    private val repository: RoomAvailabilityRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AddAvailabilitySlotsInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AddAvailabilitySlotsInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val startsAt = normalizeStartsAt(params.startsAt)
        return RoomOutput(repository.addAvailabilitySlots(roomId = roomId, startsAt = startsAt).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, startsAt: List<String>): Result<RoomOutput> =
        invoke(AddAvailabilitySlotsInput(roomId = roomId, startsAt = startsAt))
}

class UpdateMyAvailabilityUseCase(
    private val repository: RoomAvailabilityRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateMyAvailabilityInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateMyAvailabilityInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val cleanIds = params.slotIds.map { it.trim() }.filter { it.isNotEmpty() }
        requireCondition(
            cleanIds.size <= MAX_AVAILABILITY_SLOTS,
            field = "slotIds",
            code = "TOO_MANY_SLOTS",
            message = "slotIds must contain at most $MAX_AVAILABILITY_SLOTS items"
        )
        return RoomOutput(repository.updateMyAvailability(roomId = roomId, slotIds = cleanIds).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, slotIds: List<String>): Result<RoomOutput> =
        invoke(UpdateMyAvailabilityInput(roomId = roomId, slotIds = slotIds))
}

class AddAvailabilityCommentUseCase(
    private val repository: RoomAvailabilityRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AddAvailabilityCommentInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AddAvailabilityCommentInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val slotId = requireNonBlank(params.slotId, field = "slotId")
        val content = requireMaxLength(
            requireNonBlank(params.content, field = "content"),
            max = MAX_SLOT_COMMENT_LENGTH,
            field = "content"
        )
        return RoomOutput(repository.addAvailabilityComment(roomId = roomId, slotId = slotId, content = content).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, slotId: String, content: String): Result<RoomOutput> =
        invoke(AddAvailabilityCommentInput(roomId = roomId, slotId = slotId, content = content))
}

class SelectAvailabilitySlotUseCase(
    private val repository: RoomAvailabilityRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SelectAvailabilitySlotInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SelectAvailabilitySlotInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val slotId = requireNonBlank(params.slotId, field = "slotId")
        return RoomOutput(repository.selectAvailabilitySlot(roomId = roomId, slotId = slotId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, slotId: String): Result<RoomOutput> =
        invoke(SelectAvailabilitySlotInput(roomId = roomId, slotId = slotId))
}
