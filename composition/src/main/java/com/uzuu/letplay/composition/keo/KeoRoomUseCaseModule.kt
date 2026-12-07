package com.uzuu.letplay.composition.keo

import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.domain.usecase.expense.CreateExpenseUseCase
import com.uzuu.letplay.domain.usecase.expense.CreateSettlementUseCase
import com.uzuu.letplay.domain.usecase.expense.DeleteExpenseUseCase
import com.uzuu.letplay.domain.usecase.expense.GetMyExpensesUseCase
import com.uzuu.letplay.domain.usecase.expense.GetRoomExpensesUseCase
import com.uzuu.letplay.domain.usecase.expense.UpdateExpenseUseCase
import com.uzuu.letplay.domain.usecase.expense.UpdateSettlementStatusUseCase
import com.uzuu.letplay.domain.usecase.room.AddAvailabilityCommentUseCase
import com.uzuu.letplay.domain.usecase.room.AddAvailabilitySlotsUseCase
import com.uzuu.letplay.domain.usecase.room.AddProposalCommentUseCase
import com.uzuu.letplay.domain.usecase.room.ChangeRoomPhaseUseCase
import com.uzuu.letplay.domain.usecase.room.ClaimRoomUseCase
import com.uzuu.letplay.domain.usecase.room.CreateProposalUseCase
import com.uzuu.letplay.domain.usecase.room.CreateRoomUseCase
import com.uzuu.letplay.domain.usecase.room.DeleteProposalUseCase
import com.uzuu.letplay.domain.usecase.room.EndRoomUseCase
import com.uzuu.letplay.domain.usecase.room.GetAccountRoomsUseCase
import com.uzuu.letplay.domain.usecase.room.GetCalendarLinkUseCase
import com.uzuu.letplay.domain.usecase.room.GetMyRoomsUseCase
import com.uzuu.letplay.domain.usecase.room.GetRoomCollaborationUseCase
import com.uzuu.letplay.domain.usecase.room.GetRoomUseCase
import com.uzuu.letplay.domain.usecase.room.JoinRoomUseCase
import com.uzuu.letplay.domain.usecase.room.LeaveRoomUseCase
import com.uzuu.letplay.domain.usecase.room.PreviewRoomUseCase
import com.uzuu.letplay.domain.usecase.room.RegisterPushSubscriptionUseCase
import com.uzuu.letplay.domain.usecase.room.RemoveRoomMemberUseCase
import com.uzuu.letplay.domain.usecase.room.ReopenRoomUseCase
import com.uzuu.letplay.domain.usecase.room.SaveCalendarLinkUseCase
import com.uzuu.letplay.domain.usecase.room.SelectAvailabilitySlotUseCase
import com.uzuu.letplay.domain.usecase.room.SetMyProposalVoteUseCase
import com.uzuu.letplay.domain.usecase.room.ToggleProposalVoteUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateAttendanceUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateAvailabilityOptionsUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateItineraryUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateMeetupPointUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateMyAvailabilityUseCase
import com.uzuu.letplay.domain.usecase.room.UpdatePreferencesUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateProposalCompletionUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateProposalUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateRideUseCase
import com.uzuu.letplay.domain.usecase.room.UpdateRoomPlanUseCase
import com.uzuu.letplay.domain.usecase.room.WatchRoomEventsUseCase
import com.uzuu.letplay.shared.dispatcher.DispatcherProvider
import com.uzuu.letplay.shared.logging.AppLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object KeoRoomUseCaseModule {

    @Provides
    fun provideCreateRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): CreateRoomUseCase = CreateRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetAccountRoomsUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetAccountRoomsUseCase = GetAccountRoomsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMyRoomsUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMyRoomsUseCase = GetMyRoomsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun providePreviewRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): PreviewRoomUseCase = PreviewRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideJoinRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): JoinRoomUseCase = JoinRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetRoomUseCase = GetRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideClaimRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): ClaimRoomUseCase = ClaimRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideLeaveRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): LeaveRoomUseCase = LeaveRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideRemoveRoomMemberUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): RemoveRoomMemberUseCase = RemoveRoomMemberUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideEndRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): EndRoomUseCase = EndRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideReopenRoomUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): ReopenRoomUseCase = ReopenRoomUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideWatchRoomEventsUseCase(
        repository: RoomMembershipRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): WatchRoomEventsUseCase = WatchRoomEventsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideCreateProposalUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): CreateProposalUseCase = CreateProposalUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateProposalUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateProposalUseCase = UpdateProposalUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideDeleteProposalUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): DeleteProposalUseCase = DeleteProposalUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSetMyProposalVoteUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SetMyProposalVoteUseCase = SetMyProposalVoteUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideToggleProposalVoteUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): ToggleProposalVoteUseCase = ToggleProposalVoteUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAddProposalCommentUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AddProposalCommentUseCase = AddProposalCommentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideChangeRoomPhaseUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): ChangeRoomPhaseUseCase = ChangeRoomPhaseUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateItineraryUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateItineraryUseCase = UpdateItineraryUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateProposalCompletionUseCase(
        repository: RoomProposalRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateProposalCompletionUseCase = UpdateProposalCompletionUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateAvailabilityOptionsUseCase(
        repository: RoomAvailabilityRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateAvailabilityOptionsUseCase = UpdateAvailabilityOptionsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAddAvailabilitySlotsUseCase(
        repository: RoomAvailabilityRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AddAvailabilitySlotsUseCase = AddAvailabilitySlotsUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateMyAvailabilityUseCase(
        repository: RoomAvailabilityRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateMyAvailabilityUseCase = UpdateMyAvailabilityUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideAddAvailabilityCommentUseCase(
        repository: RoomAvailabilityRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): AddAvailabilityCommentUseCase = AddAvailabilityCommentUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSelectAvailabilitySlotUseCase(
        repository: RoomAvailabilityRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SelectAvailabilitySlotUseCase = SelectAvailabilitySlotUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetRoomCollaborationUseCase(
        repository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetRoomCollaborationUseCase = GetRoomCollaborationUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateRoomPlanUseCase(
        repository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateRoomPlanUseCase = UpdateRoomPlanUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateAttendanceUseCase(
        repository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateAttendanceUseCase = UpdateAttendanceUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateMeetupPointUseCase(
        repository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateMeetupPointUseCase = UpdateMeetupPointUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdatePreferencesUseCase(
        repository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdatePreferencesUseCase = UpdatePreferencesUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateRideUseCase(
        repository: RoomCollaborationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateRideUseCase = UpdateRideUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetCalendarLinkUseCase(
        repository: RoomIntegrationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetCalendarLinkUseCase = GetCalendarLinkUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideSaveCalendarLinkUseCase(
        repository: RoomIntegrationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): SaveCalendarLinkUseCase = SaveCalendarLinkUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideRegisterPushSubscriptionUseCase(
        repository: RoomIntegrationRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): RegisterPushSubscriptionUseCase = RegisterPushSubscriptionUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetRoomExpensesUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetRoomExpensesUseCase = GetRoomExpensesUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideGetMyExpensesUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): GetMyExpensesUseCase = GetMyExpensesUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideCreateExpenseUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): CreateExpenseUseCase = CreateExpenseUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateExpenseUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateExpenseUseCase = UpdateExpenseUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideDeleteExpenseUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): DeleteExpenseUseCase = DeleteExpenseUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideCreateSettlementUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): CreateSettlementUseCase = CreateSettlementUseCase(repository, dispatchers.io, logger, errorMapper)

    @Provides
    fun provideUpdateSettlementStatusUseCase(
        repository: RoomExpenseRepository,
        dispatchers: DispatcherProvider,
        logger: AppLogger,
        errorMapper: KeoErrorMapper
    ): UpdateSettlementStatusUseCase = UpdateSettlementStatusUseCase(repository, dispatchers.io, logger, errorMapper)
}
