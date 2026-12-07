package com.uzuu.letplay.domain.usecase.social

import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class ConversationsOutput(val conversations: List<Conversation>) : BaseOutput
data class ConversationOutput(val conversation: Conversation) : BaseOutput
data class OpenDirectConversationInput(val peerUserId: String) : BaseInput
data class ConversationIdInput(val conversationId: String) : BaseInput
data class DirectMessagesOutput(val messages: List<DirectMessage>) : BaseOutput
data class DirectMessageOutput(val message: DirectMessage) : BaseOutput
data class SendChatMessageInput(
    val conversationId: String,
    val text: String,
    val referencePlacementId: String? = null,
    val clientMutationId: String? = null
) : BaseInput

data class MarkConversationReadInput(val conversationId: String, val lastReadSequence: Long) : BaseInput
data class MessageIdInput(val messageId: String) : BaseInput
data class UnreadSummaryOutput(val summary: UnreadSummary) : BaseOutput

class GetConversationsUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(): Result<ConversationsOutput> = repository.getConversations().map(::ConversationsOutput)
}

class OpenDirectConversationUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: OpenDirectConversationInput): Result<ConversationOutput> = invoke(params.peerUserId)

    suspend operator fun invoke(peerUserId: String): Result<ConversationOutput> = runCatchingApp {
        val cleanPeerUserId = requireNonBlank(peerUserId, field = "peerUserId")
        ConversationOutput(repository.openDirectConversation(cleanPeerUserId).getOrThrow())
    }
}

class GetConversationMessagesUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: ConversationIdInput): Result<DirectMessagesOutput> = invoke(params.conversationId)

    suspend operator fun invoke(conversationId: String): Result<DirectMessagesOutput> = runCatchingApp {
        val cleanConversationId = requireNonBlank(conversationId, field = "conversationId")
        DirectMessagesOutput(repository.getConversationMessages(cleanConversationId).getOrThrow())
    }
}

class SendChatMessageUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: SendChatMessageInput): Result<DirectMessageOutput> = invoke(
        conversationId = params.conversationId,
        text = params.text,
        referencePlacementId = params.referencePlacementId,
        clientMutationId = params.clientMutationId
    )

    suspend operator fun invoke(
        conversationId: String,
        text: String,
        referencePlacementId: String? = null,
        clientMutationId: String? = null
    ): Result<DirectMessageOutput> = runCatchingApp {
        val cleanConversationId = requireNonBlank(conversationId, field = "conversationId")
        val cleanText = requireNonBlank(text, field = "text")
        val message = repository.sendMessage(
            conversationId = cleanConversationId,
            text = cleanText,
            referencePlacementId = referencePlacementId?.trim()?.takeIf { it.isNotEmpty() },
            clientMutationId = clientMutationId?.trim()?.takeIf { it.isNotEmpty() }
        ).getOrThrow()
        DirectMessageOutput(message)
    }
}

class MarkConversationReadUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: MarkConversationReadInput): Result<NoOutput> =
        invoke(conversationId = params.conversationId, lastReadSequence = params.lastReadSequence)

    suspend operator fun invoke(conversationId: String, lastReadSequence: Long): Result<NoOutput> = runCatchingApp {
        val cleanConversationId = requireNonBlank(conversationId, field = "conversationId")
        requireNonNegative(lastReadSequence, field = "lastReadSequence", code = "INVALID_SEQUENCE")
        repository.updateReadWatermark(conversationId = cleanConversationId, lastReadSequence = lastReadSequence).getOrThrow()
        NoOutput
    }
}

class RecallChatMessageUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: MessageIdInput): Result<NoOutput> = invoke(params.messageId)

    suspend operator fun invoke(messageId: String): Result<NoOutput> = runCatchingApp {
        val cleanMessageId = requireNonBlank(messageId, field = "messageId")
        repository.recallMessage(cleanMessageId).getOrThrow()
        NoOutput
    }
}

class GetUnreadSummaryUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(): Result<UnreadSummaryOutput> = repository.getUnreadSummary().map(::UnreadSummaryOutput)
}
