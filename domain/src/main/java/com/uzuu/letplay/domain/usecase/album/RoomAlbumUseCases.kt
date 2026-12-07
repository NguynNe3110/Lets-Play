package com.uzuu.letplay.domain.usecase.album

import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.RoomAlbum
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.moment.PhotoCommentIdInput
import com.uzuu.letplay.domain.usecase.moment.PhotoCommentOutput
import com.uzuu.letplay.domain.usecase.moment.PhotoCommentsOutput
import com.uzuu.letplay.domain.usecase.room.RoomIdInput
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

data class AlbumIdInput(val albumId: String) : BaseInput
data class UpdateAlbumPolicyInput(val albumId: String, val mode: AlbumPolicyMode, val windowHours: Int? = null) : BaseInput
data class AddAlbumCommentInput(val albumId: String, val text: String, val clientMutationId: String) : BaseInput
data class RoomAlbumOutput(val album: RoomAlbum) : BaseOutput
data class AlbumPhotosOutput(val photos: List<PhotoPlacement>) : BaseOutput

class GetRoomAlbumUseCase(
    private val repository: PhotoRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, RoomAlbumOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): RoomAlbumOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return RoomAlbumOutput(repository.getRoomAlbum(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<RoomAlbumOutput> = invoke(RoomIdInput(roomId))
}

class GetAlbumPhotosUseCase(
    private val repository: PhotoRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AlbumIdInput, AlbumPhotosOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AlbumIdInput): AlbumPhotosOutput {
        val albumId = requireNonBlank(params.albumId, field = "albumId")
        return AlbumPhotosOutput(repository.getAlbumPhotos(albumId).getOrThrow())
    }

    suspend operator fun invoke(albumId: String): Result<AlbumPhotosOutput> = invoke(AlbumIdInput(albumId))
}

class UpdateAlbumPolicyUseCase(
    private val repository: PhotoRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateAlbumPolicyInput, RoomAlbumOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateAlbumPolicyInput): RoomAlbumOutput {
        val albumId = requireNonBlank(params.albumId, field = "albumId")
        requireCondition(
            params.mode != AlbumPolicyMode.UNKNOWN,
            field = "mode",
            code = "INVALID_ALBUM_POLICY",
            message = "Album policy mode must not be UNKNOWN"
        )
        if (params.mode == AlbumPolicyMode.WINDOWED) {
            requireCondition(
                (params.windowHours ?: 0) > 0,
                field = "windowHours",
                code = "INVALID_WINDOW_HOURS",
                message = "windowHours must be positive when mode is WINDOWED"
            )
        }
        return RoomAlbumOutput(
            repository.updateAlbumPolicy(albumId = albumId, mode = params.mode, windowHours = params.windowHours).getOrThrow()
        )
    }

    suspend operator fun invoke(albumId: String, mode: AlbumPolicyMode, windowHours: Int? = null): Result<RoomAlbumOutput> =
        invoke(UpdateAlbumPolicyInput(albumId = albumId, mode = mode, windowHours = windowHours))
}

class GetAlbumCommentsUseCase(
    private val repository: PhotoRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AlbumIdInput, PhotoCommentsOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AlbumIdInput): PhotoCommentsOutput {
        val albumId = requireNonBlank(params.albumId, field = "albumId")
        return PhotoCommentsOutput(repository.getAlbumComments(albumId).getOrThrow())
    }

    suspend operator fun invoke(albumId: String): Result<PhotoCommentsOutput> = invoke(AlbumIdInput(albumId))
}

class AddAlbumCommentUseCase(
    private val repository: PhotoRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<AddAlbumCommentInput, PhotoCommentOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: AddAlbumCommentInput): PhotoCommentOutput {
        val albumId = requireNonBlank(params.albumId, field = "albumId")
        val text = requireNonBlank(params.text, field = "text")
        val mutationId = requireNonBlank(params.clientMutationId, field = "clientMutationId")
        return PhotoCommentOutput(
            repository.addAlbumComment(albumId = albumId, text = text, clientMutationId = mutationId).getOrThrow()
        )
    }

    suspend operator fun invoke(albumId: String, text: String, clientMutationId: String): Result<PhotoCommentOutput> =
        invoke(AddAlbumCommentInput(albumId = albumId, text = text, clientMutationId = clientMutationId))
}

class DeleteAlbumCommentUseCase(
    private val repository: PhotoRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<PhotoCommentIdInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: PhotoCommentIdInput): NoOutput {
        val commentId = requireNonBlank(params.commentId, field = "commentId")
        repository.deleteAlbumComment(commentId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(commentId: String): Result<NoOutput> = invoke(PhotoCommentIdInput(commentId))
}
