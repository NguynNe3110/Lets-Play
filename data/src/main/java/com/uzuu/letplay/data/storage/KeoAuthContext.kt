package com.uzuu.letplay.data.keo.storage

import com.uzuu.letplay.shared.error.AppException

private const val HTTP_UNAUTHORIZED = 401

/**
 * Resolves account and per-room guest credentials for Kèo API calls,
 * mirroring Flutter's `RoomRepositoryContext`.
 */
class KeoAuthContext(
    private val accountSessionStorage: AccountSessionStorage,
    private val roomTokenStorage: RoomTokenStorage
) {

    suspend fun optionalAccountToken(): String? = accountSessionStorage.getAccessToken()

    suspend fun requireAccountToken(): String = optionalAccountToken() ?: throw AppException.ServerError(
        httpCode = HTTP_UNAUTHORIZED,
        message = "Account authentication required.",
        canRetry = false
    )

    suspend fun roomToken(roomId: String): String {
        val guest = roomTokenStorage.read(roomId)
        if (!guest.isNullOrBlank()) {
            return guest
        }
        return requireAccountToken()
    }

    /**
     * Resolves a unified identity token in priority order:
     * 1. Guest token for [preferredRoomId]
     * 2. Active account session token
     * 3. Any stored guest room token
     */
    suspend fun optionalUnifiedToken(preferredRoomId: String? = null): String? {
        val preferred = preferredRoomId?.trim()?.takeIf { it.isNotEmpty() }
        if (preferred != null) {
            val preferredGuest = roomTokenStorage.read(preferred)
            if (!preferredGuest.isNullOrBlank()) {
                return preferredGuest
            }
        }
        val account = optionalAccountToken()
        if (!account.isNullOrBlank()) {
            return account
        }
        return roomTokenStorage.readAll().values.firstOrNull { it.isNotBlank() }
    }

    suspend fun requireUnifiedToken(preferredRoomId: String? = null): String =
        optionalUnifiedToken(preferredRoomId = preferredRoomId) ?: throw AppException.ServerError(
            httpCode = HTTP_UNAUTHORIZED,
            message = "Authentication required.",
            canRetry = false
        )

    suspend fun guestToken(roomId: String): String? = roomTokenStorage.read(roomId)

    suspend fun requireGuestToken(roomId: String): String = guestToken(roomId) ?: throw AppException.ServerError(
        httpCode = HTTP_UNAUTHORIZED,
        message = "Guest room token required.",
        canRetry = false
    )

    suspend fun allGuestTokens(): List<String> = roomTokenStorage.readAll().values
        .map(String::trim)
        .filter(String::isNotEmpty)
        .distinct()

    suspend fun guestTokensCsvHeader(): String? = allGuestTokens()
        .takeIf(List<String>::isNotEmpty)
        ?.joinToString(",")

    suspend fun saveIssuedRoomToken(roomId: String, accessToken: String?, requireGuestToken: Boolean) {
        val cleanRoomId = requireValidId(roomId)
        val cleanToken = accessToken?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanToken != null) {
            roomTokenStorage.write(cleanRoomId, cleanToken)
            return
        }
        if (requireGuestToken) {
            val existing = roomTokenStorage.read(cleanRoomId)
            if (existing.isNullOrBlank()) {
                throw AppException.ParseError(message = "Missing issued guest room token.")
            }
        }
    }

    fun requireValidId(id: String?, expectedId: String? = null): String {
        val cleanId = id?.trim()?.takeIf { it.isNotEmpty() }
            ?: throw AppException.ParseError(message = "Missing identifier in server response.")
        if (expectedId != null && cleanId != expectedId) {
            throw AppException.ParseError(message = "Response identifier mismatch.")
        }
        return cleanId
    }

    fun bearerHeader(token: String): String = "Bearer $token"

    fun optionalBearerHeader(token: String?): String? = token?.trim()?.takeIf { it.isNotEmpty() }?.let(::bearerHeader)
}
