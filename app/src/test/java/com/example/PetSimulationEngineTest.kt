package com.example

import com.example.data.PetEntity
import com.example.game.PetSimulationEngine
import com.example.model.CareSpeed
import com.example.model.FoodItem
import com.example.model.LifeStage
import com.example.model.PetSpecies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PetSimulationEngineTest {

    @Test
    fun eggHatchesIntoPipo() {
        val egg = PetEntity.createNewEgg(name = "Pixo", now = 1000L)
        val result = PetSimulationEngine.step(
            current = egg,
            elapsedSeconds = 25f,
            speed = CareSpeed.ACTIVE,
            nowMillis = 26000L
        )
        assertTrue(result.hatched)
        assertEquals(PetSpecies.PIPO.id, result.pet.speciesId)
        assertEquals(LifeStage.BABY.name, result.pet.stageName)
    }

    @Test
    fun wellCaredBabyEvolvesIntoSoli() {
        val baby = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.PIPO.id,
            stageName = LifeStage.BABY.name,
            ageSeconds = CareSpeed.FAST_DEMO.babyToChildSeconds - 1L,
            hunger = 88f,
            happiness = 90f,
            health = 95f,
            careMistakes = 0
        )
        val result = PetSimulationEngine.step(baby, 2f, CareSpeed.FAST_DEMO, 5000L)
        assertEquals(PetSpecies.SOLI, result.evolvedTo)
        assertEquals(LifeStage.CHILD.name, result.pet.stageName)
    }

    @Test
    fun neglectedChildEvolvesIntoChispa() {
        val child = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.NUBI.id,
            stageName = LifeStage.CHILD.name,
            ageSeconds = CareSpeed.FAST_DEMO.childToAdultSeconds,
            hunger = 45f,
            happiness = 40f,
            health = 40f,
            careMistakes = 4,
            careScoreAccum = 420f,
            careScoreSamples = 10L
        )
        val next = PetSimulationEngine.evaluateEvolution(child, CareSpeed.FAST_DEMO)
        assertEquals(PetSpecies.CHISPA, next)
    }

    @Test
    fun excellentChildEvolvesIntoAurelio() {
        val child = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.SOLI.id,
            stageName = LifeStage.CHILD.name,
            ageSeconds = CareSpeed.FAST_DEMO.childToAdultSeconds,
            hunger = 90f,
            happiness = 92f,
            health = 95f,
            careMistakes = 0,
            careScoreAccum = 920f,
            careScoreSamples = 10L
        )
        val next = PetSimulationEngine.evaluateEvolution(child, CareSpeed.FAST_DEMO)
        assertEquals(PetSpecies.AURELIO, next)
    }

    @Test
    fun feedingAndCleaningRestoreStats() {
        val dirtyHungry = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.PIPO.id,
            stageName = LifeStage.BABY.name,
            hunger = 30f,
            happiness = 40f,
            cleanliness = 40f,
            poopCount = 2
        )
        val fed = PetSimulationEngine.applyFood(dirtyHungry, FoodItem.ONIGIRI, 1000L)
        assertTrue(fed.hunger > dirtyHungry.hunger)
        assertTrue(fed.happiness > dirtyHungry.happiness)

        val cleaned = PetSimulationEngine.applyClean(fed, 2000L)
        assertEquals(0, cleaned.poopCount)
        assertEquals(100f, cleaned.cleanliness, 0.01f)
    }

    @Test
    fun prolongedNeglectCausesPassing() {
        val starving = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.PIPO.id,
            stageName = LifeStage.BABY.name,
            hunger = 0f,
            happiness = 5f,
            health = 10f,
            isSick = true,
            poopCount = 4,
            cleanliness = 5f
        )
        val result = PetSimulationEngine.step(starving, 600f, CareSpeed.FAST_DEMO, 600_000L)
        assertTrue(result.passedAway)
        assertFalse(result.pet.isAlive)
    }

    @Test
    fun sweetBabyEvolvesIntoMochi() {
        val baby = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.PIPO.id,
            stageName = LifeStage.BABY.name,
            ageSeconds = CareSpeed.FAST_DEMO.babyToChildSeconds - 1L,
            hunger = 80f,
            happiness = 90f,
            health = 85f,
            treatsCount = 2
        )
        val result = PetSimulationEngine.step(baby, 2f, CareSpeed.FAST_DEMO, 5000L)
        assertEquals(PetSpecies.MOCHI, result.evolvedTo)
    }

    @Test
    fun decoratedRoomEvolvesIntoKitsu() {
        val child = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.SOLI.id,
            stageName = LifeStage.CHILD.name,
            ageSeconds = CareSpeed.FAST_DEMO.childToAdultSeconds,
            hunger = 65f,
            happiness = 65f,
            health = 72f,
            bond = 34f,
            careMistakes = 1,
            equippedFurnitureCsv = "plant",
            careScoreAccum = 650f,
            careScoreSamples = 10L
        )
        assertEquals(PetSpecies.KITSU, PetSimulationEngine.evaluateEvolution(child, CareSpeed.FAST_DEMO))
    }

    @Test
    fun gameRewardGrantsCoins() {
        val pet = PetEntity.createNewEgg(now = 0L).copy(
            speciesId = PetSpecies.PIPO.id,
            stageName = LifeStage.BABY.name,
            coins = 20
        )
        val rewarded = PetSimulationEngine.applyGameReward(pet, won = true, bonusScore = 5, coinsEarned = 25, nowMillis = 2000L)
        assertEquals(45, rewarded.coins)
    }
}
