package com.uzuu.letplay.data.keo.api

import retrofit2.Retrofit

/**
 * Aggregated Retrofit services for all Kèo backend endpoints.
 */
class KeoApiService(
    val auth: KeoAuthApi,
    val roomMembership: KeoRoomMembershipApi,
    val roomPlanning: KeoRoomPlanningApi,
    val roomCollaboration: KeoRoomCollaborationApi,
    val roomExpense: KeoRoomExpenseApi,
    val moment: KeoMomentApi,
    val photoAlbum: KeoPhotoAlbumApi,
    val friends: KeoFriendsApi,
    val chat: KeoChatApi
) {
    companion object {
        fun create(retrofit: Retrofit): KeoApiService = KeoApiService(
            auth = retrofit.create(KeoAuthApi::class.java),
            roomMembership = retrofit.create(KeoRoomMembershipApi::class.java),
            roomPlanning = retrofit.create(KeoRoomPlanningApi::class.java),
            roomCollaboration = retrofit.create(KeoRoomCollaborationApi::class.java),
            roomExpense = retrofit.create(KeoRoomExpenseApi::class.java),
            moment = retrofit.create(KeoMomentApi::class.java),
            photoAlbum = retrofit.create(KeoPhotoAlbumApi::class.java),
            friends = retrofit.create(KeoFriendsApi::class.java),
            chat = retrofit.create(KeoChatApi::class.java)
        )
    }
}
