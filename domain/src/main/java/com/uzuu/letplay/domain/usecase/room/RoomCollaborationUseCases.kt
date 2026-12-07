package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireLatitude
import com.uzuu.letplay.domain.usecase.base.requireLongitude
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

class GetRoomCollaborationUseCase(
    private val repository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, RoomCollaborationOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): RoomCollaborationOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return RoomCollaborationOutput(repository.getRoomCollaboration(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<RoomCollaborationOutput> = invoke(RoomIdInput(roomId))
}

class UpdateRoomPlanUseCase(
    private val repository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateRoomPlanInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateRoomPlanInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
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
            roomId = roomId,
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
        return RoomOutput(room)
    }
}

class UpdateAttendanceUseCase(
    private val repository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateAttendanceInput, RoomOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateAttendanceInput): RoomOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        requireCondition(
            params.status.isSubmittable,
            field = "status",
            code = "INVALID_ATTENDANCE_STATUS",
            message = "Attendance status ${params.status} cannot be submitted"
        )
        return RoomOutput(repository.updateAttendance(roomId = roomId, status = params.status).getOrThrow())
    }

    suspend operator fun invoke(roomId: String, status: AttendanceStatus): Result<RoomOutput> =
        invoke(UpdateAttendanceInput(roomId = roomId, status = status))
}

class UpdateMeetupPointUseCase(
    private val repository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateMeetupPointInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateMeetupPointInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        requireLatitude(params.latitude)
        requireLongitude(params.longitude)
        repository.updateMeetupPoint(roomId = roomId, latitude = params.latitude, longitude = params.longitude).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String, latitude: Double, longitude: Double): Result<NoOutput> =
        invoke(UpdateMeetupPointInput(roomId = roomId, latitude = latitude, longitude = longitude))
}

class UpdatePreferencesUseCase(
    private val repository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdatePreferencesInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdatePreferencesInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val preferences = requireOptionalTrimmedMax(params.preferences, max = MAX_PREFERENCES_LENGTH, field = "preferences")
        params.budgetMin?.let { requireNonNegative(it, field = "budgetMin") }
        params.budgetMax?.let { requireNonNegative(it, field = "budgetMax") }
        if (params.budgetMin != null && params.budgetMax != null) {
            requireCondition(
                params.budgetMax >= params.budgetMin,
                field = "budgetMax",
                code = "INVALID_BUDGET_RANGE",
                message = "budgetMax must be greater than or equal to budgetMin"
            )
        }
        repository.updatePreferences(
            roomId = roomId,
            preferences = preferences,
            budgetMin = params.budgetMin,
            budgetMax = params.budgetMax
        ).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(
        roomId: String,
        preferences: String? = null,
        budgetMin: Long? = null,
        budgetMax: Long? = null
    ): Result<NoOutput> = invoke(
        UpdatePreferencesInput(roomId = roomId, preferences = preferences, budgetMin = budgetMin, budgetMax = budgetMax)
    )
}

class UpdateRideUseCase(
    private val repository: RoomCollaborationRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateRideInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateRideInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        requireRange(params.seatsAvailable, range = 0..MAX_RIDE_SEATS, field = "seatsAvailable")
        val pickupArea = requireOptionalTrimmedMax(params.pickupArea, max = MAX_PICKUP_AREA_LENGTH, field = "pickupArea")
        val note = requireOptionalTrimmedMax(params.note, max = MAX_RIDE_NOTE_LENGTH, field = "note")
        repository.updateRide(
            roomId = roomId,
            hasVehicle = params.hasVehicle,
            seatsAvailable = params.seatsAvailable,
            pickupArea = pickupArea,
            note = note
        ).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(
        roomId: String,
        hasVehicle: Boolean,
        seatsAvailable: Int,
        pickupArea: String? = null,
        note: String? = null
    ): Result<NoOutput> = invoke(
        UpdateRideInput(
            roomId = roomId,
            hasVehicle = hasVehicle,
            seatsAvailable = seatsAvailable,
            pickupArea = pickupArea,
            note = note
        )
    )
}
