package com.portableconsole.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.portableconsole.domain.model.Platform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [GameEntity::class, EmulatorProfileEntity::class, DefaultEmulatorEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class PortableConsoleDatabase : RoomDatabase() {

    abstract fun gameDao(): GameDao
    abstract fun emulatorDao(): EmulatorDao

    companion object {
        // internal, not private: SeedCallback below (same file, different
        // class) needs to read this after get() has assigned it.
        @Volatile internal var instance: PortableConsoleDatabase? = null

        fun get(context: Context): PortableConsoleDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): PortableConsoleDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                PortableConsoleDatabase::class.java,
                "portable_console.db",
            )
                .addCallback(SeedCallback)
                // Development-only: stage 3 has no migrations yet. Revisit
                // before any real release so users don't lose their library.
                .fallbackToDestructiveMigration()
                .build()
    }
}

/**
 * Seeds a handful of sample games the first time the database file is
 * created, so the UI isn't empty before Stage 4 (manual add / SAF folder
 * scanning) exists.
 *
 * Room only calls onCreate() when a query actually triggers DB creation,
 * which happens lazily on first use — by that point
 * `PortableConsoleDatabase.get()` has already returned and assigned
 * `instance`, so reading it here from the same file's companion object is
 * safe (it will not be null).
 */
private object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val database = PortableConsoleDatabase.instance ?: return
        CoroutineScope(Dispatchers.IO).launch {
            val dao = database.gameDao()
            if (dao.count() > 0) return@launch
            dao.insertAll(sampleGames())
        }
    }

    private fun sampleGames(): List<GameEntity> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        return listOf(
            GameEntity(title = "Neon Drifter", platform = Platform.ANDROID.name, developer = "Pixel Forge", description = "Night races through a rain-soaked cyber city.", coverUri = null, lastPlayedAt = now - 1 * hour, launchCount = 24, isFavorite = true),
            GameEntity(title = "Crystal Quest", platform = Platform.SNES.name, developer = "Moonlight Studio", description = "A classic party-based fantasy adventure.", coverUri = null, lastPlayedAt = now - 5 * hour, launchCount = 12, isFavorite = false),
            GameEntity(title = "Pocket Monsters Arena", platform = Platform.GBA.name, developer = "Handheld Labs", description = "Collect and battle in tiny arenas.", coverUri = null, lastPlayedAt = now - 26 * hour, launchCount = 40, isFavorite = true),
            GameEntity(title = "Star Courier", platform = Platform.PS2.name, developer = "Orbit Games", description = "Deliver cargo across a hostile galaxy.", coverUri = null, lastPlayedAt = now - 50 * hour, launchCount = 7, isFavorite = false),
            GameEntity(title = "Blade of Dawn", platform = Platform.PSP.name, developer = "Katana Works", description = "Fast-paced action with a sword and a story.", coverUri = null, lastPlayedAt = null, launchCount = 0, isFavorite = false),
            GameEntity(title = "Retro Brawlers", platform = Platform.ARCADE.name, developer = "Coin-Op Co.", description = "Side-scrolling beat 'em up for two players.", coverUri = null, lastPlayedAt = now - 90 * hour, launchCount = 15, isFavorite = true),
            GameEntity(title = "Sky Pirates 64", platform = Platform.N64.name, developer = "Cloud Nine", description = "Open-sky aerial combat and treasure hunting.", coverUri = null, lastPlayedAt = now - 120 * hour, launchCount = 3, isFavorite = false),
            GameEntity(title = "Hedgerow Heroes", platform = Platform.GENESIS.name, developer = "Blue Wave", description = "Speedy platforming through colourful zones.", coverUri = null, lastPlayedAt = null, launchCount = 9, isFavorite = false),
            GameEntity(title = "Puzzle Pals", platform = Platform.NDS.name, developer = "Dual Screen Inc.", description = "Touch-friendly puzzles for short sessions.", coverUri = null, lastPlayedAt = now - 8 * hour, launchCount = 18, isFavorite = false),
            GameEntity(title = "Mystic Dungeon", platform = Platform.PS1.name, developer = "Old Crypt", description = "Turn-based dungeon crawler with permadeath.", coverUri = null, lastPlayedAt = null, launchCount = 5, isFavorite = false),
        )
    }
}
