package com.uzuu.letplay.domain.repository

import com.uzuu.letplay.domain.model.MyExpenses
import com.uzuu.letplay.domain.model.RoomExpense
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomExpenses
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.shared.result.Result

interface RoomExpenseRepository {
    suspend fun getRoomExpenses(roomId: String): Result<RoomExpenses>
    suspend fun getMyExpenses(roomId: String): Result<MyExpenses>
    suspend fun createExpense(
        roomId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String? = null
    ): Result<RoomExpense>

    suspend fun updateExpense(
        roomId: String,
        expenseId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String? = null
    ): Result<RoomExpense>

    suspend fun deleteExpense(roomId: String, expenseId: String): Result<Unit>
    suspend fun createSettlement(roomId: String, fromMembershipId: String, toMembershipId: String, amount: Long): Result<RoomExpenses>
    suspend fun updateSettlementStatus(roomId: String, settlementId: String, status: RoomSettlementStatus): Result<RoomExpenses>
}
