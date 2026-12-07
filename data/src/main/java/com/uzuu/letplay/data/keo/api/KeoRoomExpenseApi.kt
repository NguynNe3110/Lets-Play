package com.uzuu.letplay.data.keo.api

import com.uzuu.letplay.data.keo.dto.CreateSettlementRequestDto
import com.uzuu.letplay.data.keo.dto.ExpenseRequestDto
import com.uzuu.letplay.data.keo.dto.MyExpensesDto
import com.uzuu.letplay.data.keo.dto.RoomExpenseDto
import com.uzuu.letplay.data.keo.dto.RoomExpensesDto
import com.uzuu.letplay.data.keo.dto.UpdateSettlementStatusRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface KeoRoomExpenseApi {

    @GET("api/rooms/{roomId}/expenses")
    suspend fun getRoomExpenses(@Path("roomId") roomId: String, @Header("Authorization") authorization: String): Response<RoomExpensesDto>

    @GET("api/rooms/{roomId}/my-expenses")
    suspend fun getMyExpenses(@Path("roomId") roomId: String, @Header("Authorization") authorization: String): Response<MyExpensesDto>

    @POST("api/rooms/{roomId}/expenses")
    suspend fun createExpense(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: ExpenseRequestDto
    ): Response<RoomExpenseDto>

    @PUT("api/rooms/{roomId}/expenses/{expenseId}")
    suspend fun updateExpense(
        @Path("roomId") roomId: String,
        @Path("expenseId") expenseId: String,
        @Header("Authorization") authorization: String,
        @Body body: ExpenseRequestDto
    ): Response<RoomExpenseDto>

    @DELETE("api/rooms/{roomId}/expenses/{expenseId}")
    suspend fun deleteExpense(
        @Path("roomId") roomId: String,
        @Path("expenseId") expenseId: String,
        @Header("Authorization") authorization: String
    ): Response<Unit>

    @POST("api/rooms/{roomId}/settlements")
    suspend fun createSettlement(
        @Path("roomId") roomId: String,
        @Header("Authorization") authorization: String,
        @Body body: CreateSettlementRequestDto
    ): Response<RoomExpensesDto>

    @PUT("api/rooms/{roomId}/settlements/{settlementId}")
    suspend fun updateSettlementStatus(
        @Path("roomId") roomId: String,
        @Path("settlementId") settlementId: String,
        @Header("Authorization") authorization: String,
        @Body body: UpdateSettlementStatusRequestDto
    ): Response<RoomExpensesDto>
}
