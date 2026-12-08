package com.uzuu.letplay.composition

import com.google.gson.Gson
import com.uzuu.letplay.composition.practice.product.PracticeRetrofit
import com.uzuu.letplay.composition.practice.product.ProductNetworkModule
import com.uzuu.letplay.composition.practice.product.ProductRepositoryModule
import com.uzuu.letplay.domain.repository.ProductRepository
import com.uzuu.letplay.domain.usecase.GetCategoriesUseCase
import com.uzuu.letplay.domain.usecase.GetProductDetailUseCase
import com.uzuu.letplay.domain.usecase.GetProductsUseCase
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
import retrofit2.converter.gson.GsonConverterFactory

class ProductCompositionTest {

    private val gson = Gson()
    private val httpClient = OkHttpClient()
    private val logger = NoOpLogger

    @Test
    fun testModuleAndQualifierAnnotations() {
        assertTrue(
            ProductNetworkModule::class.java.isAnnotationPresent(Module::class.java),
            "ProductNetworkModule must be annotated with @Module"
        )

        assertTrue(
            PracticeRetrofit::class.java.isAnnotationPresent(Qualifier::class.java),
            "PracticeRetrofit must be annotated with @Qualifier"
        )
    }

    @Test
    fun testPracticeApiBaseUrlConstant() {
        assertEquals("https://templetezuu.netlify.app/api/v1/", ProductNetworkModule.PRACTICE_API_BASE_URL)
        assertTrue(ProductNetworkModule.PRACTICE_API_BASE_URL.endsWith("/"))
    }

    @Test
    fun testProvidePracticeRetrofitConfiguredWithCorrectUrlAndConverter() {
        val retrofit = ProductNetworkModule.providePracticeRetrofit(httpClient, gson)

        assertNotNull(retrofit)
        assertEquals("https://templetezuu.netlify.app/api/v1/", retrofit.baseUrl().toString())

        val hasGsonConverter = retrofit.converterFactories().any { it is GsonConverterFactory }
        assertTrue(hasGsonConverter, "Retrofit must have GsonConverterFactory configured")
    }

    @Test
    fun testProvidePracticeProductApi() {
        val retrofit = ProductNetworkModule.providePracticeRetrofit(httpClient, gson)
        val api = ProductNetworkModule.providePracticeProductApi(retrofit)

        assertNotNull(api)
    }

    @Test
    fun testProvidePracticeDataErrorMapper() {
        val mapper = ProductNetworkModule.providePracticeDataErrorMapper(gson)

        assertNotNull(mapper)
    }

    @Test
    fun testProvideProductRepositoryAndImpl() {
        val retrofit = ProductNetworkModule.providePracticeRetrofit(httpClient, gson)
        val api = ProductNetworkModule.providePracticeProductApi(retrofit)
        val errorMapper = ProductNetworkModule.providePracticeDataErrorMapper(gson)

        val repoImpl = ProductRepositoryModule.provideProductRepositoryImpl(api, errorMapper, logger)
        assertNotNull(repoImpl)

        val repo: ProductRepository = ProductRepositoryModule.provideProductRepository(repoImpl)
        assertNotNull(repo)
        assertSame(repoImpl, repo, "provideProductRepository should return the same instance as ProductRepositoryImpl")
    }

    @Test
    fun testProductUseCasesSupportConstructorInjection() {
        val retrofit = ProductNetworkModule.providePracticeRetrofit(httpClient, gson)
        val api = ProductNetworkModule.providePracticeProductApi(retrofit)
        val practiceErrorMapper = ProductNetworkModule.providePracticeDataErrorMapper(gson)
        val repoImpl = ProductRepositoryModule.provideProductRepositoryImpl(api, practiceErrorMapper, logger)
        val repo: ProductRepository = ProductRepositoryModule.provideProductRepository(repoImpl)

        listOf(
            GetProductsUseCase::class.java,
            GetProductDetailUseCase::class.java,
            GetCategoriesUseCase::class.java
        ).forEach { useCaseClass ->
            assertTrue(
                useCaseClass.constructors.any { it.isAnnotationPresent(Inject::class.java) },
                "${useCaseClass.simpleName} must have an @Inject constructor"
            )
        }

        assertNotNull(GetProductsUseCase(repo))
        assertNotNull(GetProductDetailUseCase(repo))
        assertNotNull(GetCategoriesUseCase(repo))
    }
}
