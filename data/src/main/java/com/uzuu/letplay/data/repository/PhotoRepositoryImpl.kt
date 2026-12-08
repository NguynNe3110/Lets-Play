package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoPhotoAlbumApi
import com.uzuu.letplay.data.keo.dto.CommentRequestDto
import com.uzuu.letplay.data.keo.dto.PostEndPolicyRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoMomentMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.RoomAlbum
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class PhotoRepositoryImpl(
    private val photoAlbumApi: KeoPhotoAlbumApi,
    private val authContext: KeoAuthContext,
    private val momentMapper: KeoMomentMapper,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : PhotoRepository {

    override suspend fun getRoomAlbum(roomId: String): Result<RoomAlbum> = executeKeoCall(errorMapper, logger, "getRoomAlbum") {
        val header = authContext.optionalBearerHeader(authContext.optionalUnifiedToken(preferredRoomId = roomId))
        val dto = photoAlbumApi.getRoomAlbum(roomId, header).requireBody("GET /api/rooms/$roomId/album")
        momentMapper.mapRoomAlbum(dto)
    }

    override suspend fun getAlbumPhotos(albumId: String): Result<List<PhotoPlacement>> =
        executeKeoCall(errorMapper, logger, "getAlbumPhotos") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            photoAlbumApi.getAlbumPhotos(albumId, header)
                .requireBody("GET /api/albums/$albumId/photos")
                .map(momentMapper::mapPhotoPlacement)
        }

    override suspend fun updateAlbumPolicy(albumId: String, mode: AlbumPolicyMode, windowHours: Int?): Result<RoomAlbum> =
        executeKeoCall(errorMapper, logger, "updateAlbumPolicy") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = photoAlbumApi.updateAlbumPolicy(
                albumId = albumId,
                authorization = header,
                body = PostEndPolicyRequestDto(mode = mode.serverValue, windowHours = windowHours)
            ).requireBody("PATCH /api/albums/$albumId/post-end-policy")
            momentMapper.mapRoomAlbum(dto)
        }

    override suspend fun getAlbumComments(albumId: String): Result<List<PhotoComment>> =
        executeKeoCall(errorMapper, logger, "getAlbumComments") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            photoAlbumApi.getAlbumComments(albumId, header)
                .requireBody("GET /api/albums/$albumId/comments")
                .map(momentMapper::mapPhotoComment)
        }

    override suspend fun addAlbumComment(albumId: String, text: String, clientMutationId: String): Result<PhotoComment> =
        executeKeoCall(errorMapper, logger, "addAlbumComment") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = photoAlbumApi.addAlbumComment(
                albumId = albumId,
                authorization = header,
                body = CommentRequestDto(text = text, clientMutationId = clientMutationId)
            ).requireBody("POST /api/albums/$albumId/comments")
            momentMapper.mapPhotoComment(dto)
        }

    override suspend fun deleteAlbumComment(commentId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "deleteAlbumComment") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        photoAlbumApi.deleteAlbumComment(commentId, header).requireSuccess()
    }
}
