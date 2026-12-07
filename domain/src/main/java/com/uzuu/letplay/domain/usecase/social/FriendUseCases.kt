package com.uzuu.letplay.domain.usecase.social

import com.uzuu.letplay.domain.model.BlockedAccount
import com.uzuu.letplay.domain.model.Friend
import com.uzuu.letplay.domain.model.FriendCodeInfo
import com.uzuu.letplay.domain.model.FriendRequest
import com.uzuu.letplay.domain.model.FriendRequests
import com.uzuu.letplay.domain.model.UserLookupResult
import com.uzuu.letplay.domain.repository.SocialRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseNoInputUseCase
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.BaseUseCase
import com.uzuu.letplay.domain.usecase.base.NoInput
import com.uzuu.letplay.domain.usecase.base.NoOutput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.domain.usecase.base.requireNonBlank
import com.uzuu.letplay.domain.usecase.base.requireSixDigitCode
import com.uzuu.letplay.shared.error.DefaultErrorMapper
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.logging.AppLogger
import com.uzuu.letplay.shared.logging.NoOpLogger
import com.uzuu.letplay.shared.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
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

class GetFriendsOverviewUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<FriendsOverviewOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): FriendsOverviewOutput = coroutineScope {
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

class GetMyFriendCodeUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseNoInputUseCase<FriendCodeOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: NoInput): FriendCodeOutput = FriendCodeOutput(repository.getMyFriendCode().getOrThrow())
}

class LookupUserByCodeUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<LookupUserByCodeInput, UserLookupOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: LookupUserByCodeInput): UserLookupOutput {
        val code = requireSixDigitCode(params.userCode)
        return UserLookupOutput(repository.lookupUserByCode(code).getOrThrow())
    }

    suspend operator fun invoke(userCode: String): Result<UserLookupOutput> = invoke(LookupUserByCodeInput(userCode))
}

class SendFriendRequestUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<SendFriendRequestInput, FriendRequestOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: SendFriendRequestInput): FriendRequestOutput {
        val cleanAccountId = params.targetAccountId?.trim()?.takeIf { it.isNotEmpty() }
        val cleanCode = params.userCode?.trim()?.takeIf { it.isNotEmpty() }?.let { requireSixDigitCode(it) }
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
        return FriendRequestOutput(request)
    }

    suspend operator fun invoke(targetAccountId: String? = null, userCode: String? = null): Result<FriendRequestOutput> =
        invoke(SendFriendRequestInput(targetAccountId = targetAccountId, userCode = userCode))
}

class CancelFriendRequestUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<CancelFriendRequestInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: CancelFriendRequestInput): NoOutput {
        val requestId = requireNonBlank(params.requestId, field = "requestId")
        repository.cancelFriendRequest(requestId).getOrThrow()
        return NoOutput
    }

    suspend operator fun invoke(requestId: String): Result<NoOutput> = invoke(CancelFriendRequestInput(requestId))
}

class RespondFriendRequestUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<RespondFriendRequestInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: RespondFriendRequestInput): NoOutput {
        val requestId = requireNonBlank(params.requestId, field = "requestId")
        if (params.accept) {
            repository.acceptFriendRequest(requestId).getOrThrow()
        } else {
            repository.rejectFriendRequest(requestId).getOrThrow()
        }
        return NoOutput
    }

    suspend operator fun invoke(requestId: String, accept: Boolean): Result<NoOutput> =
        invoke(RespondFriendRequestInput(requestId = requestId, accept = accept))
}

class UpdateBlockStatusUseCase(
    private val repository: SocialRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    logger: AppLogger = NoOpLogger,
    errorMapper: ErrorMapper = DefaultErrorMapper
) : BaseUseCase<UpdateBlockStatusInput, NoOutput>(dispatcher, logger, errorMapper) {

    override suspend fun execute(params: UpdateBlockStatusInput): NoOutput {
        val userId = requireNonBlank(params.userId, field = "userId")
        if (params.block) {
            repository.blockUser(userId).getOrThrow()
        } else {
            repository.unblockUser(userId).getOrThrow()
        }
        return NoOutput
    }

    suspend operator fun invoke(userId: String, block: Boolean): Result<NoOutput> =
        invoke(UpdateBlockStatusInput(userId = userId, block = block))
}
