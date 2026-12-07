package com.portableconsole.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.portableconsole.domain.model.Game
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.GameRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlatformSummary(val platform: Platform, val gameCount: Int)

data class HomeUiState(
    val hero: Game? = null,
    val continuePlaying: List<Game> = emptyList(),
    val recentlyPlayed: List<Game> = emptyList(),
    val favorites: List<Game> = emptyList(),
    val myGames: List<Game> = emptyList(),
    val platforms: List<PlatformSummary> = emptyList(),
)

class HomeViewModel(private val repository: GameRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeGames()
        .map(::buildState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun toggleFavorite(game: Game) {
        viewModelScope.launch { repository.setFavorite(game.id, !game.isFavorite) }
    }

    private fun buildState(games: List<Game>): HomeUiState {
        val played = games.filter { it.lastPlayedAt != null }.sortedByDescending { it.lastPlayedAt }
        return HomeUiState(
            hero = played.firstOrNull() ?: games.firstOrNull(),
            continuePlaying = played.take(5),
            recentlyPlayed = played.take(10),
            favorites = games.filter { it.isFavorite },
            myGames = games.sortedBy { it.title },
            platforms = games.groupBy { it.platform }
                .map { (p, list) -> PlatformSummary(p, list.size) }
                .sortedBy { it.platform.ordinal },
        )
    }

    companion object {
        fun factory(repository: GameRepository) = viewModelFactory {
            initializer { HomeViewModel(repository) }
        }
    }
}
