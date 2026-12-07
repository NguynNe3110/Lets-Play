package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.AccountDto
import com.uzuu.letplay.data.keo.dto.AuthResponseDto
import com.uzuu.letplay.data.keo.dto.CronPingDto
import com.uzuu.letplay.data.keo.dto.GoogleLoginDto
import com.uzuu.letplay.data.keo.dto.LoginDto
import com.uzuu.letplay.data.keo.dto.PublicConfigDto
import com.uzuu.letplay.data.keo.dto.RegisterDto
import com.uzuu.letplay.data.keo.dto.SystemHealthDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface KeoAuthApi {

    @GET("api/system/public-config")
    suspend fun getPublicConfig(): Response<PublicConfigDto>

    @GET("api/system/health")
    suspend fun getSystemHealth(): Response<SystemHealthDto>

    @GET("api/system/cron-ping")
    suspend fun cronPing(): Response<CronPingDto>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginDto): Response<AuthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterDto): Response<AuthResponseDto>

    @POST("api/auth/google")
    suspend fun loginWithGoogle(@Body body: GoogleLoginDto): Response<AuthResponseDto>

    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") authorization: String): Response<Unit>

    @GET("api/auth/me")
    suspend fun getMe(@Header("Authorization") authorization: String): Response<AccountDto>
}
