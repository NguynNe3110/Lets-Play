package com.uzuu.letplay.domain.usecase.moment

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.MediaAsset
import com.uzuu.letplay.domain.model.Moment
import com.uzuu.letplay.domain.model.MomentReceipt
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.PersonalAudienceMode
import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomAlbum
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.domain.model.RoomPreview
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.model.UserLookupResult
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.album.AddAlbumCommentUseCase
import com.uzuu.letplay.domain.usecase.album.AlbumPhotosOutput
import com.uzuu.letplay.domain.usecase.album.DeleteAlbumCommentUseCase
import com.uzuu.letplay.domain.usecase.album.GetAlbumCommentsUseCase
import com.uzuu.letplay.domain.usecase.album.GetAlbumPhotosUseCase
import com.uzuu.letplay.domain.usecase.album.GetRoomAlbumUseCase
import com.uzuu.letplay.domain.usecase.album.RoomAlbumOutput
import com.uzuu.letplay.domain.usecase.album.UpdateAlbumPolicyUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.result.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class MomentAndAlbumUseCasesTest {

    private class FakeMomentRepo : MomentRepository {
        var feedResult: Result<List<PhotoPlacement>> = Result.Success(listOf(PhotoPlacement(placementId = "pl-1")))
        var accountResult: Result<Account?> = Result.Success(Account(id = "acc-1", displayName = "An"))
        var removedReaction = false

        override suspend fun getCurrentAccount(): Result<Account?> = accountResult
        override suspend fun uploadMedia(
            bytes: ByteArray,
            fileName: String,
            contentType: String?,
            preferredRoomId: String?
        ): Result<MediaAsset> = Result.Success(MediaAsset(mediaAssetId = "media-1", url = "https://img/1.jpg"))

        override suspend fun getMediaAsset(mediaAssetId: String): Result<MediaAsset> =
            Result.Success(MediaAsset(mediaAssetId = mediaAssetId))

        override suspend fun publishMoment(
            clientMutationId: String,
            mediaAssetId: String,
            caption: String?,
            audienceMode: PersonalAudienceMode?,
            recipientAccountIds: List<String>,
            roomId: String?
        ): Result<MomentReceipt> = Result.Success(MomentReceipt(momentId = "mom-1"))

        override suspend fun addMomentPlacements(
            momentId: String,
            clientMutationId: String,
            audienceMode: PersonalAudienceMode?,
            recipientAccountIds: List<String>,
            roomId: String?
        ): Result<MomentReceipt> = Result.Success(MomentReceipt(momentId = momentId))

        override suspend fun getMyMoments(): Result<List<Moment>> = Result.Success(listOf(Moment(momentId = "mom-1")))
        override suspend fun getMoment(momentId: String): Result<Moment> = Result.Success(Moment(momentId = momentId))
        override suspend fun deleteMoment(momentId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun getPhotoFeed(): Result<List<PhotoPlacement>> = feedResult
        override suspend fun setPhotoReaction(placementId: String, reaction: PhotoReaction): Result<Unit> = Result.Success(Unit)
        override suspend fun removePhotoReaction(placementId: String): Result<Unit> {
            removedReaction = true
            return Result.Success(Unit)
        }

        override suspend fun removePlacement(placementId: String, reason: String?): Result<Unit> = Result.Success(Unit)
        override suspend fun getPlacementComments(placementId: String): Result<List<PhotoComment>> =
            Result.Success(listOf(PhotoComment(id = "c-1", text = "Nice!")))

        override suspend fun addPlacementComment(placementId: String, text: String, clientMutationId: String): Result<PhotoComment> =
            Result.Success(PhotoComment(id = "c-2", text = text))

        override suspend fun deletePhotoComment(commentId: String): Result<Unit> = Result.Success(Unit)
    }

    private class FakePhotoRepo : PhotoRepository {
        override suspend fun getRoomAlbum(roomId: String): Result<RoomAlbum> = Result.Success(RoomAlbum(id = "alb-1", roomId = roomId))

        override suspend fun getAlbumPhotos(albumId: String): Result<List<PhotoPlacement>> =
            Result.Success(listOf(PhotoPlacement(placementId = "pl-1", albumId = albumId)))

        override suspend fun updateAlbumPolicy(albumId: String, mode: AlbumPolicyMode, windowHours: Int?): Result<RoomAlbum> =
            Result.Success(RoomAlbum(id = albumId, policyMode = mode, windowHours = windowHours))

        override suspend fun getAlbumComments(albumId: String): Result<List<PhotoComment>> =
            Result.Success(listOf(PhotoComment(id = "ac-1", text = "Fun trip")))

        override suspend fun addAlbumComment(albumId: String, text: String, clientMutationId: String): Result<PhotoComment> =
            Result.Success(PhotoComment(id = "ac-2", text = text))

        override suspend fun deleteAlbumComment(commentId: String): Result<Unit> = Result.Success(Unit)
    }

    private class StubSocialRepo : SocialRepository {
        var unreadResult: Result<UnreadSummary> = Result.Success(UnreadSummary(conversationUnreadTotal = 2))
        override suspend fun getFriends(): Result<List<Friend>> = Result.Success(emptyList())
        override suspend fun getMyFriendCode(): Result<FriendCodeInfo> = Result.Success(FriendCodeInfo())
        override suspend fun lookupUserByCode(userCode: String): Result<UserLookupResult> = Result.Success(UserLookupResult())
        override suspend fun getFriendRequests(): Result<FriendRequests> = Result.Success(FriendRequests())
        override suspend fun sendFriendRequest(targetAccountId: String?, userCode: String?): Result<FriendRequest> =
            Result.Success(FriendRequest())

        override suspend fun sendFriendRequestByCode(userCode: String): Result<FriendRequest> = Result.Success(FriendRequest())
        override suspend fun cancelFriendRequest(requestId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun acceptFriendRequest(requestId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun rejectFriendRequest(requestId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun getBlockedUsers(): Result<List<BlockedAccount>> = Result.Success(emptyList())
        override suspend fun blockUser(userId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun unblockUser(userId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun openDirectConversation(peerUserId: String): Result<Conversation> = Result.Success(Conversation())
        override suspend fun getConversations(): Result<List<Conversation>> = Result.Success(emptyList())
        override suspend fun getConversationMessages(conversationId: String): Result<List<DirectMessage>> = Result.Success(emptyList())
        override suspend fun sendMessage(
            conversationId: String,
            text: String,
            referencePlacementId: String?,
            clientMutationId: String?
        ): Result<DirectMessage> = Result.Success(DirectMessage())

        override suspend fun updateReadWatermark(conversationId: String, lastReadSequence: Long): Result<Unit> = Result.Success(Unit)
        override suspend fun recallMessage(messageId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun getUnreadSummary(): Result<UnreadSummary> = unreadResult
    }

    private class StubRoomRepo : RoomMembershipRepository {
        var myRoomsResult: Result<List<MyRoom>> = Result.Success(listOf(MyRoom(roomId = "room-1", name = "Trip")))
        override suspend fun createRoom(
            requestId: String,
            guestId: String,
            displayName: String,
            roomName: String,
            eventDate: String?,
            eventTime: String?,
            region: String?
        ): Result<Room> = Result.Success(Room())

        override suspend fun getAccountRooms(): Result<List<AccountRoom>> = Result.Success(emptyList())
        override suspend fun previewRoom(inviteCode: String): Result<RoomPreview> = Result.Success(RoomPreview())
        override suspend fun joinRoom(guestId: String, displayName: String, inviteCode: String): Result<Room> = Result.Success(Room())
        override suspend fun getMyRooms(): Result<List<MyRoom>> = myRoomsResult
        override suspend fun getRoom(roomId: String): Result<Room> = Result.Success(Room())
        override suspend fun claimRoom(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun leaveRoom(roomId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun removeRoomMember(roomId: String, membershipId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun endRoom(roomId: String): Result<Room> = Result.Success(Room())
        override suspend fun reopenRoom(roomId: String): Result<Room> = Result.Success(Room())
        override fun watchRoomEvents(roomId: String, lastKnownRevision: Long?): Flow<RoomEvent> = emptyFlow()
    }

    @Test
    fun cameraHomeDataHandles401And404GracefullyAndPropagates500() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val momentRepo = FakeMomentRepo()
        val socialRepo = StubSocialRepo()
        val roomRepo = StubRoomRepo()
        val useCase = GetCameraHomeDataUseCase(momentRepo, socialRepo, roomRepo, dispatcher)

        momentRepo.accountResult = Result.Failure(AppException.ServerError(httpCode = 403))
        socialRepo.unreadResult = Result.Failure(AppException.ServerError(httpCode = 404))
        val ok = assertIs<Result.Success<CameraHomeDataOutput>>(useCase()).data
        assertTrue(ok.isAuthenticated)
        assertNull(ok.account)
        assertEquals(1, ok.feed.size)
        assertEquals(1, ok.myRooms.size)

        momentRepo.feedResult = Result.Failure(AppException.ServerError(httpCode = 401))
        val unauth = assertIs<Result.Success<CameraHomeDataOutput>>(useCase()).data
        assertFalse(unauth.isAuthenticated)

        momentRepo.feedResult = Result.Failure(AppException.ServerError(httpCode = 500))
        assertIs<Result.Failure>(useCase())
    }

    @Test
    fun momentAndAlbumUseCasesValidateAndExecute() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val momentRepo = FakeMomentRepo()
        val photoRepo = FakePhotoRepo()

        val uploadMedia = UploadMediaUseCase(momentRepo, dispatcher)
        val getMediaAsset = GetMediaAssetUseCase(momentRepo, dispatcher)
        val publishMoment = PublishMomentUseCase(momentRepo, dispatcher)
        val addPlacements = AddMomentPlacementsUseCase(momentRepo, dispatcher)
        val getMyMoments = GetMyMomentsUseCase(momentRepo, dispatcher)
        val getMomentDetail = GetMomentDetailUseCase(momentRepo, dispatcher)
        val deleteMoment = DeleteMomentUseCase(momentRepo, dispatcher)
        val removePlacement = RemovePlacementUseCase(momentRepo, dispatcher)
        val toggleReaction = TogglePhotoReactionUseCase(momentRepo, dispatcher)
        val getPlacementComments = GetPlacementCommentsUseCase(momentRepo, dispatcher)
        val addPlacementComment = AddPlacementCommentUseCase(momentRepo, dispatcher)
        val deletePhotoComment = DeletePhotoCommentUseCase(momentRepo, dispatcher)

        val getRoomAlbum = GetRoomAlbumUseCase(photoRepo, dispatcher)
        val getAlbumPhotos = GetAlbumPhotosUseCase(photoRepo, dispatcher)
        val updatePolicy = UpdateAlbumPolicyUseCase(photoRepo, dispatcher)
        val getAlbumComments = GetAlbumCommentsUseCase(photoRepo, dispatcher)
        val addAlbumComment = AddAlbumCommentUseCase(photoRepo, dispatcher)
        val deleteAlbumComment = DeleteAlbumCommentUseCase(photoRepo, dispatcher)

        assertIs<Result.Failure>(uploadMedia(ByteArray(0), "photo.jpg"))
        assertIs<Result.Success<MediaAssetOutput>>(uploadMedia(byteArrayOf(1, 2, 3), "photo.jpg", "image/jpeg"))
        assertIs<Result.Success<MediaAssetOutput>>(getMediaAsset("media-1"))

        assertIs<Result.Failure>(publishMoment(PublishMomentInput("mut-1", "media-1")))
        assertIs<Result.Success<MomentReceiptOutput>>(
            publishMoment(PublishMomentInput("mut-1", "media-1", audienceMode = PersonalAudienceMode.ALL_FRIENDS_SNAPSHOT))
        )
        assertIs<Result.Success<MomentReceiptOutput>>(
            addPlacements(AddMomentPlacementsInput("mom-1", "mut-2", roomId = "room-1"))
        )
        assertEquals(1, assertIs<Result.Success<MomentsOutput>>(getMyMoments()).data.moments.size)
        assertEquals("mom-1", assertIs<Result.Success<MomentDetailOutput>>(getMomentDetail("mom-1")).data.moment.momentId)
        assertIs<Result.Success<NoOutput>>(deleteMoment("mom-1"))
        assertIs<Result.Success<NoOutput>>(removePlacement("pl-1", "off-topic"))

        assertIs<Result.Failure>(toggleReaction("pl-1", PhotoReaction.UNKNOWN))
        assertIs<Result.Success<NoOutput>>(toggleReaction("pl-1", PhotoReaction.HEART))
        assertIs<Result.Success<NoOutput>>(toggleReaction("pl-1", PhotoReaction.HEART, isRemoving = true))
        assertTrue(momentRepo.removedReaction)

        assertEquals(1, assertIs<Result.Success<PhotoCommentsOutput>>(getPlacementComments("pl-1")).data.comments.size)
        assertIs<Result.Success<PhotoCommentOutput>>(addPlacementComment("pl-1", "Love it", "mut-3"))
        assertIs<Result.Success<NoOutput>>(deletePhotoComment("c-1"))

        assertEquals("alb-1", assertIs<Result.Success<RoomAlbumOutput>>(getRoomAlbum("room-1")).data.album.id)
        assertEquals(1, assertIs<Result.Success<AlbumPhotosOutput>>(getAlbumPhotos("alb-1")).data.photos.size)
        assertIs<Result.Failure>(updatePolicy("alb-1", AlbumPolicyMode.WINDOWED, windowHours = 0))
        assertIs<Result.Success<RoomAlbumOutput>>(updatePolicy("alb-1", AlbumPolicyMode.WINDOWED, windowHours = 24))
        assertEquals(1, assertIs<Result.Success<PhotoCommentsOutput>>(getAlbumComments("alb-1")).data.comments.size)
        assertIs<Result.Success<PhotoCommentOutput>>(addAlbumComment("alb-1", "Great album", "mut-4"))
        assertIs<Result.Success<NoOutput>>(deleteAlbumComment("ac-1"))
    }
}
