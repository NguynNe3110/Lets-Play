package com.uzuu.letplay.domain.usecase.social

import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.MessageState
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomCollaboration
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.domain.model.RoomNotification
import com.uzuu.letplay.domain.model.RoomPreview
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.model.UserLookupResult
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.notification.AggregatedNotificationsOutput
import com.uzuu.letplay.domain.usecase.notification.GetAggregatedNotificationsUseCase
import com.uzuu.letplay.domain.usecase.notification.MarkRoomNotificationsReadUseCase
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.result.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class SocialAndNotificationUseCasesTest {

    private class FakeSocialRepo : SocialRepository {
        var sentByCode: String? = null
        var cancelledRequestId: String? = null
        var accepted = false
        var rejected = false
        var blocked = false
        var unblocked = false

        override suspend fun getFriends(): Result<List<Friend>> =
            Result.Success(listOf(Friend(friendshipId = "f-1", accountId = "acc-2", userCode = "654321", displayName = "Minh")))

        override suspend fun getMyFriendCode(): Result<FriendCodeInfo> =
            Result.Success(FriendCodeInfo(accountId = "acc-1", userCode = "123456", displayName = "An"))

        override suspend fun lookupUserByCode(userCode: String): Result<UserLookupResult> =
            Result.Success(UserLookupResult(accountId = "acc-3", userCode = userCode, displayName = "Hoa", relationshipStatus = "NONE"))

        override suspend fun getFriendRequests(): Result<FriendRequests> = Result.Success(FriendRequests())
        override suspend fun sendFriendRequest(targetAccountId: String?, userCode: String?): Result<FriendRequest> =
            Result.Success(FriendRequest(id = "req-1", receiverAccountId = targetAccountId.orEmpty()))

        override suspend fun sendFriendRequestByCode(userCode: String): Result<FriendRequest> {
            sentByCode = userCode
            return Result.Success(FriendRequest(id = "req-2", receiverUserCode = userCode))
        }

        override suspend fun cancelFriendRequest(requestId: String): Result<Unit> {
            cancelledRequestId = requestId
            return Result.Success(Unit)
        }

        override suspend fun acceptFriendRequest(requestId: String): Result<Unit> {
            accepted = true
            return Result.Success(Unit)
        }

        override suspend fun rejectFriendRequest(requestId: String): Result<Unit> {
            rejected = true
            return Result.Success(Unit)
        }

        override suspend fun getBlockedUsers(): Result<List<BlockedAccount>> = Result.Success(emptyList())
        override suspend fun blockUser(userId: String): Result<Unit> {
            blocked = true
            return Result.Success(Unit)
        }

        override suspend fun unblockUser(userId: String): Result<Unit> {
            unblocked = true
            return Result.Success(Unit)
        }

        override suspend fun openDirectConversation(peerUserId: String): Result<Conversation> = Result.Success(Conversation(id = "conv-1"))

        override suspend fun getConversations(): Result<List<Conversation>> = Result.Success(listOf(Conversation(id = "conv-1")))

        override suspend fun getConversationMessages(conversationId: String): Result<List<DirectMessage>> =
            Result.Success(listOf(DirectMessage(id = "msg-1", conversationId = conversationId, state = MessageState.SENT)))

        override suspend fun sendMessage(
            conversationId: String,
            text: String,
            referencePlacementId: String?,
            clientMutationId: String?
        ): Result<DirectMessage> = Result.Success(DirectMessage(id = "msg-2", conversationId = conversationId, text = text))

        override suspend fun updateReadWatermark(conversationId: String, lastReadSequence: Long): Result<Unit> = Result.Success(Unit)
        override suspend fun recallMessage(messageId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun getUnreadSummary(): Result<UnreadSummary> =
            Result.Success(UnreadSummary(conversationUnreadTotal = 3, notificationUnreadTotal = 1))
    }

    private class FakeNotificationRoomsRepo :
        RoomMembershipRepository,
        RoomCollaborationRepository,
        RoomIntegrationRepository {
        var myRoomsFailure = true
        var markedRoomId: String? = null

        override suspend fun getMyRooms(): Result<List<MyRoom>> =
            if (myRoomsFailure) Result.Failure(AppException.ServerError(401)) else Result.Success(emptyList())

        override suspend fun getAccountRooms(): Result<List<AccountRoom>> = Result.Success(
            listOf(
                AccountRoom(id = "r-1", name = "Room 1"),
                AccountRoom(id = "r-2", name = "Room 2"),
                AccountRoom(id = "r-broken", name = "Broken")
            )
        )

        override suspend fun getRoomCollaboration(roomId: String): Result<RoomCollaboration> = when (roomId) {
            "r-1" -> Result.Success(
                RoomCollaboration(
                    notifications = listOf(
                        RoomNotification(id = "n-old", title = "Old", createdAt = "2026-12-07T10:00:00Z")
                    )
                )
            )

            "r-2" -> Result.Success(
                RoomCollaboration(
                    notifications = listOf(
                        RoomNotification(id = "n-new", title = "New", createdAt = "2026-12-07T12:00:00Z")
                    )
                )
            )

            else -> Result.Failure(AppException.ServerError(500))
        }

        override suspend fun markRoomNotificationsRead(roomId: String): Result<Unit> {
            markedRoomId = roomId
            return Result.Success(Unit)
        }

        override suspend fun createRoom(
            requestId: String,
            guestId: String,
            displayName: String,
            roomName: String,
            eventDate: String?,
            eventTime: String?,
            region: String?
        ): Result<Room> = Result.Success(Room())

        override suspend fun previewRoom(inviteCode: String): Result<RoomPreview> = Result.Success(RoomPreview())
        override suspend fun joinRoom(guestId: String, displayName: String, inviteCode: String): Result<Room> = Result.Success(Room())
        override suspend fun getRoom(roomId: String): Result<Room> = Result.Success(Room())
        override suspend fun claimRoom(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun leaveRoom(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun removeRoomMember(roomId: String, membershipId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun endRoom(roomId: String): Result<Room> = Result.Success(Room())
        override suspend fun reopenRoom(roomId: String): Result<Room> = Result.Success(Room())
        override fun watchRoomEvents(roomId: String, lastKnownRevision: Long?): Flow<RoomEvent> = emptyFlow()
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
        ): Result<Room> = Result.Success(Room())

        override suspend fun updateAttendance(roomId: String, status: com.uzuu.letplay.domain.model.AttendanceStatus): Result<Room> =
            Result.Success(Room())

        override suspend fun updateMeetupPoint(roomId: String, latitude: Double, longitude: Double): Result<Unit> = Result.Success(Unit)
        override suspend fun updatePreferences(roomId: String, preferences: String?, budgetMin: Long?, budgetMax: Long?): Result<Unit> =
            Result.Success(Unit)

        override suspend fun updateRide(
            roomId: String,
            hasVehicle: Boolean,
            seatsAvailable: Int,
            pickupArea: String?,
            note: String?
        ): Result<Unit> = Result.Success(Unit)

        override suspend fun registerPushSubscription(roomId: String, endpoint: String, p256dh: String, auth: String): Result<Unit> =
            Result.Success(Unit)

        override suspend fun getCalendarLink(roomId: String): Result<com.uzuu.letplay.domain.model.CalendarLink?> = Result.Success(null)
        override suspend fun saveCalendarLink(roomId: String, eventId: String): Result<Unit> = Result.Success(Unit)
    }

    @Test
    fun friendChatAndNotificationUseCasesExecuteAndValidate() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val socialRepo = FakeSocialRepo()
        val roomRepo = FakeNotificationRoomsRepo()

        val getOverview = GetFriendsOverviewUseCase(socialRepo, dispatcher)
        val getMyCode = GetMyFriendCodeUseCase(socialRepo, dispatcher)
        val lookupByCode = LookupUserByCodeUseCase(socialRepo, dispatcher)
        val sendRequest = SendFriendRequestUseCase(socialRepo, dispatcher)
        val cancelRequest = CancelFriendRequestUseCase(socialRepo, dispatcher)
        val respondRequest = RespondFriendRequestUseCase(socialRepo, dispatcher)
        val updateBlock = UpdateBlockStatusUseCase(socialRepo, dispatcher)

        val getConversations = GetConversationsUseCase(socialRepo, dispatcher)
        val openDirect = OpenDirectConversationUseCase(socialRepo, dispatcher)
        val getMessages = GetConversationMessagesUseCase(socialRepo, dispatcher)
        val sendMessage = SendChatMessageUseCase(socialRepo, dispatcher)
        val markRead = MarkConversationReadUseCase(socialRepo, dispatcher)
        val recallMessage = RecallChatMessageUseCase(socialRepo, dispatcher)
        val getUnread = GetUnreadSummaryUseCase(socialRepo, dispatcher)

        val getNotifications = GetAggregatedNotificationsUseCase(roomRepo, roomRepo, dispatcher)
        val markRoomRead = MarkRoomNotificationsReadUseCase(roomRepo, dispatcher)

        val overview = assertIs<Result.Success<FriendsOverviewOutput>>(getOverview()).data
        assertEquals("123456", overview.myFriendCode?.userCode)
        assertEquals("123456", assertIs<Result.Success<FriendCodeOutput>>(getMyCode()).data.info.userCode)

        assertIs<Result.Failure>(lookupByCode("123"))
        assertEquals("654321", assertIs<Result.Success<UserLookupOutput>>(lookupByCode(" 654321 ")).data.user.userCode)

        assertIs<Result.Failure>(sendRequest())
        assertIs<Result.Success<FriendRequestOutput>>(sendRequest(userCode = "654321"))
        assertEquals("654321", socialRepo.sentByCode)
        assertIs<Result.Success<FriendRequestOutput>>(sendRequest(targetAccountId = "acc-2"))

        assertIs<Result.Success<NoOutput>>(cancelRequest("req-2"))
        assertEquals("req-2", socialRepo.cancelledRequestId)
        assertIs<Result.Success<NoOutput>>(respondRequest("req-1", accept = true))
        assertIs<Result.Success<NoOutput>>(respondRequest("req-1", accept = false))
        assertTrue(socialRepo.accepted && socialRepo.rejected)

        assertIs<Result.Success<NoOutput>>(updateBlock("acc-2", block = true))
        assertIs<Result.Success<NoOutput>>(updateBlock("acc-2", block = false))
        assertTrue(socialRepo.blocked && socialRepo.unblocked)

        assertEquals(1, assertIs<Result.Success<ConversationsOutput>>(getConversations()).data.conversations.size)
        assertEquals("conv-1", assertIs<Result.Success<ConversationOutput>>(openDirect("acc-2")).data.conversation.id)
        assertEquals(1, assertIs<Result.Success<DirectMessagesOutput>>(getMessages("conv-1")).data.messages.size)
        assertEquals("Hello", assertIs<Result.Success<DirectMessageOutput>>(sendMessage("conv-1", " Hello ")).data.message.text)
        assertIs<Result.Success<NoOutput>>(markRead("conv-1", 4L))
        assertIs<Result.Success<NoOutput>>(recallMessage("msg-1"))
        assertEquals(3L, assertIs<Result.Success<UnreadSummaryOutput>>(getUnread()).data.summary.conversationUnreadTotal)

        val aggregated = assertIs<Result.Success<AggregatedNotificationsOutput>>(getNotifications()).data.notifications
        assertEquals(listOf("n-new", "n-old"), aggregated.map { it.id })
        assertIs<Result.Success<NoOutput>>(markRoomRead("r-1"))
        assertEquals("r-1", roomRepo.markedRoomId)
    }
}
