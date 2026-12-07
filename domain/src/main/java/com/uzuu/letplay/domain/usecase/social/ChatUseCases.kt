package com.uzuu.letplay.domain.usecase.social

import com.uzuu.letplay.domain.model.Conversation
import com.uzuu.letplay.domain.model.DirectMessage
import com.uzuu.letplay.domain.model.UnreadSummary
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseNoInputUseCase
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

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

class GetConversationsUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<ConversationsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): ConversationsOutput = ConversationsOutput(repository.getConversations().getOrThrow())
}

class OpenDirectConversationUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<OpenDirectConversationInput, ConversationOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: OpenDirectConversationInput): ConversationOutput {
        val peerUserId = requireNonBlank(params.peerUserId, field = "peerUserId")
        return ConversationOutput(repository.openDirectConversation(peerUserId).getOrThrow())
    }

    suspend operator fun invoke(peerUserId: String): Result<ConversationOutput> = invoke(OpenDirectConversationInput(peerUserId))
}

class GetConversationMessagesUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<ConversationIdInput, DirectMessagesOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: ConversationIdInput): DirectMessagesOutput {
        val conversationId = requireNonBlank(params.conversationId, field = "conversationId")
        return DirectMessagesOutput(repository.getConversationMessages(conversationId).getOrThrow())
    }

    suspend operator fun invoke(conversationId: String): Result<DirectMessagesOutput> = invoke(ConversationIdInput(conversationId))
}

class SendChatMessageUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SendChatMessageInput, DirectMessageOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SendChatMessageInput): DirectMessageOutput {
        val conversationId = requireNonBlank(params.conversationId, field = "conversationId")
        val text = requireNonBlank(params.text, field = "text")
        val message = repository.sendMessage(
            conversationId = conversationId,
            text = text,
            referencePlacementId = params.referencePlacementId?.trim()?.takeIf { it.isNotEmpty() },
            clientMutationId = params.clientMutationId?.trim()?.takeIf { it.isNotEmpty() }
        ).getOrThrow()
        return DirectMessageOutput(message)
    }

    suspend operator fun invoke(
        conversationId: String,
        text: String,
        referencePlacementId: String? = null,
        clientMutationId: String? = null
    ): Result<DirectMessageOutput> = invoke(
        SendChatMessageInput(
            conversationId = conversationId,
            text = text,
            referencePlacementId = referencePlacementId,
            clientMutationId = clientMutationId
        )
    )
}

class MarkConversationReadUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<MarkConversationReadInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: MarkConversationReadInput): NoOutput {
        val conversationId = requireNonBlank(params.conversationId, field = "conversationId")
        requireNonNegative(params.lastReadSequence, field = "lastReadSequence", code = "INVALID_SEQUENCE")
        repository.updateReadWatermark(conversationId = conversationId, lastReadSequence = params.lastReadSequence).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(conversationId: String, lastReadSequence: Long): Result<NoOutput> =
        invoke(MarkConversationReadInput(conversationId = conversationId, lastReadSequence = lastReadSequence))
}

class RecallChatMessageUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<MessageIdInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: MessageIdInput): NoOutput {
        val messageId = requireNonBlank(params.messageId, field = "messageId")
        repository.recallMessage(messageId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(messageId: String): Result<NoOutput> = invoke(MessageIdInput(messageId))
}

class GetUnreadSummaryUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<UnreadSummaryOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): UnreadSummaryOutput = UnreadSummaryOutput(repository.getUnreadSummary().getOrThrow())
}
