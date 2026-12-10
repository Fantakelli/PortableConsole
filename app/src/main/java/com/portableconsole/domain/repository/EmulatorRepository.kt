package com.portableconsole.domain.repository

import com.portableconsole.domain.model.EmulatorProfile
import com.portableconsole.domain.model.LaunchMethod
import com.portableconsole.domain.model.Platform
import kotlinx.coroutines.flow.Flow

interface EmulatorRepository {
    fun observeProfiles(): Flow<List<EmulatorProfile>>
    suspend fun addProfile(displayName: String, packageId: String, platforms: List<Platform>, launchMethod: LaunchMethod)
    suspend fun deleteProfile(profile: EmulatorProfile)

    /** Platform -> id of the EmulatorProfile chosen as default for it, if any. */
    fun observeDefaults(): Flow<Map<Platform, Long>>
    suspend fun setDefault(platform: Platform, emulatorProfileId: Long)
}
