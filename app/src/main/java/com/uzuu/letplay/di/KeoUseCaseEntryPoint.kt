package com.uzuu.letplay.di

import com.uzuu.letplay.domain.usecase.account.AccountLoginUseCase
import com.uzuu.letplay.domain.usecase.account.GetPublicConfigUseCase
import com.uzuu.letplay.domain.usecase.album.GetRoomAlbumUseCase
import com.uzuu.letplay.domain.usecase.expense.GetRoomExpensesUseCase
import com.uzuu.letplay.domain.usecase.moment.GetCameraHomeDataUseCase
import com.uzuu.letplay.domain.usecase.notification.GetAggregatedNotificationsUseCase
import com.uzuu.letplay.domain.usecase.room.CreateRoomUseCase
import com.uzuu.letplay.domain.usecase.room.GetRoomCollaborationUseCase
import com.uzuu.letplay.domain.usecase.room.WatchRoomEventsUseCase
import com.uzuu.letplay.domain.usecase.settings.LoadInitialRouteUseCase
import com.uzuu.letplay.domain.usecase.social.GetConversationsUseCase
import com.uzuu.letplay.domain.usecase.social.GetFriendsOverviewUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class) // tồn tại xuyên suốt app
interface KeoUseCaseEntryPoint {
    fun accountLoginUseCase(): AccountLoginUseCase
    fun getPublicConfigUseCase(): GetPublicConfigUseCase
    fun loadInitialRouteUseCase(): LoadInitialRouteUseCase
    fun createRoomUseCase(): CreateRoomUseCase
    fun watchRoomEventsUseCase(): WatchRoomEventsUseCase
    fun getRoomCollaborationUseCase(): GetRoomCollaborationUseCase
    fun getRoomExpensesUseCase(): GetRoomExpensesUseCase
    fun getRoomAlbumUseCase(): GetRoomAlbumUseCase
    fun getCameraHomeDataUseCase(): GetCameraHomeDataUseCase
    fun getAggregatedNotificationsUseCase(): GetAggregatedNotificationsUseCase
    fun getFriendsOverviewUseCase(): GetFriendsOverviewUseCase
    fun getConversationsUseCase(): GetConversationsUseCase
}
