package com.portableconsole.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room row for a single library entry. `platform` is stored as the enum's
 * name (e.g. "SNES") rather than its ordinal, so reordering Platform values
 * in the future can't silently corrupt existing data.
 */
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val platform: String,
    val developer: String?,
    val description: String,
    val coverUri: String?,
    val lastPlayedAt: Long?,
    val launchCount: Int,
    val isFavorite: Boolean,
    /** SAF content:// URI of the game file; null for manually-added entries. */
    val contentUri: String? = null,
)
