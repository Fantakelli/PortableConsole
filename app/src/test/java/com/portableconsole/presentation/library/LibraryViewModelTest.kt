package com.portableconsole.presentation.library

import com.portableconsole.data.repository.InMemoryGameRepository
import com.portableconsole.domain.model.Platform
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
class LibraryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() { kotlinx.coroutines.Dispatchers.setMain(dispatcher) }

    @After
    fun tearDown() { kotlinx.coroutines.Dispatchers.resetMain() }

    @Test
    fun `search query filters by title, case-insensitively`() = runTest {
        val vm = LibraryViewModel(InMemoryGameRepository())
        val initial = vm.uiState.first { it.games.isNotEmpty() }
        assertTrue(initial.games.size > 1)

        vm.setQuery("neon")
        dispatcher.scheduler.advanceUntilIdle()

        val filtered = vm.uiState.first()
        assertTrue(filtered.games.isNotEmpty())
        assertTrue(filtered.games.all { it.title.contains("neon", ignoreCase = true) })
    }

    @Test
    fun `platform filter restricts results to that platform only`() = runTest {
        val vm = LibraryViewModel(InMemoryGameRepository())
        vm.uiState.first { it.games.isNotEmpty() }

        vm.setPlatformFilter(Platform.SNES)
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.first()
        assertTrue(state.games.isNotEmpty())
        assertTrue(state.games.all { it.platform == Platform.SNES })
    }

    @Test
    fun `sort order TITLE_AZ orders case-insensitively ascending`() = runTest {
        val vm = LibraryViewModel(InMemoryGameRepository())
        vm.uiState.first { it.games.isNotEmpty() }

        vm.setSortOrder(SortOrder.TITLE_AZ)
        dispatcher.scheduler.advanceUntilIdle()

        val titles = vm.uiState.first().games.map { it.title.lowercase() }
        assertEquals(titles.sorted(), titles)
    }

    @Test
    fun `sort order MOST_PLAYED orders launchCount descending`() = runTest {
        val vm = LibraryViewModel(InMemoryGameRepository())
        vm.uiState.first { it.games.isNotEmpty() }

        vm.setSortOrder(SortOrder.MOST_PLAYED)
        dispatcher.scheduler.advanceUntilIdle()

        val counts = vm.uiState.first().games.map { it.launchCount }
        assertEquals(counts.sortedDescending(), counts)
    }

        @Test
    fun `clearing the platform filter back to null shows all platforms again`() = runTest {
        val vm = LibraryViewModel(InMemoryGameRepository())
        val allCount = vm.uiState.first { it.games.isNotEmpty() }.games.size

        vm.setPlatformFilter(Platform.SNES)
        dispatcher.scheduler.advanceUntilIdle()

        val filtered = vm.uiState.first { it.filter.platform == Platform.SNES }
        assertTrue(filtered.games.all { it.platform == Platform.SNES })

        vm.setPlatformFilter(null)
        dispatcher.scheduler.advanceUntilIdle()

        val restored = vm.uiState.first {
            it.filter.platform == null && it.games.size == allCount
        }
        assertEquals(allCount, restored.games.size)
    }
    }
}
