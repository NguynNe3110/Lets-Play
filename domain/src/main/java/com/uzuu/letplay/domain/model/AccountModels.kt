package com.uzuu.letplay.domain.model

data class Account(val id: String = "", val email: String = "", val displayName: String = "", val userCode: String = "")

data class AccountSession(val accessToken: String = "", val expiresAt: String? = null, val account: Account = Account()) {
    override fun toString(): String = "AccountSession(expiresAt=$expiresAt, account=$account)"
}

data class PublicConfig(val vapidPublicKey: String? = null, val googleClientId: String? = null)

data class SystemHealth(val status: String = "", val database: Boolean = false)

data class CronPing(val status: String = "", val source: String = "", val lastPingAt: String? = null, val pingCount: Long = 0L)

data class AppSettings(
    val isLoggedIn: Boolean = false,
    val isFirstLaunchApp: Boolean = true,
    val isFirstLogin: Boolean = true,
    val isDarkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.EN
)
