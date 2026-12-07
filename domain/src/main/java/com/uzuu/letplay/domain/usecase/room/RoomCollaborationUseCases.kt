package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireLatitude
import com.uzuu.letplay.domain.usecase.base.requireLongitude
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.domain.usecase.base.requireRange
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

private const val MAX_PLAN_NAME_LENGTH = 100
private const val MAX_PLAN_REGION_LENGTH = 120
private const val MAX_PLAN_NOTES_LENGTH = 2000
private const val MAX_WEATHER_FALLBACK_LENGTH = 1000
private const val MAX_PREFERENCES_LENGTH = 1000
private const val MAX_RIDE_SEATS = 20
private const val MAX_PICKUP_AREA_LENGTH = 160
private const val MAX_RIDE_NOTE_LENGTH = 300

data class UpdateRoomPlanInput(
    val roomId: String,
    val name: String? = null,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val region: String? = null,
    val notes: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val weatherFallback: String? = null,
    val cancelled: Boolean? = null
) : BaseInput

data class UpdateAttendanceInput(val roomId: String, val status: AttendanceStatus) : BaseInput
data class UpdateMeetupPointInput(val roomId: String, val latitude: Double, val longitude: Double) : BaseInput
data class UpdatePreferencesInput(
    val roomId: String,
    val preferences: String? = null,
    val budgetMin: Long? = null,
    val budgetMax: Long? = null
) : BaseInput

data class UpdateRideInput(
    val roomId: String,
    val hasVehicle: Boolean,
    val seatsAvailable: Int,
    val pickupArea: String? = null,
    val note: String? = null
) : BaseInput

class GetRoomCollaborationUseCase @Inject constructor(private val repository: RoomCollaborationRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<RoomCollaborationOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<RoomCollaborationOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        RoomCollaborationOutput(repository.getRoomCollaboration(cleanRoomId).getOrThrow())
    }
}

class UpdateRoomPlanUseCase @Inject constructor(private val repository: RoomCollaborationRepository) {

    suspend operator fun invoke(params: UpdateRoomPlanInput): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(params.roomId, field = "roomId")
        val cleanName = if (params.name != null) {
            val trimmed = requireNonBlank(params.name, field = "name")
            requireOptionalTrimmedMax(trimmed, max = MAX_PLAN_NAME_LENGTH, field = "name")
        } else {
            null
        }
        val cleanRegion = requireOptionalTrimmedMax(params.region, max = MAX_PLAN_REGION_LENGTH, field = "region")
        val cleanNotes = requireOptionalTrimmedMax(params.notes, max = MAX_PLAN_NOTES_LENGTH, field = "notes")
        val cleanFallback = requireOptionalTrimmedMax(
            params.weatherFallback,
            max = MAX_WEATHER_FALLBACK_LENGTH,
            field = "weatherFallback"
        )
        params.latitude?.let { requireLatitude(it) }
        params.longitude?.let { requireLongitude(it) }
        val room = repository.updateRoomPlan(
            roomId = cleanRoomId,
            name = cleanName,
            eventDate = params.eventDate?.trim()?.takeIf { it.isNotEmpty() },
            eventTime = params.eventTime?.trim()?.takeIf { it.isNotEmpty() },
            region = cleanRegion,
            notes = cleanNotes,
            latitude = params.latitude,
            longitude = params.longitude,
            weatherFallback = cleanFallback,
            cancelled = params.cancelled
        ).getOrThrow()
        RoomOutput(room)
    }
}

class UpdateAttendanceUseCase @Inject constructor(private val repository: RoomCollaborationRepository) {

    suspend operator fun invoke(params: UpdateAttendanceInput): Result<RoomOutput> = invoke(roomId = params.roomId, status = params.status)

    suspend operator fun invoke(roomId: String, status: AttendanceStatus): Result<RoomOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        requireCondition(
            status.isSubmittable,
            field = "status",
            code = "INVALID_ATTENDANCE_STATUS",
            message = "Attendance status $status cannot be submitted"
        )
        RoomOutput(repository.updateAttendance(roomId = cleanRoomId, status = status).getOrThrow())
    }
}

class UpdateMeetupPointUseCase @Inject constructor(private val repository: RoomCollaborationRepository) {

    suspend operator fun invoke(params: UpdateMeetupPointInput): Result<NoOutput> =
        invoke(roomId = params.roomId, latitude = params.latitude, longitude = params.longitude)

    suspend operator fun invoke(roomId: String, latitude: Double, longitude: Double): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        requireLatitude(latitude)
        requireLongitude(longitude)
        repository.updateMeetupPoint(roomId = cleanRoomId, latitude = latitude, longitude = longitude).getOrThrow()
        NoOutput
    }
}

class UpdatePreferencesUseCase @Inject constructor(private val repository: RoomCollaborationRepository) {

    suspend operator fun invoke(params: UpdatePreferencesInput): Result<NoOutput> = invoke(
        roomId = params.roomId,
        preferences = params.preferences,
        budgetMin = params.budgetMin,
        budgetMax = params.budgetMax
    )

    suspend operator fun invoke(
        roomId: String,
        preferences: String? = null,
        budgetMin: Long? = null,
        budgetMax: Long? = null
    ): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanPreferences = requireOptionalTrimmedMax(preferences, max = MAX_PREFERENCES_LENGTH, field = "preferences")
        budgetMin?.let { requireNonNegative(it, field = "budgetMin") }
        budgetMax?.let { requireNonNegative(it, field = "budgetMax") }
        if (budgetMin != null && budgetMax != null) {
            requireCondition(
                budgetMax >= budgetMin,
                field = "budgetMax",
                code = "INVALID_BUDGET_RANGE",
                message = "budgetMax must be greater than or equal to budgetMin"
            )
        }
        repository.updatePreferences(
            roomId = cleanRoomId,
            preferences = cleanPreferences,
            budgetMin = budgetMin,
            budgetMax = budgetMax
        ).getOrThrow()
        NoOutput
    }
}

class UpdateRideUseCase @Inject constructor(private val repository: RoomCollaborationRepository) {

    suspend operator fun invoke(params: UpdateRideInput): Result<NoOutput> = invoke(
        roomId = params.roomId,
        hasVehicle = params.hasVehicle,
        seatsAvailable = params.seatsAvailable,
        pickupArea = params.pickupArea,
        note = params.note
    )

    suspend operator fun invoke(
        roomId: String,
        hasVehicle: Boolean,
        seatsAvailable: Int,
        pickupArea: String? = null,
        note: String? = null
    ): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        requireRange(seatsAvailable, range = 0..MAX_RIDE_SEATS, field = "seatsAvailable")
        val cleanPickupArea = requireOptionalTrimmedMax(pickupArea, max = MAX_PICKUP_AREA_LENGTH, field = "pickupArea")
        val cleanNote = requireOptionalTrimmedMax(note, max = MAX_RIDE_NOTE_LENGTH, field = "note")
        repository.updateRide(
            roomId = cleanRoomId,
            hasVehicle = hasVehicle,
            seatsAvailable = seatsAvailable,
            pickupArea = cleanPickupArea,
            note = cleanNote
        ).getOrThrow()
        NoOutput
    }
}
