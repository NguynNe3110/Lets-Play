package com.uzuu.letplay.domain.model

data class SocialUser(val id: String = "", val displayName: String = "", val avatarUrl: String? = null)

data class MediaAsset(
    val mediaAssetId: String = "",
    val url: String = "",
    val thumbnailUrl: String? = null,
    val status: String = "",
    val byteSize: Long = 0L,
    val contentType: String = "",
    val width: Int? = null,
    val height: Int? = null,
    val storageProvider: String = "",
    val createdAt: String? = null
)

data class MomentPlacement(
    val id: String = "",
    val kind: PlacementKind = PlacementKind.UNKNOWN,
    val roomId: String? = null,
    val albumId: String? = null,
    val status: String = ""
)

data class Moment(
    val momentId: String = "",
    val mediaAssetId: String = "",
    val url: String = "",
    val thumbnailUrl: String? = null,
    val caption: String? = null,
    val status: String = "",
    val revision: Int = 0,
    val publishedAt: String? = null,
    val placements: List<MomentPlacement> = emptyList()
)

data class MomentReceipt(
    val momentId: String = "",
    val revision: Int = 0,
    val publishedAt: String? = null,
    val placements: List<MomentPlacement> = emptyList()
)

data class PhotoPlacement(
    val placementId: String = "",
    val momentId: String = "",
    val kind: PlacementKind = PlacementKind.UNKNOWN,
    val roomId: String? = null,
    val albumId: String? = null,
    val url: String = "",
    val thumbnailUrl: String? = null,
    val caption: String? = null,
    val createdAt: String? = null,
    val author: SocialUser = SocialUser(),
    val reactionCount: Long = 0L,
    val myReaction: PhotoReaction? = null,
    val commentCount: Long = 0L
)

data class PhotoComment(
    val id: String = "",
    val author: SocialUser = SocialUser(),
    val text: String = "",
    val createdAt: String? = null,
    val writtenByMe: Boolean = false,
    val state: String = ""
)

data class RoomAlbum(
    val id: String = "",
    val roomId: String = "",
    val policyMode: AlbumPolicyMode = AlbumPolicyMode.UNKNOWN,
    val windowHours: Int? = null,
    val endedAt: String? = null,
    val deadlineAt: String? = null,
    val revision: Int = 0,
    val effectiveWriteState: AlbumWriteState = AlbumWriteState.UNKNOWN,
    val readOnlyReason: String? = null,
    val visiblePhotoCount: Long = 0L,
    val visibleAlbumCommentCount: Long = 0L,
    val coverPhotoUrl: String? = null
)
