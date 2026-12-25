package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM active_pet WHERE id = 1 LIMIT 1")
    fun observeActivePet(): Flow<PetEntity?>

    @Query("SELECT * FROM active_pet WHERE id = 1 LIMIT 1")
    suspend fun getActivePetOnce(): PetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivePet(pet: PetEntity)

    @Query("SELECT * FROM memorial_pets ORDER BY passedTimestamp DESC")
    fun observeMemorials(): Flow<List<MemorialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemorial(memorial: MemorialEntity)

    @Query("DELETE FROM memorial_pets WHERE id = :id")
    suspend fun deleteMemorialById(id: Long)

    @Query("SELECT * FROM care_logs ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentLogs(): Flow<List<CareLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CareLogEntity)

    @Query("DELETE FROM care_logs")
    suspend fun clearLogs()

    @Query("SELECT * FROM discovered_species")
    fun observeDiscoveredSpecies(): Flow<List<DiscoveredSpeciesEntity>>

    @Query("SELECT * FROM discovered_species WHERE speciesId = :speciesId LIMIT 1")
    suspend fun getDiscoveredSpeciesOnce(speciesId: String): DiscoveredSpeciesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiscoveredSpecies(entity: DiscoveredSpeciesEntity)
}
