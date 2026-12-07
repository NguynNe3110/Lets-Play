// Corrupt JSON payloads in local storage are safely discarded as an empty token map.
@file:Suppress("TooGenericExceptionCaught")

package com.uzuu.letplay.composition.keo.storage

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.uzuu.letplay.data.keo.storage.RoomTokenStorage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Android persistent [RoomTokenStorage] backed by [SharedPreferences] (encrypted in production)
 * for per-room guest access tokens.
 */
class EncryptedRoomTokenStorage(
    private val gson: Gson,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val prefsProvider: () -> SharedPreferences
) : RoomTokenStorage {

    private val mutex = Mutex()
    private val tokens = LinkedHashMap<String, String>()
    private var hydrated = false
    private val prefs: SharedPreferences by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { prefsProvider() }

    override suspend fun read(roomId: String): String? = mutex.withLock {
        hydrateLocked()
        tokens[roomId.trim()]?.takeIf { it.isNotEmpty() }
    }

    override suspend fun write(roomId: String, token: String) {
        val cleanRoomId = roomId.trim()
        val cleanToken = token.trim()
        if (cleanRoomId.isEmpty() || cleanToken.isEmpty()) return
        mutex.withLock {
            hydrateLocked()
            tokens[cleanRoomId] = cleanToken
            persistLocked()
        }
    }

    override suspend fun remove(roomId: String) {
        val cleanRoomId = roomId.trim()
        if (cleanRoomId.isEmpty()) return
        mutex.withLock {
            hydrateLocked()
            if (tokens.remove(cleanRoomId) != null) {
                persistLocked()
            }
        }
    }

    override suspend fun readAll(): Map<String, String> = mutex.withLock {
        hydrateLocked()
        tokens.toMap()
    }

    override suspend fun clear() {
        mutex.withLock {
            hydrated = true
            tokens.clear()
            withContext(ioDispatcher) {
                prefs.edit().remove(KEY_ROOM_TOKENS).commit()
            }
        }
    }

    private suspend fun hydrateLocked() {
        if (hydrated) return
        val loaded = withContext(ioDispatcher) {
            readMapFromPrefs()
        }
        tokens.clear()
        loaded.forEach { (roomId, token) ->
            val cleanRoomId = roomId.trim()
            val cleanToken = token.trim()
            if (cleanRoomId.isNotEmpty() && cleanToken.isNotEmpty()) {
                tokens[cleanRoomId] = cleanToken
            }
        }
        hydrated = true
    }

    private fun readMapFromPrefs(): Map<String, String> {
        val raw = prefs.getString(KEY_ROOM_TOKENS, null)?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyMap()
        return try {
            val type = object : TypeToken<Map<String, String?>>() {}.type
            gson.fromJson<Map<String, String?>>(raw, type).orEmpty()
                .mapNotNull { (roomId, token) -> token?.let { roomId to it } }
                .toMap()
        } catch (_: RuntimeException) {
            prefs.edit().remove(KEY_ROOM_TOKENS).apply()
            emptyMap()
        }
    }

    private suspend fun persistLocked() {
        val snapshot = tokens.toMap()
        withContext(ioDispatcher) {
            val editor = prefs.edit()
            if (snapshot.isEmpty()) {
                editor.remove(KEY_ROOM_TOKENS)
            } else {
                editor.putString(KEY_ROOM_TOKENS, gson.toJson(snapshot))
            }
            editor.commit()
        }
    }

    companion object {
        const val PREFS_FILE_NAME = "keo_secure_room_tokens_prefs"
        private const val KEY_ROOM_TOKENS = "keo_room_tokens"
    }
}
