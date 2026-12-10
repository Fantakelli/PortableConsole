package com.portableconsole.presentation.emulator

import com.portableconsole.domain.model.EmulatorProfile
import com.portableconsole.domain.model.LaunchMethod
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.EmulatorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

/** Fast in-memory test double — mirrors InMemoryGameRepository's role for GameRepository. */
class InMemoryEmulatorRepository : EmulatorRepository {
    private val nextId = AtomicLong(1)
    private val profiles = MutableStateFlow<List<EmulatorProfile>>(emptyList())
    private val defaults = MutableStateFlow<Map<Platform, Long>>(emptyMap())

    override fun observeProfiles(): Flow<List<EmulatorProfile>> = profiles.asStateFlow()

    override suspend fun addProfile(displayName: String, packageId: String, platforms: List<Platform>, launchMethod: LaunchMethod) {
        val profile = EmulatorProfile(nextId.getAndIncrement(), displayName, packageId, platforms, launchMethod)
        profiles.update { it + profile }
    }

    override suspend fun deleteProfile(profile: EmulatorProfile) {
        profiles.update { list -> list.filter { it.id != profile.id } }
        defaults.update { map -> map.filterValues { it != profile.id } }
    }

    override fun observeDefaults(): Flow<Map<Platform, Long>> = defaults.asStateFlow()

    override suspend fun setDefault(platform: Platform, emulatorProfileId: Long) {
        defaults.update { it + (platform to emulatorProfileId) }
    }
}
