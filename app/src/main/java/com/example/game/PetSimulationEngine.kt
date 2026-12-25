package com.example.game

import com.example.data.PetEntity
import com.example.model.CareSpeed
import com.example.model.EvolutionMilestoneInfo
import com.example.model.FoodItem
import com.example.model.FurnitureItem
import com.example.model.LifeStage
import com.example.model.PetSnapshot
import com.example.model.PetSpecies
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class TickResult(
    val pet: PetEntity,
    val evolvedFrom: PetSpecies? = null,
    val evolvedTo: PetSpecies? = null,
    val hatched: Boolean = false,
    val passedAway: Boolean = false,
    val gotSick: Boolean = false,
    val pooped: Boolean = false,
    val offlineSummary: String? = null
)

object PetSimulationEngine {

    fun step(
        current: PetEntity,
        elapsedSeconds: Float,
        speed: CareSpeed,
        nowMillis: Long,
        isOfflineCatchUp: Boolean = false
    ): TickResult {
        if (!current.isAlive || elapsedSeconds <= 0f) {
            return TickResult(current.copy(lastUpdatedTimestamp = nowMillis))
        }

        val dt = min(elapsedSeconds, 60f * 60f * 48f)
        val startHunger = current.hunger
        val startPoops = current.poopCount
        val startSick = current.isSick

        var pet = current
        var hatched = false
        var evolvedFrom: PetSpecies? = null
        var evolvedTo: PetSpecies? = null
        var passedAway = false
        var gotSick = false
        var pooped = false

        val stepSize = if (dt > 10f) 5f else dt
        var remaining = dt
        var ageFraction = 0f

        while (remaining > 0.001f && pet.isAlive) {
            val chunk = min(remaining, stepSize)
            remaining -= chunk

            val stage = runCatching { LifeStage.valueOf(pet.stageName) }.getOrDefault(LifeStage.EGG)
            val prevSpecies = PetSpecies.fromId(pet.speciesId)
            val equipped = pet.equippedFurnitureCsv.split(",").filter { it.isNotBlank() }.toSet()

            ageFraction += chunk * speed.ageMultiplier
            val wholeAge = ageFraction.toLong()
            ageFraction -= wholeAge
            val nextAge = pet.ageSeconds + wholeAge

            if (stage == LifeStage.EGG) {
                val hatchThreshold = (speed.eggHatchSeconds - pet.eggWarmTaps * 4L).coerceAtLeast(3L)
                if (nextAge >= hatchThreshold) {
                    hatched = true
                    evolvedFrom = PetSpecies.EGG
                    evolvedTo = PetSpecies.PIPO
                    pet = pet.copy(
                        speciesId = PetSpecies.PIPO.id,
                        stageName = LifeStage.BABY.name,
                        ageSeconds = 0L,
                        hunger = 82f,
                        happiness = 86f,
                        health = 100f,
                        energy = 95f,
                        cleanliness = 100f,
                        coins = pet.coins + 20,
                        poopCount = 0,
                        isSick = false,
                        isSleeping = false,
                        criticalSeconds = 0f
                    )
                } else {
                    pet = pet.copy(ageSeconds = nextAge)
                }
                continue
            }

            // Passive furniture perks
            val hasPlant = FurnitureItem.PLANT.id in equipped
            val hasCushion = FurnitureItem.CUSHION.id in equipped
            val hasBookshelf = FurnitureItem.BOOKSHELF.id in equipped
            val hasArcade = FurnitureItem.ARCADE.id in equipped
            val hasAquarium = FurnitureItem.AQUARIUM.id in equipped

            val sleepFactor = if (pet.isSleeping) 0.35f else 1.0f
            val stageDecayFactor = when (stage) {
                LifeStage.BABY -> 1.25f
                LifeStage.CHILD -> 1.0f
                LifeStage.ADULT -> 0.85f
                LifeStage.ELDER -> 1.15f
                else -> 1.0f
            }

            val m = speed.decayMultiplier * stageDecayFactor

            var hunger = pet.hunger - 0.145f * m * sleepFactor * chunk
            val happyFurnitureBonus = (if (hasArcade) 0.045f else 0f) + (if (hasAquarium) 0.025f else 0f)
            var happiness = pet.happiness - (0.115f * m * sleepFactor - happyFurnitureBonus) * chunk
            val sleepGainRate = if (hasCushion) 0.82f else 0.55f
            var energy = if (pet.isSleeping) {
                pet.energy + sleepGainRate * max(speed.decayMultiplier, 0.8f) * chunk
            } else {
                pet.energy - 0.095f * m * chunk
            }
            var cleanliness = pet.cleanliness - (0.045f + pet.poopCount * 0.13f) * m * chunk
            var health = pet.health
            var bond = pet.bond
            var poopCount = pet.poopCount
            var poopTimer = pet.poopTimerSeconds
            var sickTimer = pet.sickTimerSeconds
            var isSick = pet.isSick
            var isSleeping = pet.isSleeping
            var careMistakes = pet.careMistakes
            var criticalSeconds = pet.criticalSeconds
            var sleepRecovery = pet.sleepRecoveryAccum

            if (isSleeping) {
                sleepRecovery += chunk
                if (energy >= 99.5f) {
                    energy = 100f
                    isSleeping = false
                }
            }

            hunger = hunger.coerceIn(0f, 100f)
            happiness = happiness.coerceIn(0f, 100f)
            energy = energy.coerceIn(0f, 100f)
            cleanliness = cleanliness.coerceIn(0f, 100f)

            if (!isSleeping) {
                poopTimer += chunk * m
                val poopInterval = 110f
                if (poopTimer >= poopInterval && poopCount < 4) {
                    poopTimer = 0f
                    poopCount += 1
                    cleanliness = (cleanliness - 18f).coerceAtLeast(0f)
                    pooped = true
                }
            }

            var neglectRate = 0f
            if (hunger < 18f) neglectRate += 0.24f
            if (hunger <= 0.1f) neglectRate += 0.26f
            if (happiness < 15f) neglectRate += 0.10f
            if (poopCount >= 2) neglectRate += 0.08f * (poopCount - 1)
            if (cleanliness < 20f) neglectRate += 0.12f
            if (energy < 10f && !isSleeping) neglectRate += 0.12f
            if (isSick) neglectRate += 0.22f

            if (neglectRate > 0f) {
                health -= neglectRate * m * chunk
            } else if (hunger >= 60f && happiness >= 55f && poopCount == 0 && !isSick && energy >= 35f) {
                health += (0.06f + if (hasPlant) 0.04f else 0f) * chunk
            }

            health = health.coerceIn(0f, 100f)

            val sickRisk = (poopCount >= 3 || cleanliness < 18f || (hunger < 10f && health < 65f) || health < 42f)
            if (!isSick && sickRisk) {
                sickTimer += chunk * m
                if (sickTimer >= 45f) {
                    isSick = true
                    sickTimer = 0f
                    gotSick = true
                    careMistakes += 1
                }
            } else if (!sickRisk) {
                sickTimer = max(0f, sickTimer - chunk * 0.5f)
            }

            val isCritical = health <= 0.5f || (hunger <= 0.5f && health < 28f) || (isSick && health < 22f)
            if (isCritical) {
                val prevCrit = criticalSeconds
                criticalSeconds += chunk * max(speed.decayMultiplier * 0.65f, 0.5f)
                if (prevCrit < 15f && criticalSeconds >= 15f) {
                    careMistakes += 1
                }
            } else {
                criticalSeconds = max(0f, criticalSeconds - chunk * 0.8f)
            }

            if (hunger >= 55f && happiness >= 55f && health >= 65f && !isSick) {
                val bondBonus = (if (hasBookshelf) 0.02f else 0f) + (if (hasAquarium) 0.02f else 0f)
                bond = (bond + (0.025f + bondBonus) * chunk).coerceAtMost(100f)
            } else if (health < 30f || hunger < 10f) {
                bond = (bond - 0.03f * chunk).coerceAtLeast(0f)
            }

            val instantCare = hunger * 0.34f + happiness * 0.30f + health * 0.36f
            val newAccum = pet.careScoreAccum + instantCare * (chunk / 5f)
            val newSamples = pet.careScoreSamples + 1L

            val elderMaxLife = when (speed) {
                CareSpeed.CLASSIC -> 60L * 60L * 24L * 14L
                CareSpeed.ACTIVE -> 60L * 90L
                CareSpeed.FAST_DEMO -> 60L * 18L
            }

            val causeOfDeath = when {
                health <= 0f -> if (isSick) "Enfermedad sin tratar" else if (hunger <= 1f) "Desnutrición severa" else "Falta de cuidados"
                criticalSeconds >= 95f && isSick -> "Enfermedad prolongada"
                criticalSeconds >= 95f && hunger <= 1f -> "Hambre extrema"
                stage == LifeStage.ELDER && nextAge >= elderMaxLife -> "Vejez tranquila y feliz"
                else -> null
            }

            if (causeOfDeath != null) {
                passedAway = true
                pet = pet.copy(
                    hunger = hunger,
                    happiness = happiness,
                    health = 0f,
                    energy = energy,
                    cleanliness = cleanliness,
                    bond = bond,
                    ageSeconds = nextAge,
                    poopCount = poopCount,
                    isSick = isSick,
                    isSleeping = false,
                    isAlive = false,
                    careMistakes = careMistakes,
                    careScoreAccum = newAccum,
                    careScoreSamples = newSamples,
                    criticalSeconds = criticalSeconds,
                    poopTimerSeconds = poopTimer,
                    sickTimerSeconds = sickTimer,
                    sleepRecoveryAccum = sleepRecovery,
                    passingCause = causeOfDeath,
                    passedTimestamp = nowMillis
                )
                break
            }

            pet = pet.copy(
                hunger = hunger,
                happiness = happiness,
                health = health,
                energy = energy,
                cleanliness = cleanliness,
                bond = bond,
                ageSeconds = nextAge,
                poopCount = poopCount,
                isSick = isSick,
                isSleeping = isSleeping,
                careMistakes = careMistakes,
                careScoreAccum = newAccum,
                careScoreSamples = newSamples,
                criticalSeconds = criticalSeconds,
                poopTimerSeconds = poopTimer,
                sickTimerSeconds = sickTimer,
                sleepRecoveryAccum = sleepRecovery
            )

            val nextEvolution = evaluateEvolution(pet, speed)
            if (nextEvolution != null && nextEvolution != prevSpecies) {
                evolvedFrom = prevSpecies
                evolvedTo = nextEvolution
                pet = pet.copy(
                    speciesId = nextEvolution.id,
                    stageName = nextEvolution.stage.name,
                    health = (pet.health + 18f).coerceAtMost(100f),
                    energy = (pet.energy + 15f).coerceAtMost(100f),
                    happiness = (pet.happiness + 12f).coerceAtMost(100f),
                    coins = pet.coins + 35,
                    isSleeping = false
                )
            }
        }

        val summary = if (isOfflineCatchUp && dt >= 45f) {
            buildOfflineSummary(
                elapsedSeconds = dt,
                startHunger = startHunger,
                endHunger = pet.hunger,
                startPoops = startPoops,
                endPoops = pet.poopCount,
                becameSick = !startSick && pet.isSick,
                evolvedTo = evolvedTo,
                passedAway = passedAway,
                name = pet.name
            )
        } else null

        return TickResult(
            pet = pet.copy(lastUpdatedTimestamp = nowMillis),
            evolvedFrom = evolvedFrom,
            evolvedTo = evolvedTo,
            hatched = hatched,
            passedAway = passedAway,
            gotSick = gotSick,
            pooped = pooped,
            offlineSummary = summary
        )
    }

    fun evaluateEvolution(pet: PetEntity, speed: CareSpeed): PetSpecies? {
        val stage = runCatching { LifeStage.valueOf(pet.stageName) }.getOrDefault(LifeStage.EGG)
        val avgCare = if (pet.careScoreSamples > 0L) {
            pet.careScoreAccum / pet.careScoreSamples
        } else {
            (pet.hunger + pet.happiness + pet.health) / 3f
        }

        return when (stage) {
            LifeStage.BABY -> {
                if (pet.ageSeconds >= speed.babyToChildSeconds) {
                    predictChildEvolution(pet.toSnapshot())
                } else null
            }

            LifeStage.CHILD -> {
                if (pet.ageSeconds >= speed.childToAdultSeconds) {
                    predictAdultEvolution(pet.toSnapshot(), avgCare)
                } else null
            }

            LifeStage.ADULT -> {
                if (pet.ageSeconds >= speed.adultToElderSeconds && pet.health >= 45f && pet.careMistakes <= 5) {
                    PetSpecies.SABIO
                } else null
            }

            else -> null
        }
    }

    fun predictChildEvolution(snapshot: PetSnapshot): PetSpecies {
        return when {
            snapshot.happiness >= 75f && snapshot.treatsCount >= 1 && snapshot.health >= 55f -> PetSpecies.MOCHI
            snapshot.health >= 65f && snapshot.hunger >= 55f && snapshot.careMistakes <= 1 -> PetSpecies.SOLI
            else -> PetSpecies.NUBI
        }
    }

    fun predictAdultEvolution(
        snapshot: PetSnapshot,
        avgCare: Float = snapshot.careScoreAvg
    ): PetSpecies {
        return when {
            snapshot.careMistakes >= 3 || snapshot.health < 45f -> PetSpecies.CHISPA
            snapshot.gamesWon >= 3 && snapshot.happiness >= 70f && snapshot.bond >= 35f -> PetSpecies.ASTRO
            avgCare >= 74f && snapshot.hunger >= 60f && snapshot.happiness >= 65f && snapshot.health >= 70f && snapshot.careMistakes <= 1 -> {
                PetSpecies.AURELIO
            }
            snapshot.equippedFurniture.isNotEmpty() && snapshot.health >= 68f && snapshot.bond >= 28f -> {
                PetSpecies.KITSU
            }
            snapshot.cleanliness >= 85f && snapshot.cleanCount >= 2 && snapshot.poopCount == 0 -> {
                PetSpecies.PINGU
            }
            snapshot.happiness >= 62f && (snapshot.gamesWon >= 1 || snapshot.gamesPlayed >= 2) -> {
                PetSpecies.BAMBU
            }
            snapshot.energy >= 55f || snapshot.species == PetSpecies.NUBI -> {
                PetSpecies.NOCTULO
            }
            else -> PetSpecies.CHISPA
        }
    }

    fun milestoneInfo(snapshot: PetSnapshot, speed: CareSpeed): EvolutionMilestoneInfo {
        if (!snapshot.isAlive) {
            return EvolutionMilestoneInfo(
                nextSpecies = null,
                predictedPathLabel = "Ciclo completado",
                progress = 1f,
                remainingLabel = "En el álbum",
                isMaxStage = true
            )
        }
        return when (snapshot.stage) {
            LifeStage.EGG -> {
                val target = (speed.eggHatchSeconds - snapshot.eggWarmTaps * 4L).coerceAtLeast(3L)
                val progress = (snapshot.ageSeconds.toFloat() / target).coerceIn(0f, 1f)
                val rem = (target - snapshot.ageSeconds).coerceAtLeast(0L)
                EvolutionMilestoneInfo(
                    nextSpecies = PetSpecies.PIPO,
                    predictedPathLabel = "Eclosión",
                    progress = progress,
                    remainingLabel = formatDuration(rem),
                    isMaxStage = false
                )
            }
            LifeStage.BABY -> {
                val target = speed.babyToChildSeconds
                val next = predictChildEvolution(snapshot)
                val progress = (snapshot.ageSeconds.toFloat() / target).coerceIn(0f, 1f)
                val rem = (target - snapshot.ageSeconds).coerceAtLeast(0L)
                EvolutionMilestoneInfo(
                    nextSpecies = next,
                    predictedPathLabel = next.carePathLabel,
                    progress = progress,
                    remainingLabel = formatDuration(rem),
                    isMaxStage = false
                )
            }
            LifeStage.CHILD -> {
                val target = speed.childToAdultSeconds
                val next = predictAdultEvolution(snapshot)
                val progress = (snapshot.ageSeconds.toFloat() / target).coerceIn(0f, 1f)
                val rem = (target - snapshot.ageSeconds).coerceAtLeast(0L)
                EvolutionMilestoneInfo(
                    nextSpecies = next,
                    predictedPathLabel = next.carePathLabel,
                    progress = progress,
                    remainingLabel = formatDuration(rem),
                    isMaxStage = false
                )
            }
            LifeStage.ADULT -> {
                val target = speed.adultToElderSeconds
                val progress = (snapshot.ageSeconds.toFloat() / target).coerceIn(0f, 1f)
                val rem = (target - snapshot.ageSeconds).coerceAtLeast(0L)
                EvolutionMilestoneInfo(
                    nextSpecies = PetSpecies.SABIO,
                    predictedPathLabel = "Vida Plena",
                    progress = progress,
                    remainingLabel = formatDuration(rem),
                    isMaxStage = false
                )
            }
            LifeStage.ELDER, LifeStage.DECEASED -> EvolutionMilestoneInfo(
                nextSpecies = null,
                predictedPathLabel = "Etapa final",
                progress = 1f,
                remainingLabel = "Forma máxima",
                isMaxStage = true
            )
        }
    }

    fun applyFood(pet: PetEntity, food: FoodItem, nowMillis: Long): PetEntity {
        val excessTreatsPenalty = if (food == FoodItem.CAKE && pet.treatsCount >= 3) -4 else 0
        val newHunger = (pet.hunger + food.hungerGain).coerceIn(0f, 100f)
        val newHappiness = (pet.happiness + food.happinessGain).coerceIn(0f, 100f)
        val newHealth = (pet.health + food.healthDelta + excessTreatsPenalty).coerceIn(0f, 100f)
        val newEnergy = (pet.energy + food.energyGain).coerceIn(0f, 100f)
        val newBond = (pet.bond + if (food.isTreat) 3f else 2f).coerceIn(0f, 100f)
        return pet.copy(
            hunger = newHunger,
            happiness = newHappiness,
            health = newHealth,
            energy = newEnergy,
            bond = newBond,
            coins = pet.coins + 3,
            feedsCount = pet.feedsCount + 1,
            treatsCount = pet.treatsCount + if (food.isTreat) 1 else 0,
            isSleeping = false,
            lastUpdatedTimestamp = nowMillis
        )
    }

    fun applyPetting(pet: PetEntity, nowMillis: Long): PetEntity = pet.copy(
        happiness = (pet.happiness + 8f).coerceIn(0f, 100f),
        bond = (pet.bond + 4f).coerceIn(0f, 100f),
        coins = pet.coins + 2,
        lastUpdatedTimestamp = nowMillis
    )

    fun applyGameReward(pet: PetEntity, won: Boolean, bonusScore: Int = 0, coinsEarned: Int, nowMillis: Long): PetEntity {
        val happyGain = (if (won) 24f else 12f) + (bonusScore * 1.4f).coerceAtMost(12f)
        val energyCost = 9f
        val hungerCost = 5f
        val healthBonus = if (won) 4f else 1f
        return pet.copy(
            happiness = (pet.happiness + happyGain).coerceIn(0f, 100f),
            energy = (pet.energy - energyCost).coerceIn(0f, 100f),
            hunger = (pet.hunger - hungerCost).coerceIn(0f, 100f),
            health = (pet.health + healthBonus).coerceIn(0f, 100f),
            bond = (pet.bond + if (won) 6f else 3f).coerceIn(0f, 100f),
            coins = pet.coins + coinsEarned.coerceAtLeast(5),
            gamesPlayed = pet.gamesPlayed + 1,
            gamesWon = pet.gamesWon + if (won) 1 else 0,
            isSleeping = false,
            lastUpdatedTimestamp = nowMillis
        )
    }

    fun applyClean(pet: PetEntity, nowMillis: Long): PetEntity = pet.copy(
        poopCount = 0,
        cleanliness = 100f,
        happiness = (pet.happiness + if (pet.poopCount > 0) 14f else 6f).coerceIn(0f, 100f),
        health = (pet.health + if (pet.poopCount > 0) 6f else 2f).coerceIn(0f, 100f),
        coins = pet.coins + if (pet.poopCount > 0) 8 else 2,
        cleanCount = pet.cleanCount + 1,
        poopTimerSeconds = 0f,
        isSleeping = false,
        lastUpdatedTimestamp = nowMillis
    )

    fun applyMedicine(pet: PetEntity, nowMillis: Long): PetEntity = pet.copy(
        isSick = false,
        health = (pet.health + if (pet.isSick) 34f else 12f).coerceIn(0f, 100f),
        happiness = (pet.happiness + if (pet.isSick) 8f else -2f).coerceIn(0f, 100f),
        coins = pet.coins + if (pet.isSick) 6 else 0,
        criticalSeconds = 0f,
        sickTimerSeconds = 0f,
        healCount = pet.healCount + 1,
        isSleeping = false,
        lastUpdatedTimestamp = nowMillis
    )

    fun estimateMinutesUntilAttention(pet: PetEntity, speed: CareSpeed): Pair<Long, String> {
        if (!pet.isAlive || pet.stageName == LifeStage.EGG.name) {
            return 15L to "Tu huevo está listo para nacer. ¡Ven a verlo!"
        }
        val m = speed.decayMultiplier.coerceAtLeast(0.25f)
        val hungerDropPerMin = 0.145f * m * 60f
        val happyDropPerMin = 0.115f * m * 60f
        val energyDropPerMin = 0.095f * m * 60f

        val minsToHunger = if (pet.hunger <= 30f) 1f else (pet.hunger - 30f) / hungerDropPerMin
        val minsToHappy = if (pet.happiness <= 30f) 1f else (pet.happiness - 30f) / happyDropPerMin
        val minsToEnergy = if (pet.isSleeping || pet.energy <= 20f) 999f else (pet.energy - 20f) / energyDropPerMin

        return when {
            pet.isSick -> 5L to "¡Urgente! ${pet.name} está enfermo y necesita medicina."
            pet.health < 35f -> 5L to "¡Cuidado! La salud de ${pet.name} está muy baja."
            pet.poopCount >= 2 -> 10L to "${pet.name} necesita limpieza urgente para no enfermar."
            minsToHunger <= minsToHappy && minsToHunger <= minsToEnergy -> {
                minsToHunger.roundToLong().coerceIn(5L, 180L) to "${pet.name} tiene hambre. ¡Es hora de darle de comer!"
            }
            minsToHappy <= minsToEnergy -> {
                minsToHappy.roundToLong().coerceIn(5L, 180L) to "${pet.name} se aburre y quiere jugar contigo."
            }
            else -> {
                minsToEnergy.roundToLong().coerceIn(10L, 180L) to "${pet.name} está cansado y necesita dormir."
            }
        }
    }

    fun formatDuration(seconds: Long): String {
        val s = seconds.coerceAtLeast(0L)
        return when {
            s < 60 -> "${s}s"
            s < 3600 -> {
                val m = s / 60
                val rem = s % 60
                if (rem == 0L || m >= 10) "${m}m" else "${m}m ${rem}s"
            }
            else -> {
                val h = s / 3600
                val m = (s % 3600) / 60
                if (m == 0L) "${h}h" else "${h}h ${m}m"
            }
        }
    }

    private fun buildOfflineSummary(
        elapsedSeconds: Float,
        startHunger: Float,
        endHunger: Float,
        startPoops: Int,
        endPoops: Int,
        becameSick: Boolean,
        evolvedTo: PetSpecies?,
        passedAway: Boolean,
        name: String
    ): String? {
        val elapsedText = formatDuration(elapsedSeconds.toLong())
        return when {
            passedAway -> "Mientras no estabas ($elapsedText), $name partió hacia las estrellas."
            evolvedTo != null -> "¡En $elapsedText, $name evolucionó a ${evolvedTo.displayName}!"
            becameSick -> "En tu ausencia ($elapsedText), $name enfermó. ¡Dale medicina!"
            endPoops > startPoops -> "En $elapsedText, $name dejó ${endPoops - startPoops} sorpresa(s) en la pantalla."
            startHunger - endHunger >= 15f -> "Han pasado $elapsedText y $name tiene más hambre."
            else -> null
        }
    }
}
