package com.uzuu.letplay.data.keo.dto

import com.google.gson.annotations.SerializedName

data class ExpenseAllocationDto(
    @SerializedName("membershipId") val membershipId: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("amount") val amount: Long? = null
)

data class ExpenseAllocationRequestDto(@SerializedName("membershipId") val membershipId: String, @SerializedName("amount") val amount: Long)

data class ExpenseRequestDto(
    @SerializedName("title") val title: String,
    @SerializedName("totalAmount") val totalAmount: Long,
    @SerializedName("payers") val payers: List<ExpenseAllocationRequestDto>,
    @SerializedName("shares") val shares: List<ExpenseAllocationRequestDto>,
    @SerializedName("note") val note: String? = null
)

data class RoomExpenseDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("totalAmount") val totalAmount: Long? = null,
    @SerializedName("note") val note: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("payers") val payers: List<ExpenseAllocationDto>? = null,
    @SerializedName("shares") val shares: List<ExpenseAllocationDto>? = null
)

data class ExpenseAuditEntryDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("expenseId") val expenseId: String? = null,
    @SerializedName("actor") val actor: String? = null,
    @SerializedName("action") val action: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class MemberBalanceDto(
    @SerializedName("membershipId") val membershipId: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("netAmount") val netAmount: Long? = null
)

data class SuggestedTransferDto(
    @SerializedName("fromMembershipId") val fromMembershipId: String? = null,
    @SerializedName("from") val from: String? = null,
    @SerializedName("toMembershipId") val toMembershipId: String? = null,
    @SerializedName("to") val to: String? = null,
    @SerializedName("amount") val amount: Long? = null
)

data class RoomSettlementDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("fromMembershipId") val fromMembershipId: String? = null,
    @SerializedName("from") val from: String? = null,
    @SerializedName("toMembershipId") val toMembershipId: String? = null,
    @SerializedName("to") val to: String? = null,
    @SerializedName("amount") val amount: Long? = null,
    @SerializedName("status") val status: String? = null
)

data class ExpenseBalancesDto(
    @SerializedName("members") val members: List<MemberBalanceDto>? = null,
    @SerializedName("suggestedTransfers") val suggestedTransfers: List<SuggestedTransferDto>? = null,
    @SerializedName("settlements") val settlements: List<RoomSettlementDto>? = null
)

data class RoomExpensesDto(
    @SerializedName("expenses") val expenses: List<RoomExpenseDto>? = null,
    @SerializedName("audit") val audit: List<ExpenseAuditEntryDto>? = null,
    @SerializedName("balances") val balances: ExpenseBalancesDto? = null
)

data class MyExpensesDto(
    @SerializedName("expenses") val expenses: List<RoomExpenseDto>? = null,
    @SerializedName("myBalance") val myBalance: MemberBalanceDto? = null,
    @SerializedName("settlements") val settlements: List<RoomSettlementDto>? = null
)

data class CreateSettlementRequestDto(
    @SerializedName("fromMembershipId") val fromMembershipId: String,
    @SerializedName("toMembershipId") val toMembershipId: String,
    @SerializedName("amount") val amount: Long
)

data class UpdateSettlementStatusRequestDto(@SerializedName("status") val status: String)
