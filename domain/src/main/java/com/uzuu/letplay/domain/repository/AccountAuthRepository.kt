package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth
import com.uzuu.letplay.shared.result.Result

interface AccountAuthRepository {
    suspend fun getPublicConfig(): Result<PublicConfig>
    suspend fun getSystemHealth(): Result<SystemHealth>
    suspend fun login(email: String, password: String): Result<AccountSession>
    suspend fun register(displayName: String, email: String, password: String): Result<AccountSession>
    suspend fun loginWithGoogle(credential: String): Result<AccountSession>
    suspend fun logout(): Result<Unit>
    suspend fun getCurrentAccount(): Result<Account?>
}
