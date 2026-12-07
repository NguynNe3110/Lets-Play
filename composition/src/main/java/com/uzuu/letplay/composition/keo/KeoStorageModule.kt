package com.uzuu.letplay.composition.keo

import android.content.Context
import com.google.gson.Gson
import com.uzuu.letplay.composition.keo.storage.DataStoreAppSettingsStorage
import com.uzuu.letplay.composition.keo.storage.EncryptedAccountSessionStorage
import com.uzuu.letplay.composition.keo.storage.EncryptedRoomTokenStorage
import com.uzuu.letplay.composition.keo.storage.KeoSecurePrefsFactory
import com.uzuu.letplay.composition.keo.storage.keoAppSettingsDataStore
import com.uzuu.letplay.data.keo.storage.AccountSessionStorage
import com.uzuu.letplay.data.keo.storage.AppSettingsStorage
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.data.keo.storage.RoomTokenStorage
import com.uzuu.letplay.shared.dispatcher.DispatcherProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KeoStorageModule {

    @Provides
    @Singleton
    fun provideAccountSessionStorage(
        @ApplicationContext context: Context,
        gson: Gson,
        dispatchers: DispatcherProvider
    ): AccountSessionStorage = EncryptedAccountSessionStorage(
        gson = gson,
        ioDispatcher = dispatchers.io
    ) {
        KeoSecurePrefsFactory.create(context, EncryptedAccountSessionStorage.PREFS_FILE_NAME)
    }

    @Provides
    @Singleton
    fun provideRoomTokenStorage(@ApplicationContext context: Context, gson: Gson, dispatchers: DispatcherProvider): RoomTokenStorage =
        EncryptedRoomTokenStorage(
            gson = gson,
            ioDispatcher = dispatchers.io
        ) {
            KeoSecurePrefsFactory.create(context, EncryptedRoomTokenStorage.PREFS_FILE_NAME)
        }

    @Provides
    @Singleton
    fun provideAppSettingsStorage(@ApplicationContext context: Context, dispatchers: DispatcherProvider): AppSettingsStorage =
        DataStoreAppSettingsStorage(
            dataStore = context.keoAppSettingsDataStore,
            ioDispatcher = dispatchers.io
        )

    @Provides
    @Singleton
    fun provideKeoAuthContext(accountSessionStorage: AccountSessionStorage, roomTokenStorage: RoomTokenStorage): KeoAuthContext =
        KeoAuthContext(accountSessionStorage, roomTokenStorage)
}
