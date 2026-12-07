package com.uzuu.letplay.domain.usecase.moment

import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

data class PlacementIdInput(val placementId: String) : BaseInput
data class RemovePlacementInput(val placementId: String, val reason: String? = null) : BaseInput
data class TogglePhotoReactionInput(val placementId: String, val reaction: PhotoReaction, val isRemoving: Boolean = false) : BaseInput
data class AddPlacementCommentInput(val placementId: String, val text: String, val clientMutationId: String) : BaseInput
data class PhotoCommentIdInput(val commentId: String) : BaseInput
data class PhotoCommentsOutput(val comments: List<PhotoComment>) : BaseOutput
data class PhotoCommentOutput(val comment: PhotoComment) : BaseOutput

class RemovePlacementUseCase(
    private val repository: MomentRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RemovePlacementInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RemovePlacementInput): NoOutput {
        val placementId = requireNonBlank(params.placementId, field = "placementId")
        val cleanReason = params.reason?.trim()?.takeIf { it.isNotEmpty() }
        repository.removePlacement(placementId = placementId, reason = cleanReason).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(placementId: String, reason: String? = null): Result<NoOutput> =
        invoke(RemovePlacementInput(placementId = placementId, reason = reason))
}

class TogglePhotoReactionUseCase(
    private val repository: MomentRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<TogglePhotoReactionInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: TogglePhotoReactionInput): NoOutput {
        val placementId = requireNonBlank(params.placementId, field = "placementId")
        if (params.isRemoving) {
            repository.removePhotoReaction(placementId).getOrThrow()
        } else {
            requireCondition(
                params.reaction != PhotoReaction.UNKNOWN,
                field = "reaction",
                code = "INVALID_REACTION",
                message = "Photo reaction must not be UNKNOWN"
            )
            repository.setPhotoReaction(placementId = placementId, reaction = params.reaction).getOrThrow()
        }
        return NoOutput
    }

    suspend operator fun invoke(placementId: String, reaction: PhotoReaction, isRemoving: Boolean = false): Result<NoOutput> =
        invoke(TogglePhotoReactionInput(placementId = placementId, reaction = reaction, isRemoving = isRemoving))
}

class GetPlacementCommentsUseCase(
    private val repository: MomentRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<PlacementIdInput, PhotoCommentsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: PlacementIdInput): PhotoCommentsOutput {
        val placementId = requireNonBlank(params.placementId, field = "placementId")
        return PhotoCommentsOutput(repository.getPlacementComments(placementId).getOrThrow())
    }

    suspend operator fun invoke(placementId: String): Result<PhotoCommentsOutput> = invoke(PlacementIdInput(placementId))
}

class AddPlacementCommentUseCase(
    private val repository: MomentRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AddPlacementCommentInput, PhotoCommentOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AddPlacementCommentInput): PhotoCommentOutput {
        val placementId = requireNonBlank(params.placementId, field = "placementId")
        val text = requireNonBlank(params.text, field = "text")
        val mutationId = requireNonBlank(params.clientMutationId, field = "clientMutationId")
        return PhotoCommentOutput(
            repository.addPlacementComment(placementId = placementId, text = text, clientMutationId = mutationId).getOrThrow()
        )
    }

    suspend operator fun invoke(placementId: String, text: String, clientMutationId: String): Result<PhotoCommentOutput> =
        invoke(AddPlacementCommentInput(placementId = placementId, text = text, clientMutationId = clientMutationId))
}

class DeletePhotoCommentUseCase(
    private val repository: MomentRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<PhotoCommentIdInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: PhotoCommentIdInput): NoOutput {
        val commentId = requireNonBlank(params.commentId, field = "commentId")
        repository.deletePhotoComment(commentId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(commentId: String): Result<NoOutput> = invoke(PhotoCommentIdInput(commentId))
}
