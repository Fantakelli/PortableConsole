package com.portableconsole.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmulatorDao {

    @Query("SELECT * FROM emulator_profiles ORDER BY displayName ASC")
    fun observeProfiles(): Flow<List<EmulatorProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProfile(profile: EmulatorProfileEntity): Long

    @Delete
    suspend fun deleteProfile(profile: EmulatorProfileEntity)

    @Query("DELETE FROM default_emulators WHERE emulatorProfileId = :profileId")
    suspend fun clearDefaultsForProfile(profileId: Long)

    @Query("SELECT * FROM default_emulators")
    fun observeDefaults(): Flow<List<DefaultEmulatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setDefault(entity: DefaultEmulatorEntity)
}
