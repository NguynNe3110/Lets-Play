package com.uzuu.letplay.data.keo.mapper

import com.uzuu.letplay.data.keo.dto.MediaAssetDto
import com.uzuu.letplay.data.keo.dto.MomentDto
import com.uzuu.letplay.data.keo.dto.MomentPlacementDto
import com.uzuu.letplay.data.keo.dto.MomentReceiptDto
import com.uzuu.letplay.data.keo.dto.PhotoCommentDto
import com.uzuu.letplay.data.keo.dto.PhotoPlacementDto
import com.uzuu.letplay.data.keo.dto.RoomAlbumDto
import com.uzuu.letplay.data.keo.dto.SocialUserDto
import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.AlbumWriteState
import com.uzuu.letplay.domain.model.MediaAsset
import com.uzuu.letplay.domain.model.Moment
import com.uzuu.letplay.domain.model.MomentPlacement
import com.uzuu.letplay.domain.model.MomentReceipt
import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.model.PlacementKind
import com.uzuu.letplay.domain.model.RoomAlbum
import com.uzuu.letplay.domain.model.SocialUser

class KeoMomentMapper(private val urlResolver: MediaUrlResolver) {

    fun mapSocialUser(dto: SocialUserDto?): SocialUser = SocialUser(
        id = dto?.id.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        avatarUrl = urlResolver.resolveOrNull(dto?.avatarUrl)
    )

    fun mapMediaAsset(dto: MediaAssetDto?): MediaAsset = MediaAsset(
        mediaAssetId = dto?.mediaAssetId.orEmpty(),
        url = urlResolver.resolve(dto?.url),
        thumbnailUrl = urlResolver.resolveOrNull(dto?.thumbnailUrl),
        status = dto?.status.orEmpty(),
        byteSize = dto?.byteSize ?: 0L,
        contentType = dto?.contentType.orEmpty(),
        width = dto?.width,
        height = dto?.height,
        storageProvider = dto?.storageProvider.orEmpty(),
        createdAt = dto?.createdAt
    )

    fun mapMomentPlacement(dto: MomentPlacementDto?): MomentPlacement = MomentPlacement(
        id = dto?.id.orEmpty(),
        kind = PlacementKind.fromServerValue(dto?.kind),
        roomId = dto?.roomId,
        albumId = dto?.albumId,
        status = dto?.status.orEmpty()
    )

    fun mapMoment(dto: MomentDto?): Moment = Moment(
        momentId = dto?.momentId.orEmpty(),
        mediaAssetId = dto?.mediaAssetId.orEmpty(),
        url = urlResolver.resolve(dto?.url),
        thumbnailUrl = urlResolver.resolveOrNull(dto?.thumbnailUrl),
        caption = dto?.caption,
        status = dto?.status.orEmpty(),
        revision = dto?.revision ?: 0,
        publishedAt = dto?.publishedAt,
        placements = dto?.placements.orEmpty().map(::mapMomentPlacement)
    )

    fun mapMomentReceipt(dto: MomentReceiptDto?): MomentReceipt = MomentReceipt(
        momentId = dto?.momentId.orEmpty(),
        revision = dto?.revision ?: 0,
        publishedAt = dto?.publishedAt,
        placements = dto?.placements.orEmpty().map(::mapMomentPlacement)
    )

    fun mapPhotoPlacement(dto: PhotoPlacementDto?): PhotoPlacement {
        val rawReaction = dto?.myReaction?.trim()?.takeIf { it.isNotEmpty() }
        return PhotoPlacement(
            placementId = dto?.placementId.orEmpty(),
            momentId = dto?.momentId.orEmpty(),
            kind = PlacementKind.fromServerValue(dto?.kind),
            roomId = dto?.roomId,
            albumId = dto?.albumId,
            url = urlResolver.resolve(dto?.url),
            thumbnailUrl = urlResolver.resolveOrNull(dto?.thumbnailUrl),
            caption = dto?.caption,
            createdAt = dto?.createdAt,
            author = mapSocialUser(dto?.author),
            reactionCount = dto?.reactionCount ?: 0L,
            myReaction = rawReaction?.let(PhotoReaction::fromServerValue),
            commentCount = dto?.commentCount ?: 0L
        )
    }

    fun mapPhotoComment(dto: PhotoCommentDto?): PhotoComment = PhotoComment(
        id = dto?.id.orEmpty(),
        author = mapSocialUser(dto?.author),
        text = dto?.text.orEmpty(),
        createdAt = dto?.createdAt,
        writtenByMe = dto?.writtenByMe ?: false,
        state = dto?.state.orEmpty()
    )

    fun mapRoomAlbum(dto: RoomAlbumDto?): RoomAlbum = RoomAlbum(
        id = dto?.id.orEmpty(),
        roomId = dto?.roomId.orEmpty(),
        policyMode = AlbumPolicyMode.fromServerValue(dto?.policyMode),
        windowHours = dto?.windowHours,
        endedAt = dto?.endedAt,
        deadlineAt = dto?.deadlineAt,
        revision = dto?.revision ?: 0,
        effectiveWriteState = AlbumWriteState.fromServerValue(dto?.effectiveWriteState),
        readOnlyReason = dto?.readOnlyReason,
        visiblePhotoCount = dto?.visiblePhotoCount ?: 0L,
        visibleAlbumCommentCount = dto?.visibleAlbumCommentCount ?: 0L,
        coverPhotoUrl = urlResolver.resolveOrNull(dto?.coverPhotoUrl)
    )
}
