package com.uzuu.letplay.domain.usecase.moment

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.MediaAsset
import com.uzuu.letplay.domain.model.Moment
import com.uzuu.letplay.domain.model.MomentReceipt
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.PersonalAudienceMode
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_FORBIDDEN = 403
private const val HTTP_NOT_FOUND = 404
private val AUTH_OR_NOT_FOUND_CODES = setOf(HTTP_UNAUTHORIZED, HTTP_FORBIDDEN, HTTP_NOT_FOUND)

data class CameraHomeDataOutput(
    val isAuthenticated: Boolean,
    val account: Account? = null,
    val feed: List<PhotoPlacement> = emptyList(),
    val myMoments: List<Moment> = emptyList(),
    val friends: List<Friend> = emptyList(),
    val friendRequests: FriendRequests = FriendRequests(),
    val blockedUsers: List<BlockedAccount> = emptyList(),
    val myRooms: List<MyRoom> = emptyList(),
    val unreadSummary: UnreadSummary = UnreadSummary()
) : BaseOutput

class UploadMediaInput(val bytes: ByteArray, val fileName: String, val contentType: String? = null, val preferredRoomId: String? = null) :
    BaseInput

data class MediaAssetIdInput(val mediaAssetId: String) : BaseInput
data class MediaAssetOutput(val mediaAsset: MediaAsset) : BaseOutput
data class MomentIdInput(val momentId: String) : BaseInput
data class MomentDetailOutput(val moment: Moment) : BaseOutput
data class MomentsOutput(val moments: List<Moment>) : BaseOutput
data class MomentReceiptOutput(val receipt: MomentReceipt) : BaseOutput

data class PublishMomentInput(
    val clientMutationId: String,
    val mediaAssetId: String,
    val caption: String? = null,
    val audienceMode: PersonalAudienceMode? = null,
    val recipientAccountIds: List<String> = emptyList(),
    val roomId: String? = null
) : BaseInput

data class AddMomentPlacementsInput(
    val momentId: String,
    val clientMutationId: String,
    val audienceMode: PersonalAudienceMode? = null,
    val recipientAccountIds: List<String> = emptyList(),
    val roomId: String? = null
) : BaseInput

private fun validateDestination(
    audienceMode: PersonalAudienceMode?,
    recipientAccountIds: List<String>,
    roomId: String?
): Pair<String?, List<String>> {
    requireCondition(
        audienceMode != PersonalAudienceMode.UNKNOWN,
        field = "audienceMode",
        code = "INVALID_AUDIENCE_MODE",
        message = "Personal audience mode must not be UNKNOWN"
    )
    val cleanRoomId = roomId?.trim()?.takeIf { it.isNotEmpty() }
    val cleanRecipients = recipientAccountIds.map { it.trim() }.filter { it.isNotEmpty() }
    requireCondition(
        audienceMode != null || cleanRoomId != null,
        field = "destinations",
        code = "MISSING_DESTINATION",
        message = "At least one personal or room destination is required"
    )
    return cleanRoomId to cleanRecipients
}

private fun AppException.isUnauthorized(): Boolean =
    this is AppException.RefreshTokenFailed || (this is AppException.ServerError && httpCode == HTTP_UNAUTHORIZED)

private fun <T> Result<T>.orDefaultOnAuthOrNotFound(fallback: T): T = when (this) {
    is Result.Success -> data

    is Result.Failure -> {
        val code = (exception as? AppException.ServerError)?.httpCode
        if (exception is AppException.RefreshTokenFailed || code in AUTH_OR_NOT_FOUND_CODES) {
            fallback
        } else {
            throw exception
        }
    }
}

class GetCameraHomeDataUseCase @Inject constructor(
    private val momentRepository: MomentRepository,
    private val socialRepository: SocialRepository,
    private val roomMembershipRepository: RoomMembershipRepository
) {

    suspend operator fun invoke(): Result<CameraHomeDataOutput> = runCatchingApp {
        coroutineScope {
            val feedDeferred = async { momentRepository.getPhotoFeed() }
            val momentsDeferred = async { momentRepository.getMyMoments() }
            val friendsDeferred = async { socialRepository.getFriends() }
            val accountDeferred = async { momentRepository.getCurrentAccount() }
            val requestsDeferred = async { socialRepository.getFriendRequests() }
            val blockedDeferred = async { socialRepository.getBlockedUsers() }
            val roomsDeferred = async { roomMembershipRepository.getMyRooms() }
            val unreadDeferred = async { socialRepository.getUnreadSummary() }

            val feedResult = feedDeferred.await()
            val momentsResult = momentsDeferred.await()
            val friendsResult = friendsDeferred.await()

            val unauthorized = listOf(feedResult, momentsResult, friendsResult).any { result ->
                result is Result.Failure && result.exception.isUnauthorized()
            }
            if (unauthorized) {
                return@coroutineScope CameraHomeDataOutput(
                    isAuthenticated = false,
                    myRooms = roomsDeferred.await().orDefaultOnAuthOrNotFound(emptyList())
                )
            }

            CameraHomeDataOutput(
                isAuthenticated = true,
                account = accountDeferred.await().orDefaultOnAuthOrNotFound(null),
                feed = feedResult.getOrThrow(),
                myMoments = momentsResult.getOrThrow(),
                friends = friendsResult.getOrThrow(),
                friendRequests = requestsDeferred.await().orDefaultOnAuthOrNotFound(FriendRequests()),
                blockedUsers = blockedDeferred.await().orDefaultOnAuthOrNotFound(emptyList()),
                myRooms = roomsDeferred.await().orDefaultOnAuthOrNotFound(emptyList()),
                unreadSummary = unreadDeferred.await().orDefaultOnAuthOrNotFound(UnreadSummary())
            )
        }
    }
}

class UploadMediaUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: UploadMediaInput): Result<MediaAssetOutput> = invoke(
        bytes = params.bytes,
        fileName = params.fileName,
        contentType = params.contentType,
        preferredRoomId = params.preferredRoomId
    )

    suspend operator fun invoke(
        bytes: ByteArray,
        fileName: String,
        contentType: String? = null,
        preferredRoomId: String? = null
    ): Result<MediaAssetOutput> = runCatchingApp {
        requireCondition(
            bytes.isNotEmpty(),
            field = "bytes",
            code = "EMPTY_FILE",
            message = "Uploaded media bytes must not be empty"
        )
        val cleanFileName = requireNonBlank(fileName, field = "fileName")
        val asset = repository.uploadMedia(
            bytes = bytes,
            fileName = cleanFileName,
            contentType = contentType?.trim()?.takeIf { it.isNotEmpty() },
            preferredRoomId = preferredRoomId?.trim()?.takeIf { it.isNotEmpty() }
        ).getOrThrow()
        MediaAssetOutput(asset)
    }
}

class GetMediaAssetUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: MediaAssetIdInput): Result<MediaAssetOutput> = invoke(params.mediaAssetId)

    suspend operator fun invoke(mediaAssetId: String): Result<MediaAssetOutput> = runCatchingApp {
        val cleanMediaAssetId = requireNonBlank(mediaAssetId, field = "mediaAssetId")
        MediaAssetOutput(repository.getMediaAsset(cleanMediaAssetId).getOrThrow())
    }
}

class PublishMomentUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: PublishMomentInput): Result<MomentReceiptOutput> = runCatchingApp {
        val mutationId = requireNonBlank(params.clientMutationId, field = "clientMutationId")
        val mediaAssetId = requireNonBlank(params.mediaAssetId, field = "mediaAssetId")
        val (cleanRoomId, cleanRecipients) = validateDestination(
            audienceMode = params.audienceMode,
            recipientAccountIds = params.recipientAccountIds,
            roomId = params.roomId
        )
        val receipt = repository.publishMoment(
            clientMutationId = mutationId,
            mediaAssetId = mediaAssetId,
            caption = params.caption?.trim()?.takeIf { it.isNotEmpty() },
            audienceMode = params.audienceMode,
            recipientAccountIds = cleanRecipients,
            roomId = cleanRoomId
        ).getOrThrow()
        MomentReceiptOutput(receipt)
    }
}

class AddMomentPlacementsUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: AddMomentPlacementsInput): Result<MomentReceiptOutput> = runCatchingApp {
        val momentId = requireNonBlank(params.momentId, field = "momentId")
        val mutationId = requireNonBlank(params.clientMutationId, field = "clientMutationId")
        val (cleanRoomId, cleanRecipients) = validateDestination(
            audienceMode = params.audienceMode,
            recipientAccountIds = params.recipientAccountIds,
            roomId = params.roomId
        )
        val receipt = repository.addMomentPlacements(
            momentId = momentId,
            clientMutationId = mutationId,
            audienceMode = params.audienceMode,
            recipientAccountIds = cleanRecipients,
            roomId = cleanRoomId
        ).getOrThrow()
        MomentReceiptOutput(receipt)
    }
}

class GetMyMomentsUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(): Result<MomentsOutput> = repository.getMyMoments().map(::MomentsOutput)
}

class GetMomentDetailUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: MomentIdInput): Result<MomentDetailOutput> = invoke(params.momentId)

    suspend operator fun invoke(momentId: String): Result<MomentDetailOutput> = runCatchingApp {
        val cleanMomentId = requireNonBlank(momentId, field = "momentId")
        MomentDetailOutput(repository.getMoment(cleanMomentId).getOrThrow())
    }
}

class DeleteMomentUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: MomentIdInput): Result<NoOutput> = invoke(params.momentId)

    suspend operator fun invoke(momentId: String): Result<NoOutput> = runCatchingApp {
        val cleanMomentId = requireNonBlank(momentId, field = "momentId")
        repository.deleteMoment(cleanMomentId).getOrThrow()
        NoOutput
    }
}
