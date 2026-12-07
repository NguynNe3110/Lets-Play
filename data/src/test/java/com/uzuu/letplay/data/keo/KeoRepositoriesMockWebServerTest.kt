package com.uzuu.letplay.data.keo

import com.google.gson.Gson
import com.uzuu.letplay.data.keo.api.KeoApiService
import com.uzuu.letplay.data.keo.mapper.KeoMomentMapper
import com.uzuu.letplay.data.keo.mapper.KeoSocialMapper
import com.uzuu.letplay.data.keo.mapper.MediaUrlResolver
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
import com.uzuu.letplay.data.keo.storage.InMemoryAccountSessionStorage
import com.uzuu.letplay.data.keo.storage.InMemoryAppSettingsStorage
import com.uzuu.letplay.data.keo.storage.InMemoryRoomTokenStorage
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.AlbumWriteState
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.model.MessageState
import com.uzuu.letplay.domain.model.PersonalAudienceMode
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.model.PlacementKind
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.model.RoomRole
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.model.RoomStatus
import com.uzuu.letplay.shared.result.Result
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class KeoRepositoriesMockWebServerTest {

    private lateinit var server: MockWebServer
    private lateinit var baseUrl: String
    private lateinit var services: KeoApiService
    private lateinit var accountStorage: InMemoryAccountSessionStorage
    private lateinit var roomStorage: InMemoryRoomTokenStorage
    private lateinit var settingsStorage: InMemoryAppSettingsStorage
    private lateinit var authContext: KeoAuthContext
    private lateinit var momentMapper: KeoMomentMapper
    private lateinit var socialMapper: KeoSocialMapper

    @BeforeTest
    fun setUp() {
        server = MockWebServer().apply { start() }
        baseUrl = server.url("/").toString()
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        services = KeoApiService.create(retrofit)
        accountStorage = InMemoryAccountSessionStorage(
            clock = Clock.fixed(Instant.parse("2026-12-07T10:00:00Z"), ZoneOffset.UTC)
        )
        roomStorage = InMemoryRoomTokenStorage()
        settingsStorage = InMemoryAppSettingsStorage()
        authContext = KeoAuthContext(accountStorage, roomStorage)
        val urlResolver = MediaUrlResolver(baseUrl)
        momentMapper = KeoMomentMapper(urlResolver)
        socialMapper = KeoSocialMapper(urlResolver, momentMapper)
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun accountAuthAndPreferencesRepositoriesCoverAuthLifecycle() = runTest {
        val authRepo = AccountAuthRepositoryImpl(services.auth, accountStorage, settingsStorage)
        val prefsRepo = AppPreferencesRepositoryImpl(settingsStorage, accountStorage, roomStorage)

        server.enqueue(json("""{"vapidPublicKey":"","googleClientId":"google-client-id"}"""))
        val config = assertIs<Result.Success<*>>(authRepo.getPublicConfig()).data
        assertEquals(com.uzuu.letplay.domain.model.PublicConfig(null, "google-client-id"), config)

        server.enqueue(json("""{"status":"UP","database":true}"""))
        val health = assertIs<Result.Success<*>>(authRepo.getSystemHealth()).data
        assertEquals(com.uzuu.letplay.domain.model.SystemHealth("UP", true), health)

        server.enqueue(
            json(
                """{"accessToken":"acc-1","expiresAt":"2030-01-01T00:00:00Z",
                    |"account":{"id":"u1","email":"u@test","displayName":"Lan","userCode":"123456"}}
                """.trimMargin()
            )
        )
        val session = authRepo.login("u@test", "password123")
        assertIs<Result.Success<*>>(session)
        assertEquals(true, (prefsRepo.isLoggedIn() as Result.Success).data)
        assertEquals("123456", accountStorage.getSession()?.account?.userCode)

        server.enqueue(json("""{"id":"u1","email":"u@test","displayName":"Lan Updated","userCode":"123456"}"""))
        val me = (authRepo.getCurrentAccount() as Result.Success).data
        assertEquals("Lan Updated", me?.displayName)

        prefsRepo.saveIsDarkMode(true)
        prefsRepo.saveLanguage(AppLanguage.VI)
        prefsRepo.saveIsFirstLaunchApp(false)
        assertEquals(AppLanguage.VI, prefsRepo.observeSettings().first().language)

        server.enqueue(MockResponse().setResponseCode(200))
        assertIs<Result.Success<Unit>>(authRepo.logout())
        assertEquals(false, (prefsRepo.isLoggedIn() as Result.Success).data)
        assertNull(accountStorage.getSession())

        roomStorage.write("r1", "guest-tok")
        prefsRepo.clearCurrentUserData()
        assertTrue(roomStorage.readAll().isEmpty())
        assertEquals(AppLanguage.VI, (prefsRepo.getLanguage() as Result.Success).data)
    }

    @Test
    fun roomMembershipPlanningAvailabilityCollaborationIntegrationAndExpenseRepositories() = runTest {
        val sseClient = RoomSseClient(OkHttpClient(), baseUrl, Gson())
        val membershipRepo = RoomMembershipRepositoryImpl(services.roomMembership, authContext, sseClient)
        val proposalRepo = RoomProposalRepositoryImpl(services.roomPlanning, authContext)
        val availabilityRepo = RoomAvailabilityRepositoryImpl(services.roomPlanning, authContext)
        val collabRepo = RoomCollaborationRepositoryImpl(services.roomCollaboration, authContext)
        val integrationRepo = RoomIntegrationRepositoryImpl(services.roomCollaboration, authContext)
        val expenseRepo = RoomExpenseRepositoryImpl(services.roomExpense, authContext)

        // Guest createRoom stores accessToken in RoomTokenStorage and strips it from returned Room.
        server.enqueue(json(roomJson(id = "room-1", accessToken = "guest-tok-1")))
        val created = (membershipRepo.createRoom("req-1", "guest-1", "Minh", "Đi Đà Lạt") as Result.Success).data
        assertEquals("room-1", created.id)
        assertNull(created.accessToken)
        assertEquals("guest-tok-1", roomStorage.read("room-1"))

        // getMyRooms sends X-Guest-Tokens CSV.
        server.enqueue(json("""[{"roomId":"room-1","name":"Đi Đà Lạt","phase":"COLLECTING","viewerRole":"HOST","memberCount":1}]"""))
        val myRooms = (membershipRepo.getMyRooms() as Result.Success).data
        assertEquals(1, myRooms.size)
        assertEquals(RoomRole.HOST, myRooms.first().viewerRole)
        // Skip createRoom request, check getMyRooms request.
        server.takeRequest()
        val myRoomsReq = server.takeRequest()
        assertEquals("guest-tok-1", myRoomsReq.getHeader("X-Guest-Tokens"))

        // changeRoomPhase normalizes IDEAS -> COLLECTING.
        server.enqueue(json(roomJson(id = "room-1", phase = "COLLECTING")))
        assertIs<Result.Success<*>>(proposalRepo.changeRoomPhase("room-1", RoomPhase.IDEAS))
        val phaseBody = server.takeRequest().body.readUtf8()
        assertTrue(phaseBody.contains("\"COLLECTING\""))

        // Availability + Collaboration.
        server.enqueue(json(roomJson(id = "room-1")))
        assertIs<Result.Success<*>>(availabilityRepo.selectAvailabilitySlot("room-1", "slot-1"))
        server.takeRequest()

        server.enqueue(json(roomJson(id = "room-1")))
        assertIs<Result.Success<*>>(collabRepo.updateAttendance("room-1", AttendanceStatus.GOING))
        server.takeRequest()

        server.enqueue(
            json(
                """{"attendance":[{"membershipId":"m1","displayName":"Minh","status":"GOING"}],
                    |"preferences":[],"rides":[],"notifications":[],"planHistory":[]}
                """.trimMargin()
            )
        )
        val collab = (collabRepo.getRoomCollaboration("room-1") as Result.Success).data
        assertEquals(AttendanceStatus.GOING, collab.attendance.first().status)
        server.takeRequest()

        // Calendar link 204 -> null, then 200 -> CalendarLink.
        server.enqueue(MockResponse().setResponseCode(204))
        assertNull((integrationRepo.getCalendarLink("room-1") as Result.Success).data)
        server.takeRequest()

        server.enqueue(json("""{"eventId":"cal-evt-1"}"""))
        assertEquals("cal-evt-1", (integrationRepo.getCalendarLink("room-1") as Result.Success).data?.eventId)
        server.takeRequest()

        // Expenses & Settlements.
        server.enqueue(
            json(
                """{"id":"exp-1","title":"Lẩu","totalAmount":200000,
                    |"payers":[{"membershipId":"m1","displayName":"Minh","amount":200000}],
                    |"shares":[{"membershipId":"m1","displayName":"Minh","amount":100000},
                    |{"membershipId":"m2","displayName":"An","amount":100000}]}
                """.trimMargin()
            )
        )
        val createdExpense = (
            expenseRepo.createExpense(
                roomId = "room-1",
                title = "Lẩu",
                totalAmount = 200_000L,
                payers = listOf(RoomExpenseAllocation(membershipId = "m1", amount = 200_000L)),
                shares = listOf(
                    RoomExpenseAllocation(membershipId = "m1", amount = 100_000L),
                    RoomExpenseAllocation(membershipId = "m2", amount = 100_000L)
                )
            ) as Result.Success
            ).data
        assertEquals(200_000L, createdExpense.totalAmount)
        server.takeRequest()

        server.enqueue(
            json(
                """{"expenses":[],"audit":[],"balances":{"members":[],
                    |"suggestedTransfers":[],"settlements":[{"id":"set-1","fromMembershipId":"m2",
                    |"from":"An","toMembershipId":"m1","to":"Minh","amount":100000,"status":"PAID"}]}}
                """.trimMargin()
            )
        )
        val updatedExpenses = (
            expenseRepo.updateSettlementStatus("room-1", "set-1", RoomSettlementStatus.PAID) as Result.Success
            ).data
        assertEquals(RoomSettlementStatus.PAID, updatedExpenses.balances.settlements.first().status)
        server.takeRequest()

        // Claim room requires account token + guest token and sends X-Guest-Token + X-Guest-Access-Token.
        accountStorage.saveSession(
            com.uzuu.letplay.domain.model.AccountSession(
                accessToken = "acc-claim-tok",
                expiresAt = "2030-01-01T00:00:00Z"
            )
        )
        server.enqueue(MockResponse().setResponseCode(200))
        assertIs<Result.Success<Unit>>(membershipRepo.claimRoom("room-1"))
        val claimReq = server.takeRequest()
        assertEquals("Bearer acc-claim-tok", claimReq.getHeader("Authorization"))
        assertEquals("guest-tok-1", claimReq.getHeader("X-Guest-Token"))
        assertEquals("guest-tok-1", claimReq.getHeader("X-Guest-Access-Token"))
    }

    @Test
    fun momentPhotoAndSocialRepositoriesCoverMediaFeedAlbumsFriendsAndChat() = runTest {
        roomStorage.write("room-1", "guest-room-tok")
        val momentRepo = MomentRepositoryImpl(services.moment, services.auth, authContext, momentMapper)
        val photoRepo = PhotoRepositoryImpl(services.photoAlbum, authContext, momentMapper)
        val socialRepo = SocialRepositoryImpl(services.friends, services.chat, authContext, socialMapper)

        // No account token -> getCurrentAccount returns null without hitting network.
        assertNull((momentRepo.getCurrentAccount() as Result.Success).data)

        // Upload media resolves relative URLs against baseUrl.
        server.enqueue(
            json(
                """{"mediaAssetId":"ma-1","url":"/api/media/files/photo.jpg",
                    |"thumbnailUrl":"/api/media/files/thumb.jpg","status":"READY","byteSize":1234,"contentType":"image/jpeg"}
                """.trimMargin()
            )
        )
        val asset = (momentRepo.uploadMedia(byteArrayOf(1, 2, 3), "photo.jpg", "image/jpeg", "room-1") as Result.Success).data
        assertEquals("${baseUrl}api/media/files/photo.jpg", asset.url)
        assertEquals("${baseUrl}api/media/files/thumb.jpg", asset.thumbnailUrl)
        val uploadReq = server.takeRequest()
        assertEquals("Bearer guest-room-tok", uploadReq.getHeader("Authorization"))

        // Publish moment + feed.
        server.enqueue(
            json(
                """{"momentId":"mom-1","revision":1,"placements":[{"id":"pl-1","kind":"PERSONAL","status":"ACTIVE"}]}"""
            )
        )
        val receipt = (
            momentRepo.publishMoment(
                clientMutationId = "mut-1",
                mediaAssetId = "ma-1",
                caption = "Chiều Đà Lạt",
                audienceMode = PersonalAudienceMode.ALL_FRIENDS_SNAPSHOT
            ) as Result.Success
            ).data
        assertEquals(PlacementKind.PERSONAL, receipt.placements.first().kind)
        server.takeRequest()

        server.enqueue(
            json(
                """[{"placementId":"pl-1","momentId":"mom-1","kind":"PERSONAL","url":"/api/media/files/photo.jpg",
                    |"author":{"id":"u1","displayName":"Lan","avatarUrl":"/api/media/files/av.jpg"},
                    |"reactionCount":2,"myReaction":"FIRE","commentCount":1}]
                """.trimMargin()
            )
        )
        val feed = (momentRepo.getPhotoFeed() as Result.Success).data
        assertEquals(PhotoReaction.FIRE, feed.first().myReaction)
        assertEquals("${baseUrl}api/media/files/av.jpg", feed.first().author.avatarUrl)
        server.takeRequest()

        // Room Album.
        server.enqueue(
            json(
                """{"id":"alb-1","roomId":"room-1","policyMode":"WINDOWED","windowHours":24,
                    |"effectiveWriteState":"OPEN","visiblePhotoCount":5,"coverPhotoUrl":"/api/media/files/cov.jpg"}
                """.trimMargin()
            )
        )
        val album = (photoRepo.getRoomAlbum("room-1") as Result.Success).data
        assertEquals(AlbumPolicyMode.WINDOWED, album.policyMode)
        assertEquals(AlbumWriteState.OPEN, album.effectiveWriteState)
        assertEquals("${baseUrl}api/media/files/cov.jpg", album.coverPhotoUrl)
        server.takeRequest()

        // Friends 6-digit userCode endpoints & cancel request.
        server.enqueue(json("""{"accountId":"u1","userCode":"654321","displayName":"Lan"}"""))
        val myCode = (socialRepo.getMyFriendCode() as Result.Success).data
        assertEquals("654321", myCode.userCode)
        server.takeRequest()

        server.enqueue(json("""{"accountId":"u2","userCode":"111222","displayName":"Bình","relationshipStatus":"NONE"}"""))
        val lookup = (socialRepo.lookupUserByCode("111222") as Result.Success).data
        assertEquals("Bình", lookup.displayName)
        assertEquals("111222", server.takeRequest().requestUrl?.queryParameter("userCode"))

        server.enqueue(
            json("""{"id":"fr-1","senderAccountId":"u1","receiverAccountId":"u2","receiverUserCode":"111222","status":"PENDING"}""")
        )
        val sentReq = (socialRepo.sendFriendRequestByCode("111222") as Result.Success).data
        assertEquals("fr-1", sentReq.id)
        server.takeRequest()

        server.enqueue(MockResponse().setResponseCode(204))
        assertIs<Result.Success<Unit>>(socialRepo.cancelFriendRequest("fr-1"))
        val cancelReq = server.takeRequest()
        assertEquals("DELETE", cancelReq.method)
        assertEquals("/api/friends/requests/fr-1", cancelReq.path)

        // Chat & Unread summary.
        server.enqueue(
            json(
                """[{"id":"msg-1","conversationId":"c1","senderId":"u1","senderDisplayName":"Lan",
                    |"text":"Hello","sequence":4,"state":"SENT"}]
                """.trimMargin()
            )
        )
        val messages = (socialRepo.getConversationMessages("c1") as Result.Success).data
        assertEquals(MessageState.SENT, messages.first().state)
        assertEquals(4L, messages.first().sequence)
        server.takeRequest()

        server.enqueue(json("""{"conversationUnreadTotal":3,"notificationUnreadTotal":2}"""))
        val unread = (socialRepo.getUnreadSummary() as Result.Success).data
        assertEquals(3L, unread.conversationUnreadTotal)
        assertEquals(2L, unread.notificationUnreadTotal)
    }

    private fun json(body: String): MockResponse = MockResponse()
        .setHeader("Content-Type", "application/json")
        .setBody(body)

    private fun roomJson(id: String, phase: String = "VOTING", accessToken: String? = null): String {
        val tokenField = accessToken?.let { """"accessToken":"$it",""" }.orEmpty()
        return """{
            "id":"$id",
            "name":"Đi Đà Lạt",
            "inviteCode":"ABC123",
            "phase":"$phase",
            "status":"${RoomStatus.OPEN.serverValue}",
            $tokenField
            "revision":1,
            "memberCount":1
        }
        """.trimIndent()
    }
}
