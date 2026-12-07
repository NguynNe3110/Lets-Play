package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.model.CalendarLink
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomCollaboration
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.model.RoomPreview
import com.uzuu.letplay.domain.model.RoomRole
import com.uzuu.letplay.domain.model.RoomStatus
import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.result.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class RoomUseCasesTest {

    private class FakeRoomRepo :
        RoomMembershipRepository,
        RoomProposalRepository,
        RoomAvailabilityRepository,
        RoomCollaborationRepository,
        RoomIntegrationRepository {

        var lastPhaseSent: RoomPhase? = null
        var lastCalendarEventId: String? = null
        var lastMeetupLat: Double? = null
        var lastVoteValue: Int? = null

        val sampleRoom = Room(
            id = "room-1",
            name = "Dalat Trip",
            inviteCode = "ABC123",
            phase = RoomPhase.COLLECTING,
            status = RoomStatus.OPEN,
            accessToken = "one-time-guest-secret"
        )

        override suspend fun createRoom(
            requestId: String,
            guestId: String,
            displayName: String,
            roomName: String,
            eventDate: String?,
            eventTime: String?,
            region: String?
        ): Result<Room> = Result.Success(sampleRoom.copy(name = roomName))

        override suspend fun getAccountRooms(): Result<List<AccountRoom>> =
            Result.Success(listOf(AccountRoom(id = "room-1", name = "Dalat Trip", role = RoomRole.HOST)))

        override suspend fun previewRoom(inviteCode: String): Result<RoomPreview> =
            Result.Success(RoomPreview(id = "room-1", name = "Dalat Trip", inviteCode = inviteCode))

        override suspend fun joinRoom(guestId: String, displayName: String, inviteCode: String): Result<Room> = Result.Success(sampleRoom)

        override suspend fun getMyRooms(): Result<List<MyRoom>> =
            Result.Success(listOf(MyRoom(roomId = "room-1", name = "Dalat Trip", viewerRole = RoomRole.HOST)))

        override suspend fun getRoom(roomId: String): Result<Room> = Result.Success(sampleRoom)
        override suspend fun claimRoom(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun leaveRoom(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun removeRoomMember(roomId: String, membershipId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun endRoom(roomId: String): Result<Room> = Result.Success(sampleRoom.copy(status = RoomStatus.ENDED))
        override suspend fun reopenRoom(roomId: String): Result<Room> = Result.Success(sampleRoom.copy(status = RoomStatus.OPEN))
        override fun watchRoomEvents(roomId: String, lastKnownRevision: Long?): Flow<RoomEvent> =
            flowOf(RoomEvent.Ready(roomId = roomId, revision = lastKnownRevision ?: 1L))

        override suspend fun createProposal(
            roomId: String,
            title: String,
            description: String?,
            scheduledTime: String?,
            location: String?,
            estimatedCostPerPerson: Long?,
            latitude: Double?,
            longitude: Double?
        ): Result<Room> = Result.Success(sampleRoom)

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
        ): Result<Room> = Result.Success(sampleRoom)

        override suspend fun deleteProposal(roomId: String, proposalId: String): Result<Room> = Result.Success(sampleRoom)
        override suspend fun setMyProposalVote(roomId: String, proposalId: String, value: Int): Result<Room> {
            lastVoteValue = value
            return Result.Success(sampleRoom)
        }

        override suspend fun toggleProposalVote(roomId: String, proposalId: String): Result<Room> = Result.Success(sampleRoom)
        override suspend fun addProposalComment(roomId: String, proposalId: String, content: String): Result<Room> =
            Result.Success(sampleRoom)

        override suspend fun changeRoomPhase(roomId: String, phase: RoomPhase, selectedProposalId: String?): Result<Room> {
            lastPhaseSent = phase
            return Result.Success(sampleRoom.copy(phase = phase))
        }

        override suspend fun updateItinerary(roomId: String, selectedProposalIds: List<String>): Result<Room> =
            Result.Success(sampleRoom.copy(selectedProposalIds = selectedProposalIds))

        override suspend fun updateProposalCompletion(
            roomId: String,
            proposalId: String,
            completed: Boolean?,
            skipped: Boolean?
        ): Result<Room> = Result.Success(sampleRoom)

        override suspend fun updateAvailabilityOptions(roomId: String, startsAt: List<String>, title: String?): Result<Room> =
            Result.Success(sampleRoom)

        override suspend fun addAvailabilitySlots(roomId: String, startsAt: List<String>): Result<Room> = Result.Success(sampleRoom)

        override suspend fun updateMyAvailability(roomId: String, slotIds: List<String>): Result<Room> = Result.Success(sampleRoom)

        override suspend fun addAvailabilityComment(roomId: String, slotId: String, content: String): Result<Room> =
            Result.Success(sampleRoom)

        override suspend fun selectAvailabilitySlot(roomId: String, slotId: String): Result<Room> = Result.Success(sampleRoom)

        override suspend fun updateRoomPlan(
            roomId: String,
            name: String?,
            eventDate: String?,
            eventTime: String?,
            region: String?,
            notes: String?,
            latitude: Double?,
            longitude: Double?,
            weatherFallback: String?,
            cancelled: Boolean?
        ): Result<Room> = Result.Success(sampleRoom)

        override suspend fun updateAttendance(roomId: String, status: AttendanceStatus): Result<Room> = Result.Success(sampleRoom)

        override suspend fun updateMeetupPoint(roomId: String, latitude: Double, longitude: Double): Result<Unit> {
            lastMeetupLat = latitude
            return Result.Success(Unit)
        }

        override suspend fun updatePreferences(roomId: String, preferences: String?, budgetMin: Long?, budgetMax: Long?): Result<Unit> =
            Result.Success(Unit)

        override suspend fun updateRide(
            roomId: String,
            hasVehicle: Boolean,
            seatsAvailable: Int,
            pickupArea: String?,
            note: String?
        ): Result<Unit> = Result.Success(Unit)

        override suspend fun getRoomCollaboration(roomId: String): Result<RoomCollaboration> = Result.Success(RoomCollaboration())

        override suspend fun registerPushSubscription(roomId: String, endpoint: String, p256dh: String, auth: String): Result<Unit> =
            Result.Success(Unit)

        override suspend fun markRoomNotificationsRead(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun getCalendarLink(roomId: String): Result<CalendarLink?> = Result.Success(CalendarLink(eventId = "cal-1"))

        override suspend fun saveCalendarLink(roomId: String, eventId: String): Result<Unit> {
            lastCalendarEventId = eventId
            return Result.Success(Unit)
        }
    }

    @Test
    fun membershipAndIntegrationUseCasesExecuteAndValidate() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = FakeRoomRepo()
        assertFalse(repo.sampleRoom.toString().contains("one-time-guest-secret"))

        val createRoom = CreateRoomUseCase(repo, dispatcher)
        val getAccountRooms = GetAccountRoomsUseCase(repo, dispatcher)
        val getMyRooms = GetMyRoomsUseCase(repo, dispatcher)
        val previewRoom = PreviewRoomUseCase(repo, dispatcher)
        val joinRoom = JoinRoomUseCase(repo, dispatcher)
        val getRoom = GetRoomUseCase(repo, dispatcher)
        val claimRoom = ClaimRoomUseCase(repo, dispatcher)
        val leaveRoom = LeaveRoomUseCase(repo, dispatcher)
        val removeMember = RemoveRoomMemberUseCase(repo, dispatcher)
        val endRoom = EndRoomUseCase(repo, dispatcher)
        val reopenRoom = ReopenRoomUseCase(repo, dispatcher)
        val watchEvents = WatchRoomEventsUseCase(repo, dispatcher)
        val getCalendar = GetCalendarLinkUseCase(repo, dispatcher)
        val saveCalendar = SaveCalendarLinkUseCase(repo, dispatcher)
        val registerPush = RegisterPushSubscriptionUseCase(repo, dispatcher)

        assertIs<Result.Failure>(previewRoom("AB1"))
        assertIs<Result.Success<RoomOutput>>(createRoom("req-1", "guest-1", " An ", " Dalat "))
        assertEquals(1, assertIs<Result.Success<AccountRoomsOutput>>(getAccountRooms()).data.rooms.size)
        assertEquals(1, assertIs<Result.Success<MyRoomsOutput>>(getMyRooms()).data.rooms.size)
        assertEquals("ABC123", assertIs<Result.Success<RoomPreviewOutput>>(previewRoom("ABC123")).data.preview.inviteCode)
        assertIs<Result.Success<RoomOutput>>(joinRoom("guest-1", "Minh", "ABC123"))
        assertIs<Result.Success<RoomOutput>>(getRoom("room-1"))
        assertIs<Result.Success<NoOutput>>(claimRoom("room-1"))
        assertIs<Result.Success<NoOutput>>(leaveRoom("room-1"))
        assertIs<Result.Success<NoOutput>>(removeMember("room-1", "m-2"))
        assertEquals(RoomStatus.ENDED, assertIs<Result.Success<RoomOutput>>(endRoom("room-1")).data.room.status)
        assertEquals(RoomStatus.OPEN, assertIs<Result.Success<RoomOutput>>(reopenRoom("room-1")).data.room.status)
        val event = assertIs<Result.Success<RoomEventOutput>>(watchEvents("room-1", 5L).first()).data.event
        assertEquals(5L, (event as RoomEvent.Ready).revision)
        assertEquals("cal-1", assertIs<Result.Success<CalendarLinkOutput>>(getCalendar("room-1")).data.calendarLink?.eventId)
        assertIs<Result.Success<NoOutput>>(saveCalendar("room-1", " ev-99 "))
        assertEquals("ev-99", repo.lastCalendarEventId)
        assertIs<Result.Success<NoOutput>>(registerPush("room-1", "https://push.example/1", "p256", "auth"))
        assertFalse(RegisterPushSubscriptionInput("r1", "e", "p256-secret", "auth-secret").toString().contains("auth-secret"))
    }

    @Test
    fun proposalAvailabilityAndCollaborationUseCasesEnforceRules() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = FakeRoomRepo()

        val createProposal = CreateProposalUseCase(repo, dispatcher)
        val updateProposal = UpdateProposalUseCase(repo, dispatcher)
        val deleteProposal = DeleteProposalUseCase(repo, dispatcher)
        val setVote = SetMyProposalVoteUseCase(repo, dispatcher)
        val toggleVote = ToggleProposalVoteUseCase(repo, dispatcher)
        val addProposalComment = AddProposalCommentUseCase(repo, dispatcher)
        val changePhase = ChangeRoomPhaseUseCase(repo, dispatcher)
        val updateItinerary = UpdateItineraryUseCase(repo, dispatcher)
        val updateCompletion = UpdateProposalCompletionUseCase(repo, dispatcher)

        val updateOptions = UpdateAvailabilityOptionsUseCase(repo, dispatcher)
        val addSlots = AddAvailabilitySlotsUseCase(repo, dispatcher)
        val updateAvailability = UpdateMyAvailabilityUseCase(repo, dispatcher)
        val addSlotComment = AddAvailabilityCommentUseCase(repo, dispatcher)
        val selectSlot = SelectAvailabilitySlotUseCase(repo, dispatcher)

        val getCollab = GetRoomCollaborationUseCase(repo, dispatcher)
        val updatePlan = UpdateRoomPlanUseCase(repo, dispatcher)
        val updateAttendance = UpdateAttendanceUseCase(repo, dispatcher)
        val updateMeetup = UpdateMeetupPointUseCase(repo, dispatcher)
        val updatePrefs = UpdatePreferencesUseCase(repo, dispatcher)
        val updateRide = UpdateRideUseCase(repo, dispatcher)

        assertIs<Result.Success<RoomOutput>>(createProposal("room-1", "Coffee", latitude = 10.7, longitude = 106.6))
        assertIs<Result.Success<RoomOutput>>(updateProposal(UpdateProposalInput("room-1", "p-1", "Coffee 2")))
        assertIs<Result.Success<RoomOutput>>(deleteProposal("room-1", "p-1"))

        assertIs<Result.Failure>(setVote("room-1", "p-1", 3))
        assertIs<Result.Success<RoomOutput>>(setVote("room-1", "p-1", 2))
        assertEquals(2, repo.lastVoteValue)

        assertIs<Result.Success<RoomOutput>>(toggleVote("room-1", "p-1"))
        assertIs<Result.Success<RoomOutput>>(addProposalComment("room-1", "p-1", "Great spot"))

        assertIs<Result.Failure>(changePhase("room-1", RoomPhase.UNKNOWN))
        assertIs<Result.Success<RoomOutput>>(changePhase("room-1", RoomPhase.IDEAS))
        assertEquals(RoomPhase.COLLECTING, repo.lastPhaseSent)

        assertIs<Result.Success<RoomOutput>>(updateItinerary("room-1", listOf("p-1", "p-2")))
        assertIs<Result.Failure>(updateCompletion("room-1", "p-1", completed = null, skipped = null))
        assertIs<Result.Success<RoomOutput>>(updateCompletion("room-1", "p-1", completed = true))

        assertIs<Result.Failure>(updateOptions("room-1", emptyList()))
        assertIs<Result.Success<RoomOutput>>(updateOptions("room-1", listOf("2026-12-10T10:00:00"), "When?"))
        assertIs<Result.Success<RoomOutput>>(addSlots("room-1", listOf("2026-12-11T10:00:00")))
        assertIs<Result.Success<RoomOutput>>(updateAvailability("room-1", listOf("slot-1")))
        assertIs<Result.Success<RoomOutput>>(addSlotComment("room-1", "slot-1", "Works for me"))
        assertIs<Result.Success<RoomOutput>>(selectSlot("room-1", "slot-1"))

        assertIs<Result.Success<RoomCollaborationOutput>>(getCollab("room-1"))
        assertIs<Result.Success<RoomOutput>>(updatePlan(UpdateRoomPlanInput("room-1", name = "Updated")))

        val rejectedNoResp = updateAttendance("room-1", AttendanceStatus.NO_RESPONSE)
        assertIs<Result.Failure>(rejectedNoResp)
        assertIs<AppException.ValidationError>(rejectedNoResp.exception)
        assertIs<Result.Success<RoomOutput>>(updateAttendance("room-1", AttendanceStatus.GOING))

        assertIs<Result.Failure>(updateMeetup("room-1", 95.0, 106.0))
        assertIs<Result.Success<NoOutput>>(updateMeetup("room-1", 10.77, 106.7))
        assertEquals(10.77, repo.lastMeetupLat)

        assertIs<Result.Failure>(updatePrefs("room-1", budgetMin = 500_000L, budgetMax = 200_000L))
        assertIs<Result.Success<NoOutput>>(updatePrefs("room-1", "Hotpot", 200_000L, 500_000L))

        assertIs<Result.Failure>(updateRide("room-1", true, 25))
        assertIs<Result.Success<NoOutput>>(updateRide("room-1", true, 3, "District 1", "Helmet ready"))
        assertTrue(true)
    }
}
