package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.MediaAsset
import com.uzuu.letplay.domain.model.Moment
import com.uzuu.letplay.domain.model.MomentReceipt
import com.uzuu.letplay.domain.model.PersonalAudienceMode
import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.shared.result.Result

interface MomentRepository {
    suspend fun getCurrentAccount(): Result<Account?>
    suspend fun uploadMedia(
        bytes: ByteArray,
        fileName: String,
        contentType: String? = null,
        preferredRoomId: String? = null
    ): Result<MediaAsset>

    suspend fun getMediaAsset(mediaAssetId: String): Result<MediaAsset>
    suspend fun publishMoment(
        clientMutationId: String,
        mediaAssetId: String,
        caption: String? = null,
        audienceMode: PersonalAudienceMode? = null,
        recipientAccountIds: List<String> = emptyList(),
        roomId: String? = null
    ): Result<MomentReceipt>

    suspend fun addMomentPlacements(
        momentId: String,
        clientMutationId: String,
        audienceMode: PersonalAudienceMode? = null,
        recipientAccountIds: List<String> = emptyList(),
        roomId: String? = null
    ): Result<MomentReceipt>

    suspend fun getMyMoments(): Result<List<Moment>>
    suspend fun getMoment(momentId: String): Result<Moment>
    suspend fun deleteMoment(momentId: String): Result<Unit>
    suspend fun getPhotoFeed(): Result<List<PhotoPlacement>>
    suspend fun setPhotoReaction(placementId: String, reaction: PhotoReaction): Result<Unit>
    suspend fun removePhotoReaction(placementId: String): Result<Unit>
    suspend fun removePlacement(placementId: String, reason: String? = null): Result<Unit>
    suspend fun getPlacementComments(placementId: String): Result<List<PhotoComment>>
    suspend fun addPlacementComment(placementId: String, text: String, clientMutationId: String): Result<PhotoComment>
    suspend fun deletePhotoComment(commentId: String): Result<Unit>
}
