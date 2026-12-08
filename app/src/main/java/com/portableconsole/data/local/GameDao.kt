package com.portableconsole.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM games ORDER BY title ASC")
    fun observeAll(): Flow<List<GameEntity>>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(game: GameEntity): Long

    @Update
    suspend fun update(game: GameEntity)

    @Query("UPDATE games SET isFavorite = :favorite WHERE id = :gameId")
    suspend fun setFavorite(gameId: Long, favorite: Boolean)

    @Query("UPDATE games SET lastPlayedAt = :playedAt, launchCount = launchCount + 1 WHERE id = :gameId")
    suspend fun recordLaunch(gameId: Long, playedAt: Long)

    @Query("DELETE FROM games WHERE id = :gameId")
    suspend fun delete(gameId: Long)

    @Query("SELECT contentUri FROM games WHERE contentUri IS NOT NULL")
    suspend fun allContentUris(): List<String>
}
