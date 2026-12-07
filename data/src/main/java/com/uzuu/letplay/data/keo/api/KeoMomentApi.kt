package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.AddPlacementRequestDto
import com.uzuu.letplay.data.keo.dto.CommentRequestDto
import com.uzuu.letplay.data.keo.dto.CreateMomentRequestDto
import com.uzuu.letplay.data.keo.dto.MediaAssetDto
import com.uzuu.letplay.data.keo.dto.MomentDto
import com.uzuu.letplay.data.keo.dto.MomentReceiptDto
import com.uzuu.letplay.data.keo.dto.PhotoCommentDto
import com.uzuu.letplay.data.keo.dto.PhotoPlacementDto
import com.uzuu.letplay.data.keo.dto.ReactionRequestDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface KeoMomentApi {

    @Multipart
    @POST("api/media/upload")
    suspend fun uploadMedia(@Header("Authorization") authorization: String, @Part file: MultipartBody.Part): Response<MediaAssetDto>

    @GET("api/media-assets/{mediaAssetId}")
    suspend fun getMediaAsset(
        @Path("mediaAssetId") mediaAssetId: String,
        @Header("Authorization") authorization: String
    ): Response<MediaAssetDto>

    @POST("api/moments")
    suspend fun publishMoment(
        @Header("Authorization") authorization: String,
        @Body body: CreateMomentRequestDto
    ): Response<MomentReceiptDto>

    @POST("api/moments/{id}/placements")
    suspend fun addMomentPlacements(
        @Path("id") momentId: String,
        @Header("Authorization") authorization: String,
        @Body body: AddPlacementRequestDto
    ): Response<MomentReceiptDto>

    @GET("api/me/moments")
    suspend fun getMyMoments(@Header("Authorization") authorization: String): Response<List<MomentDto>>

    @GET("api/moments/{id}")
    suspend fun getMoment(@Path("id") momentId: String, @Header("Authorization") authorization: String): Response<MomentDto>

    @DELETE("api/moments/{id}")
    suspend fun deleteMoment(@Path("id") momentId: String, @Header("Authorization") authorization: String): Response<Unit>

    @GET("api/photo-feed")
    suspend fun getPhotoFeed(@Header("Authorization") authorization: String): Response<List<PhotoPlacementDto>>

    @PUT("api/placements/{placementId}/my-reaction")
    suspend fun setPhotoReaction(
        @Path("placementId") placementId: String,
        @Header("Authorization") authorization: String,
        @Body body: ReactionRequestDto
    ): Response<Unit>

    @DELETE("api/placements/{placementId}/my-reaction")
    suspend fun removePhotoReaction(
        @Path("placementId") placementId: String,
        @Header("Authorization") authorization: String
    ): Response<Unit>

    @DELETE("api/placements/{placementId}")
    suspend fun removePlacement(
        @Path("placementId") placementId: String,
        @Header("Authorization") authorization: String,
        @Query("reason") reason: String? = null
    ): Response<Unit>

    @GET("api/placements/{placementId}/comments")
    suspend fun getPlacementComments(
        @Path("placementId") placementId: String,
        @Header("Authorization") authorization: String
    ): Response<List<PhotoCommentDto>>

    @POST("api/placements/{placementId}/comments")
    suspend fun addPlacementComment(
        @Path("placementId") placementId: String,
        @Header("Authorization") authorization: String,
        @Body body: CommentRequestDto
    ): Response<PhotoCommentDto>

    @DELETE("api/photo-comments/{commentId}")
    suspend fun deletePhotoComment(@Path("commentId") commentId: String, @Header("Authorization") authorization: String): Response<Unit>
}
