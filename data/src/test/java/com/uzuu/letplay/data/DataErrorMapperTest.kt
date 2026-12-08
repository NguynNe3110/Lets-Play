package com.uzuu.letplay.data

import com.google.gson.Gson
import com.uzuu.letplay.data.api.base.ApiErrorParser
import com.uzuu.letplay.data.api.base.DataErrorMapper
import com.uzuu.letplay.shared.error.AppException
import kotlin.test.Test
import kotlin.test.assertEquals
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class DataErrorMapperTest {
    @Test
    fun mapsServerStatusToRetryableFailure() {
        val failure = DataErrorMapper(ApiErrorParser(Gson())).map(
            HttpException(
                Response.error<Any>(503, "".toResponseBody(null))
            )
        )

        assertEquals(true, failure is AppException.ServerError)
        assertEquals(true, failure.retryable)
    }
}
