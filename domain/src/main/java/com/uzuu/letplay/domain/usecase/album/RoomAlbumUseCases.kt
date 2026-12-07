package com.uzuu.letplay.domain.usecase.album

import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.RoomAlbum
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.moment.PhotoCommentIdInput
import com.uzuu.letplay.domain.usecase.moment.PhotoCommentOutput
import com.uzuu.letplay.domain.usecase.moment.PhotoCommentsOutput
import com.uzuu.letplay.domain.usecase.room.RoomIdInput
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class AlbumIdInput(val albumId: String) : BaseInput
data class UpdateAlbumPolicyInput(val albumId: String, val mode: AlbumPolicyMode, val windowHours: Int? = null) : BaseInput
data class AddAlbumCommentInput(val albumId: String, val text: String, val clientMutationId: String) : BaseInput
data class RoomAlbumOutput(val album: RoomAlbum) : BaseOutput
data class AlbumPhotosOutput(val photos: List<PhotoPlacement>) : BaseOutput

class GetRoomAlbumUseCase @Inject constructor(private val repository: PhotoRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<RoomAlbumOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<RoomAlbumOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        RoomAlbumOutput(repository.getRoomAlbum(cleanRoomId).getOrThrow())
    }
}

class GetAlbumPhotosUseCase @Inject constructor(private val repository: PhotoRepository) {

    suspend operator fun invoke(params: AlbumIdInput): Result<AlbumPhotosOutput> = invoke(params.albumId)

    suspend operator fun invoke(albumId: String): Result<AlbumPhotosOutput> = runCatchingApp {
        val cleanAlbumId = requireNonBlank(albumId, field = "albumId")
        AlbumPhotosOutput(repository.getAlbumPhotos(cleanAlbumId).getOrThrow())
    }
}

class UpdateAlbumPolicyUseCase @Inject constructor(private val repository: PhotoRepository) {

    suspend operator fun invoke(params: UpdateAlbumPolicyInput): Result<RoomAlbumOutput> =
        invoke(albumId = params.albumId, mode = params.mode, windowHours = params.windowHours)

    suspend operator fun invoke(albumId: String, mode: AlbumPolicyMode, windowHours: Int? = null): Result<RoomAlbumOutput> =
        runCatchingApp {
            val cleanAlbumId = requireNonBlank(albumId, field = "albumId")
            requireCondition(
                mode != AlbumPolicyMode.UNKNOWN,
                field = "mode",
                code = "INVALID_ALBUM_POLICY",
                message = "Album policy mode must not be UNKNOWN"
            )
            if (mode == AlbumPolicyMode.WINDOWED) {
                requireCondition(
                    (windowHours ?: 0) > 0,
                    field = "windowHours",
                    code = "INVALID_WINDOW_HOURS",
                    message = "windowHours must be positive when mode is WINDOWED"
                )
            }
            RoomAlbumOutput(repository.updateAlbumPolicy(albumId = cleanAlbumId, mode = mode, windowHours = windowHours).getOrThrow())
        }
}

class GetAlbumCommentsUseCase @Inject constructor(private val repository: PhotoRepository) {

    suspend operator fun invoke(params: AlbumIdInput): Result<PhotoCommentsOutput> = invoke(params.albumId)

    suspend operator fun invoke(albumId: String): Result<PhotoCommentsOutput> = runCatchingApp {
        val cleanAlbumId = requireNonBlank(albumId, field = "albumId")
        PhotoCommentsOutput(repository.getAlbumComments(cleanAlbumId).getOrThrow())
    }
}

class AddAlbumCommentUseCase @Inject constructor(private val repository: PhotoRepository) {

    suspend operator fun invoke(params: AddAlbumCommentInput): Result<PhotoCommentOutput> =
        invoke(albumId = params.albumId, text = params.text, clientMutationId = params.clientMutationId)

    suspend operator fun invoke(albumId: String, text: String, clientMutationId: String): Result<PhotoCommentOutput> = runCatchingApp {
        val cleanAlbumId = requireNonBlank(albumId, field = "albumId")
        val cleanText = requireNonBlank(text, field = "text")
        val cleanMutationId = requireNonBlank(clientMutationId, field = "clientMutationId")
        PhotoCommentOutput(
            repository.addAlbumComment(albumId = cleanAlbumId, text = cleanText, clientMutationId = cleanMutationId).getOrThrow()
        )
    }
}

class DeleteAlbumCommentUseCase @Inject constructor(private val repository: PhotoRepository) {

    suspend operator fun invoke(params: PhotoCommentIdInput): Result<NoOutput> = invoke(params.commentId)

    suspend operator fun invoke(commentId: String): Result<NoOutput> = runCatchingApp {
        val cleanCommentId = requireNonBlank(commentId, field = "commentId")
        repository.deleteAlbumComment(cleanCommentId).getOrThrow()
        NoOutput
    }
}
