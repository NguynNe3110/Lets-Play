package com.uzuu.letplay.domain.usecase.expense

import com.uzuu.letplay.domain.model.MyExpenses
import com.uzuu.letplay.domain.model.RoomExpense
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomExpenses
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireMaxLength
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireNonNegative
import com.uzuu.letplay.domain.usecase.base.requireOptionalTrimmedMax
import com.uzuu.letplay.domain.usecase.base.requirePositive
import com.uzuu.letplay.domain.usecase.room.RoomIdInput
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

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

class GetRoomExpensesUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, RoomExpensesOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): RoomExpensesOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return RoomExpensesOutput(repository.getRoomExpenses(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<RoomExpensesOutput> = invoke(RoomIdInput(roomId))
}

class GetMyExpensesUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RoomIdInput, MyExpensesOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RoomIdInput): MyExpensesOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        return MyExpensesOutput(repository.getMyExpenses(roomId).getOrThrow())
    }

    suspend operator fun invoke(roomId: String): Result<MyExpensesOutput> = invoke(RoomIdInput(roomId))
}

class CreateExpenseUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<CreateExpenseInput, RoomExpenseOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: CreateExpenseInput): RoomExpenseOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val (title, note) = validateExpensePayload(
            title = params.title,
            totalAmount = params.totalAmount,
            payers = params.payers,
            shares = params.shares,
            note = params.note
        )
        val created = repository.createExpense(
            roomId = roomId,
            title = title,
            totalAmount = params.totalAmount,
            payers = params.payers,
            shares = params.shares,
            note = note
        ).getOrThrow()
        return RoomExpenseOutput(created)
    }

    suspend operator fun invoke(
        roomId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String? = null
    ): Result<RoomExpenseOutput> = invoke(
        CreateExpenseInput(
            roomId = roomId,
            title = title,
            totalAmount = totalAmount,
            payers = payers,
            shares = shares,
            note = note
        )
    )
}

class UpdateExpenseUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateExpenseInput, RoomExpenseOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateExpenseInput): RoomExpenseOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val expenseId = requireNonBlank(params.expenseId, field = "expenseId")
        val (title, note) = validateExpensePayload(
            title = params.title,
            totalAmount = params.totalAmount,
            payers = params.payers,
            shares = params.shares,
            note = params.note
        )
        val updated = repository.updateExpense(
            roomId = roomId,
            expenseId = expenseId,
            title = title,
            totalAmount = params.totalAmount,
            payers = params.payers,
            shares = params.shares,
            note = note
        ).getOrThrow()
        return RoomExpenseOutput(updated)
    }

    suspend operator fun invoke(
        roomId: String,
        expenseId: String,
        title: String,
        totalAmount: Long,
        payers: List<RoomExpenseAllocation>,
        shares: List<RoomExpenseAllocation>,
        note: String? = null
    ): Result<RoomExpenseOutput> = invoke(
        UpdateExpenseInput(
            roomId = roomId,
            expenseId = expenseId,
            title = title,
            totalAmount = totalAmount,
            payers = payers,
            shares = shares,
            note = note
        )
    )
}

class DeleteExpenseUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<DeleteExpenseInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: DeleteExpenseInput): NoOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val expenseId = requireNonBlank(params.expenseId, field = "expenseId")
        repository.deleteExpense(roomId = roomId, expenseId = expenseId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(roomId: String, expenseId: String): Result<NoOutput> =
        invoke(DeleteExpenseInput(roomId = roomId, expenseId = expenseId))
}

class CreateSettlementUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<CreateSettlementInput, RoomExpensesOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: CreateSettlementInput): RoomExpensesOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val fromId = requireNonBlank(params.fromMembershipId, field = "fromMembershipId")
        val toId = requireNonBlank(params.toMembershipId, field = "toMembershipId")
        requireCondition(
            fromId != toId,
            field = "toMembershipId",
            code = "SAME_MEMBERSHIP",
            message = "Sender and receiver must be different members"
        )
        requirePositive(params.amount, field = "amount")
        return RoomExpensesOutput(
            repository.createSettlement(
                roomId = roomId,
                fromMembershipId = fromId,
                toMembershipId = toId,
                amount = params.amount
            ).getOrThrow()
        )
    }

    suspend operator fun invoke(
        roomId: String,
        fromMembershipId: String,
        toMembershipId: String,
        amount: Long
    ): Result<RoomExpensesOutput> = invoke(
        CreateSettlementInput(
            roomId = roomId,
            fromMembershipId = fromMembershipId,
            toMembershipId = toMembershipId,
            amount = amount
        )
    )
}

class UpdateSettlementStatusUseCase(
    private val repository: RoomExpenseRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateSettlementStatusInput, RoomExpensesOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateSettlementStatusInput): RoomExpensesOutput {
        val roomId = requireNonBlank(params.roomId, field = "roomId")
        val settlementId = requireNonBlank(params.settlementId, field = "settlementId")
        requireCondition(
            params.status != RoomSettlementStatus.UNKNOWN,
            field = "status",
            code = "INVALID_SETTLEMENT_STATUS",
            message = "Settlement status must not be UNKNOWN"
        )
        return RoomExpensesOutput(
            repository.updateSettlementStatus(roomId = roomId, settlementId = settlementId, status = params.status).getOrThrow()
        )
    }

    suspend operator fun invoke(roomId: String, settlementId: String, status: RoomSettlementStatus): Result<RoomExpensesOutput> =
        invoke(UpdateSettlementStatusInput(roomId = roomId, settlementId = settlementId, status = status))
}
