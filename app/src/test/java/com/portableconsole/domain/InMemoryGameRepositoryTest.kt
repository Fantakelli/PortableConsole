package com.portableconsole.domain

import com.portableconsole.data.repository.InMemoryGameRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Real unit tests for the one repository that exists today.
 * Room-backed repository tests will replace/extend this in stage 3.
 */
class InMemoryGameRepositoryTest {

    @Test
    fun `observeGames returns the seeded sample library`() = runTest {
        val repo = InMemoryGameRepository()
        val games = repo.observeGames().first()
        assertTrue("expected sample games to be present", games.isNotEmpty())
    }

    @Test
    fun `setFavorite toggles favorite flag for the matching game only`() = runTest {
        val repo = InMemoryGameRepository()
        val before = repo.observeGames().first()
        val target = before.first { !it.isFavorite }

        repo.setFavorite(target.id, true)

        val after = repo.observeGames().first()
        assertTrue(after.first { it.id == target.id }.isFavorite)
        // every other game's favorite flag must be unchanged
        val others = before.filter { it.id != target.id }
        val othersAfter = after.filter { it.id != target.id }
        assertEquals(others.map { it.id to it.isFavorite }, othersAfter.map { it.id to it.isFavorite })
    }

    @Test
    fun `setFavorite on unknown id changes nothing`() = runTest {
        val repo = InMemoryGameRepository()
        val before = repo.observeGames().first()

        repo.setFavorite(gameId = 999_999L, favorite = true)

        val after = repo.observeGames().first()
        assertEquals(before, after)
    }
}
