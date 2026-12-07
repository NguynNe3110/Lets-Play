package com.uzuu.letplay.di

import com.uzuu.letplay.composition.keo.GoogleServerClientId
import com.uzuu.letplay.composition.keo.KeoBaseUrl
import com.uzuu.letplay.domain.repository.AccountAuthRepository
import com.uzuu.letplay.domain.repository.AppPreferencesRepository
import com.uzuu.letplay.domain.repository.MomentRepository
import com.uzuu.letplay.domain.repository.PhotoRepository
import com.uzuu.letplay.domain.repository.RoomAvailabilityRepository
import com.uzuu.letplay.domain.repository.RoomCollaborationRepository
import com.uzuu.letplay.domain.repository.RoomExpenseRepository
import com.uzuu.letplay.domain.repository.RoomIntegrationRepository
import com.uzuu.letplay.domain.repository.RoomMembershipRepository
import com.uzuu.letplay.domain.repository.RoomProposalRepository
import com.uzuu.letplay.domain.repository.SocialRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt EntryPoint for retrieving Kèo dependencies and runtime config from [SingletonComponent].
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface KeoEntryPoint {
    @KeoBaseUrl
    fun keoBaseUrl(): String

    @GoogleServerClientId
    fun googleServerClientId(): String

    fun accountAuthRepository(): AccountAuthRepository
    fun appPreferencesRepository(): AppPreferencesRepository
    fun roomMembershipRepository(): RoomMembershipRepository
    fun roomProposalRepository(): RoomProposalRepository
    fun roomAvailabilityRepository(): RoomAvailabilityRepository
    fun roomCollaborationRepository(): RoomCollaborationRepository
    fun roomExpenseRepository(): RoomExpenseRepository
    fun roomIntegrationRepository(): RoomIntegrationRepository
    fun momentRepository(): MomentRepository
    fun photoRepository(): PhotoRepository
    fun socialRepository(): SocialRepository
}
