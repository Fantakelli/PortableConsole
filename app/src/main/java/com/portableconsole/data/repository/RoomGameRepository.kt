package com.portableconsole.data.repository

import com.portableconsole.data.local.GameDao
import com.portableconsole.data.local.GameEntity
import com.portableconsole.domain.model.Game
import com.portableconsole.domain.model.ImportResult
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.model.ScannedGameEntry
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

    override suspend fun addManualGame(title: String, platform: Platform, developer: String?, description: String) {
        dao.insert(
            GameEntity(
                title = title,
                platform = platform.name,
                developer = developer?.takeIf { it.isNotBlank() },
                description = description,
                coverUri = null,
                lastPlayedAt = null,
                launchCount = 0,
                isFavorite = false,
                contentUri = null,
            )
        )
    }

    override suspend fun importScannedGames(entries: List<ScannedGameEntry>): ImportResult {
        val existing = dao.allContentUris().toSet()
        val newEntries = entries.filter { it.contentUri !in existing }
        if (newEntries.isNotEmpty()) {
            dao.insertAll(
                newEntries.map { entry ->
                    GameEntity(
                        title = entry.title,
                        platform = entry.platform.name,
                        developer = null,
                        description = "",
                        coverUri = null,
                        lastPlayedAt = null,
                        launchCount = 0,
                        isFavorite = false,
                        contentUri = entry.contentUri,
                    )
                }
            )
        }
        return ImportResult(added = newEntries.size, skipped = entries.size - newEntries.size)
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
    contentUri = contentUri,
)
