package com.uzuu.letplay.domain.model

data class RoomExpenseAllocation(val membershipId: String = "", val displayName: String = "", val amount: Long = 0L)

data class RoomExpense(
    val id: String = "",
    val title: String = "",
    val totalAmount: Long = 0L,
    val note: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val payers: List<RoomExpenseAllocation> = emptyList(),
    val shares: List<RoomExpenseAllocation> = emptyList()
)

data class ExpenseAuditEntry(
    val id: String = "",
    val expenseId: String = "",
    val actor: String = "",
    val action: String = "",
    val description: String = "",
    val createdAt: String? = null
)

data class MemberBalance(val membershipId: String = "", val displayName: String = "", val netAmount: Long = 0L)

data class SuggestedTransfer(
    val fromMembershipId: String = "",
    val from: String = "",
    val toMembershipId: String = "",
    val to: String = "",
    val amount: Long = 0L
)

data class RoomSettlement(
    val id: String = "",
    val fromMembershipId: String = "",
    val from: String = "",
    val toMembershipId: String = "",
    val to: String = "",
    val amount: Long = 0L,
    val status: RoomSettlementStatus = RoomSettlementStatus.UNKNOWN
)

data class BalanceSummary(
    val members: List<MemberBalance> = emptyList(),
    val suggestedTransfers: List<SuggestedTransfer> = emptyList(),
    val settlements: List<RoomSettlement> = emptyList()
)

typealias ExpenseBalances = BalanceSummary

data class RoomExpenses(
    val expenses: List<RoomExpense> = emptyList(),
    val audit: List<ExpenseAuditEntry> = emptyList(),
    val balances: BalanceSummary = BalanceSummary()
)

data class MyExpenses(
    val expenses: List<RoomExpense> = emptyList(),
    val myBalance: MemberBalance? = null,
    val settlements: List<RoomSettlement> = emptyList()
)
