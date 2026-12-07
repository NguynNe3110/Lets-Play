package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.model.UserLookupResult
import com.uzuu.letplay.shared.result.Result

interface SocialRepository {
    suspend fun getFriends(): Result<List<Friend>>
    suspend fun getMyFriendCode(): Result<FriendCodeInfo>
    suspend fun lookupUserByCode(userCode: String): Result<UserLookupResult>
    suspend fun getFriendRequests(): Result<FriendRequests>
    suspend fun sendFriendRequest(targetAccountId: String? = null, userCode: String? = null): Result<FriendRequest>
    suspend fun sendFriendRequestByCode(userCode: String): Result<FriendRequest>
    suspend fun cancelFriendRequest(requestId: String): Result<Unit>
    suspend fun acceptFriendRequest(requestId: String): Result<Unit>
    suspend fun rejectFriendRequest(requestId: String): Result<Unit>
    suspend fun getBlockedUsers(): Result<List<BlockedAccount>>
    suspend fun blockUser(userId: String): Result<Unit>
    suspend fun unblockUser(userId: String): Result<Unit>
    suspend fun openDirectConversation(peerUserId: String): Result<Conversation>
    suspend fun getConversations(): Result<List<Conversation>>
    suspend fun getConversationMessages(conversationId: String): Result<List<DirectMessage>>
    suspend fun sendMessage(
        conversationId: String,
        text: String,
        referencePlacementId: String? = null,
        clientMutationId: String? = null
    ): Result<DirectMessage>

    suspend fun updateReadWatermark(conversationId: String, lastReadSequence: Long): Result<Unit>
    suspend fun recallMessage(messageId: String): Result<Unit>
    suspend fun getUnreadSummary(): Result<UnreadSummary>
}
