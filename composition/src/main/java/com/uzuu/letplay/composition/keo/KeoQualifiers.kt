package com.uzuu.letplay.composition.keo

import javax.inject.Qualifier

/**
 * Base URL for Kèo backend API endpoints (must end with `/`).
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class KeoBaseUrl

/**
 * Optional build-time Google OAuth server client ID for Credential Manager sign-in.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class GoogleServerClientId

/**
 * OkHttp client dedicated to Kèo REST and SSE traffic without credential/token logging.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class KeoHttpClient

/**
 * Retrofit instance configured for Kèo backend endpoints.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class KeoRetrofit
