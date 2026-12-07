package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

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

class UpdateAvailabilityOptionsUseCase @Inject constructor(private val repository: RoomAvailabilityRepository) {

    suspend operator fun invoke(params: UpdateAvailabilityOptionsInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, startsAt = params.startsAt, title = params.title)

    suspend operator fun invoke(roomId: String, startsAt: List<String>, title: String? = null): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanStartsAt = normalizeStartsAt(startsAt)
        val cleanTitle = requireOptionalTrimmedMax(title, max = MAX_AVAILABILITY_TITLE_LENGTH, field = "title")
        RoomOutput(repository.updateAvailabilityOptions(roomId = cleanRoomId, startsAt = cleanStartsAt, title = cleanTitle).getOrThrow())
    }
}

class AddAvailabilitySlotsUseCase @Inject constructor(private val repository: RoomAvailabilityRepository) {

    suspend operator fun invoke(params: AddAvailabilitySlotsInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, startsAt = params.startsAt)

    suspend operator fun invoke(roomId: String, startsAt: List<String>): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanStartsAt = normalizeStartsAt(startsAt)
        RoomOutput(repository.addAvailabilitySlots(roomId = cleanRoomId, startsAt = cleanStartsAt).getOrThrow())
    }
}

class UpdateMyAvailabilityUseCase @Inject constructor(private val repository: RoomAvailabilityRepository) {

    suspend operator fun invoke(params: UpdateMyAvailabilityInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, slotIds = params.slotIds)

    suspend operator fun invoke(roomId: String, slotIds: List<String>): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanIds = slotIds.map { it.trim() }.filter { it.isNotEmpty() }
        requireCondition(
            cleanIds.size <= MAX_AVAILABILITY_SLOTS,
            field = "slotIds",
            code = "TOO_MANY_SLOTS",
            message = "slotIds must contain at most $MAX_AVAILABILITY_SLOTS items"
        )
        RoomOutput(repository.updateMyAvailability(roomId = cleanRoomId, slotIds = cleanIds).getOrThrow())
    }
}

class AddAvailabilityCommentUseCase @Inject constructor(private val repository: RoomAvailabilityRepository) {

    suspend operator fun invoke(params: AddAvailabilityCommentInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, slotId = params.slotId, content = params.content)

    suspend operator fun invoke(roomId: String, slotId: String, content: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanSlotId = requireNonBlank(slotId, field = "slotId")
        val cleanContent = requireMaxLength(
            requireNonBlank(content, field = "content"),
            max = MAX_SLOT_COMMENT_LENGTH,
            field = "content"
        )
        RoomOutput(
            repository.addAvailabilityComment(roomId = cleanRoomId, slotId = cleanSlotId, content = cleanContent).getOrThrow()
        )
    }
}

class SelectAvailabilitySlotUseCase @Inject constructor(private val repository: RoomAvailabilityRepository) {

    suspend operator fun invoke(params: SelectAvailabilitySlotInput): Result<RoomOutput> =
        invoke(roomId = params.roomId, slotId = params.slotId)

    suspend operator fun invoke(roomId: String, slotId: String): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanSlotId = requireNonBlank(slotId, field = "slotId")
        RoomOutput(repository.selectAvailabilitySlot(roomId = cleanRoomId, slotId = cleanSlotId).getOrThrow())
    }
}
