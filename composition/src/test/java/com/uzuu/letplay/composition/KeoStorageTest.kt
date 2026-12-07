package com.uzuu.letplay.composition

import android.app.Application
import android.content.Context
import com.google.gson.Gson
import com.uzuu.letplay.composition.keo.storage.EncryptedAccountSessionStorage
import com.uzuu.letplay.composition.keo.storage.EncryptedRoomTokenStorage
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class KeoStorageTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-07T10:00:00Z"), ZoneId.of("UTC"))
    private val session = AccountSession(
        accessToken = "test-account-token",
        expiresAt = "2026-12-08T10:00:00Z",
        account = Account(id = "account-1", email = "user@example.test", displayName = "Test")
    )

    private fun preferences(name: String) = RuntimeEnvironment.getApplication()
        .getSharedPreferences(name, Context.MODE_PRIVATE)

    @Test
    fun accountSessionSurvivesRecreationAndLogoutRemovesPersistedCredentials() = runTest {
        val prefs = preferences("account-round-trip")
        val dispatcher = StandardTestDispatcher(testScheduler)
        val first = EncryptedAccountSessionStorage(Gson(), dispatcher, clock) { prefs }
        first.saveSession(session)

        val recreated = EncryptedAccountSessionStorage(Gson(), dispatcher, clock) { prefs }
        assertEquals(session, recreated.observeSession().first())
        val updated = session.account.copy(displayName = "Updated")
        recreated.updateAccount(updated)
        val afterUpdate = EncryptedAccountSessionStorage(Gson(), dispatcher, clock) { prefs }
        assertEquals(updated, afterUpdate.getSession()?.account)

        afterUpdate.clearSession()
        val afterLogout = EncryptedAccountSessionStorage(Gson(), dispatcher, clock) { prefs }
        assertNull(afterLogout.getAccessToken())
        assertNull(afterLogout.observeSession().first())
        assertTrue(prefs.all.isEmpty())
    }

    @Test
    fun sessionExpiresAtExactBoundaryAndIsRemovedFromDisk() = runTest {
        val prefs = preferences("account-expiration")
        val dispatcher = StandardTestDispatcher(testScheduler)
        EncryptedAccountSessionStorage(Gson(), dispatcher, clock) { prefs }.saveSession(session)

        val expiredClock = Clock.fixed(Instant.parse(session.expiresAt), ZoneId.of("UTC"))
        val expired = EncryptedAccountSessionStorage(Gson(), dispatcher, expiredClock) { prefs }
        assertNull(expired.observeSession().first())
        assertNull(expired.getAccessToken())
        assertTrue(prefs.all.isEmpty())
    }

    @Test
    fun invalidSessionJsonIsDiscardedDuringRestore() = runTest {
        val prefs = preferences("account-corruption")
        assertTrue(prefs.edit().putString("keo_account_session", "{invalid-json").commit())
        val storage = EncryptedAccountSessionStorage(Gson(), StandardTestDispatcher(testScheduler), clock) { prefs }

        assertNull(storage.getSession())
        assertTrue(prefs.all.isEmpty())
    }

    @Test
    fun guestTokensRemainSeparateAcrossRoomsAndSurviveRecreation() = runTest {
        val prefs = preferences("room-round-trip")
        val dispatcher = StandardTestDispatcher(testScheduler)
        val first = EncryptedRoomTokenStorage(Gson(), dispatcher) { prefs }
        first.write("room-1", "guest-1")
        first.write("room-2", "guest-2")

        val recreated = EncryptedRoomTokenStorage(Gson(), dispatcher) { prefs }
        assertEquals(mapOf("room-1" to "guest-1", "room-2" to "guest-2"), recreated.readAll())
        recreated.remove("room-1")
        val afterRemove = EncryptedRoomTokenStorage(Gson(), dispatcher) { prefs }
        assertNull(afterRemove.read("room-1"))
        assertEquals("guest-2", afterRemove.read("room-2"))

        afterRemove.clear()
        assertTrue(EncryptedRoomTokenStorage(Gson(), dispatcher) { prefs }.readAll().isEmpty())
        assertTrue(prefs.all.isEmpty())
    }

    @Test
    fun nullTokenInStoredJsonDoesNotPreventOtherRoomsFromRestoring() = runTest {
        val prefs = preferences("room-corruption")
        assertTrue(prefs.edit().putString("keo_room_tokens", """{"room-1":null,"room-2":"guest-2"}""").commit())
        val storage = EncryptedRoomTokenStorage(Gson(), StandardTestDispatcher(testScheduler)) { prefs }

        assertNull(storage.read("room-1"))
        assertEquals(mapOf("room-2" to "guest-2"), storage.readAll())
    }
}
