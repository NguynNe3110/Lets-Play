package com.uzuu.letplay.composition.keo

import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.usecase.account.AccountLoginUseCase
import com.uzuu.letplay.domain.usecase.account.AccountLogoutUseCase
import com.uzuu.letplay.domain.usecase.account.AccountRegisterUseCase
import com.uzuu.letplay.domain.usecase.account.GetMyAccountUseCase
import com.uzuu.letplay.domain.usecase.account.GetPublicConfigUseCase
import com.uzuu.letplay.domain.usecase.account.GetSystemHealthUseCase
import com.uzuu.letplay.domain.usecase.account.GoogleLoginUseCase
import com.uzuu.letplay.domain.usecase.notification.GetAggregatedNotificationsUseCase
import com.uzuu.letplay.domain.usecase.notification.MarkRoomNotificationsReadUseCase
import com.uzuu.letplay.domain.usecase.settings.ClearCurrentUserDataUseCase
import com.uzuu.letplay.domain.usecase.settings.GetAppSettingsUseCase
import com.uzuu.letplay.domain.usecase.settings.LoadInitialRouteUseCase
import com.uzuu.letplay.domain.usecase.settings.ObserveAppSettingsUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveAppLanguageUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveIsDarkModeUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveIsFirstLaunchAppUseCase
import com.uzuu.letplay.domain.usecase.settings.SaveIsFirstLoginUseCase
import com.uzuu.letplay.shared.dispatcher.DispatcherProvider
import com.uzuu.letplay.shared.logging.AppLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object KeoAccountSettingsUseCaseModule {

    @Provides
    fun provideAccountLoginUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AccountLoginUseCase = AccountLoginUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAccountRegisterUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AccountRegisterUseCase = AccountRegisterUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGoogleLoginUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GoogleLoginUseCase = GoogleLoginUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAccountLogoutUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AccountLogoutUseCase = AccountLogoutUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMyAccountUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMyAccountUseCase = GetMyAccountUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetPublicConfigUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetPublicConfigUseCase = GetPublicConfigUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetSystemHealthUseCase(
        repository: AccountAuthRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetSystemHealthUseCase = GetSystemHealthUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetAppSettingsUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetAppSettingsUseCase = GetAppSettingsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideObserveAppSettingsUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): ObserveAppSettingsUseCase = ObserveAppSettingsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideLoadInitialRouteUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): LoadInitialRouteUseCase = LoadInitialRouteUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSaveIsFirstLaunchAppUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SaveIsFirstLaunchAppUseCase = SaveIsFirstLaunchAppUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSaveIsFirstLoginUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SaveIsFirstLoginUseCase = SaveIsFirstLoginUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSaveIsDarkModeUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SaveIsDarkModeUseCase = SaveIsDarkModeUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSaveAppLanguageUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SaveAppLanguageUseCase = SaveAppLanguageUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideClearCurrentUserDataUseCase(
        repository: AppPreferencesRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): ClearCurrentUserDataUseCase = ClearCurrentUserDataUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetAggregatedNotificationsUseCase(
        roomMembershipRepository: RoomMembershipRepository,
        roomCollaborationRepository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetAggregatedNotificationsUseCase = GetAggregatedNotificationsUseCase(
        roomMembershipRepository = roomMembershipRepository,
        roomCollaborationRepository = roomCollaborationRepository,
        dispatcher = dispatchers.io,
        logger = logger,
        errorMapper = errorMapper
    )

    @Provides
    fun provideMarkRoomNotificationsReadUseCase(
        repository: RoomIntegrationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): MarkRoomNotificationsReadUseCase = MarkRoomNotificationsReadUseCase(repository, dispatchers.io, logger, errorMapper)
}
