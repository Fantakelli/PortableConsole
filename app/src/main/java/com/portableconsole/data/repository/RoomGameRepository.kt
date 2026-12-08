package com.portableconsole.data.repository

import com.portableconsole.data.local.GameDao
import com.portableconsole.data.local.GameEntity
import com.portableconsole.domain.model.Game
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomGameRepository(private val dao: GameDao) : GameRepository {

    override fun observeGames(): Flow<List<Game>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun setFavorite(gameId: Long, favorite: Boolean) {
        dao.setFavorite(gameId, favorite)
    }

    override suspend fun recordLaunch(gameId: Long) {
        dao.recordLaunch(gameId, playedAt = System.currentTimeMillis())
    }
}

/**
 * Entity -> domain mapping. An unrecognized/corrupted platform string falls
 * back to PC rather than crashing the whole library screen over one bad row.
 */
fun GameEntity.toDomain(): Game = Game(
    id = id,
    title = title,
    platform = runCatching { Platform.valueOf(platform) }.getOrDefault(Platform.PC),
    developer = developer,
    description = description,
    coverUri = coverUri,
    lastPlayedAt = lastPlayedAt,
    launchCount = launchCount,
    isFavorite = isFavorite,
)
