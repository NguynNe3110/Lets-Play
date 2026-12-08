package com.uzuu.letplay.data.keo.storage

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * SPI for persisting per-room guest access tokens issued on room create/join.
 */
interface RoomTokenStorage {
    suspend fun read(roomId: String): String?
    suspend fun write(roomId: String, token: String)
    suspend fun remove(roomId: String)
    suspend fun readAll(): Map<String, String>
    suspend fun clear()
}

/**
 * Thread-safe in-memory [RoomTokenStorage].
 */
class InMemoryRoomTokenStorage(initialTokens: Map<String, String> = emptyMap()) : RoomTokenStorage {

    private val mutex = Mutex()
    private val tokens = LinkedHashMap<String, String>().apply {
        initialTokens.forEach { (roomId, token) ->
            val cleanRoomId = roomId.trim()
            val cleanToken = token.trim()
            if (cleanRoomId.isNotEmpty() && cleanToken.isNotEmpty()) {
                put(cleanRoomId, cleanToken)
            }
        }
    }

    override suspend fun read(roomId: String): String? = mutex.withLock {
        tokens[roomId.trim()]?.takeIf { it.isNotEmpty() }
    }

    override suspend fun write(roomId: String, token: String) {
        val cleanRoomId = roomId.trim()
        val cleanToken = token.trim()
        if (cleanRoomId.isEmpty() || cleanToken.isEmpty()) return
        mutex.withLock {
            tokens[cleanRoomId] = cleanToken
        }
    }

    override suspend fun remove(roomId: String) {
        mutex.withLock {
            tokens.remove(roomId.trim())
        }
    }

    override suspend fun readAll(): Map<String, String> = mutex.withLock {
        tokens.toMap()
    }

    override suspend fun clear() {
        mutex.withLock {
            tokens.clear()
        }
    }
}
