package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoChatApi
import com.uzuu.letplay.data.keo.api.KeoFriendsApi
import com.uzuu.letplay.data.keo.dto.DirectConversationRequestDto
import com.uzuu.letplay.data.keo.dto.FriendRequestByCodeCreateDto
import com.uzuu.letplay.data.keo.dto.FriendRequestCreateDto
import com.uzuu.letplay.data.keo.dto.ReadWatermarkRequestDto
import com.uzuu.letplay.data.keo.dto.SendMessageRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoSocialMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.model.UserLookupResult
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class SocialRepositoryImpl(
    private val friendsApi: KeoFriendsApi,
    private val chatApi: KeoChatApi,
    private val authContext: KeoAuthContext,
    private val socialMapper: KeoSocialMapper,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : SocialRepository {

    override suspend fun getFriends(): Result<List<Friend>> = executeKeoCall(errorMapper, logger, "getFriends") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.getFriends(header).requireBody("GET /api/friends").map(socialMapper::mapFriend)
    }

    override suspend fun getMyFriendCode(): Result<FriendCodeInfo> = executeKeoCall(errorMapper, logger, "getMyFriendCode") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        val dto = friendsApi.getMyFriendCode(header).requireBody("GET /api/friends/my-code")
        socialMapper.mapFriendCode(dto)
    }

    override suspend fun lookupUserByCode(userCode: String): Result<UserLookupResult> =
        executeKeoCall(errorMapper, logger, "lookupUserByCode") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = friendsApi.lookupUserByCode(header, userCode).requireBody("GET /api/friends/lookup")
            socialMapper.mapUserLookup(dto)
        }

    override suspend fun getFriendRequests(): Result<FriendRequests> = executeKeoCall(errorMapper, logger, "getFriendRequests") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        val dto = friendsApi.getFriendRequests(header).requireBody("GET /api/friends/requests")
        socialMapper.mapFriendRequests(dto)
    }

    override suspend fun sendFriendRequest(targetAccountId: String?, userCode: String?): Result<FriendRequest> =
        executeKeoCall(errorMapper, logger, "sendFriendRequest") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = friendsApi.sendFriendRequest(
                authorization = header,
                body = FriendRequestCreateDto(targetAccountId = targetAccountId, userCode = userCode)
            ).requireBody("POST /api/friends/requests")
            socialMapper.mapFriendRequest(dto)
        }

    override suspend fun sendFriendRequestByCode(userCode: String): Result<FriendRequest> =
        executeKeoCall(errorMapper, logger, "sendFriendRequestByCode") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = friendsApi.sendFriendRequestByCode(
                authorization = header,
                body = FriendRequestByCodeCreateDto(userCode = userCode)
            ).requireBody("POST /api/friends/requests/by-code")
            socialMapper.mapFriendRequest(dto)
        }

    override suspend fun cancelFriendRequest(requestId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "cancelFriendRequest") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.cancelFriendRequest(requestId, header).requireSuccess()
    }

    override suspend fun acceptFriendRequest(requestId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "acceptFriendRequest") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.acceptFriendRequest(requestId, header).requireSuccess()
    }

    override suspend fun rejectFriendRequest(requestId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "rejectFriendRequest") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.rejectFriendRequest(requestId, header).requireSuccess()
    }

    override suspend fun getBlockedUsers(): Result<List<BlockedAccount>> = executeKeoCall(errorMapper, logger, "getBlockedUsers") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.getBlockedUsers(header).requireBody("GET /api/users/blocked").map(socialMapper::mapBlockedAccount)
    }

    override suspend fun blockUser(userId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "blockUser") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.blockUser(userId, header).requireSuccess()
    }

    override suspend fun unblockUser(userId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "unblockUser") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        friendsApi.unblockUser(userId, header).requireSuccess()
    }

    override suspend fun openDirectConversation(peerUserId: String): Result<Conversation> =
        executeKeoCall(errorMapper, logger, "openDirectConversation") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = chatApi.openDirectConversation(header, DirectConversationRequestDto(peerUserId))
                .requireBody("POST /api/conversations/direct")
            socialMapper.mapConversation(dto)
        }

    override suspend fun getConversations(): Result<List<Conversation>> = executeKeoCall(errorMapper, logger, "getConversations") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        chatApi.getConversations(header).requireBody("GET /api/conversations").map(socialMapper::mapConversation)
    }

    override suspend fun getConversationMessages(conversationId: String): Result<List<DirectMessage>> =
        executeKeoCall(errorMapper, logger, "getConversationMessages") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            chatApi.getConversationMessages(conversationId, header)
                .requireBody("GET /api/conversations/$conversationId/messages")
                .map(socialMapper::mapDirectMessage)
        }

    override suspend fun sendMessage(
        conversationId: String,
        text: String,
        referencePlacementId: String?,
        clientMutationId: String?
    ): Result<DirectMessage> = executeKeoCall(errorMapper, logger, "sendMessage") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        val dto = chatApi.sendMessage(
            conversationId = conversationId,
            authorization = header,
            body = SendMessageRequestDto(
                text = text,
                referencePlacementId = referencePlacementId?.trim()?.takeIf { it.isNotEmpty() },
                clientMutationId = clientMutationId?.trim()?.takeIf { it.isNotEmpty() }
            )
        ).requireBody("POST /api/conversations/$conversationId/messages")
        socialMapper.mapDirectMessage(dto)
    }

    override suspend fun updateReadWatermark(conversationId: String, lastReadSequence: Long): Result<Unit> =
        executeKeoCall(errorMapper, logger, "updateReadWatermark") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            chatApi.updateReadWatermark(conversationId, header, ReadWatermarkRequestDto(lastReadSequence)).requireSuccess()
        }

    override suspend fun recallMessage(messageId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "recallMessage") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        chatApi.recallMessage(messageId, header).requireSuccess()
    }

    override suspend fun getUnreadSummary(): Result<UnreadSummary> = executeKeoCall(errorMapper, logger, "getUnreadSummary") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        val dto = chatApi.getUnreadSummary(header).requireBody("GET /api/me/unread-summary")
        socialMapper.mapUnreadSummary(dto)
    }
}
