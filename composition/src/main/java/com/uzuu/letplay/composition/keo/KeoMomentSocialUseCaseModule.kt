package com.uzuu.letplay.composition.keo

import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.album.AddAlbumCommentUseCase
import com.uzuu.letplay.domain.usecase.album.DeleteAlbumCommentUseCase
import com.uzuu.letplay.domain.usecase.album.GetAlbumCommentsUseCase
import com.uzuu.letplay.domain.usecase.album.GetAlbumPhotosUseCase
import com.uzuu.letplay.domain.usecase.album.GetRoomAlbumUseCase
import com.uzuu.letplay.domain.usecase.album.UpdateAlbumPolicyUseCase
import com.uzuu.letplay.domain.usecase.moment.AddMomentPlacementsUseCase
import com.uzuu.letplay.domain.usecase.moment.AddPlacementCommentUseCase
import com.uzuu.letplay.domain.usecase.moment.DeleteMomentUseCase
import com.uzuu.letplay.domain.usecase.moment.DeletePhotoCommentUseCase
import com.uzuu.letplay.domain.usecase.moment.GetCameraHomeDataUseCase
import com.uzuu.letplay.domain.usecase.moment.GetMediaAssetUseCase
import com.uzuu.letplay.domain.usecase.moment.GetMomentDetailUseCase
import com.uzuu.letplay.domain.usecase.moment.GetMyMomentsUseCase
import com.uzuu.letplay.domain.usecase.moment.GetPlacementCommentsUseCase
import com.uzuu.letplay.domain.usecase.moment.PublishMomentUseCase
import com.uzuu.letplay.domain.usecase.moment.RemovePlacementUseCase
import com.uzuu.letplay.domain.usecase.moment.TogglePhotoReactionUseCase
import com.uzuu.letplay.domain.usecase.moment.UploadMediaUseCase
import com.uzuu.letplay.domain.usecase.social.CancelFriendRequestUseCase
import com.uzuu.letplay.domain.usecase.social.GetConversationMessagesUseCase
import com.uzuu.letplay.domain.usecase.social.GetConversationsUseCase
import com.uzuu.letplay.domain.usecase.social.GetFriendsOverviewUseCase
import com.uzuu.letplay.domain.usecase.social.GetMyFriendCodeUseCase
import com.uzuu.letplay.domain.usecase.social.GetUnreadSummaryUseCase
import com.uzuu.letplay.domain.usecase.social.LookupUserByCodeUseCase
import com.uzuu.letplay.domain.usecase.social.MarkConversationReadUseCase
import com.uzuu.letplay.domain.usecase.social.OpenDirectConversationUseCase
import com.uzuu.letplay.domain.usecase.social.RecallChatMessageUseCase
import com.uzuu.letplay.domain.usecase.social.RespondFriendRequestUseCase
import com.uzuu.letplay.domain.usecase.social.SendChatMessageUseCase
import com.uzuu.letplay.domain.usecase.social.SendFriendRequestUseCase
import com.uzuu.letplay.domain.usecase.social.UpdateBlockStatusUseCase
import com.uzuu.letplay.shared.dispatcher.DispatcherProvider
import com.uzuu.letplay.shared.logging.AppLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object KeoMomentSocialUseCaseModule {

    @Provides
    fun provideGetRoomAlbumUseCase(
        repository: PhotoRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetRoomAlbumUseCase = GetRoomAlbumUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetAlbumPhotosUseCase(
        repository: PhotoRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetAlbumPhotosUseCase = GetAlbumPhotosUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateAlbumPolicyUseCase(
        repository: PhotoRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateAlbumPolicyUseCase = UpdateAlbumPolicyUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetAlbumCommentsUseCase(
        repository: PhotoRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetAlbumCommentsUseCase = GetAlbumCommentsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAddAlbumCommentUseCase(
        repository: PhotoRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AddAlbumCommentUseCase = AddAlbumCommentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideDeleteAlbumCommentUseCase(
        repository: PhotoRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): DeleteAlbumCommentUseCase = DeleteAlbumCommentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetCameraHomeDataUseCase(
        momentRepository: MomentRepository,
        socialRepository: SocialRepository,
        roomMembershipRepository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetCameraHomeDataUseCase = GetCameraHomeDataUseCase(
        momentRepository = momentRepository,
        socialRepository = socialRepository,
        roomMembershipRepository = roomMembershipRepository,
        dispatcher = dispatchers.io,
        logger = logger,
        errorMapper = errorMapper
    )

    @Provides
    fun provideUploadMediaUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UploadMediaUseCase = UploadMediaUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMediaAssetUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMediaAssetUseCase = GetMediaAssetUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun providePublishMomentUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): PublishMomentUseCase = PublishMomentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAddMomentPlacementsUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AddMomentPlacementsUseCase = AddMomentPlacementsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMyMomentsUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMyMomentsUseCase = GetMyMomentsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMomentDetailUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMomentDetailUseCase = GetMomentDetailUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideDeleteMomentUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): DeleteMomentUseCase = DeleteMomentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideRemovePlacementUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): RemovePlacementUseCase = RemovePlacementUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideTogglePhotoReactionUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): TogglePhotoReactionUseCase = TogglePhotoReactionUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetPlacementCommentsUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetPlacementCommentsUseCase = GetPlacementCommentsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAddPlacementCommentUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AddPlacementCommentUseCase = AddPlacementCommentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideDeletePhotoCommentUseCase(
        repository: MomentRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): DeletePhotoCommentUseCase = DeletePhotoCommentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetFriendsOverviewUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetFriendsOverviewUseCase = GetFriendsOverviewUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMyFriendCodeUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMyFriendCodeUseCase = GetMyFriendCodeUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideLookupUserByCodeUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): LookupUserByCodeUseCase = LookupUserByCodeUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSendFriendRequestUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SendFriendRequestUseCase = SendFriendRequestUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideCancelFriendRequestUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): CancelFriendRequestUseCase = CancelFriendRequestUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideRespondFriendRequestUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): RespondFriendRequestUseCase = RespondFriendRequestUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateBlockStatusUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateBlockStatusUseCase = UpdateBlockStatusUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetConversationsUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetConversationsUseCase = GetConversationsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideOpenDirectConversationUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): OpenDirectConversationUseCase = OpenDirectConversationUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetConversationMessagesUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetConversationMessagesUseCase = GetConversationMessagesUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSendChatMessageUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SendChatMessageUseCase = SendChatMessageUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideMarkConversationReadUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): MarkConversationReadUseCase = MarkConversationReadUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideRecallChatMessageUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): RecallChatMessageUseCase = RecallChatMessageUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetUnreadSummaryUseCase(
        repository: SocialRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetUnreadSummaryUseCase = GetUnreadSummaryUseCase(repository, dispatchers.io, logger, errorMapper)
}
