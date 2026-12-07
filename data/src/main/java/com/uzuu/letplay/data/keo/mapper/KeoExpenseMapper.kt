package com.uzuu.letplay.data.keo.mapper

import com.uzuu.letplay.data.keo.dto.ExpenseAllocationDto
import com.uzuu.letplay.data.keo.dto.ExpenseAllocationRequestDto
import com.uzuu.letplay.data.keo.dto.ExpenseAuditEntryDto
import com.uzuu.letplay.data.keo.dto.ExpenseBalancesDto
import com.uzuu.letplay.data.keo.dto.MemberBalanceDto
import com.uzuu.letplay.data.keo.dto.MyExpensesDto
import com.uzuu.letplay.data.keo.dto.RoomExpenseDto
import com.uzuu.letplay.data.keo.dto.RoomExpensesDto
import com.uzuu.letplay.data.keo.dto.RoomSettlementDto
import com.uzuu.letplay.data.keo.dto.SuggestedTransferDto
import com.uzuu.letplay.domain.model.BalanceSummary
import com.uzuu.letplay.domain.model.ExpenseAuditEntry
import com.uzuu.letplay.domain.model.MemberBalance
import com.uzuu.letplay.domain.model.MyExpenses
import com.uzuu.letplay.domain.model.RoomExpense
import com.uzuu.letplay.domain.model.RoomExpenseAllocation
import com.uzuu.letplay.domain.model.RoomExpenses
import com.uzuu.letplay.domain.model.RoomSettlement
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.model.SuggestedTransfer

object KeoExpenseMapper {

    fun mapRoomExpenses(dto: RoomExpensesDto?): RoomExpenses = RoomExpenses(
        expenses = dto?.expenses.orEmpty().map(::mapExpense),
        audit = dto?.audit.orEmpty().map(::mapAuditEntry),
        balances = mapBalances(dto?.balances)
    )

    fun mapMyExpenses(dto: MyExpensesDto?): MyExpenses = MyExpenses(
        expenses = dto?.expenses.orEmpty().map(::mapExpense),
        myBalance = dto?.myBalance?.let(::mapMemberBalance),
        settlements = dto?.settlements.orEmpty().map(::mapSettlement)
    )

    fun mapExpense(dto: RoomExpenseDto?): RoomExpense = RoomExpense(
        id = dto?.id.orEmpty(),
        title = dto?.title.orEmpty(),
        totalAmount = dto?.totalAmount ?: 0L,
        note = dto?.note,
        createdAt = dto?.createdAt,
        updatedAt = dto?.updatedAt,
        payers = dto?.payers.orEmpty().map(::mapAllocation),
        shares = dto?.shares.orEmpty().map(::mapAllocation)
    )

    fun mapAllocation(dto: ExpenseAllocationDto?): RoomExpenseAllocation = RoomExpenseAllocation(
        membershipId = dto?.membershipId.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        amount = dto?.amount ?: 0L
    )

    fun mapAllocationRequest(allocation: RoomExpenseAllocation): ExpenseAllocationRequestDto = ExpenseAllocationRequestDto(
        membershipId = allocation.membershipId,
        amount = allocation.amount
    )

    fun mapAuditEntry(dto: ExpenseAuditEntryDto?): ExpenseAuditEntry = ExpenseAuditEntry(
        id = dto?.id.orEmpty(),
        expenseId = dto?.expenseId.orEmpty(),
        actor = dto?.actor.orEmpty(),
        action = dto?.action.orEmpty(),
        description = dto?.description.orEmpty(),
        createdAt = dto?.createdAt
    )

    fun mapBalances(dto: ExpenseBalancesDto?): BalanceSummary = BalanceSummary(
        members = dto?.members.orEmpty().map(::mapMemberBalance),
        suggestedTransfers = dto?.suggestedTransfers.orEmpty().map(::mapSuggestedTransfer),
        settlements = dto?.settlements.orEmpty().map(::mapSettlement)
    )

    fun mapMemberBalance(dto: MemberBalanceDto?): MemberBalance = MemberBalance(
        membershipId = dto?.membershipId.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        netAmount = dto?.netAmount ?: 0L
    )

    fun mapSuggestedTransfer(dto: SuggestedTransferDto?): SuggestedTransfer = SuggestedTransfer(
        fromMembershipId = dto?.fromMembershipId.orEmpty(),
        from = dto?.from.orEmpty(),
        toMembershipId = dto?.toMembershipId.orEmpty(),
        to = dto?.to.orEmpty(),
        amount = dto?.amount ?: 0L
    )

    fun mapSettlement(dto: RoomSettlementDto?): RoomSettlement = RoomSettlement(
        id = dto?.id.orEmpty(),
        fromMembershipId = dto?.fromMembershipId.orEmpty(),
        from = dto?.from.orEmpty(),
        toMembershipId = dto?.toMembershipId.orEmpty(),
        to = dto?.to.orEmpty(),
        amount = dto?.amount ?: 0L,
        status = RoomSettlementStatus.fromServerValue(dto?.status)
    )
}
