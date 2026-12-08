package com.uzuu.letplay.composition.network

import com.google.gson.Gson
import com.uzuu.letplay.composition.config.NetworkConfig
import com.uzuu.letplay.data.api.JsonPlaceholderService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule { // cấu hình cơ bản

    @Provides @Singleton
    fun gson(): Gson = Gson() // tạo gson

    @Provides @Singleton
    fun httpClient(): OkHttpClient = OkHttpClient.Builder() // tạo httpClient cơ bản
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton
    fun retrofit(client: OkHttpClient, gson: Gson, config: NetworkConfig): Retrofit = Retrofit.Builder() // tạo retrofit mặc định
        .baseUrl(config.apiBaseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
}
