package com.uzuu.letplay.data.keo.dto

import com.google.gson.annotations.SerializedName

data class FriendDto(
    @SerializedName("friendshipId") val friendshipId: String? = null,
    @SerializedName("accountId") val accountId: String? = null,
    @SerializedName("userCode") val userCode: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("friendsSince") val friendsSince: String? = null
)

data class FriendRequestDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("senderAccountId") val senderAccountId: String? = null,
    @SerializedName("senderUserCode") val senderUserCode: String? = null,
    @SerializedName("senderDisplayName") val senderDisplayName: String? = null,
    @SerializedName("receiverAccountId") val receiverAccountId: String? = null,
    @SerializedName("receiverUserCode") val receiverUserCode: String? = null,
    @SerializedName("receiverDisplayName") val receiverDisplayName: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class FriendRequestsDto(
    @SerializedName("incoming") val incoming: List<FriendRequestDto>? = null,
    @SerializedName("outgoing") val outgoing: List<FriendRequestDto>? = null
)

data class MyFriendCodeDto(
    @SerializedName("accountId") val accountId: String? = null,
    @SerializedName("userCode") val userCode: String? = null,
    @SerializedName("displayName") val displayName: String? = null
)

data class UserLookupDto(
    @SerializedName("accountId") val accountId: String? = null,
    @SerializedName("userCode") val userCode: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("relationshipStatus") val relationshipStatus: String? = null
)

data class FriendRequestCreateDto(
    @SerializedName("targetAccountId") val targetAccountId: String? = null,
    @SerializedName("userCode") val userCode: String? = null
)

data class FriendRequestByCodeCreateDto(@SerializedName("userCode") val userCode: String)

data class BlockedUserDto(
    @SerializedName("blockId") val blockId: String? = null,
    @SerializedName("blockedAccountId") val blockedAccountId: String? = null,
    @SerializedName("blockedDisplayName") val blockedDisplayName: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class ConversationDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("peer") val peer: SocialUserDto? = null,
    @SerializedName("lastMessage") val lastMessage: String? = null,
    @SerializedName("lastMessageAt") val lastMessageAt: String? = null,
    @SerializedName("unreadCount") val unreadCount: Long? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class DirectMessageDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("conversationId") val conversationId: String? = null,
    @SerializedName("senderId") val senderId: String? = null,
    @SerializedName("senderDisplayName") val senderDisplayName: String? = null,
    @SerializedName("text") val text: String? = null,
    @SerializedName("referencePlacementId") val referencePlacementId: String? = null,
    @SerializedName("sequence") val sequence: Long? = null,
    @SerializedName("state") val state: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class UnreadSummaryDto(
    @SerializedName("conversationUnreadTotal") val conversationUnreadTotal: Long? = null,
    @SerializedName("notificationUnreadTotal") val notificationUnreadTotal: Long? = null
)

data class DirectConversationRequestDto(@SerializedName("peerUserId") val peerUserId: String)

data class SendMessageRequestDto(
    @SerializedName("text") val text: String,
    @SerializedName("referencePlacementId") val referencePlacementId: String? = null,
    @SerializedName("clientMutationId") val clientMutationId: String? = null
)

data class ReadWatermarkRequestDto(@SerializedName("lastReadSequence") val lastReadSequence: Long)
