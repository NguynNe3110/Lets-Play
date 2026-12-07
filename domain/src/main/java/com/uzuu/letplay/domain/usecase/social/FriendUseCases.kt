package com.uzuu.letplay.domain.usecase.social

import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.UserLookupResult
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireSixDigitCode
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class FriendsOverviewOutput(
    val friends: List<Friend>,
    val friendRequests: FriendRequests,
    val blockedUsers: List<BlockedAccount>,
    val myFriendCode: FriendCodeInfo? = null
) : BaseOutput

data class FriendCodeOutput(val info: FriendCodeInfo) : BaseOutput
data class LookupUserByCodeInput(val userCode: String) : BaseInput
data class UserLookupOutput(val user: UserLookupResult) : BaseOutput
data class SendFriendRequestInput(val targetAccountId: String? = null, val userCode: String? = null) : BaseInput
data class FriendRequestOutput(val request: FriendRequest) : BaseOutput
data class CancelFriendRequestInput(val requestId: String) : BaseInput
data class RespondFriendRequestInput(val requestId: String, val accept: Boolean) : BaseInput
data class UpdateBlockStatusInput(val userId: String, val block: Boolean) : BaseInput

class GetFriendsOverviewUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(): Result<FriendsOverviewOutput> = runCatchingApp {
        coroutineScope {
            val friendsDeferred = async { repository.getFriends() }
            val requestsDeferred = async { repository.getFriendRequests() }
            val blockedDeferred = async { repository.getBlockedUsers() }
            val codeDeferred = async { repository.getMyFriendCode() }

            FriendsOverviewOutput(
                friends = friendsDeferred.await().getOrThrow(),
                friendRequests = requestsDeferred.await().getOrThrow(),
                blockedUsers = blockedDeferred.await().getOrThrow(),
                myFriendCode = codeDeferred.await().getOrNull()
            )
        }
    }
}

class GetMyFriendCodeUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(): Result<FriendCodeOutput> = repository.getMyFriendCode().map(::FriendCodeOutput)
}

class LookupUserByCodeUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: LookupUserByCodeInput): Result<UserLookupOutput> = invoke(params.userCode)

    suspend operator fun invoke(userCode: String): Result<UserLookupOutput> = runCatchingApp {
        val code = requireSixDigitCode(userCode)
        UserLookupOutput(repository.lookupUserByCode(code).getOrThrow())
    }
}

class SendFriendRequestUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: SendFriendRequestInput): Result<FriendRequestOutput> =
        invoke(targetAccountId = params.targetAccountId, userCode = params.userCode)

    suspend operator fun invoke(targetAccountId: String? = null, userCode: String? = null): Result<FriendRequestOutput> = runCatchingApp {
        val cleanAccountId = targetAccountId?.trim()?.takeIf { it.isNotEmpty() }
        val cleanCode = userCode?.trim()?.takeIf { it.isNotEmpty() }?.let { requireSixDigitCode(it) }
        requireCondition(
            cleanAccountId != null || cleanCode != null,
            field = "targetAccountId",
            code = "MISSING_TARGET",
            message = "Either targetAccountId or 6-digit userCode is required"
        )
        val request = if (cleanAccountId == null && cleanCode != null) {
            repository.sendFriendRequestByCode(cleanCode).getOrThrow()
        } else {
            repository.sendFriendRequest(targetAccountId = cleanAccountId, userCode = cleanCode).getOrThrow()
        }
        FriendRequestOutput(request)
    }
}

class CancelFriendRequestUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: CancelFriendRequestInput): Result<NoOutput> = invoke(params.requestId)

    suspend operator fun invoke(requestId: String): Result<NoOutput> = runCatchingApp {
        val cleanRequestId = requireNonBlank(requestId, field = "requestId")
        repository.cancelFriendRequest(cleanRequestId).getOrThrow()
        NoOutput
    }
}

class RespondFriendRequestUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: RespondFriendRequestInput): Result<NoOutput> =
        invoke(requestId = params.requestId, accept = params.accept)

    suspend operator fun invoke(requestId: String, accept: Boolean): Result<NoOutput> = runCatchingApp {
        val cleanRequestId = requireNonBlank(requestId, field = "requestId")
        if (accept) {
            repository.acceptFriendRequest(cleanRequestId).getOrThrow()
        } else {
            repository.rejectFriendRequest(cleanRequestId).getOrThrow()
        }
        NoOutput
    }
}

class UpdateBlockStatusUseCase @Inject constructor(private val repository: SocialRepository) {

    suspend operator fun invoke(params: UpdateBlockStatusInput): Result<NoOutput> = invoke(userId = params.userId, block = params.block)

    suspend operator fun invoke(userId: String, block: Boolean): Result<NoOutput> = runCatchingApp {
        val cleanUserId = requireNonBlank(userId, field = "userId")
        if (block) {
            repository.blockUser(cleanUserId).getOrThrow()
        } else {
            repository.unblockUser(cleanUserId).getOrThrow()
        }
        NoOutput
    }
}
