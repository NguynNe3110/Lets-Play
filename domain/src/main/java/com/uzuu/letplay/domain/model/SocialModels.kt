package com.uzuu.letplay.domain.model

data class Friend(
    val friendshipId: String = "",
    val accountId: String = "",
    val userCode: String = "",
    val email: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val friendsSince: String? = null
)

data class FriendRequest(
    val id: String = "",
    val senderAccountId: String = "",
    val senderUserCode: String = "",
    val senderDisplayName: String = "",
    val receiverAccountId: String = "",
    val receiverUserCode: String = "",
    val receiverDisplayName: String = "",
    val status: String = "",
    val createdAt: String? = null
)

data class FriendRequests(val incoming: List<FriendRequest> = emptyList(), val outgoing: List<FriendRequest> = emptyList())

data class FriendCodeInfo(val accountId: String = "", val userCode: String = "", val displayName: String = "")

data class UserLookupResult(
    val accountId: String = "",
    val userCode: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val relationshipStatus: String = ""
)

data class BlockedAccount(
    val blockId: String = "",
    val blockedAccountId: String = "",
    val blockedDisplayName: String = "",
    val createdAt: String? = null
)

data class Conversation(
    val id: String = "",
    val peer: SocialUser = SocialUser(),
    val lastMessage: String? = null,
    val lastMessageAt: String? = null,
    val unreadCount: Long = 0L,
    val updatedAt: String? = null
)

data class DirectMessage(
    val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderDisplayName: String = "",
    val text: String = "",
    val referencePlacementId: String? = null,
    val sequence: Long = 0L,
    val state: MessageState = MessageState.UNKNOWN,
    val createdAt: String? = null
)

data class UnreadSummary(val conversationUnreadTotal: Long = 0L, val notificationUnreadTotal: Long = 0L)
