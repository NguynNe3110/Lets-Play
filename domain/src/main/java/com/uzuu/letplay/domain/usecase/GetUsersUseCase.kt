package com.uzuu.letplay.domain.usecase

import com.uzuu.letplay.domain.model.User
import com.uzuu.letplay.domain.repository.UserRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.domain.usecase.base.PagingInput
import com.uzuu.letplay.domain.usecase.base.requireCondition
import com.uzuu.letplay.shared.extension.getOrThrow
import com.uzuu.letplay.shared.extension.runCatchingApp
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class GetUsersInput(override val page: Int = 1, override val pageSize: Int = 10) :
    BaseInput,
    PagingInput

data class GetUsersOutput(val users: List<User>, val page: Int = 1, val pageSize: Int = users.size, val hasNext: Boolean = false) :
    BaseOutput {
    val items: List<User> get() = users
}

class GetUsersUseCase @Inject constructor(private val repository: UserRepository) {

    suspend operator fun invoke(params: GetUsersInput = GetUsersInput()): Result<GetUsersOutput> =
        invoke(page = params.page, pageSize = params.pageSize)

    suspend operator fun invoke(page: Int = 1, pageSize: Int = 10): Result<GetUsersOutput> = runCatchingApp {
        requireCondition(page > 0, field = "page", code = "INVALID_PAGING", message = "Page and pageSize must be positive")
        requireCondition(pageSize > 0, field = "pageSize", code = "INVALID_PAGING", message = "Page and pageSize must be positive")
        val pageResult = repository.getUsers(page, pageSize).getOrThrow()
        GetUsersOutput(
            users = pageResult.items,
            page = pageResult.page,
            pageSize = pageResult.pageSize,
            hasNext = pageResult.hasNext
        )
    }
}
