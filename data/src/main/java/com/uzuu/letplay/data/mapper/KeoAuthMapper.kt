package com.uzuu.letplay.data.keo.mapper

import com.uzuu.letplay.data.keo.dto.AccountDto
import com.uzuu.letplay.data.keo.dto.AuthResponseDto
import com.uzuu.letplay.data.keo.dto.CronPingDto
import com.uzuu.letplay.data.keo.dto.PublicConfigDto
import com.uzuu.letplay.data.keo.dto.SystemHealthDto
import com.uzuu.letplay.domain.model.Account
import com.uzuu.letplay.domain.model.AccountSession
import com.uzuu.letplay.domain.model.CronPing
import com.uzuu.letplay.domain.model.PublicConfig
import com.uzuu.letplay.domain.model.SystemHealth

object KeoAuthMapper {

    fun mapPublicConfig(dto: PublicConfigDto?): PublicConfig = PublicConfig(
        vapidPublicKey = dto?.vapidPublicKey?.takeIf { it.isNotBlank() },
        googleClientId = dto?.googleClientId?.takeIf { it.isNotBlank() }
    )

    fun mapSystemHealth(dto: SystemHealthDto?): SystemHealth = SystemHealth(
        status = dto?.status.orEmpty(),
        database = dto?.database ?: false
    )

    fun mapCronPing(dto: CronPingDto?): CronPing = CronPing(
        status = dto?.status.orEmpty(),
        source = dto?.source.orEmpty(),
        lastPingAt = dto?.lastPingAt,
        pingCount = dto?.pingCount ?: 0L
    )

    fun mapAccount(dto: AccountDto?): Account = Account(
        id = dto?.id.orEmpty(),
        email = dto?.email.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        userCode = dto?.userCode.orEmpty()
    )

    fun mapAuthSession(dto: AuthResponseDto?): AccountSession = AccountSession(
        accessToken = dto?.accessToken.orEmpty(),
        expiresAt = dto?.expiresAt,
        account = mapAccount(dto?.account)
    )
}
