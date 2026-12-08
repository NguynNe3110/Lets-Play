package com.uzuu.letplay.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.uzuu.letplay.composition.config.NetworkConfig
import com.uzuu.letplay.composition.keo.GoogleServerClientId
import com.uzuu.letplay.composition.keo.KeoBaseUrl
import com.uzuu.letplay.config.AppConfig
import com.uzuu.letplay.domain.session.SessionManager
import com.uzuu.letplay.session.DataStoreSessionManager
import com.uzuu.letplay.shared.dispatcher.DefaultDispatcherProvider
import com.uzuu.letplay.shared.dispatcher.DispatcherProvider
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.ConsoleLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

private val Context.sessionDataStore by preferencesDataStore(name = "app_session")//

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun appConfig(): AppConfig = AppConfig.fromBuildConfig()

    @Provides @Singleton
    fun networkConfig(config: AppConfig): NetworkConfig = NetworkConfig(config.apiBaseUrl)

    @Provides @Singleton @KeoBaseUrl // trả về string nên cần phải tạo nhãn customer để phân biệt
    fun keoBaseUrl(config: AppConfig): String = config.letsPlayApiBaseUrl

    @Provides @Singleton @GoogleServerClientId // trả về cùng  kiểu với keoBaseUrl,
    fun googleServerClientId(config: AppConfig): String = config.googleServerClientId

    @Provides @Singleton
    fun dispatchers(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides @Singleton
    fun logger(): AppLogger = ConsoleLogger()

    @Provides @Singleton @ApplicationScope
    fun applicationScope(dispatchers: DispatcherProvider): CoroutineScope = CoroutineScope(SupervisorJob() + dispatchers.io)

    @Provides @Singleton
    fun persistentSession(@ApplicationContext context: Context, @ApplicationScope scope: CoroutineScope): DataStoreSessionManager =
        DataStoreSessionManager(context.sessionDataStore, scope)

    @Provides @Singleton
    fun sessionManager(manager: DataStoreSessionManager): SessionManager = manager
}
