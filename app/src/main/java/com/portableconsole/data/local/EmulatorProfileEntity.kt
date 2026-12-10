package com.portableconsole.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * supportedPlatforms stored as a comma-joined list of Platform enum names
 * (e.g. "NES,SNES,GBA") rather than a join table — simple and fine at this
 * scale; revisit only if per-platform queries on this table are ever needed.
 */
@Entity(tableName = "emulator_profiles")
data class EmulatorProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val packageId: String,
    val supportedPlatforms: String,
    val launchMethod: String,
)

/** One row per platform that has a chosen default emulator. */
@Entity(tableName = "default_emulators")
data class DefaultEmulatorEntity(
    @PrimaryKey val platform: String,
    val emulatorProfileId: Long,
)
