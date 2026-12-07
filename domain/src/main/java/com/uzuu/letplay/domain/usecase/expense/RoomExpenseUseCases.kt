package com.uzuu.letplay.domain.usecase.expense

import com.uzuu.letplay.domain.model.MyExpenses
import com.uzuu.letplay.domain.model.RoomExpense
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomExpenses
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.domain.usecase.base.requirePositive
import com.uzuu.letplay.domain.usecase.room.RoomIdInput
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

private const val MAX_EXPENSE_TITLE_LENGTH = 160
private const val MAX_EXPENSE_NOTE_LENGTH = 1000

data class RoomExpensesOutput(val expenses: RoomExpenses) : BaseOutput
data class MyExpensesOutput(val expenses: MyExpenses) : BaseOutput
data class RoomExpenseOutput(val expense: RoomExpense) : BaseOutput

data class CreateExpenseInput(
    val roomId: String,
    val title: String,
    val totalAmount: Long,
    val payers: List<RoomExpenseAllocation>,
    val shares: List<RoomExpenseAllocation>,
    val note: String? = null
) : BaseInput

data class UpdateExpenseInput(
    val roomId: String,
    val expenseId: String,
    val title: String,
    val totalAmount: Long,
    val payers: List<RoomExpenseAllocation>,
    val shares: List<RoomExpenseAllocation>,
    val note: String? = null
) : BaseInput

data class DeleteExpenseInput(val roomId: String, val expenseId: String) : BaseInput

data class CreateSettlementInput(val roomId: String, val fromMembershipId: String, val toMembershipId: String, val amount: Long) : BaseInput

data class UpdateSettlementStatusInput(val roomId: String, val settlementId: String, val status: RoomSettlementStatus) : BaseInput

private fun validateExpensePayload(
    title: String,
    totalAmount: Long,
    payers: List<RoomExpenseAllocation>,
    shares: List<RoomExpenseAllocation>,
    note: String?
): Pair<String, String?> {
    val cleanTitle = requireMaxLength(
        requireNonBlank(title, field = "title"),
        max = MAX_EXPENSE_TITLE_LENGTH,
        field = "title"
    )
    requirePositive(totalAmount, field = "totalAmount")
    requireCondition(payers.isNotEmpty(), field = "payers", code = "EMPTY_PAYERS", message = "Expense must have at least one payer")
    requireCondition(shares.isNotEmpty(), field = "shares", code = "EMPTY_SHARES", message = "Expense must have at least one share")
    payers.forEach {
        requireNonBlank(it.membershipId, field = "payers.membershipId")
        requireNonNegative(it.amount, field = "payers.amount")
    }
    shares.forEach {
        requireNonBlank(it.membershipId, field = "shares.membershipId")
        requireNonNegative(it.amount, field = "shares.amount")
    }
    val payerSum = payers.fold(0L) { acc, item -> Math.addExact(acc, item.amount) }
    val shareSum = shares.fold(0L) { acc, item -> Math.addExact(acc, item.amount) }
    requireCondition(
        payerSum == totalAmount,
        field = "payers",
        code = "PAYER_SUM_MISMATCH",
        message = "Sum of payers ($payerSum) must equal totalAmount ($totalAmount)"
    )
    requireCondition(
        shareSum == totalAmount,
        field = "shares",
        code = "SHARE_SUM_MISMATCH",
        message = "Sum of shares ($shareSum) must equal totalAmount ($totalAmount)"
    )
    val cleanNote = requireOptionalTrimmedMax(note, max = MAX_EXPENSE_NOTE_LENGTH, field = "note")
    return cleanTitle to cleanNote
}

class GetRoomExpensesUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<RoomExpensesOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<RoomExpensesOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        RoomExpensesOutput(repository.getRoomExpenses(cleanRoomId).getOrThrow())
    }
}

class GetMyExpensesUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: RoomIdInput): Result<MyExpensesOutput> = invoke(params.roomId)

    suspend operator fun invoke(roomId: String): Result<MyExpensesOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        MyExpensesOutput(repository.getMyExpenses(cleanRoomId).getOrThrow())
    }
}

class CreateExpenseUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: CreateExpenseInput): Result<RoomExpenseOutput> = invoke(
        roomId = params.roomId,
        title = params.title,
        totalAmount = params.totalAmount,
        payers = params.payers,
        shares = params.shares,
        note = params.note
    )

    suspend operator fun invoke(
        roomId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String? = null
    ): Result<RoomExpenseOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val (cleanTitle, cleanNote) = validateExpensePayload(
            title = title,
            totalAmount = totalAmount,
            payers = payers,
            shares = shares,
            note = note
        )
        val created = repository.createExpense(
            roomId = cleanRoomId,
            title = cleanTitle,
            totalAmount = totalAmount,
            payers = payers,
            shares = shares,
            note = cleanNote
        ).getOrThrow()
        RoomExpenseOutput(created)
    }
}

class UpdateExpenseUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: UpdateExpenseInput): Result<RoomExpenseOutput> = invoke(
        roomId = params.roomId,
        expenseId = params.expenseId,
        title = params.title,
        totalAmount = params.totalAmount,
        payers = params.payers,
        shares = params.shares,
        note = params.note
    )

    suspend operator fun invoke(
        roomId: String,
        expenseId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String? = null
    ): Result<RoomExpenseOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanExpenseId = requireNonBlank(expenseId, field = "expenseId")
        val (cleanTitle, cleanNote) = validateExpensePayload(
            title = title,
            totalAmount = totalAmount,
            payers = payers,
            shares = shares,
            note = note
        )
        val updated = repository.updateExpense(
            roomId = cleanRoomId,
            expenseId = cleanExpenseId,
            title = cleanTitle,
            totalAmount = totalAmount,
            payers = payers,
            shares = shares,
            note = cleanNote
        ).getOrThrow()
        RoomExpenseOutput(updated)
    }
}

class DeleteExpenseUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: DeleteExpenseInput): Result<NoOutput> = invoke(roomId = params.roomId, expenseId = params.expenseId)

    suspend operator fun invoke(roomId: String, expenseId: String): Result<NoOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val cleanExpenseId = requireNonBlank(expenseId, field = "expenseId")
        repository.deleteExpense(roomId = cleanRoomId, expenseId = cleanExpenseId).getOrThrow()
        NoOutput
    }
}

class CreateSettlementUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: CreateSettlementInput): Result<RoomExpensesOutput> = invoke(
        roomId = params.roomId,
        fromMembershipId = params.fromMembershipId,
        toMembershipId = params.toMembershipId,
        amount = params.amount
    )

    suspend operator fun invoke(
        roomId: String,
        fromMembershipId: String,
        toMembershipId: String,
        amount: Long
    ): Result<RoomExpensesOutput> = runCatchingApp {
        val cleanRoomId = requireNonBlank(roomId, field = "roomId")
        val fromId = requireNonBlank(fromMembershipId, field = "fromMembershipId")
        val toId = requireNonBlank(toMembershipId, field = "toMembershipId")
        requireCondition(
            fromId != toId,
            field = "toMembershipId",
            code = "SAME_MEMBERSHIP",
            message = "Sender and receiver must be different members"
        )
        requirePositive(amount, field = "amount")
        RoomExpensesOutput(
            repository.createSettlement(
                roomId = cleanRoomId,
                fromMembershipId = fromId,
                toMembershipId = toId,
                amount = amount
            ).getOrThrow()
        )
    }
}

class UpdateSettlementStatusUseCase @Inject constructor(private val repository: RoomExpenseRepository) {

    suspend operator fun invoke(params: UpdateSettlementStatusInput): Result<RoomExpensesOutput> =
        invoke(roomId = params.roomId, settlementId = params.settlementId, status = params.status)

    suspend operator fun invoke(roomId: String, settlementId: String, status: RoomSettlementStatus): Result<RoomExpensesOutput> =
        runCatchingApp {
            val cleanRoomId = requireNonBlank(roomId, field = "roomId")
            val cleanSettlementId = requireNonBlank(settlementId, field = "settlementId")
            requireCondition(
                status != RoomSettlementStatus.UNKNOWN,
                field = "status",
                code = "INVALID_SETTLEMENT_STATUS",
                message = "Settlement status must not be UNKNOWN"
            )
            RoomExpensesOutput(
                repository.updateSettlementStatus(
                    roomId = cleanRoomId,
                    settlementId = cleanSettlementId,
                    status = status
                ).getOrThrow()
            )
        }
}
