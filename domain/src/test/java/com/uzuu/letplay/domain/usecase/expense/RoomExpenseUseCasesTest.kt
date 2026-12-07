package com.uzuu.letplay.domain.usecase.expense

import com.uzuu.letplay.domain.model.MyExpenses
import com.uzuu.letplay.domain.model.RoomExpense
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomExpenses
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.shared.error.AppException
import com.uzuu.letplay.shared.result.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class RoomExpenseUseCasesTest {

    private class FakeRoomExpenseRepository : RoomExpenseRepository {
        val sampleExpense = RoomExpense(id = "exp-1", title = "Dinner", totalAmount = 200_000L)
        val sampleExpenses = RoomExpenses(expenses = listOf(sampleExpense))

        override suspend fun getRoomExpenses(roomId: String): Result<RoomExpenses> = Result.Success(sampleExpenses)
        override suspend fun getMyExpenses(roomId: String): Result<MyExpenses> =
            Result.Success(MyExpenses(expenses = listOf(sampleExpense)))

        override suspend fun createExpense(
            roomId: String,
            title: String,
            totalAmount: Long,
            payers: List<RoomExpenseAllocation>,
            shares: List<RoomExpenseAllocation>,
            note: String?
        ): Result<RoomExpense> = Result.Success(sampleExpense.copy(title = title, totalAmount = totalAmount))

        override suspend fun updateExpense(
            roomId: String,
            expenseId: String,
            title: String,
            totalAmount: Long,
            payers: List<RoomExpenseAllocation>,
            shares: List<RoomExpenseAllocation>,
            note: String?
        ): Result<RoomExpense> = Result.Success(sampleExpense.copy(id = expenseId, title = title, totalAmount = totalAmount))

        override suspend fun deleteExpense(roomId: String, expenseId: String): Result<Unit> = Result.Success(Unit)
        override suspend fun createSettlement(
            roomId: String,
            fromMembershipId: String,
            toMembershipId: String,
            amount: Long
        ): Result<RoomExpenses> = Result.Success(sampleExpenses)

        override suspend fun updateSettlementStatus(
            roomId: String,
            settlementId: String,
            status: RoomSettlementStatus
        ): Result<RoomExpenses> = Result.Success(sampleExpenses)
    }

    @Test
    fun expenseAndSettlementUseCasesValidateAmountsAndStatus() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repo = FakeRoomExpenseRepository()

        val getExpenses = GetRoomExpensesUseCase(repo, dispatcher)
        val getMyExpenses = GetMyExpensesUseCase(repo, dispatcher)
        val createExpense = CreateExpenseUseCase(repo, dispatcher)
        val updateExpense = UpdateExpenseUseCase(repo, dispatcher)
        val deleteExpense = DeleteExpenseUseCase(repo, dispatcher)
        val createSettlement = CreateSettlementUseCase(repo, dispatcher)
        val updateSettlementStatus = UpdateSettlementStatusUseCase(repo, dispatcher)

        val payers = listOf(RoomExpenseAllocation(membershipId = "m1", amount = 200_000L))
        val shares = listOf(
            RoomExpenseAllocation(membershipId = "m1", amount = 100_000L),
            RoomExpenseAllocation(membershipId = "m2", amount = 100_000L)
        )

        val mismatch = createExpense(
            roomId = "room-1",
            title = "Dinner",
            totalAmount = 300_000L,
            payers = payers,
            shares = shares
        )
        assertIs<Result.Failure>(mismatch)
        assertIs<AppException.ValidationError>(mismatch.exception)

        val created = assertIs<Result.Success<RoomExpenseOutput>>(
            createExpense("room-1", "Dinner", 200_000L, payers, shares, "Split equally")
        )
        assertEquals(200_000L, created.data.expense.totalAmount)

        assertIs<Result.Success<RoomExpenseOutput>>(
            updateExpense("room-1", "exp-1", "Dinner 2", 200_000L, payers, shares)
        )
        assertIs<Result.Success<RoomExpensesOutput>>(getExpenses("room-1"))
        assertIs<Result.Success<MyExpensesOutput>>(getMyExpenses("room-1"))
        assertIs<Result.Success<NoOutput>>(deleteExpense("room-1", "exp-1"))

        assertIs<Result.Failure>(createSettlement("room-1", "m1", "m1", 50_000L))
        assertIs<Result.Success<RoomExpensesOutput>>(createSettlement("room-1", "m2", "m1", 100_000L))

        assertIs<Result.Failure>(updateSettlementStatus("room-1", "set-1", RoomSettlementStatus.UNKNOWN))
        assertIs<Result.Success<RoomExpensesOutput>>(updateSettlementStatus("room-1", "set-1", RoomSettlementStatus.PAID))
    }
}
