package com.portableconsole.domain.repository

import com.portableconsole.domain.model.Game
import kotlinx.coroutines.flow.Flow

/** Single source of truth for the game library. Implemented by Room in stage 3. */
interface GameRepository {
    fun observeGames(): Flow<List<Game>>
    suspend fun setFavorite(gameId: Long, favorite: Boolean)
}
