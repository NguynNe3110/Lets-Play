package com.uzuu.letplay.di

import com.uzuu.letplay.MainApplication
import com.uzuu.letplay.config.AppConfig
import com.uzuu.letplay.shared.result.Result
import dagger.hilt.android.EntryPointAccessors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = MainApplication::class)
class KeoDiGraphTest {
    @Test
    fun keoGraphResolvesRepositoriesAndUseCasesWithRuntimeConfiguration() = runTest {
        val app = RuntimeEnvironment.getApplication() as MainApplication
        val repositories = EntryPointAccessors.fromApplication(app, KeoEntryPoint::class.java)
        val useCases = EntryPointAccessors.fromApplication(app, KeoUseCaseEntryPoint::class.java)
        val config = AppConfig.fromBuildConfig()

        assertEquals(config.letsPlayApiBaseUrl, repositories.keoBaseUrl())
        assertEquals(config.googleServerClientId, repositories.googleServerClientId())
        assertSame(repositories.accountAuthRepository(), repositories.accountAuthRepository())
        assertSame(repositories.roomMembershipRepository(), repositories.roomMembershipRepository())
        assertSame(repositories.appPreferencesRepository(), repositories.appPreferencesRepository())
        assertNotNull(repositories.roomProposalRepository())
        assertNotNull(repositories.roomAvailabilityRepository())
        assertNotNull(repositories.roomCollaborationRepository())
        assertNotNull(repositories.roomExpenseRepository())
        assertNotNull(repositories.roomIntegrationRepository())
        assertNotNull(repositories.momentRepository())
        assertNotNull(repositories.photoRepository())
        assertNotNull(repositories.socialRepository())

        assertNotNull(useCases.accountLoginUseCase())
        assertNotNull(useCases.getPublicConfigUseCase())
        assertNotNull(useCases.createRoomUseCase())
        assertNotNull(useCases.watchRoomEventsUseCase())
        assertNotNull(useCases.getRoomCollaborationUseCase())
        assertNotNull(useCases.getRoomExpensesUseCase())
        assertNotNull(useCases.getRoomAlbumUseCase())
        assertNotNull(useCases.getCameraHomeDataUseCase())
        assertNotNull(useCases.getAggregatedNotificationsUseCase())
        assertNotNull(useCases.getFriendsOverviewUseCase())
        assertNotNull(useCases.getConversationsUseCase())

        // Reading local settings exercises the Android storage binding without contacting a backend.
        assertIs<Result.Success<*>>(useCases.loadInitialRouteUseCase()())
    }
}
