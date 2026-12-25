package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroSoundPlayer
import com.example.data.CareLogEntity
import com.example.data.DiscoveredSpeciesEntity
import com.example.data.MemorialEntity
import com.example.data.PetEntity
import com.example.data.PetRepository
import com.example.data.PixoPetDatabase
import com.example.data.SettingsRepository
import com.example.game.PetSimulationEngine
import com.example.model.ActiveBanner
import com.example.model.AppSettings
import com.example.model.AppTab
import com.example.model.CareSpeed
import com.example.model.EvolutionMilestoneInfo
import com.example.model.FallingItem
import com.example.model.FoodItem
import com.example.model.GuessGameState
import com.example.model.LcdOverlay
import com.example.model.LifeStage
import com.example.model.MiniGameType
import com.example.model.PetAction
import com.example.model.PetMood
import com.example.model.PetSnapshot
import com.example.model.PetSpecies
import com.example.model.StarGameState
import com.example.notifications.PetNotificationHelper
import com.example.ui.theme.ShellStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class PixoPetUiState(
    val isLoading: Boolean = true,
    val pet: PetSnapshot? = null,
    val milestone: EvolutionMilestoneInfo? = null,
    val settings: AppSettings = AppSettings(),
    val currentTab: AppTab = AppTab.PET,
    val selectedActionIndex: Int = 0,
    val activeOverlay: LcdOverlay = LcdOverlay.NONE,
    val banner: ActiveBanner? = null,
    val animTick: Int = 0,
    val petOffsetFraction: Float = 0f,
    val facingRight: Boolean = true,
    val tempMood: PetMood? = null,
    val activeFood: FoodItem? = null,
    val eatingStep: Int = 0,
    val cleaningProgress: Float = 0f,
    val evolutionFlash: Float = 0f,
    val lastEvolutionFrom: PetSpecies? = null,
    val lastEvolutionTo: PetSpecies? = null,
    val guessGame: GuessGameState? = null,
    val starGame: StarGameState? = null,
    val memorials: List<MemorialEntity> = emptyList(),
    val recentLogs: List<CareLogEntity> = emptyList(),
    val discoveredSpecies: Map<String, DiscoveredSpeciesEntity> = emptyMap()
)

class PixoPetViewModel(application: Application) : AndroidViewModel(application) {
    private val db = PixoPetDatabase.getInstance(application)
    private val repository = PetRepository(db.petDao())
    private val settingsRepository = SettingsRepository(application)
    val soundPlayer = RetroSoundPlayer(application)

    private val _currentTab = MutableStateFlow(AppTab.PET)
    private val _selectedActionIndex = MutableStateFlow(0)
    private val _activeOverlay = MutableStateFlow(LcdOverlay.NONE)
    private val _banner = MutableStateFlow<ActiveBanner?>(null)
    private val _animTick = MutableStateFlow(0)
    private val _petOffset = MutableStateFlow(0f)
    private val _facingRight = MutableStateFlow(true)
    private val _tempMood = MutableStateFlow<PetMood?>(null)
    private val _activeFood = MutableStateFlow<FoodItem?>(null)
    private val _eatingStep = MutableStateFlow(0)
    private val _cleaningProgress = MutableStateFlow(0f)
    private val _evolutionFlash = MutableStateFlow(0f)
    private val _lastEvolution = MutableStateFlow<Pair<PetSpecies, PetSpecies>?>(null)
    private val _guessGame = MutableStateFlow<GuessGameState?>(null)
    private val _starGame = MutableStateFlow<StarGameState?>(null)
    private val _activePetEntity = MutableStateFlow<PetEntity?>(null)
    private val _isLoading = MutableStateFlow(true)

    private var simJob: Job? = null
    private var animJob: Job? = null
    private var starGameJob: Job? = null
    private var bannerJob: Job? = null
    private var nextFallingId = 1L
    private var persistTickCounter = 0

    val uiState: StateFlow<PixoPetUiState> = combine(
        combine(_activePetEntity, _isLoading, settingsRepository.settings) { pet, loading, settings ->
            Triple(pet, loading, settings)
        },
        combine(_currentTab, _selectedActionIndex, _activeOverlay, _banner) { tab, idx, overlay, banner ->
            listOf(tab, idx, overlay, banner)
        },
        combine(_animTick, _petOffset, _facingRight, _tempMood) { tick, offset, right, temp ->
            listOf(tick, offset, right, temp)
        },
        combine(_activeFood, _eatingStep, _cleaningProgress, _evolutionFlash, _lastEvolution) { food, step, clean, flash, evo ->
            arrayOf(food, step, clean, flash, evo)
        },
        combine(_guessGame, _starGame, repository.memorials, repository.recentLogs, repository.discoveredSpecies) { guess, star, memorials, logs, disc ->
            arrayOf(guess, star, memorials, logs, disc)
        }
    ) { core, ui, motion, fx, data ->
        val petEntity = core.first
        val loading = core.second
        val settings = core.third
        val speed = CareSpeed.fromId(settings.careSpeedId)
        val snapshot = petEntity?.toSnapshot()
        val milestone = snapshot?.let { PetSimulationEngine.milestoneInfo(it, speed) }
        val lastEvo = fx[4] as? Pair<*, *>

        @Suppress("UNCHECKED_CAST")
        PixoPetUiState(
            isLoading = loading,
            pet = snapshot,
            milestone = milestone,
            settings = settings,
            currentTab = ui[0] as AppTab,
            selectedActionIndex = ui[1] as Int,
            activeOverlay = ui[2] as LcdOverlay,
            banner = ui[3] as ActiveBanner?,
            animTick = motion[0] as Int,
            petOffsetFraction = motion[1] as Float,
            facingRight = motion[2] as Boolean,
            tempMood = motion[3] as PetMood?,
            activeFood = fx[0] as FoodItem?,
            eatingStep = fx[1] as Int,
            cleaningProgress = fx[2] as Float,
            evolutionFlash = fx[3] as Float,
            lastEvolutionFrom = lastEvo?.first as? PetSpecies,
            lastEvolutionTo = lastEvo?.second as? PetSpecies,
            guessGame = data[0] as GuessGameState?,
            starGame = data[1] as StarGameState?,
            memorials = data[2] as List<MemorialEntity>,
            recentLogs = data[3] as List<CareLogEntity>,
            discoveredSpecies = (data[4] as List<DiscoveredSpeciesEntity>).associateBy { it.speciesId }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PixoPetUiState()
    )

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                soundPlayer.enabled = settings.soundEnabled
            }
        }
        viewModelScope.launch {
            PetNotificationHelper.ensureChannel(getApplication())
            repository.ensureEggDiscovered()
            var pet = repository.getActivePetOnce()
            val now = System.currentTimeMillis()
            if (pet == null) {
                pet = PetEntity.createNewEgg(name = "Pixo", now = now)
                repository.savePet(pet)
                repository.addLog("egg", "Un nuevo huevo ha llegado. ¡Tócalo para calentarlo!", now)
            } else if (pet.isAlive) {
                val elapsed = ((now - pet.lastUpdatedTimestamp) / 1000f).coerceAtLeast(0f)
                val speed = CareSpeed.fromId(settingsRepository.settings.value.careSpeedId)
                val result = PetSimulationEngine.step(pet, elapsed, speed, now, isOfflineCatchUp = true)
                pet = result.pet
                repository.savePet(pet)
                handleSimulationEvents(result)
                result.offlineSummary?.let { msg ->
                    showBanner(
                        title = if (result.passedAway) "Hasta siempre" else if (result.evolvedTo != null) "¡Evolución!" else "Resumen",
                        message = msg,
                        isUrgent = result.passedAway || result.gotSick,
                        isEvolution = result.evolvedTo != null
                    )
                }
            }
            _activePetEntity.value = pet
            _isLoading.value = false
            startLoops()
        }
    }

    private fun startLoops() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activePetEntity.value ?: continue
                if (!current.isAlive) continue
                val now = System.currentTimeMillis()
                val speed = CareSpeed.fromId(settingsRepository.settings.value.careSpeedId)
                val result = PetSimulationEngine.step(current, 1f, speed, now)
                _activePetEntity.value = result.pet
                handleSimulationEvents(result)

                persistTickCounter++
                if (persistTickCounter >= 5 || result.hatched || result.evolvedTo != null || result.passedAway || result.gotSick || result.pooped) {
                    persistTickCounter = 0
                    repository.savePet(result.pet)
                }
            }
        }

        animJob?.cancel()
        animJob = viewModelScope.launch {
            var wanderTarget = 0f
            while (true) {
                delay(420L)
                val nextTick = _animTick.value + 1
                _animTick.value = nextTick

                val pet = _activePetEntity.value
                if (pet != null && pet.isAlive && !pet.isSleeping && _starGame.value == null && _activeOverlay.value == LcdOverlay.NONE) {
                    if (nextTick % 7 == 0) {
                        wanderTarget = Random.nextFloat() * 1.4f - 0.7f
                    }
                    val cur = _petOffset.value
                    val delta = wanderTarget - cur
                    if (kotlin.math.abs(delta) > 0.05f) {
                        val step = delta.coerceIn(-0.14f, 0.14f)
                        _petOffset.value = cur + step
                        _facingRight.value = step >= 0f
                    }
                }
            }
        }
    }

    private suspend fun handleSimulationEvents(result: com.example.game.TickResult) {
        if (result.hatched) {
            soundPlayer.playHatch()
            repository.markSpeciesDiscovered(PetSpecies.PIPO)
            repository.addLog("hatch", "¡${result.pet.name} ha nacido como Pipo!")
            triggerEvolutionSequence(PetSpecies.EGG, PetSpecies.PIPO)
        } else if (result.evolvedTo != null && result.evolvedFrom != null) {
            soundPlayer.playEvolution()
            repository.recordEvolutionDiscovery(result.evolvedTo)
            repository.addLog("evolve", "¡${result.pet.name} evolucionó a ${result.evolvedTo.displayName}!")
            triggerEvolutionSequence(result.evolvedFrom, result.evolvedTo)
        }

        if (result.pooped) {
            repository.addLog("poop", "${result.pet.name} dejó una sorpresa. ¡Hora de limpiar!")
        }

        if (result.gotSick) {
            soundPlayer.playAlert()
            repository.addLog("sick", "${result.pet.name} se ha enfermado. Necesita medicina.")
            showBanner("¡Cuidado!", "${result.pet.name} está enfermo. Dale medicina.", isUrgent = true)
        }

        if (result.passedAway) {
            soundPlayer.playFarewell()
            val pet = result.pet
            val avgCare = if (pet.careScoreSamples > 0L) (pet.careScoreAccum / pet.careScoreSamples).toInt() else 50
            repository.recordMemorial(
                MemorialEntity(
                    name = pet.name,
                    speciesId = pet.speciesId,
                    stageName = pet.stageName,
                    ageSeconds = pet.ageSeconds,
                    careScoreAvg = avgCare.coerceIn(0, 100),
                    careMistakes = pet.careMistakes,
                    gamesWon = pet.gamesWon,
                    feedsCount = pet.feedsCount,
                    passingCause = pet.passingCause ?: "Falta de cuidados",
                    bornTimestamp = pet.bornTimestamp,
                    passedTimestamp = pet.passedTimestamp ?: System.currentTimeMillis()
                )
            )
            repository.addLog("memorial", "${pet.name} partió hacia las estrellas.")
            showBanner("Descansa en paz", "${pet.name} se ha guardado en Recuerdos.", isUrgent = true)
            _activeOverlay.value = LcdOverlay.NONE
        }
    }

    private fun triggerEvolutionSequence(from: PetSpecies, to: PetSpecies) {
        _lastEvolution.value = from to to
        _tempMood.value = PetMood.EVOLVING
        _activeOverlay.value = LcdOverlay.EVOLUTION_SPLASH
        viewModelScope.launch {
            _evolutionFlash.value = 1f
            repeat(10) {
                delay(70L)
                _evolutionFlash.value = (_evolutionFlash.value - 0.1f).coerceAtLeast(0f)
            }
            delay(600L)
            _tempMood.value = null
        }
    }

    fun selectTab(tab: AppTab) {
        soundPlayer.playClick()
        _currentTab.value = tab
    }

    fun onPetScreenTapped() {
        val current = _activePetEntity.value ?: return
        if (!current.isAlive) return

        if (current.stageName == LifeStage.EGG.name) {
            soundPlayer.playHappy()
            val updated = current.copy(
                eggWarmTaps = current.eggWarmTaps + 1,
                bond = (current.bond + 2f).coerceAtMost(100f)
            )
            _activePetEntity.value = updated
            viewModelScope.launch {
                repository.savePet(updated)
                val speed = CareSpeed.fromId(settingsRepository.settings.value.careSpeedId)
                val result = PetSimulationEngine.step(updated, 1f, speed, System.currentTimeMillis())
                _activePetEntity.value = result.pet
                repository.savePet(result.pet)
                handleSimulationEvents(result)
            }
            if (!resultWillHatchSoon(updated)) {
                showBanner("¡Calentando huevo!", "Sigue tocando para ayudar a nacer a ${current.name}.")
            }
            return
        }

        if (_starGame.value != null) return
        soundPlayer.playClick()
        val happy = current.copy(
            happiness = (current.happiness + 3f).coerceAtMost(100f),
            bond = (current.bond + 1f).coerceAtMost(100f)
        )
        _activePetEntity.value = happy
        _tempMood.value = PetMood.HAPPY
        viewModelScope.launch {
            repository.savePet(happy)
            delay(900L)
            if (_tempMood.value == PetMood.HAPPY) _tempMood.value = null
        }
    }

    private fun resultWillHatchSoon(pet: PetEntity): Boolean {
        val speed = CareSpeed.fromId(settingsRepository.settings.value.careSpeedId)
        val threshold = (speed.eggHatchSeconds - pet.eggWarmTaps * 4L).coerceAtLeast(3L)
        return pet.ageSeconds >= threshold - 1L
    }

    fun selectCareAction(action: PetAction) {
        val pet = _activePetEntity.value ?: return
        _selectedActionIndex.value = action.ordinal
        if (!pet.isAlive) {
            soundPlayer.playBack()
            showBanner("En memoria de ${pet.name}", "Pulsa \"Nuevo huevo\" para comenzar una nueva vida.")
            return
        }
        if (pet.stageName == LifeStage.EGG.name && action != PetAction.STATS) {
            soundPlayer.playClick()
            showBanner("Aún es un huevo", "Tócalo sobre la pantalla LCD para ayudarlo a nacer.")
            return
        }

        soundPlayer.playClick()
        when (action) {
            PetAction.FEED -> _activeOverlay.value = LcdOverlay.FOOD_MENU
            PetAction.PLAY -> _activeOverlay.value = LcdOverlay.PLAY_MENU
            PetAction.CLEAN -> performClean()
            PetAction.MEDICINE -> performMedicine()
            PetAction.SLEEP -> toggleSleep()
            PetAction.STATS -> _activeOverlay.value = LcdOverlay.STATS_SHEET
        }
    }

    // Physical retro A / B / C buttons
    fun onPhysicalButtonA() {
        val star = _starGame.value
        if (star != null && !star.finished) {
            soundPlayer.playClick()
            _starGame.value = star.copy(petLane = (star.petLane - 1).coerceAtLeast(0))
            return
        }
        val guess = _guessGame.value
        if (guess != null && !guess.finished && guess.petDirection == 0) {
            submitGuess(-1)
            return
        }
        soundPlayer.playClick()
        _selectedActionIndex.value = (_selectedActionIndex.value - 1 + PetAction.entries.size) % PetAction.entries.size
    }

    fun onPhysicalButtonB() {
        val overlay = _activeOverlay.value
        if (overlay == LcdOverlay.EVOLUTION_SPLASH) {
            dismissOverlay()
            return
        }
        val star = _starGame.value
        if (star != null) {
            if (star.finished) dismissOverlay()
            return
        }
        val guess = _guessGame.value
        if (guess != null) {
            if (guess.finished) dismissOverlay()
            return
        }
        val pet = _activePetEntity.value
        if (pet != null && !pet.isAlive) {
            startNewEgg()
            return
        }
        if (pet != null && pet.stageName == LifeStage.EGG.name) {
            onPetScreenTapped()
            return
        }
        selectCareAction(PetAction.entries[_selectedActionIndex.value])
    }

    fun onPhysicalButtonC() {
        val star = _starGame.value
        if (star != null && !star.finished) {
            soundPlayer.playClick()
            _starGame.value = star.copy(petLane = (star.petLane + 1).coerceAtMost(4))
            return
        }
        val guess = _guessGame.value
        if (guess != null && !guess.finished && guess.petDirection == 0) {
            submitGuess(1)
            return
        }
        if (_activeOverlay.value != LcdOverlay.NONE) {
            soundPlayer.playBack()
            dismissOverlay()
            return
        }
        soundPlayer.playClick()
        _selectedActionIndex.value = (_selectedActionIndex.value + 1) % PetAction.entries.size
    }

    fun moveStarLane(lane: Int) {
        val star = _starGame.value ?: return
        if (star.finished) return
        _starGame.value = star.copy(petLane = lane.coerceIn(0, 4))
    }

    fun feedPet(food: FoodItem) {
        val current = _activePetEntity.value ?: return
        if (!current.isAlive) return
        _activeOverlay.value = LcdOverlay.NONE
        soundPlayer.playEat()
        val updated = PetSimulationEngine.applyFood(current, food, System.currentTimeMillis())
        _activePetEntity.value = updated
        _activeFood.value = food
        _tempMood.value = PetMood.EATING
        _petOffset.value = 0f
        _facingRight.value = false

        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog("food", "${updated.name} comió ${food.label} (${food.note}).")
            for (step in 0..3) {
                _eatingStep.value = step
                delay(320L)
            }
            _activeFood.value = null
            _eatingStep.value = 0
            _tempMood.value = PetMood.HAPPY
            delay(700L)
            if (_tempMood.value == PetMood.HAPPY) _tempMood.value = null
        }
        showBanner("¡Qué rico!", "${updated.name} disfrutó su ${food.label}.")
    }

    private fun performClean() {
        val current = _activePetEntity.value ?: return
        val hadPoop = current.poopCount > 0
        soundPlayer.playClean()
        val updated = PetSimulationEngine.applyClean(current, System.currentTimeMillis())
        _activePetEntity.value = updated
        _tempMood.value = PetMood.CLEANING
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog(
                "clean",
                if (hadPoop) "Se limpió la pantalla y ${updated.name} sonríe." else "Baño de burbujas para ${updated.name}."
            )
            var p = 0f
            while (p <= 1.05f) {
                _cleaningProgress.value = p
                p += 0.08f
                delay(35L)
            }
            _cleaningProgress.value = 0f
            _tempMood.value = PetMood.HAPPY
            delay(600L)
            if (_tempMood.value == PetMood.HAPPY) _tempMood.value = null
        }
        showBanner(
            if (hadPoop) "¡Reluciente!" else "¡Burbujas!",
            if (hadPoop) "Limpiaste toda la pantalla." else "${updated.name} está impecable."
        )
    }

    private fun performMedicine() {
        val current = _activePetEntity.value ?: return
        val wasSick = current.isSick
        soundPlayer.playHeal()
        val updated = PetSimulationEngine.applyMedicine(current, System.currentTimeMillis())
        _activePetEntity.value = updated
        _tempMood.value = PetMood.HEALING
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog(
                "heal",
                if (wasSick) "${updated.name} se curó con medicina." else "${updated.name} tomó vitaminas."
            )
            delay(1300L)
            _tempMood.value = if (wasSick) PetMood.HAPPY else null
            if (wasSick) {
                delay(700L)
                if (_tempMood.value == PetMood.HAPPY) _tempMood.value = null
            }
        }
        showBanner(
            if (wasSick) "¡Recuperado!" else "Vitaminas",
            if (wasSick) "${updated.name} ya se siente mucho mejor." else "Reforzaste la salud de ${updated.name}."
        )
    }

    private fun toggleSleep() {
        val current = _activePetEntity.value ?: return
        soundPlayer.playClick()
        val nextSleep = !current.isSleeping
        val updated = current.copy(isSleeping = nextSleep, lastUpdatedTimestamp = System.currentTimeMillis())
        _activePetEntity.value = updated
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog(
                "sleep",
                if (nextSleep) "${updated.name} se fue a dormir." else "${updated.name} despertó con energía."
            )
        }
        showBanner(
            if (nextSleep) "Buenas noches" else "¡Buenos días!",
            if (nextSleep) "Recuperando energía mientras descansa." else "${updated.name} está listo para jugar."
        )
    }

    fun startMiniGame(type: MiniGameType) {
        soundPlayer.playClick()
        when (type) {
            MiniGameType.GUESS_DIRECTION -> {
                _activeOverlay.value = LcdOverlay.GUESS_GAME
                _guessGame.value = GuessGameState()
            }
            MiniGameType.STAR_CATCHER -> {
                _activeOverlay.value = LcdOverlay.STAR_GAME
                startStarCatcherLoop()
            }
        }
    }

    fun submitGuess(direction: Int) {
        val g = _guessGame.value ?: return
        if (g.finished || g.petDirection != 0) return

        val petDir = if (Random.nextBoolean()) -1 else 1
        val correct = direction == petDir
        if (correct) soundPlayer.playHappy() else soundPlayer.playMiss()

        _facingRight.value = petDir > 0
        _petOffset.value = petDir * 0.55f
        val newWins = g.wins + if (correct) 1 else 0
        _guessGame.value = g.copy(petDirection = petDir, wins = newWins, lastGuessCorrect = correct)

        viewModelScope.launch {
            delay(850L)
            _petOffset.value = 0f
            if (g.round >= g.totalRounds) {
                val won = newWins >= 3
                _guessGame.value = g.copy(
                    petDirection = petDir,
                    wins = newWins,
                    lastGuessCorrect = correct,
                    finished = true
                )
                applyMiniGameReward(won = won, score = newWins, gameName = "¿Izq o Der?")
            } else {
                _guessGame.value = GuessGameState(
                    round = g.round + 1,
                    totalRounds = g.totalRounds,
                    wins = newWins
                )
            }
        }
    }

    private fun startStarCatcherLoop() {
        starGameJob?.cancel()
        val initial = StarGameState(petLane = 2, score = 0, missed = 0, timeLeftSeconds = 18f)
        _starGame.value = initial

        starGameJob = viewModelScope.launch {
            var spawnTimer = 0f
            var flashTimer = 0f
            val dt = 0.05f
            while (true) {
                delay(50L)
                val state = _starGame.value ?: break
                if (state.finished) break

                val nextTime = (state.timeLeftSeconds - dt).coerceAtLeast(0f)
                spawnTimer += dt
                val items = state.items.toMutableList()
                if (spawnTimer >= 0.58f) {
                    spawnTimer = 0f
                    val isStar = Random.nextFloat() < 0.72f
                    items.add(
                        FallingItem(
                            id = nextFallingId++,
                            lane = Random.nextInt(0, 5),
                            y = 0f,
                            isStar = isStar
                        )
                    )
                }

                var score = state.score
                var missed = state.missed
                var flash = state.lastCatchFlash
                if (flashTimer > 0f) {
                    flashTimer -= dt
                    if (flashTimer <= 0f) flash = 0
                }

                val remainingItems = mutableListOf<FallingItem>()
                for (item in items) {
                    val newY = item.y + (if (item.isStar) 0.042f else 0.050f)
                    if (newY >= 0.86f && newY <= 1.02f && item.lane == state.petLane) {
                        if (item.isStar) {
                            score += 1
                            flash = 1
                            flashTimer = 0.16f
                            soundPlayer.playClick()
                        } else {
                            missed += 1
                            score = (score - 1).coerceAtLeast(0)
                            flash = -1
                            flashTimer = 0.22f
                            soundPlayer.playMiss()
                        }
                    } else if (newY < 1.05f) {
                        remainingItems.add(item.copy(y = newY))
                    }
                }

                if (nextTime <= 0f) {
                    val won = score >= 6
                    _starGame.value = state.copy(
                        score = score,
                        missed = missed,
                        timeLeftSeconds = 0f,
                        items = emptyList(),
                        finished = true,
                        lastCatchFlash = 0
                    )
                    if (won) soundPlayer.playHappy() else soundPlayer.playClean()
                    applyMiniGameReward(won = won, score = score, gameName = "Atrapa Estrellas")
                    break
                } else {
                    _starGame.value = state.copy(
                        score = score,
                        missed = missed,
                        timeLeftSeconds = nextTime,
                        items = remainingItems,
                        lastCatchFlash = flash
                    )
                }
            }
        }
    }

    private suspend fun applyMiniGameReward(won: Boolean, score: Int, gameName: String) {
        val current = _activePetEntity.value ?: return
        val updated = PetSimulationEngine.applyGameReward(current, won, score, System.currentTimeMillis())
        _activePetEntity.value = updated
        repository.savePet(updated)
        repository.addLog(
            "play",
            if (won) "¡${updated.name} ganó en $gameName ($score pts)!" else "${updated.name} jugó $gameName ($score pts)."
        )
        showBanner(
            if (won) "¡Victoria!" else "¡Buen juego!",
            "${updated.name} está más feliz (+vínculo)."
        )
    }

    fun dismissOverlay() {
        starGameJob?.cancel()
        _starGame.value = null
        _guessGame.value = null
        _activeOverlay.value = LcdOverlay.NONE
    }

    fun openRenameDialog() {
        soundPlayer.playClick()
        _activeOverlay.value = LcdOverlay.NAME_PET
    }

    fun renamePet(newName: String) {
        val trimmed = newName.trim().take(12)
        if (trimmed.isEmpty()) return
        val current = _activePetEntity.value ?: return
        soundPlayer.playHappy()
        val updated = current.copy(name = trimmed)
        _activePetEntity.value = updated
        _activeOverlay.value = LcdOverlay.NONE
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog("rename", "Ahora tu mascota se llama $trimmed.")
        }
        showBanner("¡Nuevo nombre!", "Tu compañero ahora es $trimmed.")
    }

    fun startNewEgg(name: String = "Pixo") {
        soundPlayer.playHatch()
        dismissOverlay()
        viewModelScope.launch {
            val prev = _activePetEntity.value
            if (prev != null && prev.isAlive && prev.stageName != LifeStage.EGG.name) {
                val avgCare = if (prev.careScoreSamples > 0L) (prev.careScoreAccum / prev.careScoreSamples).toInt() else 50
                repository.recordMemorial(
                    MemorialEntity(
                        name = prev.name,
                        speciesId = prev.speciesId,
                        stageName = prev.stageName,
                        ageSeconds = prev.ageSeconds,
                        careScoreAvg = avgCare,
                        careMistakes = prev.careMistakes,
                        gamesWon = prev.gamesWon,
                        feedsCount = prev.feedsCount,
                        passingCause = "Inició una nueva aventura",
                        bornTimestamp = prev.bornTimestamp,
                        passedTimestamp = System.currentTimeMillis()
                    )
                )
            }
            val egg = PetEntity.createNewEgg(name = name.trim().ifEmpty { "Pixo" }.take(12))
            repository.clearLogs()
            repository.savePet(egg)
            repository.addLog("egg", "Un nuevo huevo ha comenzado a incubarse.")
            _activePetEntity.value = egg
            _currentTab.value = AppTab.PET
            showBanner("¡Nuevo huevo!", "Tócalo para darle calor y verlo nacer.")
        }
    }

    fun deleteMemorial(id: Long) {
        soundPlayer.playBack()
        viewModelScope.launch { repository.deleteMemorial(id) }
    }

    fun setShellStyle(style: ShellStyle) {
        soundPlayer.playClick()
        settingsRepository.setShellStyle(style)
    }

    fun setCareSpeed(speed: CareSpeed) {
        soundPlayer.playClick()
        settingsRepository.setCareSpeed(speed)
        showBanner("Ritmo actualizado", "Ahora tu mascota usa el modo ${speed.label}.")
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        soundPlayer.playClick()
        settingsRepository.setNotificationsEnabled(enabled)
        if (!enabled) {
            PetNotificationHelper.cancelReminders(getApplication())
        } else {
            scheduleBackgroundReminder()
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        settingsRepository.setSoundEnabled(enabled)
        soundPlayer.enabled = enabled
        if (enabled) soundPlayer.playClick()
    }

    fun setVibrationEnabled(enabled: Boolean) {
        soundPlayer.playClick()
        settingsRepository.setVibrationEnabled(enabled)
    }

    fun testSound() {
        val wasEnabled = soundPlayer.enabled
        if (!wasEnabled) {
            setSoundEnabled(true)
        }
        soundPlayer.playEvolution()
        showBanner("Sonido retro", "Reproduciendo melodía de prueba 8-bit.")
    }

    fun dismissNotifPrompt() {
        settingsRepository.dismissNotifPrompt()
    }

    fun sendTestNotification() {
        soundPlayer.playHappy()
        val petName = _activePetEntity.value?.name ?: "Pixo"
        PetNotificationHelper.showCareNotification(
            getApplication(),
            "¡$petName te saluda!",
            "Los recordatorios de cuidado están activos. Te avisaremos cuando necesite atención."
        )
        showBanner("Recordatorio enviado", "Revisa la barra de notificaciones.")
    }

    fun onAppPaused() {
        val current = _activePetEntity.value ?: return
        viewModelScope.launch {
            repository.savePet(current.copy(lastUpdatedTimestamp = System.currentTimeMillis()))
        }
        scheduleBackgroundReminder()
    }

    fun onAppResumed() {
        PetNotificationHelper.cancelReminders(getApplication())
        val current = _activePetEntity.value ?: return
        if (!current.isAlive) return
        val now = System.currentTimeMillis()
        val elapsed = ((now - current.lastUpdatedTimestamp) / 1000f).coerceAtLeast(0f)
        if (elapsed >= 3f) {
            viewModelScope.launch {
                val speed = CareSpeed.fromId(settingsRepository.settings.value.careSpeedId)
                val result = PetSimulationEngine.step(current, elapsed, speed, now, isOfflineCatchUp = true)
                _activePetEntity.value = result.pet
                repository.savePet(result.pet)
                handleSimulationEvents(result)
                result.offlineSummary?.let { msg ->
                    showBanner(
                        title = if (result.passedAway) "Hasta siempre" else if (result.evolvedTo != null) "¡Evolución!" else "Mientras no estabas",
                        message = msg,
                        isUrgent = result.passedAway || result.gotSick,
                        isEvolution = result.evolvedTo != null
                    )
                }
            }
        }
    }

    private fun scheduleBackgroundReminder() {
        val settings = settingsRepository.settings.value
        if (!settings.notificationsEnabled) return
        val pet = _activePetEntity.value ?: return
        if (!pet.isAlive) return
        val speed = CareSpeed.fromId(settings.careSpeedId)
        val (delayMins, message) = PetSimulationEngine.estimateMinutesUntilAttention(pet, speed)
        PetNotificationHelper.scheduleReminder(
            context = getApplication(),
            delayMinutes = delayMins,
            title = "¡${pet.name} necesita atención!",
            message = message
        )
    }

    private fun showBanner(
        title: String,
        message: String,
        isUrgent: Boolean = false,
        isEvolution: Boolean = false
    ) {
        bannerJob?.cancel()
        _banner.value = ActiveBanner(title, message, isUrgent, isEvolution)
        bannerJob = viewModelScope.launch {
            delay(3800L)
            _banner.value = null
        }
    }

    fun dismissBanner() {
        _banner.value = null
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}
