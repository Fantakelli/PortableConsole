package com.portableconsole.presentation.home

import com.portableconsole.data.repository.InMemoryGameRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() { kotlinx.coroutines.Dispatchers.setMain(dispatcher) }

    @After
    fun tearDown() { kotlinx.coroutines.Dispatchers.resetMain() }

    @Test
    fun `uiState groups played games into recentlyPlayed ordered by recency`() = runTest {
        val repository = InMemoryGameRepository()
        val viewModel = HomeViewModel(repository)

        val state = viewModel.uiState.first { it.recentlyPlayed.isNotEmpty() }

        val timestamps = state.recentlyPlayed.mapNotNull { it.lastPlayedAt }
        assertEquals(timestamps.sortedDescending(), timestamps)
    }

    @Test
    fun `uiState favorites only contains games marked favorite`() = runTest {
        val repository = InMemoryGameRepository()
        val viewModel = HomeViewModel(repository)

        val state = viewModel.uiState.first { it.myGames.isNotEmpty() }

        assertTrue(state.favorites.all { it.isFavorite })
    }

    @Test
    fun `toggleFavorite flips the flag for the given game`() = runTest {
        val repository = InMemoryGameRepository()
        val viewModel = HomeViewModel(repository)
        val initial = viewModel.uiState.first { it.myGames.isNotEmpty() }
        val target = initial.myGames.first { !it.isFavorite }

        viewModel.toggleFavorite(target)
        dispatcher.scheduler.advanceUntilIdle()

        val updated = viewModel.uiState.first()
        assertTrue(updated.myGames.first { it.id == target.id }.isFavorite)
    }
}
