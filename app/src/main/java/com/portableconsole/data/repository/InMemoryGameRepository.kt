package com.portableconsole.data.repository

import com.portableconsole.domain.model.Game
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * TEMPORARY repository with fictional sample data so the UI can be developed
 * before the Room database exists (stage 3). It will be replaced, not extended.
 */
class InMemoryGameRepository : GameRepository {

    private val now = System.currentTimeMillis()
    private val hour = 3_600_000L

    private val games = MutableStateFlow(
        listOf(
            Game(1, "Neon Drifter", Platform.ANDROID, "Pixel Forge", "Night races through a rain-soaked cyber city.", lastPlayedAt = now - 1 * hour, launchCount = 24, isFavorite = true),
            Game(2, "Crystal Quest", Platform.SNES, "Moonlight Studio", "A classic party-based fantasy adventure.", lastPlayedAt = now - 5 * hour, launchCount = 12),
            Game(3, "Pocket Monsters Arena", Platform.GBA, "Handheld Labs", "Collect and battle in tiny arenas.", lastPlayedAt = now - 26 * hour, launchCount = 40, isFavorite = true),
            Game(4, "Star Courier", Platform.PS2, "Orbit Games", "Deliver cargo across a hostile galaxy.", lastPlayedAt = now - 50 * hour, launchCount = 7),
            Game(5, "Blade of Dawn", Platform.PSP, "Katana Works", "Fast-paced action with a sword and a story.", launchCount = 0),
            Game(6, "Retro Brawlers", Platform.ARCADE, "Coin-Op Co.", "Side-scrolling beat 'em up for two players.", lastPlayedAt = now - 90 * hour, launchCount = 15, isFavorite = true),
            Game(7, "Sky Pirates 64", Platform.N64, "Cloud Nine", "Open-sky aerial combat and treasure hunting.", launchCount = 3, lastPlayedAt = now - 120 * hour),
            Game(8, "Hedgerow Heroes", Platform.GENESIS, "Blue Wave", "Speedy platforming through colourful zones.", launchCount = 9),
            Game(9, "Puzzle Pals", Platform.NDS, "Dual Screen Inc.", "Touch-friendly puzzles for short sessions.", launchCount = 18, lastPlayedAt = now - 8 * hour),
            Game(10, "Mystic Dungeon", Platform.PS1, "Old Crypt", "Turn-based dungeon crawler with permadeath.", launchCount = 5),
        )
    )

    override fun observeGames(): Flow<List<Game>> = games.asStateFlow()

    override suspend fun setFavorite(gameId: Long, favorite: Boolean) {
        games.update { list -> list.map { if (it.id == gameId) it.copy(isFavorite = favorite) else it } }
    }

    override suspend fun recordLaunch(gameId: Long) {
        val now = System.currentTimeMillis()
        games.update { list ->
            list.map { if (it.id == gameId) it.copy(lastPlayedAt = now, launchCount = it.launchCount + 1) else it }
        }
    }
}
