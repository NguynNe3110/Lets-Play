package com.uzuu.letplay.domain.usecase.auth

import com.uzuu.letplay.domain.repository.AuthRepository
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput
import com.uzuu.letplay.shared.extension.map
import com.uzuu.letplay.shared.result.Result
import javax.inject.Inject

data class LogoutInput(val allDevices: Boolean = false) : BaseInput

data class LogoutOutput(val success: Boolean = true) : BaseOutput

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {

    suspend operator fun invoke(params: LogoutInput): Result<LogoutOutput> = invoke(params.allDevices)

    suspend operator fun invoke(allDevices: Boolean = false): Result<LogoutOutput> {
        val result = if (allDevices) repository.logoutAll() else repository.logout()
        return result.map { LogoutOutput(success = true) }
    }
}
