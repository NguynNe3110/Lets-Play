package com.uzuu.letplay.composition

import com.google.gson.Gson
import com.uzuu.letplay.composition.practice.AuthNetworkModule
import com.uzuu.letplay.composition.practice.auth.ProtectedAuthApi
import com.uzuu.letplay.composition.practice.auth.ProtectedHttpClient
import com.uzuu.letplay.composition.practice.auth.ProtectedRetrofit
import com.uzuu.letplay.composition.practice.auth.PublicAuthApi
import com.uzuu.letplay.composition.practice.AuthRepositoryModule
import com.uzuu.letplay.data.api.practice.PracticeDataErrorMapper
import com.uzuu.letplay.domain.repository.AuthRepository
import com.uzuu.letplay.domain.usecase.auth.ChangePasswordUseCase
import com.uzuu.letplay.domain.usecase.auth.GetMeUseCase
import com.uzuu.letplay.domain.usecase.auth.LoginUseCase
import com.uzuu.letplay.domain.usecase.auth.LogoutUseCase
import com.uzuu.letplay.domain.usecase.auth.RegisterUseCase
import com.uzuu.letplay.shared.logging.NoOpLogger
import dagger.Module
import javax.inject.Inject
import javax.inject.Qualifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import okhttp3.OkHttpClient

class AuthCompositionTest {

    private val gson = Gson()
    private val httpClient = OkHttpClient()
    private val logger = NoOpLogger

    @Test
    fun testModuleAndQualifierAnnotations() {
        assertTrue(
            AuthNetworkModule::class.java.isAnnotationPresent(Module::class.java),
            "AuthNetworkModule must be annotated with @Module"
        )
        assertTrue(
            ProtectedHttpClient::class.java.isAnnotationPresent(Qualifier::class.java),
            "ProtectedHttpClient must be annotated with @Qualifier"
        )
        assertTrue(
            ProtectedRetrofit::class.java.isAnnotationPresent(Qualifier::class.java),
            "ProtectedRetrofit must be annotated with @Qualifier"
        )
        assertTrue(
            PublicAuthApi::class.java.isAnnotationPresent(Qualifier::class.java),
            "PublicAuthApi must be annotated with @Qualifier"
        )
        assertTrue(
            ProtectedAuthApi::class.java.isAnnotationPresent(Qualifier::class.java),
            "ProtectedAuthApi must be annotated with @Qualifier"
        )
    }

    @Test
    fun testPracticeAuthApiBaseUrlConstant() {
        assertEquals("https://templetezuu.netlify.app/api/v1/", AuthNetworkModule.PRACTICE_AUTH_BASE_URL)
        assertTrue(AuthNetworkModule.PRACTICE_AUTH_BASE_URL.endsWith("/"))
    }

    @Test
    fun testProvideTokenStorage() {
        val storage = AuthNetworkModule.provideTokenStorage()
        assertNotNull(storage)
        assertNotNull(storage.sessionFlow)
    }

    @Test
    fun testProvidePublicPracticeAuthApi() {
        val publicApi = AuthNetworkModule.providePublicPracticeAuthApi(httpClient, gson)
        assertNotNull(publicApi)
    }

    @Test
    fun testProvideAuthInterceptorAndProtectedHttpClient() {
        val storage = AuthNetworkModule.provideTokenStorage()
        val publicApi = AuthNetworkModule.providePublicPracticeAuthApi(httpClient, gson)
        val interceptor = AuthNetworkModule.provideAuthInterceptor(storage, publicApi)
        assertNotNull(interceptor)

        val protectedClient = AuthNetworkModule.provideProtectedHttpClient(httpClient, interceptor)
        assertNotNull(protectedClient)
        assertTrue(protectedClient.interceptors.contains(interceptor), "Protected OkHttpClient must contain AuthInterceptor")
    }

    @Test
    fun testProvideProtectedRetrofitAndProtectedApi() {
        val storage = AuthNetworkModule.provideTokenStorage()
        val publicApi = AuthNetworkModule.providePublicPracticeAuthApi(httpClient, gson)
        val interceptor = AuthNetworkModule.provideAuthInterceptor(storage, publicApi)
        val protectedClient = AuthNetworkModule.provideProtectedHttpClient(httpClient, interceptor)

        val protectedRetrofit = AuthNetworkModule.provideProtectedRetrofit(protectedClient, gson)
        assertNotNull(protectedRetrofit)
        assertEquals("https://templetezuu.netlify.app/api/v1/", protectedRetrofit.baseUrl().toString())

        val protectedApi = AuthNetworkModule.provideProtectedPracticeAuthApi(protectedRetrofit)
        assertNotNull(protectedApi)
    }

    @Test
    fun testProvideDelegatingPracticeAuthApi() {
        val storage = AuthNetworkModule.provideTokenStorage()
        val publicApi = AuthNetworkModule.providePublicPracticeAuthApi(httpClient, gson)
        val interceptor = AuthNetworkModule.provideAuthInterceptor(storage, publicApi)
        val protectedClient = AuthNetworkModule.provideProtectedHttpClient(httpClient, interceptor)
        val protectedRetrofit = AuthNetworkModule.provideProtectedRetrofit(protectedClient, gson)
        val protectedApi = AuthNetworkModule.provideProtectedPracticeAuthApi(protectedRetrofit)

        val delegatingApi = AuthNetworkModule.providePracticeAuthApi(publicApi, protectedApi)
        assertNotNull(delegatingApi)
    }

    @Test
    fun testProvideAuthRepositoryAndImpl() {
        val storage = AuthNetworkModule.provideTokenStorage()
        val publicApi = AuthNetworkModule.providePublicPracticeAuthApi(httpClient, gson)
        val interceptor = AuthNetworkModule.provideAuthInterceptor(storage, publicApi)
        val protectedClient = AuthNetworkModule.provideProtectedHttpClient(httpClient, interceptor)
        val protectedRetrofit = AuthNetworkModule.provideProtectedRetrofit(protectedClient, gson)
        val protectedApi = AuthNetworkModule.provideProtectedPracticeAuthApi(protectedRetrofit)
        val practiceAuthApi = AuthNetworkModule.providePracticeAuthApi(publicApi, protectedApi)
        val practiceDataErrorMapper = PracticeDataErrorMapper(gson)

        val repoImpl = AuthRepositoryModule.provideAuthRepositoryImpl(practiceAuthApi, storage, practiceDataErrorMapper, logger)
        assertNotNull(repoImpl)

        val repo: AuthRepository = AuthRepositoryModule.provideAuthRepository(repoImpl)
        assertNotNull(repo)
        assertSame(repoImpl, repo)
    }

    @Test
    fun testAuthUseCasesSupportConstructorInjection() {
        val storage = AuthNetworkModule.provideTokenStorage()
        val publicApi = AuthNetworkModule.providePublicPracticeAuthApi(httpClient, gson)
        val interceptor = AuthNetworkModule.provideAuthInterceptor(storage, publicApi)
        val protectedClient = AuthNetworkModule.provideProtectedHttpClient(httpClient, interceptor)
        val protectedRetrofit = AuthNetworkModule.provideProtectedRetrofit(protectedClient, gson)
        val protectedApi = AuthNetworkModule.provideProtectedPracticeAuthApi(protectedRetrofit)
        val practiceAuthApi = AuthNetworkModule.providePracticeAuthApi(publicApi, protectedApi)
        val practiceDataErrorMapper = PracticeDataErrorMapper(gson)
        val repo: AuthRepository = AuthRepositoryModule.provideAuthRepository(
            AuthRepositoryModule.provideAuthRepositoryImpl(practiceAuthApi, storage, practiceDataErrorMapper, logger)
        )

        listOf(
            LoginUseCase::class.java,
            RegisterUseCase::class.java,
            GetMeUseCase::class.java,
            LogoutUseCase::class.java,
            ChangePasswordUseCase::class.java
        ).forEach { useCaseClass ->
            assertTrue(
                useCaseClass.constructors.any { it.isAnnotationPresent(Inject::class.java) },
                "${useCaseClass.simpleName} must have an @Inject constructor"
            )
        }

        assertNotNull(LoginUseCase(repo))
        assertNotNull(RegisterUseCase(repo))
        assertNotNull(GetMeUseCase(repo))
        assertNotNull(LogoutUseCase(repo))
        assertNotNull(ChangePasswordUseCase(repo))
    }
}
