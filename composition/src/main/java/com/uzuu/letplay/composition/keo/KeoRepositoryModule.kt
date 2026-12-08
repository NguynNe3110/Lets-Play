package com.uzuu.letplay.composition.keo

import com.google.gson.Gson
import com.uzuu.letplay.data.api.KeoRoomMembershipApi
import com.uzuu.letplay.data.keo.api.KeoAuthApi
import com.uzuu.letplay.data.keo.api.KeoChatApi
import com.uzuu.letplay.data.keo.api.KeoFriendsApi
import com.uzuu.letplay.data.keo.api.KeoMomentApi
import com.uzuu.letplay.data.keo.api.KeoPhotoAlbumApi
import com.uzuu.letplay.data.keo.api.KeoRoomCollaborationApi
import com.uzuu.letplay.data.keo.api.KeoRoomExpenseApi
import com.uzuu.letplay.data.keo.api.KeoRoomMembershipApi
import com.uzuu.letplay.data.keo.api.KeoRoomPlanningApi
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.mapper.KeoMomentMapper
import com.uzuu.letplay.data.keo.mapper.KeoSocialMapper
import com.uzuu.letplay.data.keo.repository.AccountAuthRepositoryImpl
import com.uzuu.letplay.data.keo.repository.AppPreferencesRepositoryImpl
import com.uzuu.letplay.data.keo.repository.MomentRepositoryImpl
import com.uzuu.letplay.data.keo.repository.PhotoRepositoryImpl
import com.uzuu.letplay.data.keo.repository.RoomAvailabilityRepositoryImpl
import com.uzuu.letplay.data.keo.repository.RoomCollaborationRepositoryImpl
import com.uzuu.letplay.data.keo.repository.RoomExpenseRepositoryImpl
import com.uzuu.letplay.data.keo.repository.RoomIntegrationRepositoryImpl
import com.uzuu.letplay.data.keo.repository.RoomMembershipRepositoryImpl
import com.uzuu.letplay.data.keo.repository.RoomProposalRepositoryImpl
import com.uzuu.letplay.data.keo.repository.SocialRepositoryImpl
import com.uzuu.letplay.data.keo.sse.RoomSseClient
import com.uzuu.letplay.data.keo.storage.AccountSessionStorage
import com.uzuu.letplay.data.keo.storage.AppSettingsStorage
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.data.keo.storage.RoomTokenStorage
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.shared.logging.AppLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KeoRepositoryModule {

    @Provides
    @Singleton
    fun provideAccountAuthRepository(
        authApi: KeoAuthApi,
        accountSessionStorage: AccountSessionStorage,
        appSettingsStorage: AppSettingsStorage,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): AccountAuthRepository = AccountAuthRepositoryImpl(
        authApi = authApi,
        accountSessionStorage = accountSessionStorage,
        appSettingsStorage = appSettingsStorage,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideAppPreferencesRepository(
        appSettingsStorage: AppSettingsStorage,
        accountSessionStorage: AccountSessionStorage,
        roomTokenStorage: RoomTokenStorage,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): AppPreferencesRepository = AppPreferencesRepositoryImpl(
        appSettingsStorage = appSettingsStorage,
        accountSessionStorage = accountSessionStorage,
        roomTokenStorage = roomTokenStorage,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideRoomMembershipRepository(
        membershipApi: KeoRoomMembershipApi,
        authContext: KeoAuthContext,
        sseClient: RoomSseClient,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): RoomMembershipRepository = RoomMembershipRepositoryImpl(
        membershipApi = membershipApi,
        authContext = authContext,
        sseClient = sseClient,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideRoomProposalRepository(
        planningApi: KeoRoomPlanningApi,
        authContext: KeoAuthContext,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): RoomProposalRepository = RoomProposalRepositoryImpl(
        planningApi = planningApi,
        authContext = authContext,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideRoomAvailabilityRepository(
        planningApi: KeoRoomPlanningApi,
        authContext: KeoAuthContext,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): RoomAvailabilityRepository = RoomAvailabilityRepositoryImpl(
        planningApi = planningApi,
        authContext = authContext,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideRoomCollaborationRepository(
        collaborationApi: KeoRoomCollaborationApi,
        authContext: KeoAuthContext,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): RoomCollaborationRepository = RoomCollaborationRepositoryImpl(
        collaborationApi = collaborationApi,
        authContext = authContext,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideRoomExpenseRepository(
        expenseApi: KeoRoomExpenseApi,
        authContext: KeoAuthContext,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): RoomExpenseRepository = RoomExpenseRepositoryImpl(
        expenseApi = expenseApi,
        authContext = authContext,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideRoomIntegrationRepository(
        collaborationApi: KeoRoomCollaborationApi,
        authContext: KeoAuthContext,
        gson: Gson,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): RoomIntegrationRepository = RoomIntegrationRepositoryImpl(
        collaborationApi = collaborationApi,
        authContext = authContext,
        gson = gson,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideMomentRepository(
        momentApi: KeoMomentApi,
        authApi: KeoAuthApi,
        authContext: KeoAuthContext,
        momentMapper: KeoMomentMapper,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): MomentRepository = MomentRepositoryImpl(
        momentApi = momentApi,
        authApi = authApi,
        authContext = authContext,
        momentMapper = momentMapper,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun providePhotoRepository(
        photoAlbumApi: KeoPhotoAlbumApi,
        authContext: KeoAuthContext,
        momentMapper: KeoMomentMapper,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): PhotoRepository = PhotoRepositoryImpl(
        photoAlbumApi = photoAlbumApi,
        authContext = authContext,
        momentMapper = momentMapper,
        errorMapper = errorMapper,
        logger = logger
    )

    @Provides
    @Singleton
    fun provideSocialRepository(
        friendsApi: KeoFriendsApi,
        chatApi: KeoChatApi,
        authContext: KeoAuthContext,
        socialMapper: KeoSocialMapper,
        errorMapper: KeoErrorMapper,
        logger: AppLogger
    ): SocialRepository = SocialRepositoryImpl(
        friendsApi = friendsApi,
        chatApi = chatApi,
        authContext = authContext,
        socialMapper = socialMapper,
        errorMapper = errorMapper,
        logger = logger
    )
}
