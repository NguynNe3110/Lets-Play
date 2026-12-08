package com.uzuu.letplay.composition.keo

import com.google.gson.Gson
import com.uzuu.letplay.data.api.base.ApiErrorParser
import com.uzuu.letplay.data.keo.api.KeoApiService
import com.uzuu.letplay.data.keo.api.KeoAuthApi
import com.uzuu.letplay.data.keo.api.KeoChatApi
import com.uzuu.letplay.data.keo.api.KeoFriendsApi
import com.uzuu.letplay.data.keo.api.KeoMomentApi
import com.uzuu.letplay.data.keo.api.KeoPhotoAlbumApi
import com.uzuu.letplay.data.keo.api.KeoRoomCollaborationApi
import com.uzuu.letplay.data.keo.api.KeoRoomExpenseApi
import com.uzuu.letplay.data.keo.api.KeoRoomMembershipApi
import com.uzuu.letplay.data.keo.api.KeoRoomPlanningApi
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.mapper.KeoMomentMapper
import com.uzuu.letplay.data.keo.mapper.KeoSocialMapper
import com.uzuu.letplay.data.keo.mapper.MediaUrlResolver
import com.uzuu.letplay.data.keo.sse.RoomSseClient
import com.uzuu.letplay.shared.dispatcher.DispatcherProvider
import com.uzuu.letplay.shared.logging.AppLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val KEO_HTTP_TIMEOUT_SECONDS = 30L

/**
 * Hilt wiring for Kèo Retrofit APIs, SSE client, mappers, and error handling.
 * Intentionally omits HTTP body/header logging interceptors so bearer/guest tokens are never logged.
 */
@Module
@InstallIn(SingletonComponent::class)
object KeoNetworkModule {

    @Provides
    @Singleton
    @KeoHttpClient
    fun provideKeoHttpClient(baseClient: OkHttpClient): OkHttpClient = baseClient.newBuilder()
        .connectTimeout(KEO_HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(KEO_HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(KEO_HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    @KeoRetrofit
    fun provideKeoRetrofit(@KeoHttpClient client: OkHttpClient, gson: Gson, @KeoBaseUrl baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides
    @Singleton
    fun provideKeoApiService(@KeoRetrofit retrofit: Retrofit): KeoApiService = KeoApiService.create(retrofit)

    @Provides
    @Singleton
    fun provideKeoAuthApi(apiService: KeoApiService): KeoAuthApi = apiService.auth

    @Provides
    @Singleton
    fun provideKeoRoomMembershipApi(apiService: KeoApiService): KeoRoomMembershipApi = apiService.roomMembership

    @Provides
    @Singleton
    fun provideKeoRoomPlanningApi(apiService: KeoApiService): KeoRoomPlanningApi = apiService.roomPlanning

    @Provides
    @Singleton
    fun provideKeoRoomCollaborationApi(apiService: KeoApiService): KeoRoomCollaborationApi = apiService.roomCollaboration

    @Provides
    @Singleton
    fun provideKeoRoomExpenseApi(apiService: KeoApiService): KeoRoomExpenseApi = apiService.roomExpense

    @Provides
    @Singleton
    fun provideKeoMomentApi(apiService: KeoApiService): KeoMomentApi = apiService.moment

    @Provides
    @Singleton
    fun provideKeoPhotoAlbumApi(apiService: KeoApiService): KeoPhotoAlbumApi = apiService.photoAlbum

    @Provides
    @Singleton
    fun provideKeoFriendsApi(apiService: KeoApiService): KeoFriendsApi = apiService.friends

    @Provides
    @Singleton
    fun provideKeoChatApi(apiService: KeoApiService): KeoChatApi = apiService.chat

    @Provides
    @Singleton
    fun provideMediaUrlResolver(@KeoBaseUrl baseUrl: String): MediaUrlResolver = MediaUrlResolver(baseUrl)

    @Provides
    @Singleton
    fun provideKeoErrorMapper(errorParser: ApiErrorParser): KeoErrorMapper = KeoErrorMapper(errorParser)

    @Provides
    @Singleton
    fun provideKeoMomentMapper(urlResolver: MediaUrlResolver): KeoMomentMapper = KeoMomentMapper(urlResolver)

    @Provides
    @Singleton
    fun provideKeoSocialMapper(urlResolver: MediaUrlResolver, momentMapper: KeoMomentMapper): KeoSocialMapper =
        KeoSocialMapper(urlResolver, momentMapper)

    @Provides
    @Singleton
    fun provideRoomSseClient(
        @KeoHttpClient client: OkHttpClient,
        @KeoBaseUrl baseUrl: String,
        gson: Gson,
        logger: AppLogger,
        dispatchers: DispatcherProvider
    ): RoomSseClient = RoomSseClient(
        okHttpClient = client,
        baseUrl = baseUrl,
        gson = gson,
        logger = logger,
        ioDispatcher = dispatchers.io
    )
}
