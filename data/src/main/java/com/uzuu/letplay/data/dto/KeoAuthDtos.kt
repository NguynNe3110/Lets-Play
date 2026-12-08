package com.uzuu.letplay.data.keo.dto

import com.google.gson.annotations.SerializedName

data class PublicConfigDto(
    @SerializedName("vapidPublicKey") val vapidPublicKey: String? = null,
    @SerializedName("googleClientId") val googleClientId: String? = null
)

data class SystemHealthDto(@SerializedName("status") val status: String? = null, @SerializedName("database") val database: Boolean? = null)

data class CronPingDto(
    @SerializedName("status") val status: String? = null,
    @SerializedName("source") val source: String? = null,
    @SerializedName("lastPingAt") val lastPingAt: String? = null,
    @SerializedName("pingCount") val pingCount: Long? = null
)

data class AccountDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("userCode") val userCode: String? = null
)

data class AuthResponseDto(
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("expiresAt") val expiresAt: String? = null,
    @SerializedName("account") val account: AccountDto? = null
) {
    override fun toString(): String = "AuthResponseDto(expiresAt=$expiresAt, account=$account)"
}

data class LoginDto(@SerializedName("email") val email: String, @SerializedName("password") val password: String) {
    override fun toString(): String = "LoginDto(email=[REDACTED], password=[REDACTED])"
}

data class RegisterDto(
    @SerializedName("displayName") val displayName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
) {
    override fun toString(): String = "RegisterDto(displayName=$displayName, email=[REDACTED], password=[REDACTED])"
}

data class GoogleLoginDto(@SerializedName("credential") val credential: String) {
    override fun toString(): String = "GoogleLoginDto(credential=[REDACTED])"
}
