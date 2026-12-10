package com.portableconsole.data.repository

import com.portableconsole.data.local.DefaultEmulatorEntity
import com.portableconsole.data.local.EmulatorDao
import com.portableconsole.data.local.EmulatorProfileEntity
import com.portableconsole.domain.model.EmulatorProfile
import com.portableconsole.domain.model.LaunchMethod
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.EmulatorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomEmulatorRepository(private val dao: EmulatorDao) : EmulatorRepository {

    override fun observeProfiles(): Flow<List<EmulatorProfile>> =
        dao.observeProfiles().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addProfile(displayName: String, packageId: String, platforms: List<Platform>, launchMethod: LaunchMethod) {
        dao.insertProfile(
            EmulatorProfileEntity(
                displayName = displayName,
                packageId = packageId,
                supportedPlatforms = platforms.joinToString(",") { it.name },
                launchMethod = launchMethod.name,
            )
        )
    }

    override suspend fun deleteProfile(profile: EmulatorProfile) {
        dao.clearDefaultsForProfile(profile.id)
        dao.deleteProfile(
            EmulatorProfileEntity(
                id = profile.id,
                displayName = profile.displayName,
                packageId = profile.packageId,
                supportedPlatforms = profile.supportedPlatforms.joinToString(",") { it.name },
                launchMethod = profile.launchMethod.name,
            )
        )
    }

    override fun observeDefaults(): Flow<Map<Platform, Long>> =
        dao.observeDefaults().map { list ->
            list.mapNotNull { entity ->
                runCatching { Platform.valueOf(entity.platform) }.getOrNull()?.let { it to entity.emulatorProfileId }
            }.toMap()
        }

    override suspend fun setDefault(platform: Platform, emulatorProfileId: Long) {
        dao.setDefault(DefaultEmulatorEntity(platform = platform.name, emulatorProfileId = emulatorProfileId))
    }
}

private fun EmulatorProfileEntity.toDomain(): EmulatorProfile = EmulatorProfile(
    id = id,
    displayName = displayName,
    packageId = packageId,
    supportedPlatforms = supportedPlatforms.split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { runCatching { Platform.valueOf(it) }.getOrNull() },
    launchMethod = runCatching { LaunchMethod.valueOf(launchMethod) }.getOrDefault(LaunchMethod.VIEW_INTENT),
)
