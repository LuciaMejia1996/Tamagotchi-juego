package com.example.data

import com.example.model.PetSpecies
import kotlinx.coroutines.flow.Flow

class PetRepository(private val dao: PetDao) {
    val activePet: Flow<PetEntity?> = dao.observeActivePet()
    val memorials: Flow<List<MemorialEntity>> = dao.observeMemorials()
    val recentLogs: Flow<List<CareLogEntity>> = dao.observeRecentLogs()
    val discoveredSpecies: Flow<List<DiscoveredSpeciesEntity>> = dao.observeDiscoveredSpecies()

    suspend fun getActivePetOnce(): PetEntity? = dao.getActivePetOnce()

    suspend fun savePet(pet: PetEntity) {
        dao.upsertActivePet(pet)
    }

    suspend fun markSpeciesDiscovered(species: PetSpecies, timestamp: Long = System.currentTimeMillis()) {
        val existing = dao.getDiscoveredSpeciesOnce(species.id)
        if (existing == null) {
            dao.upsertDiscoveredSpecies(
                DiscoveredSpeciesEntity(
                    speciesId = species.id,
                    firstDiscoveredTimestamp = timestamp,
                    timesReached = 1
                )
            )
        } else {
            dao.upsertDiscoveredSpecies(
                existing.copy(timesReached = existing.timesReached + 1)
            )
        }
    }

    suspend fun recordEvolutionDiscovery(species: PetSpecies, timestamp: Long = System.currentTimeMillis()) {
        val existing = dao.getDiscoveredSpeciesOnce(species.id)
        if (existing == null) {
            dao.upsertDiscoveredSpecies(
                DiscoveredSpeciesEntity(
                    speciesId = species.id,
                    firstDiscoveredTimestamp = timestamp,
                    timesReached = 1
                )
            )
        } else {
            dao.upsertDiscoveredSpecies(existing.copy(timesReached = existing.timesReached + 1))
        }
    }

    suspend fun ensureEggDiscovered() {
        val existing = dao.getDiscoveredSpeciesOnce(PetSpecies.EGG.id)
        if (existing == null) {
            dao.upsertDiscoveredSpecies(
                DiscoveredSpeciesEntity(
                    speciesId = PetSpecies.EGG.id,
                    firstDiscoveredTimestamp = System.currentTimeMillis(),
                    timesReached = 1
                )
            )
        }
    }

    suspend fun addLog(iconType: String, message: String, timestamp: Long = System.currentTimeMillis()) {
        dao.insertLog(CareLogEntity(timestamp = timestamp, iconType = iconType, message = message))
    }

    suspend fun clearLogs() {
        dao.clearLogs()
    }

    suspend fun recordMemorial(memorial: MemorialEntity) {
        dao.insertMemorial(memorial)
    }

    suspend fun deleteMemorial(id: Long) {
        dao.deleteMemorialById(id)
    }
}
