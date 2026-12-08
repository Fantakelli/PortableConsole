package com.portableconsole.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real Room tests against an in-memory database — these need the Android
 * SQLite driver, which is why they're instrumented (androidTest) rather than
 * plain JVM unit tests.
 */
@RunWith(AndroidJUnit4::class)
class GameDaoTest {

    private lateinit var db: PortableConsoleDatabase
    private lateinit var dao: GameDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, PortableConsoleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.gameDao()
    }

    @After
    fun tearDown() { db.close() }

    private fun entity(title: String, favorite: Boolean = false) = GameEntity(
        title = title, platform = "ANDROID", developer = null, description = "",
        coverUri = null, lastPlayedAt = null, launchCount = 0, isFavorite = favorite,
    )

    @Test
    fun insertAndObserve_returnsInsertedGame() = runBlocking {
        dao.insert(entity("Test Game"))
        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Test Game", all.first().title)
    }

    @Test
    fun setFavorite_updatesOnlyTargetRow() = runBlocking {
        val idA = dao.insert(entity("Game A"))
        val idB = dao.insert(entity("Game B"))

        dao.setFavorite(idA, true)

        val all = dao.observeAll().first()
        assertTrue(all.first { it.id == idA }.isFavorite)
        assertTrue(!all.first { it.id == idB }.isFavorite)
    }

    @Test
    fun recordLaunch_incrementsCountAndSetsTimestamp() = runBlocking {
        val id = dao.insert(entity("Game C"))

        dao.recordLaunch(id, playedAt = 12345L)

        val row = dao.observeAll().first().first { it.id == id }
        assertEquals(1, row.launchCount)
        assertEquals(12345L, row.lastPlayedAt)
    }

    @Test
    fun delete_removesRow() = runBlocking {
        val id = dao.insert(entity("Game D"))
        dao.delete(id)
        assertTrue(dao.observeAll().first().isEmpty())
    }
}
