package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoAuthApi
import com.uzuu.letplay.data.keo.api.KeoMomentApi
import com.uzuu.letplay.data.keo.dto.AddPlacementRequestDto
import com.uzuu.letplay.data.keo.dto.CommentRequestDto
import com.uzuu.letplay.data.keo.dto.CreateMomentRequestDto
import com.uzuu.letplay.data.keo.dto.DestinationsDto
import com.uzuu.letplay.data.keo.dto.PersonalDestinationDto
import com.uzuu.letplay.data.keo.dto.ReactionRequestDto
import com.uzuu.letplay.data.keo.dto.RoomDestinationDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoAuthMapper
import com.uzuu.letplay.data.keo.mapper.KeoMomentMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.MediaAsset
import com.uzuu.letplay.domain.model.Moment
import com.uzuu.letplay.domain.model.MomentReceipt
import com.uzuu.letplay.domain.model.PersonalAudienceMode
import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class MomentRepositoryImpl(
    private val momentApi: KeoMomentApi,
    private val authApi: KeoAuthApi,
    private val authContext: KeoAuthContext,
    private val momentMapper: KeoMomentMapper,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : MomentRepository {

    override suspend fun getCurrentAccount(): Result<Account?> = executeKeoCall(errorMapper, logger, "getCurrentAccount") {
        val token = authContext.optionalAccountToken() ?: return@executeKeoCall null
        val dto = authApi.getMe(authContext.bearerHeader(token)).requireBody("GET /api/auth/me")
        KeoAuthMapper.mapAccount(dto)
    }

    override suspend fun uploadMedia(
        bytes: ByteArray,
        fileName: String,
        contentType: String?,
        preferredRoomId: String?
    ): Result<MediaAsset> = executeKeoCall(errorMapper, logger, "uploadMedia") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken(preferredRoomId))
        val mediaType = resolveMediaType(contentType)
        val part = MultipartBody.Part.createFormData("file", fileName, bytes.toRequestBody(mediaType))
        val dto = momentApi.uploadMedia(header, part).requireBody("POST /api/media/upload")
        momentMapper.mapMediaAsset(dto)
    }

    override suspend fun getMediaAsset(mediaAssetId: String): Result<MediaAsset> = executeKeoCall(errorMapper, logger, "getMediaAsset") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        val dto = momentApi.getMediaAsset(mediaAssetId, header).requireBody("GET /api/media-assets/$mediaAssetId")
        momentMapper.mapMediaAsset(dto)
    }

    override suspend fun publishMoment(
        clientMutationId: String,
        mediaAssetId: String,
        caption: String?,
        audienceMode: PersonalAudienceMode?,
        recipientAccountIds: List<String>,
        roomId: String?
    ): Result<MomentReceipt> = executeKeoCall(errorMapper, logger, "publishMoment") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken(preferredRoomId = roomId))
        val dto = momentApi.publishMoment(
            authorization = header,
            body = CreateMomentRequestDto(
                clientMutationId = clientMutationId,
                mediaAssetId = mediaAssetId,
                caption = caption?.trim()?.takeIf { it.isNotEmpty() },
                destinations = buildDestinations(audienceMode, recipientAccountIds, roomId)
            )
        ).requireBody("POST /api/moments")
        momentMapper.mapMomentReceipt(dto)
    }

    override suspend fun addMomentPlacements(
        momentId: String,
        clientMutationId: String,
        audienceMode: PersonalAudienceMode?,
        recipientAccountIds: List<String>,
        roomId: String?
    ): Result<MomentReceipt> = executeKeoCall(errorMapper, logger, "addMomentPlacements") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken(preferredRoomId = roomId))
        val dto = momentApi.addMomentPlacements(
            momentId = momentId,
            authorization = header,
            body = AddPlacementRequestDto(
                clientMutationId = clientMutationId,
                destinations = buildDestinations(audienceMode, recipientAccountIds, roomId)
            )
        ).requireBody("POST /api/moments/$momentId/placements")
        momentMapper.mapMomentReceipt(dto)
    }

    override suspend fun getMyMoments(): Result<List<Moment>> = executeKeoCall(errorMapper, logger, "getMyMoments") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        momentApi.getMyMoments(header).requireBody("GET /api/me/moments").map(momentMapper::mapMoment)
    }

    override suspend fun getMoment(momentId: String): Result<Moment> = executeKeoCall(errorMapper, logger, "getMoment") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        val dto = momentApi.getMoment(momentId, header).requireBody("GET /api/moments/$momentId")
        momentMapper.mapMoment(dto)
    }

    override suspend fun deleteMoment(momentId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "deleteMoment") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        momentApi.deleteMoment(momentId, header).requireSuccess()
    }

    override suspend fun getPhotoFeed(): Result<List<PhotoPlacement>> = executeKeoCall(errorMapper, logger, "getPhotoFeed") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        momentApi.getPhotoFeed(header).requireBody("GET /api/photo-feed").map(momentMapper::mapPhotoPlacement)
    }

    override suspend fun setPhotoReaction(placementId: String, reaction: PhotoReaction): Result<Unit> =
        executeKeoCall(errorMapper, logger, "setPhotoReaction") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            momentApi.setPhotoReaction(placementId, header, ReactionRequestDto(type = reaction.serverValue)).requireSuccess()
        }

    override suspend fun removePhotoReaction(placementId: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "removePhotoReaction") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            momentApi.removePhotoReaction(placementId, header).requireSuccess()
        }

    override suspend fun removePlacement(placementId: String, reason: String?): Result<Unit> =
        executeKeoCall(errorMapper, logger, "removePlacement") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val cleanReason = reason?.trim()?.takeIf { it.isNotEmpty() }
            momentApi.removePlacement(placementId, header, cleanReason).requireSuccess()
        }

    override suspend fun getPlacementComments(placementId: String): Result<List<PhotoComment>> =
        executeKeoCall(errorMapper, logger, "getPlacementComments") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            momentApi.getPlacementComments(placementId, header)
                .requireBody("GET /api/placements/$placementId/comments")
                .map(momentMapper::mapPhotoComment)
        }

    override suspend fun addPlacementComment(placementId: String, text: String, clientMutationId: String): Result<PhotoComment> =
        executeKeoCall(errorMapper, logger, "addPlacementComment") {
            val header = authContext.bearerHeader(authContext.requireUnifiedToken())
            val dto = momentApi.addPlacementComment(
                placementId = placementId,
                authorization = header,
                body = CommentRequestDto(text = text, clientMutationId = clientMutationId)
            ).requireBody("POST /api/placements/$placementId/comments")
            momentMapper.mapPhotoComment(dto)
        }

    override suspend fun deletePhotoComment(commentId: String): Result<Unit> = executeKeoCall(errorMapper, logger, "deletePhotoComment") {
        val header = authContext.bearerHeader(authContext.requireUnifiedToken())
        momentApi.deletePhotoComment(commentId, header).requireSuccess()
    }

    private fun buildDestinations(
        audienceMode: PersonalAudienceMode?,
        recipientAccountIds: List<String>,
        roomId: String?
    ): DestinationsDto {
        val personal = if (audienceMode != null && audienceMode != PersonalAudienceMode.UNKNOWN) {
            PersonalDestinationDto(
                audienceMode = audienceMode.serverValue,
                recipientAccountIds = if (audienceMode == PersonalAudienceMode.SELECTED_FRIENDS) {
                    recipientAccountIds
                } else {
                    null
                }
            )
        } else {
            null
        }
        val room = roomId?.trim()?.takeIf { it.isNotEmpty() }?.let(::RoomDestinationDto)
        return DestinationsDto(personal = personal, room = room)
    }

    private fun resolveMediaType(contentType: String?): MediaType {
        val normalized = contentType?.trim()?.takeIf { it.contains('/') } ?: DEFAULT_IMAGE_MEDIA_TYPE
        return normalized.toMediaTypeOrNull() ?: DEFAULT_IMAGE_MEDIA_TYPE.toMediaType()
    }

    companion object {
        private const val DEFAULT_IMAGE_MEDIA_TYPE = "image/jpeg"
    }
}
