package com.uzuu.letplay.domain.usecase.moment

import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class PlacementIdInput(val placementId: String) : BaseInput
data class RemovePlacementInput(val placementId: String, val reason: String? = null) : BaseInput
data class TogglePhotoReactionInput(val placementId: String, val reaction: PhotoReaction, val isRemoving: Boolean = false) : BaseInput
data class AddPlacementCommentInput(val placementId: String, val text: String, val clientMutationId: String) : BaseInput
data class PhotoCommentIdInput(val commentId: String) : BaseInput
data class PhotoCommentsOutput(val comments: List<PhotoComment>) : BaseOutput
data class PhotoCommentOutput(val comment: PhotoComment) : BaseOutput

class RemovePlacementUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: RemovePlacementInput): Result<NoOutput> =
        invoke(placementId = params.placementId, reason = params.reason)

    suspend operator fun invoke(placementId: String, reason: String? = null): Result<NoOutput> = runCatchingApp {
        val cleanPlacementId = requireNonBlank(placementId, field = "placementId")
        val cleanReason = reason?.trim()?.takeIf { it.isNotEmpty() }
        repository.removePlacement(placementId = cleanPlacementId, reason = cleanReason).getOrThrow()
        NoOutput
    }
}

class TogglePhotoReactionUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: TogglePhotoReactionInput): Result<NoOutput> =
        invoke(placementId = params.placementId, reaction = params.reaction, isRemoving = params.isRemoving)

    suspend operator fun invoke(placementId: String, reaction: PhotoReaction, isRemoving: Boolean = false): Result<NoOutput> =
        runCatchingApp {
            val cleanPlacementId = requireNonBlank(placementId, field = "placementId")
            if (isRemoving) {
                repository.removePhotoReaction(cleanPlacementId).getOrThrow()
            } else {
                requireCondition(
                    reaction != PhotoReaction.UNKNOWN,
                    field = "reaction",
                    code = "INVALID_REACTION",
                    message = "Photo reaction must not be UNKNOWN"
                )
                repository.setPhotoReaction(placementId = cleanPlacementId, reaction = reaction).getOrThrow()
            }
            NoOutput
        }
}

class GetPlacementCommentsUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: PlacementIdInput): Result<PhotoCommentsOutput> = invoke(params.placementId)

    suspend operator fun invoke(placementId: String): Result<PhotoCommentsOutput> = runCatchingApp {
        val cleanPlacementId = requireNonBlank(placementId, field = "placementId")
        PhotoCommentsOutput(repository.getPlacementComments(cleanPlacementId).getOrThrow())
    }
}

class AddPlacementCommentUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: AddPlacementCommentInput): Result<PhotoCommentOutput> =
        invoke(placementId = params.placementId, text = params.text, clientMutationId = params.clientMutationId)

    suspend operator fun invoke(placementId: String, text: String, clientMutationId: String): Result<PhotoCommentOutput> = runCatchingApp {
        val cleanPlacementId = requireNonBlank(placementId, field = "placementId")
        val cleanText = requireNonBlank(text, field = "text")
        val cleanMutationId = requireNonBlank(clientMutationId, field = "clientMutationId")
        PhotoCommentOutput(
            repository.addPlacementComment(
                placementId = cleanPlacementId,
                text = cleanText,
                clientMutationId = cleanMutationId
            ).getOrThrow()
        )
    }
}

class DeletePhotoCommentUseCase @Inject constructor(private val repository: MomentRepository) {

    suspend operator fun invoke(params: PhotoCommentIdInput): Result<NoOutput> = invoke(params.commentId)

    suspend operator fun invoke(commentId: String): Result<NoOutput> = runCatchingApp {
        val cleanCommentId = requireNonBlank(commentId, field = "commentId")
        repository.deletePhotoComment(cleanCommentId).getOrThrow()
        NoOutput
    }
}
