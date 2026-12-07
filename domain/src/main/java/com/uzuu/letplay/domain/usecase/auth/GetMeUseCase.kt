package com.uzuu.letplay.domain.usecase.auth

import com.uzuu.letplay.domain.model.AuthUser
import com.uzuu.letplay.domain.repository.AuthRepository
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class GetMeOutput(val user: AuthUser) : BaseOutput

class GetMeUseCase @Inject constructor(private val repository: AuthRepository) {

    suspend operator fun invoke(): Result<GetMeOutput> = repository.getMe().map(::GetMeOutput)
}
