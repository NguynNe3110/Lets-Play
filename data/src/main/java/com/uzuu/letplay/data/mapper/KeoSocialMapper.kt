package com.uzuu.letplay.data.keo.mapper

import com.uzuu.letplay.data.keo.dto.BlockedUserDto
import com.uzuu.letplay.data.keo.dto.ConversationDto
import com.uzuu.letplay.data.keo.dto.DirectMessageDto
import com.uzuu.letplay.data.keo.dto.FriendDto
import com.uzuu.letplay.data.keo.dto.FriendRequestDto
import com.uzuu.letplay.data.keo.dto.FriendRequestsDto
import com.uzuu.letplay.data.keo.dto.MyFriendCodeDto
import com.uzuu.letplay.data.keo.dto.UnreadSummaryDto
import com.uzuu.letplay.data.keo.dto.UserLookupDto
import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.MessageState
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.model.UserLookupResult

class KeoSocialMapper(private val urlResolver: MediaUrlResolver, private val momentMapper: KeoMomentMapper) {

    fun mapFriend(dto: FriendDto?): Friend = Friend(
        friendshipId = dto?.friendshipId.orEmpty(),
        accountId = dto?.accountId.orEmpty(),
        userCode = dto?.userCode.orEmpty(),
        email = dto?.email.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        avatarUrl = urlResolver.resolveOrNull(dto?.avatarUrl),
        friendsSince = dto?.friendsSince
    )

    fun mapFriendRequest(dto: FriendRequestDto?): FriendRequest = FriendRequest(
        id = dto?.id.orEmpty(),
        senderAccountId = dto?.senderAccountId.orEmpty(),
        senderUserCode = dto?.senderUserCode.orEmpty(),
        senderDisplayName = dto?.senderDisplayName.orEmpty(),
        receiverAccountId = dto?.receiverAccountId.orEmpty(),
        receiverUserCode = dto?.receiverUserCode.orEmpty(),
        receiverDisplayName = dto?.receiverDisplayName.orEmpty(),
        status = dto?.status.orEmpty(),
        createdAt = dto?.createdAt
    )

    fun mapFriendRequests(dto: FriendRequestsDto?): FriendRequests = FriendRequests(
        incoming = dto?.incoming.orEmpty().map(::mapFriendRequest),
        outgoing = dto?.outgoing.orEmpty().map(::mapFriendRequest)
    )

    fun mapFriendCode(dto: MyFriendCodeDto?): FriendCodeInfo = FriendCodeInfo(
        accountId = dto?.accountId.orEmpty(),
        userCode = dto?.userCode.orEmpty(),
        displayName = dto?.displayName.orEmpty()
    )

    fun mapUserLookup(dto: UserLookupDto?): UserLookupResult = UserLookupResult(
        accountId = dto?.accountId.orEmpty(),
        userCode = dto?.userCode.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        avatarUrl = urlResolver.resolveOrNull(dto?.avatarUrl),
        relationshipStatus = dto?.relationshipStatus.orEmpty()
    )

    fun mapBlockedAccount(dto: BlockedUserDto?): BlockedAccount = BlockedAccount(
        blockId = dto?.blockId.orEmpty(),
        blockedAccountId = dto?.blockedAccountId.orEmpty(),
        blockedDisplayName = dto?.blockedDisplayName.orEmpty(),
        createdAt = dto?.createdAt
    )

    fun mapConversation(dto: ConversationDto?): Conversation = Conversation(
        id = dto?.id.orEmpty(),
        peer = momentMapper.mapSocialUser(dto?.peer),
        lastMessage = dto?.lastMessage,
        lastMessageAt = dto?.lastMessageAt,
        unreadCount = dto?.unreadCount ?: 0L,
        updatedAt = dto?.updatedAt
    )

    fun mapDirectMessage(dto: DirectMessageDto?): DirectMessage = DirectMessage(
        id = dto?.id.orEmpty(),
        conversationId = dto?.conversationId.orEmpty(),
        senderId = dto?.senderId.orEmpty(),
        senderDisplayName = dto?.senderDisplayName.orEmpty(),
        text = dto?.text.orEmpty(),
        referencePlacementId = dto?.referencePlacementId,
        sequence = dto?.sequence ?: 0L,
        state = MessageState.fromServerValue(dto?.state),
        createdAt = dto?.createdAt
    )

    fun mapUnreadSummary(dto: UnreadSummaryDto?): UnreadSummary = UnreadSummary(
        conversationUnreadTotal = dto?.conversationUnreadTotal ?: 0L,
        notificationUnreadTotal = dto?.notificationUnreadTotal ?: 0L
    )
}
