package com.portableconsole.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.portableconsole.domain.model.Game
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOrder(val label: String) {
    TITLE_AZ("Title A–Z"),
    RECENTLY_PLAYED("Recently Played"),
    MOST_PLAYED("Most Played"),
}

data class LibraryFilterState(
    val query: String = "",
    val platform: Platform? = null, // null = All platforms
    val sortOrder: SortOrder = SortOrder.TITLE_AZ,
)

data class LibraryUiState(
    val games: List<Game> = emptyList(),
    val availablePlatforms: List<Platform> = emptyList(),
    val filter: LibraryFilterState = LibraryFilterState(),
)

class LibraryViewModel(private val repository: GameRepository) : ViewModel() {

    private val filterState = MutableStateFlow(LibraryFilterState())

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeGames(), filterState,
    ) { games, filter ->
        val filtered = games
            .filter { filter.platform == null || it.platform == filter.platform }
            .filter { filter.query.isBlank() || it.title.contains(filter.query, ignoreCase = true) }
        val sorted = when (filter.sortOrder) {
            SortOrder.TITLE_AZ -> filtered.sortedBy { it.title.lowercase() }
            SortOrder.RECENTLY_PLAYED -> filtered.sortedByDescending { it.lastPlayedAt ?: -1L }
            SortOrder.MOST_PLAYED -> filtered.sortedByDescending { it.launchCount }
        }
        LibraryUiState(
            games = sorted,
            availablePlatforms = games.map { it.platform }.distinct().sortedBy { it.ordinal },
            filter = filter,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun setQuery(query: String) {
        filterState.value = filterState.value.copy(query = query)
    }

    fun setPlatformFilter(platform: Platform?) {
        filterState.value = filterState.value.copy(platform = platform)
    }

    fun setSortOrder(order: SortOrder) {
        filterState.value = filterState.value.copy(sortOrder = order)
    }

    fun toggleFavorite(game: Game) {
        viewModelScope.launch { repository.setFavorite(game.id, !game.isFavorite) }
    }

    companion object {
        fun factory(repository: GameRepository) = viewModelFactory {
            initializer { LibraryViewModel(repository) }
        }
    }
}
