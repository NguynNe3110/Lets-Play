package com.uzuu.letplay.data.keo.dto

import com.google.gson.annotations.SerializedName

data class SocialUserDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("avatarUrl") val avatarUrl: String? = null
)

data class MediaAssetDto(
    @SerializedName("mediaAssetId") val mediaAssetId: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("thumbnailUrl") val thumbnailUrl: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("byteSize") val byteSize: Long? = null,
    @SerializedName("contentType") val contentType: String? = null,
    @SerializedName("width") val width: Int? = null,
    @SerializedName("height") val height: Int? = null,
    @SerializedName("storageProvider") val storageProvider: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class MomentPlacementDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("kind") val kind: String? = null,
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("albumId") val albumId: String? = null,
    @SerializedName("status") val status: String? = null
)

data class MomentDto(
    @SerializedName("momentId") val momentId: String? = null,
    @SerializedName("mediaAssetId") val mediaAssetId: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("thumbnailUrl") val thumbnailUrl: String? = null,
    @SerializedName("caption") val caption: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("revision") val revision: Int? = null,
    @SerializedName("publishedAt") val publishedAt: String? = null,
    @SerializedName("placements") val placements: List<MomentPlacementDto>? = null
)

data class MomentReceiptDto(
    @SerializedName("momentId") val momentId: String? = null,
    @SerializedName("revision") val revision: Int? = null,
    @SerializedName("publishedAt") val publishedAt: String? = null,
    @SerializedName("placements") val placements: List<MomentPlacementDto>? = null
)

data class PhotoPlacementDto(
    @SerializedName("placementId") val placementId: String? = null,
    @SerializedName("momentId") val momentId: String? = null,
    @SerializedName("kind") val kind: String? = null,
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("albumId") val albumId: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("thumbnailUrl") val thumbnailUrl: String? = null,
    @SerializedName("caption") val caption: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("author") val author: SocialUserDto? = null,
    @SerializedName("reactionCount") val reactionCount: Long? = null,
    @SerializedName("myReaction") val myReaction: String? = null,
    @SerializedName("commentCount") val commentCount: Long? = null
)

data class PhotoCommentDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("author") val author: SocialUserDto? = null,
    @SerializedName("text") val text: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("writtenByMe") val writtenByMe: Boolean? = null,
    @SerializedName("state") val state: String? = null
)

data class RoomAlbumDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("policyMode") val policyMode: String? = null,
    @SerializedName("windowHours") val windowHours: Int? = null,
    @SerializedName("endedAt") val endedAt: String? = null,
    @SerializedName("deadlineAt") val deadlineAt: String? = null,
    @SerializedName("revision") val revision: Int? = null,
    @SerializedName("effectiveWriteState") val effectiveWriteState: String? = null,
    @SerializedName("readOnlyReason") val readOnlyReason: String? = null,
    @SerializedName("visiblePhotoCount") val visiblePhotoCount: Long? = null,
    @SerializedName("visibleAlbumCommentCount") val visibleAlbumCommentCount: Long? = null,
    @SerializedName("coverPhotoUrl") val coverPhotoUrl: String? = null
)

data class PersonalDestinationDto(
    @SerializedName("audienceMode") val audienceMode: String,
    @SerializedName("recipientAccountIds") val recipientAccountIds: List<String>? = null
)

data class RoomDestinationDto(@SerializedName("roomId") val roomId: String)

data class DestinationsDto(
    @SerializedName("personal") val personal: PersonalDestinationDto? = null,
    @SerializedName("room") val room: RoomDestinationDto? = null
)

data class CreateMomentRequestDto(
    @SerializedName("clientMutationId") val clientMutationId: String,
    @SerializedName("mediaAssetId") val mediaAssetId: String,
    @SerializedName("caption") val caption: String? = null,
    @SerializedName("destinations") val destinations: DestinationsDto
)

data class AddPlacementRequestDto(
    @SerializedName("clientMutationId") val clientMutationId: String,
    @SerializedName("destinations") val destinations: DestinationsDto
)

data class ReactionRequestDto(@SerializedName("type") val type: String)

data class CommentRequestDto(@SerializedName("text") val text: String, @SerializedName("clientMutationId") val clientMutationId: String)

data class PostEndPolicyRequestDto(@SerializedName("mode") val mode: String, @SerializedName("windowHours") val windowHours: Int? = null)
