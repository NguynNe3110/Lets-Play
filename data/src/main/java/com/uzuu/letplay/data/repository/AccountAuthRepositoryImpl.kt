package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoAuthApi
import com.uzuu.letplay.data.keo.dto.GoogleLoginDto
import com.uzuu.letplay.data.keo.dto.LoginDto
import com.uzuu.letplay.data.keo.dto.RegisterDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoAuthMapper
import com.uzuu.letplay.data.keo.storage.AccountSessionStorage
import com.uzuu.letplay.data.keo.storage.AppSettingsStorage
import com.uzuu.letplay.data.keo.storage.InMemoryAppSettingsStorage
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class AccountAuthRepositoryImpl(
    private val authApi: KeoAuthApi,
    private val accountSessionStorage: AccountSessionStorage,
    private val appSettingsStorage: AppSettingsStorage = InMemoryAppSettingsStorage(),
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : AccountAuthRepository {

    override suspend fun getPublicConfig(): Result<PublicConfig> = executeKeoCall(errorMapper, logger, "getPublicConfig") {
        val dto = authApi.getPublicConfig().requireBody("GET /api/system/public-config")
        KeoAuthMapper.mapPublicConfig(dto)
    }

    override suspend fun getSystemHealth(): Result<SystemHealth> = executeKeoCall(errorMapper, logger, "getSystemHealth") {
        val dto = authApi.getSystemHealth().requireBody("GET /api/system/health")
        KeoAuthMapper.mapSystemHealth(dto)
    }

    override suspend fun login(email: String, password: String): Result<AccountSession> = executeKeoCall(errorMapper, logger, "login") {
        val dto = authApi.login(LoginDto(email = email, password = password))
            .requireBody("POST /api/auth/login")
        saveSession(KeoAuthMapper.mapAuthSession(dto))
    }

    override suspend fun register(displayName: String, email: String, password: String): Result<AccountSession> =
        executeKeoCall(errorMapper, logger, "register") {
            val dto = authApi.register(RegisterDto(displayName = displayName, email = email, password = password))
                .requireBody("POST /api/auth/register")
            saveSession(KeoAuthMapper.mapAuthSession(dto))
        }

    override suspend fun loginWithGoogle(credential: String): Result<AccountSession> =
        executeKeoCall(errorMapper, logger, "loginWithGoogle") {
            val dto = authApi.loginWithGoogle(GoogleLoginDto(credential = credential))
                .requireBody("POST /api/auth/google")
            saveSession(KeoAuthMapper.mapAuthSession(dto))
        }

    override suspend fun logout(): Result<Unit> = executeKeoCall(errorMapper, logger, "logout") {
        try {
            val token = accountSessionStorage.getAccessToken()
            if (!token.isNullOrBlank()) {
                authApi.logout("Bearer $token").requireSuccess()
            }
        } finally {
            accountSessionStorage.clearSession()
            appSettingsStorage.updateSettings { it.copy(isLoggedIn = false) }
        }
    }

    override suspend fun getCurrentAccount(): Result<Account?> = executeKeoCall(errorMapper, logger, "getCurrentAccount") {
        val token = accountSessionStorage.getAccessToken() ?: return@executeKeoCall null
        val dto = authApi.getMe("Bearer $token").requireBody("GET /api/auth/me")
        val account = KeoAuthMapper.mapAccount(dto)
        accountSessionStorage.updateAccount(account)
        account
    }

    private suspend fun saveSession(session: AccountSession): AccountSession {
        accountSessionStorage.saveSession(session)
        appSettingsStorage.updateSettings { it.copy(isLoggedIn = true) }
        return session
    }
}
