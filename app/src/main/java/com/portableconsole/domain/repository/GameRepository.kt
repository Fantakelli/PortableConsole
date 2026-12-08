package com.portableconsole.domain.repository

import com.portableconsole.domain.model.Game
import com.portableconsole.domain.model.ImportResult
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.model.ScannedGameEntry
import kotlinx.coroutines.flow.Flow

/** Single source of truth for the game library. Backed by Room (stage 3). */
interface GameRepository {
    fun observeGames(): Flow<List<Game>>
    suspend fun setFavorite(gameId: Long, favorite: Boolean)

    /** Marks the game as just launched: bumps launchCount, sets lastPlayedAt=now. */
    suspend fun recordLaunch(gameId: Long)

    /** Adds a game with no linked file yet (stage 4: manual add). */
    suspend fun addManualGame(title: String, platform: Platform, developer: String?, description: String)

    /**
     * Saves scanned folder entries, skipping any whose contentUri is already
     * in the library (so re-scanning the same folder doesn't duplicate rows).
     */
    suspend fun importScannedGames(entries: List<ScannedGameEntry>): ImportResult
}
