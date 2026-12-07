package com.uzuu.letplay.data.keo

import com.uzuu.letplay.data.keo.storage.InMemoryAccountSessionStorage
import com.uzuu.letplay.data.keo.storage.InMemoryAppSettingsStorage
import com.uzuu.letplay.data.keo.storage.InMemoryRoomTokenStorage
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AppSettings
import com.uzuu.letplay.shared.error.AppException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class KeoStorageAndAuthContextTest {

    private val fixedClock = Clock.fixed(Instant.parse("2026-12-07T10:00:00Z"), ZoneOffset.UTC)

    @Test
    fun accountSessionStorageClearsExpiredSessions() = runTest {
        val expiredSession = AccountSession(
            accessToken = "expired-tok",
            expiresAt = "2026-12-07T09:59:59Z",
            account = Account(id = "acc-1", email = "a@b.test", displayName = "Alice")
        )
        val storage = InMemoryAccountSessionStorage(initialSession = expiredSession, clock = fixedClock)
        assertNull(storage.getSession())
        assertNull(storage.getAccessToken())

        val validSession = expiredSession.copy(
            accessToken = "valid-tok",
            expiresAt = "2026-12-08T10:00:00Z"
        )
        storage.saveSession(validSession)
        assertEquals("valid-tok", storage.getAccessToken())

        storage.updateAccount(Account(id = "acc-1", email = "a@b.test", displayName = "Alice Updated", userCode = "123456"))
        assertEquals("123456", storage.getSession()?.account?.userCode)
    }

    @Test
    fun roomTokenStorageAndAuthContextResolveCredentialsInPriorityOrder() = runTest {
        val accountStorage = InMemoryAccountSessionStorage(clock = fixedClock)
        val roomStorage = InMemoryRoomTokenStorage()
        val authContext = KeoAuthContext(accountStorage, roomStorage)

        assertFailsWith<AppException.ServerError> {
            authContext.requireUnifiedToken()
        }.also { assertEquals(401, it.httpCode) }

        roomStorage.write("room-1", "guest-room-1")
        roomStorage.write("room-2", "guest-room-2")
        assertEquals("guest-room-1", authContext.requireUnifiedToken(preferredRoomId = "room-1"))
        assertEquals("guest-room-1", authContext.requireUnifiedToken())
        assertEquals("guest-room-1,guest-room-2", authContext.guestTokensCsvHeader())

        accountStorage.saveSession(
            AccountSession(
                accessToken = "acc-tok",
                expiresAt = "2026-12-09T10:00:00Z",
                account = Account(id = "acc-1")
            )
        )
        // Preferred guest token takes precedence over account token; otherwise account token beats arbitrary guest tokens.
        assertEquals("guest-room-2", authContext.requireUnifiedToken(preferredRoomId = "room-2"))
        assertEquals("acc-tok", authContext.requireUnifiedToken(preferredRoomId = "room-unknown"))
        assertEquals("guest-room-1", authContext.roomToken("room-1"))
        assertEquals("acc-tok", authContext.roomToken("room-other"))
    }

    @Test
    fun saveIssuedRoomTokenRequiresGuestTokenWhenUnauthenticated() = runTest {
        val accountStorage = InMemoryAccountSessionStorage(clock = fixedClock)
        val roomStorage = InMemoryRoomTokenStorage()
        val authContext = KeoAuthContext(accountStorage, roomStorage)

        assertFailsWith<AppException.ParseError> {
            authContext.saveIssuedRoomToken(roomId = "room-1", accessToken = null, requireGuestToken = true)
        }

        authContext.saveIssuedRoomToken(roomId = "room-1", accessToken = "guest-secret", requireGuestToken = true)
        assertEquals("guest-secret", roomStorage.read("room-1"))

        // If already stored, a subsequent null accessToken when account is absent succeeds.
        authContext.saveIssuedRoomToken(roomId = "room-1", accessToken = null, requireGuestToken = true)
    }

    @Test
    fun appSettingsStorageClearUserSettingsPreservesDevicePreferences() = runTest {
        val storage = InMemoryAppSettingsStorage(
            AppSettings(
                isLoggedIn = true,
                isFirstLaunchApp = false,
                isFirstLogin = false,
                isDarkMode = true,
                language = AppLanguage.VI
            )
        )
        storage.clearUserSettings()
        val updated = storage.getSettings()
        assertEquals(false, updated.isLoggedIn)
        assertEquals(true, updated.isFirstLogin)
        assertEquals(false, updated.isFirstLaunchApp)
        assertEquals(true, updated.isDarkMode)
        assertEquals(AppLanguage.VI, updated.language)
    }
}
