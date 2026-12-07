package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.PhotoComment
import com.uzuu.letplay.domain.model.PhotoPlacement
import com.uzuu.letplay.domain.model.RoomAlbum
import com.uzuu.letplay.shared.result.Result

interface PhotoRepository {
    suspend fun getRoomAlbum(roomId: String): Result<RoomAlbum>
    suspend fun getAlbumPhotos(albumId: String): Result<List<PhotoPlacement>>
    suspend fun updateAlbumPolicy(albumId: String, mode: AlbumPolicyMode, windowHours: Int? = null): Result<RoomAlbum>
    suspend fun getAlbumComments(albumId: String): Result<List<PhotoComment>>
    suspend fun addAlbumComment(albumId: String, text: String, clientMutationId: String): Result<PhotoComment>
    suspend fun deleteAlbumComment(commentId: String): Result<Unit>
}
