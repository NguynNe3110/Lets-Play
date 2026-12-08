package com.uzuu.letplay.data.keo.repository

import com.uzuu.letplay.data.api.base.requireBody
import com.uzuu.letplay.data.keo.api.KeoRoomExpenseApi
import com.uzuu.letplay.data.keo.dto.CreateSettlementRequestDto
import com.uzuu.letplay.data.keo.dto.ExpenseRequestDto
import com.uzuu.letplay.data.keo.dto.UpdateSettlementStatusRequestDto
import com.uzuu.letplay.data.keo.error.KeoErrorMapper
import com.uzuu.letplay.data.keo.error.executeKeoCall
import com.uzuu.letplay.data.keo.error.requireSuccess
import com.uzuu.letplay.data.keo.mapper.KeoExpenseMapper
import com.uzuu.letplay.data.keo.storage.KeoAuthContext
import com.uzuu.letplay.domain.model.MyExpenses
import com.uzuu.letplay.domain.model.RoomExpense
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomExpenses
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result

class RoomExpenseRepositoryImpl(
    private val expenseApi: KeoRoomExpenseApi,
    private val authContext: KeoAuthContext,
    private val errorMapper: KeoErrorMapper = KeoErrorMapper(),
    private val logger: AppLogger = NoOpLogger
) : RoomExpenseRepository {

    override suspend fun getRoomExpenses(roomId: String): Result<RoomExpenses> = executeKeoCall(errorMapper, logger, "getRoomExpenses") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = expenseApi.getRoomExpenses(roomId, header).requireBody("GET /api/rooms/$roomId/expenses")
        KeoExpenseMapper.mapRoomExpenses(dto)
    }

    override suspend fun getMyExpenses(roomId: String): Result<MyExpenses> = executeKeoCall(errorMapper, logger, "getMyExpenses") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = expenseApi.getMyExpenses(roomId, header).requireBody("GET /api/rooms/$roomId/my-expenses")
        KeoExpenseMapper.mapMyExpenses(dto)
    }

    override suspend fun createExpense(
        roomId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String?
    ): Result<RoomExpense> = executeKeoCall(errorMapper, logger, "createExpense") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = expenseApi.createExpense(
            roomId = roomId,
            authorization = header,
            body = buildExpenseRequest(title, totalAmount, payers, shares, note)
        ).requireBody("POST /api/rooms/$roomId/expenses")
        KeoExpenseMapper.mapExpense(dto)
    }

    override suspend fun updateExpense(
        roomId: String,
        expenseId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String?
    ): Result<RoomExpense> = executeKeoCall(errorMapper, logger, "updateExpense") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = expenseApi.updateExpense(
            roomId = roomId,
            expenseId = expenseId,
            authorization = header,
            body = buildExpenseRequest(title, totalAmount, payers, shares, note)
        ).requireBody("PUT /api/rooms/$roomId/expenses/$expenseId")
        KeoExpenseMapper.mapExpense(dto)
    }

    override suspend fun deleteExpense(roomId: String, expenseId: String): Result<Unit> =
        executeKeoCall(errorMapper, logger, "deleteExpense") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            expenseApi.deleteExpense(roomId, expenseId, header).requireSuccess()
        }

    override suspend fun createSettlement(
        roomId: String,
        fromMembershipId: String,
        toMembershipId: String,
        amount: Long
    ): Result<RoomExpenses> = executeKeoCall(errorMapper, logger, "createSettlement") {
        val header = authContext.bearerHeader(authContext.roomToken(roomId))
        val dto = expenseApi.createSettlement(
            roomId = roomId,
            authorization = header,
            body = CreateSettlementRequestDto(
                fromMembershipId = fromMembershipId,
                toMembershipId = toMembershipId,
                amount = amount
            )
        ).requireBody("POST /api/rooms/$roomId/settlements")
        KeoExpenseMapper.mapRoomExpenses(dto)
    }

    override suspend fun updateSettlementStatus(roomId: String, settlementId: String, status: RoomSettlementStatus): Result<RoomExpenses> =
        executeKeoCall(errorMapper, logger, "updateSettlementStatus") {
            val header = authContext.bearerHeader(authContext.roomToken(roomId))
            val dto = expenseApi.updateSettlementStatus(
                roomId = roomId,
                settlementId = settlementId,
                authorization = header,
                body = UpdateSettlementStatusRequestDto(status = status.serverValue)
            ).requireBody("PUT /api/rooms/$roomId/settlements/$settlementId")
            KeoExpenseMapper.mapRoomExpenses(dto)
        }

    private fun buildExpenseRequest(
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String?
    ): ExpenseRequestDto = ExpenseRequestDto(
        title = title,
        totalAmount = totalAmount,
        payers = payers.map(KeoExpenseMapper::mapAllocationRequest),
        shares = shares.map(KeoExpenseMapper::mapAllocationRequest),
        note = note
    )
}
