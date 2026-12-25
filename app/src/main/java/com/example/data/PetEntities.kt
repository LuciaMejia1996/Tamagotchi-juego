package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.LifeStage
import com.example.model.PetSnapshot
import com.example.model.PetSpecies
import com.example.model.RoomTheme

@Entity(tableName = "active_pet")
data class PetEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val speciesId: String,
    val stageName: String,
    val hunger: Float,
    val happiness: Float,
    val health: Float,
    val energy: Float,
    val cleanliness: Float,
    val bond: Float,
    val coins: Int = 60,
    val activeRoomThemeId: String = RoomTheme.MEADOW.id,
    val ownedRoomThemesCsv: String = RoomTheme.MEADOW.id,
    val ownedFurnitureCsv: String = "",
    val equippedFurnitureCsv: String = "",
    val ageSeconds: Long,
    val poopCount: Int,
    val isSick: Boolean,
    val isSleeping: Boolean,
    val isAlive: Boolean,
    val eggWarmTaps: Int,
    val careMistakes: Int,
    val gamesPlayed: Int,
    val gamesWon: Int,
    val feedsCount: Int,
    val treatsCount: Int,
    val healCount: Int,
    val cleanCount: Int,
    val careScoreAccum: Float,
    val careScoreSamples: Long,
    val criticalSeconds: Float,
    val poopTimerSeconds: Float,
    val sickTimerSeconds: Float,
    val sleepRecoveryAccum: Float,
    val bornTimestamp: Long,
    val lastUpdatedTimestamp: Long,
    val passingCause: String?,
    val passedTimestamp: Long?
) {
    fun toSnapshot(): PetSnapshot {
        val avgCare = if (careScoreSamples > 0L) {
            (careScoreAccum / careScoreSamples).coerceIn(0f, 100f)
        } else {
            ((hunger + happiness + health) / 3f).coerceIn(0f, 100f)
        }
        return PetSnapshot(
            id = id,
            name = name,
            species = PetSpecies.fromId(speciesId),
            stage = runCatching { LifeStage.valueOf(stageName) }.getOrDefault(LifeStage.EGG),
            hunger = hunger.coerceIn(0f, 100f),
            happiness = happiness.coerceIn(0f, 100f),
            health = health.coerceIn(0f, 100f),
            energy = energy.coerceIn(0f, 100f),
            cleanliness = cleanliness.coerceIn(0f, 100f),
            bond = bond.coerceIn(0f, 100f),
            coins = coins.coerceAtLeast(0),
            roomTheme = RoomTheme.fromId(activeRoomThemeId),
            ownedRoomThemes = ownedRoomThemesCsv.split(",").filter { it.isNotBlank() }.toSet() + RoomTheme.MEADOW.id,
            ownedFurniture = ownedFurnitureCsv.split(",").filter { it.isNotBlank() }.toSet(),
            equippedFurniture = equippedFurnitureCsv.split(",").filter { it.isNotBlank() }.toSet(),
            ageSeconds = ageSeconds,
            poopCount = poopCount.coerceIn(0, 4),
            isSick = isSick,
            isSleeping = isSleeping,
            isAlive = isAlive,
            eggWarmTaps = eggWarmTaps,
            careMistakes = careMistakes,
            gamesPlayed = gamesPlayed,
            gamesWon = gamesWon,
            feedsCount = feedsCount,
            treatsCount = treatsCount,
            healCount = healCount,
            cleanCount = cleanCount,
            careScoreAvg = avgCare,
            criticalSeconds = criticalSeconds,
            bornTimestamp = bornTimestamp,
            lastUpdatedTimestamp = lastUpdatedTimestamp,
            passingCause = passingCause,
            passedTimestamp = passedTimestamp
        )
    }

    companion object {
        fun createNewEgg(
            name: String = "Pixo",
            now: Long = System.currentTimeMillis(),
            carryCoins: Int = 60,
            carryOwnedFurnitureCsv: String = "",
            carryEquippedFurnitureCsv: String = "",
            carryRoomThemeId: String = RoomTheme.MEADOW.id,
            carryOwnedRoomThemesCsv: String = RoomTheme.MEADOW.id
        ): PetEntity = PetEntity(
            id = 1,
            name = name,
            speciesId = PetSpecies.EGG.id,
            stageName = LifeStage.EGG.name,
            hunger = 90f,
            happiness = 90f,
            health = 100f,
            energy = 100f,
            cleanliness = 100f,
            bond = 15f,
            coins = carryCoins,
            activeRoomThemeId = carryRoomThemeId,
            ownedRoomThemesCsv = carryOwnedRoomThemesCsv,
            ownedFurnitureCsv = carryOwnedFurnitureCsv,
            equippedFurnitureCsv = carryEquippedFurnitureCsv,
            ageSeconds = 0L,
            poopCount = 0,
            isSick = false,
            isSleeping = false,
            isAlive = true,
            eggWarmTaps = 0,
            careMistakes = 0,
            gamesPlayed = 0,
            gamesWon = 0,
            feedsCount = 0,
            treatsCount = 0,
            healCount = 0,
            cleanCount = 0,
            careScoreAccum = 92f,
            careScoreSamples = 1L,
            criticalSeconds = 0f,
            poopTimerSeconds = 0f,
            sickTimerSeconds = 0f,
            sleepRecoveryAccum = 0f,
            bornTimestamp = now,
            lastUpdatedTimestamp = now,
            passingCause = null,
            passedTimestamp = null
        )
    }
}

@Entity(tableName = "memorial_pets")
data class MemorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val speciesId: String,
    val stageName: String,
    val ageSeconds: Long,
    val careScoreAvg: Int,
    val careMistakes: Int,
    val gamesWon: Int,
    val feedsCount: Int,
    val passingCause: String,
    val bornTimestamp: Long,
    val passedTimestamp: Long
)

@Entity(tableName = "care_logs")
data class CareLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val iconType: String,
    val message: String
)

@Entity(tableName = "discovered_species")
data class DiscoveredSpeciesEntity(
    @PrimaryKey val speciesId: String,
    val firstDiscoveredTimestamp: Long,
    val timesReached: Int = 1
)
