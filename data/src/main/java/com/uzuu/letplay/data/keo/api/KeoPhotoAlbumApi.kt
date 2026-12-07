package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.CommentRequestDto
import com.uzuu.letplay.data.keo.dto.PhotoCommentDto
import com.uzuu.letplay.data.keo.dto.PhotoPlacementDto
import com.uzuu.letplay.data.keo.dto.PostEndPolicyRequestDto
import com.uzuu.letplay.data.keo.dto.RoomAlbumDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface KeoPhotoAlbumApi {

    @GET("api/rooms/{roomId}/album")
    suspend fun getRoomAlbum(@Path("roomId") roomId: String, @Header("Authorization") authorization: String? = null): Response<RoomAlbumDto>

    @GET("api/albums/{albumId}/photos")
    suspend fun getAlbumPhotos(
        @Path("albumId") albumId: String,
        @Header("Authorization") authorization: String
    ): Response<List<PhotoPlacementDto>>

    @PATCH("api/albums/{albumId}/post-end-policy")
    suspend fun updateAlbumPolicy(
        @Path("albumId") albumId: String,
        @Header("Authorization") authorization: String,
        @Body body: PostEndPolicyRequestDto
    ): Response<RoomAlbumDto>

    @GET("api/albums/{albumId}/comments")
    suspend fun getAlbumComments(
        @Path("albumId") albumId: String,
        @Header("Authorization") authorization: String
    ): Response<List<PhotoCommentDto>>

    @POST("api/albums/{albumId}/comments")
    suspend fun addAlbumComment(
        @Path("albumId") albumId: String,
        @Header("Authorization") authorization: String,
        @Body body: CommentRequestDto
    ): Response<PhotoCommentDto>

    @DELETE("api/album-comments/{commentId}")
    suspend fun deleteAlbumComment(@Path("commentId") commentId: String, @Header("Authorization") authorization: String): Response<Unit>
}
