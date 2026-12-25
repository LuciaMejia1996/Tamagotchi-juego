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
import com.example.game.TickResult
import com.example.model.ActiveBanner
import com.example.model.AppSettings
import com.example.model.AppTab
import com.example.model.CareSpeed
import com.example.model.EvolutionMilestoneInfo
import com.example.model.FallingItem
import com.example.model.FoodItem
import com.example.model.FurnitureItem
import com.example.model.GuessGameState
import com.example.model.JumpRunnerState
import com.example.model.LcdOverlay
import com.example.model.LifeStage
import com.example.model.MemoryGameState
import com.example.model.MiniGameType
import com.example.model.PetAction
import com.example.model.PetMood
import com.example.model.PetSnapshot
import com.example.model.PetSpecies
import com.example.model.RoomTheme
import com.example.model.RunnerObstacle
import com.example.model.StarGameState
import com.example.notifications.PetNotificationHelper
import com.example.ui.theme.ShellStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

data class PixoPetUiState(
    val isLoading: Boolean = true,
    val pet: PetSnapshot? = null,
    val milestone: EvolutionMilestoneInfo? = null,
    val settings: AppSettings = AppSettings(),
    val currentTab: AppTab = AppTab.PET,
    val activeOverlay: LcdOverlay = LcdOverlay.NONE,
    val banner: ActiveBanner? = null,
    val speechBubble: String? = null,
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
    val memoryGame: MemoryGameState? = null,
    val runnerGame: JumpRunnerState? = null,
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
    private val _activeOverlay = MutableStateFlow(LcdOverlay.NONE)
    private val _banner = MutableStateFlow<ActiveBanner?>(null)
    private val _speechBubble = MutableStateFlow<String?>(null)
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
    private val _memoryGame = MutableStateFlow<MemoryGameState?>(null)
    private val _runnerGame = MutableStateFlow<JumpRunnerState?>(null)
    private val _activePetEntity = MutableStateFlow<PetEntity?>(null)
    private val _isLoading = MutableStateFlow(true)

    private var simJob: Job? = null
    private var animJob: Job? = null
    private var starGameJob: Job? = null
    private var memoryJob: Job? = null
    private var runnerJob: Job? = null
    private var bannerJob: Job? = null
    private var speechJob: Job? = null
    private var nextFallingId = 1L
    private var persistTickCounter = 0

    val uiState: StateFlow<PixoPetUiState> = combine(
        combine(_activePetEntity, _isLoading, settingsRepository.settings) { pet, loading, settings ->
            Triple(pet, loading, settings)
        },
        combine(_currentTab, _activeOverlay, _banner, _speechBubble) { tab, overlay, banner, speech ->
            arrayOf<Any?>(tab, overlay, banner, speech)
        },
        combine(_animTick, _petOffset, _facingRight, _tempMood) { tick, offset, right, temp ->
            arrayOf<Any?>(tick, offset, right, temp)
        },
        combine(_activeFood, _eatingStep, _cleaningProgress, _evolutionFlash, _lastEvolution) { food, step, clean, flash, evo ->
            arrayOf<Any?>(food, step, clean, flash, evo)
        },
        combine(
            combine(_guessGame, _starGame, _memoryGame, _runnerGame) { g, s, m, r -> arrayOf<Any?>(g, s, m, r) },
            repository.memorials,
            repository.recentLogs,
            repository.discoveredSpecies
        ) { games, memorials, logs, disc ->
            arrayOf<Any?>(games, memorials, logs, disc)
        }
    ) { core, ui, motion, fx, data ->
        val petEntity = core.first
        val loading = core.second
        val settings = core.third
        val speed = CareSpeed.fromId(settings.careSpeedId)
        val snapshot = petEntity?.toSnapshot()
        val milestone = snapshot?.let { PetSimulationEngine.milestoneInfo(it, speed) }
        val lastEvo = fx[4] as? Pair<*, *>
        val games = data[0] as Array<*>

        @Suppress("UNCHECKED_CAST")
        PixoPetUiState(
            isLoading = loading,
            pet = snapshot,
            milestone = milestone,
            settings = settings,
            currentTab = ui[0] as AppTab,
            activeOverlay = ui[1] as LcdOverlay,
            banner = ui[2] as ActiveBanner?,
            speechBubble = ui[3] as String?,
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
            guessGame = games[0] as GuessGameState?,
            starGame = games[1] as StarGameState?,
            memoryGame = games[2] as MemoryGameState?,
            runnerGame = games[3] as JumpRunnerState?,
            memorials = data[1] as List<MemorialEntity>,
            recentLogs = data[2] as List<CareLogEntity>,
            discoveredSpecies = (data[3] as List<DiscoveredSpeciesEntity>).associateBy { it.speciesId }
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
                val inGame = _starGame.value != null || _runnerGame.value != null || _memoryGame.value != null
                if (pet != null && pet.isAlive && !pet.isSleeping && !pet.isSick && !inGame && _activeOverlay.value == LcdOverlay.NONE) {
                    if (nextTick % 7 == 0) {
                        wanderTarget = Random.nextFloat() * 1.4f - 0.7f
                    }
                    val cur = _petOffset.value
                    val delta = wanderTarget - cur
                    if (abs(delta) > 0.05f) {
                        val step = delta.coerceIn(-0.14f, 0.14f)
                        _petOffset.value = cur + step
                        _facingRight.value = step >= 0f
                    }
                }
            }
        }
    }

    private suspend fun handleSimulationEvents(result: TickResult) {
        if (result.hatched) {
            soundPlayer.playHatch()
            repository.markSpeciesDiscovered(PetSpecies.PIPO)
            repository.addLog("hatch", "¡${result.pet.name} ha nacido como Pipo! (+20 monedas)")
            triggerEvolutionSequence(PetSpecies.EGG, PetSpecies.PIPO)
        } else if (result.evolvedTo != null && result.evolvedFrom != null) {
            soundPlayer.playEvolution()
            repository.recordEvolutionDiscovery(result.evolvedTo)
            repository.addLog("evolve", "¡${result.pet.name} evolucionó a ${result.evolvedTo.displayName}! (+35 monedas)")
            triggerEvolutionSequence(result.evolvedFrom, result.evolvedTo)
        }

        if (result.pooped) {
            repository.addLog("poop", "${result.pet.name} dejó una sorpresa. ¡Hora de limpiar!")
            showSpeech("¡Ups! Limpia porfa...")
        }

        if (result.gotSick) {
            soundPlayer.playAlert()
            repository.addLog("sick", "${result.pet.name} se ha enfermado. Necesita medicina.")
            showSpeech("¡Ay! Me siento malito...")
            showBanner("¡Enfermo!", "${result.pet.name} necesita medicina urgente.", isUrgent = true)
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
            showSpeech("¡Qué calentito!")
            return
        }

        if (_starGame.value != null || _runnerGame.value != null) return
        performPetting()
    }

    fun selectCareAction(action: PetAction) {
        val pet = _activePetEntity.value ?: return
        if (!pet.isAlive) {
            soundPlayer.playBack()
            showBanner("En memoria de ${pet.name}", "Pulsa \"Nuevo huevo\" para comenzar una nueva vida.")
            return
        }
        if (pet.stageName == LifeStage.EGG.name) {
            soundPlayer.playClick()
            onPetScreenTapped()
            return
        }

        when (action) {
            PetAction.FEED -> {
                soundPlayer.playClick()
                _activeOverlay.value = LcdOverlay.FOOD_MENU
            }
            PetAction.PLAY -> {
                if (pet.isSick) {
                    // Classic Tamagotchi behavior: refuses to play when sick!
                    soundPlayer.playAlert()
                    showSpeech("Estoy enfermo... dame cura primero")
                    showBanner("¡Enfermo!", "${pet.name} no puede jugar hasta que lo cures.", isUrgent = true)
                    return
                }
                if (pet.energy < 12f) {
                    soundPlayer.playBack()
                    showSpeech("Tengo mucho sueño...")
                    showBanner("Cansado", "Deja que ${pet.name} descanse un poco.")
                    return
                }
                soundPlayer.playClick()
                _activeOverlay.value = LcdOverlay.PLAY_MENU
            }
            PetAction.PET -> performPetting()
            PetAction.CLEAN -> performClean()
            PetAction.MEDICINE -> performMedicine()
            PetAction.SLEEP -> toggleSleep()
        }
    }

    fun openStatsDialog() {
        soundPlayer.playClick()
        _activeOverlay.value = LcdOverlay.STATS_SHEET
    }

    private fun performPetting() {
        val current = _activePetEntity.value ?: return
        if (!current.isAlive || current.isSleeping) {
            showSpeech("Zzz...")
            return
        }
        if (current.isSick) {
            soundPlayer.playAlert()
            showSpeech("Ay... necesito medicina")
            return
        }
        soundPlayer.playHappy()
        val updated = PetSimulationEngine.applyPetting(current, System.currentTimeMillis())
        _activePetEntity.value = updated
        _tempMood.value = PetMood.HAPPY
        val messages = listOf(
            "¡Qué gusto!",
            "¡Te quiero mucho!",
            "¡Jijiji, más caricias!",
            if (current.equippedFurnitureCsv.isNotBlank()) "¡Me encanta mi cuarto!" else "¡Somos mejores amigos!"
        )
        showSpeech(messages.random())
        viewModelScope.launch {
            repository.savePet(updated)
            delay(950L)
            if (_tempMood.value == PetMood.HAPPY) _tempMood.value = null
        }
    }

    fun moveStarLane(lane: Int) {
        val star = _starGame.value ?: return
        if (star.finished) return
        _starGame.value = star.copy(petLane = lane.coerceIn(0, 4))
    }

    fun jumpRunner() {
        val r = _runnerGame.value ?: return
        if (r.finished || r.petY > 0.04f) return
        soundPlayer.playClick()
        _runnerGame.value = r.copy(velocityY = 0.145f)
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
        showSpeech("¡Ñam, qué rico ${food.label}!")

        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog("food", "${updated.name} comió ${food.label} (+3 monedas).")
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
        showBanner("¡Delicioso!", "${updated.name} disfrutó su ${food.label} (+3 monedas).")
    }

    private fun performClean() {
        val current = _activePetEntity.value ?: return
        val hadPoop = current.poopCount > 0
        soundPlayer.playClean()
        val updated = PetSimulationEngine.applyClean(current, System.currentTimeMillis())
        _activePetEntity.value = updated
        _tempMood.value = PetMood.CLEANING
        showSpeech(if (hadPoop) "¡Todo limpito!" else "¡Qué burbujas!")
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog(
                "clean",
                if (hadPoop) "Limpieza completada (+8 monedas)." else "Baño de burbujas para ${updated.name}."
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
            if (hadPoop) "Limpiaste toda la pantalla (+8 monedas)." else "${updated.name} está impecable."
        )
    }

    private fun performMedicine() {
        val current = _activePetEntity.value ?: return
        val wasSick = current.isSick
        soundPlayer.playHeal()
        val updated = PetSimulationEngine.applyMedicine(current, System.currentTimeMillis())
        _activePetEntity.value = updated
        _tempMood.value = PetMood.HEALING
        showSpeech(if (wasSick) "¡Uf, ya me siento mejor!" else "¡Gracias por cuidarme!")
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog(
                "heal",
                if (wasSick) "${updated.name} se curó con medicina (+6 monedas)." else "${updated.name} tomó vitaminas."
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
            if (wasSick) "${updated.name} ya está sano de nuevo." else "Reforzaste la salud de ${updated.name}."
        )
    }

    private fun toggleSleep() {
        val current = _activePetEntity.value ?: return
        soundPlayer.playClick()
        val nextSleep = !current.isSleeping
        val updated = current.copy(isSleeping = nextSleep, lastUpdatedTimestamp = System.currentTimeMillis())
        _activePetEntity.value = updated
        showSpeech(if (nextSleep) "Buenas noches... Zzz" else "¡Buenos días!")
        viewModelScope.launch {
            repository.savePet(updated)
            repository.addLog(
                "sleep",
                if (nextSleep) "${updated.name} se fue a dormir." else "${updated.name} despertó con energía."
            )
        }
    }

    // ═══ SHOP: FURNITURE & ROOM THEMES ═══
    fun buyOrToggleFurniture(item: FurnitureItem) {
        val current = _activePetEntity.value ?: return
        val owned = current.ownedFurnitureCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val equipped = current.equippedFurnitureCsv.split(",").filter { it.isNotBlank() }.toMutableSet()

        if (item.id in owned) {
            soundPlayer.playClick()
            val added = if (item.id in equipped) {
                equipped.remove(item.id); false
            } else {
                equipped.add(item.id); true
            }
            val updated = current.copy(equippedFurnitureCsv = equipped.joinToString(","))
            _activePetEntity.value = updated
            viewModelScope.launch { repository.savePet(updated) }
            showBanner(
                item.displayName,
                if (added) "Colocado en la habitación de ${current.name}." else "Guardado en el almacén."
            )
        } else {
            if (current.coins < item.price) {
                soundPlayer.playMiss()
                showBanner("Faltan monedas", "Juega minijuegos para ganar ${item.price - current.coins} monedas más.", isUrgent = true)
                return
            }
            soundPlayer.playEvolution()
            owned.add(item.id)
            equipped.add(item.id)
            val updated = current.copy(
                coins = current.coins - item.price,
                ownedFurnitureCsv = owned.joinToString(","),
                equippedFurnitureCsv = equipped.joinToString(","),
                happiness = (current.happiness + 12f).coerceAtMost(100f),
                bond = (current.bond + 6f).coerceAtMost(100f)
            )
            _activePetEntity.value = updated
            showSpeech("¡Gracias por el ${item.displayName}!")
            viewModelScope.launch {
                repository.savePet(updated)
                repository.addLog("shop", "¡Compraste ${item.displayName} para el cuarto!")
            }
            showBanner("¡Comprado!", "${item.displayName} ya luce en el cuarto de ${current.name}.", isEvolution = true)
        }
    }

    fun buyOrSelectRoomTheme(theme: RoomTheme) {
        val current = _activePetEntity.value ?: return
        val owned = (current.ownedRoomThemesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()).apply {
            add(RoomTheme.MEADOW.id)
        }

        if (theme.id in owned) {
            soundPlayer.playClick()
            val updated = current.copy(activeRoomThemeId = theme.id)
            _activePetEntity.value = updated
            viewModelScope.launch { repository.savePet(updated) }
            showBanner("Fondo aplicado", "Ahora tu mascota está en ${theme.displayName}.")
        } else {
            if (current.coins < theme.price) {
                soundPlayer.playMiss()
                showBanner("Faltan monedas", "Necesitas ${theme.price - current.coins} monedas más.", isUrgent = true)
                return
            }
            soundPlayer.playHappy()
            owned.add(theme.id)
            val updated = current.copy(
                coins = current.coins - theme.price,
                ownedRoomThemesCsv = owned.joinToString(","),
                activeRoomThemeId = theme.id,
                happiness = (current.happiness + 10f).coerceAtMost(100f)
            )
            _activePetEntity.value = updated
            showSpeech("¡Qué bonito se ve el cuarto!")
            viewModelScope.launch {
                repository.savePet(updated)
                repository.addLog("shop", "¡Desbloqueaste el fondo ${theme.displayName}!")
            }
            showBanner("¡Nuevo fondo!", "Activaste ${theme.displayName}.", isEvolution = true)
        }
    }

    // ═══ 4 MINI-GAMES ═══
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
            MiniGameType.MEMORY_PIXEL -> {
                _activeOverlay.value = LcdOverlay.MEMORY_GAME
                startMemoryGame()
            }
            MiniGameType.JUMP_RUNNER -> {
                _activeOverlay.value = LcdOverlay.RUNNER_GAME
                startJumpRunnerLoop()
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
                val coins = 10 + newWins * 3
                _guessGame.value = g.copy(petDirection = petDir, wins = newWins, lastGuessCorrect = correct, finished = true)
                applyMiniGameReward(won = won, score = newWins, coins = coins, gameName = "¿Izq o Der?")
            } else {
                _guessGame.value = GuessGameState(round = g.round + 1, totalRounds = g.totalRounds, wins = newWins)
            }
        }
    }

    private fun startStarCatcherLoop() {
        starGameJob?.cancel()
        _starGame.value = StarGameState()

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
                    items.add(FallingItem(id = nextFallingId++, lane = Random.nextInt(0, 5), y = 0f, isStar = Random.nextFloat() < 0.72f))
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
                            score += 1; flash = 1; flashTimer = 0.16f; soundPlayer.playClick()
                        } else {
                            missed += 1; score = (score - 1).coerceAtLeast(0); flash = -1; flashTimer = 0.22f; soundPlayer.playMiss()
                        }
                    } else if (newY < 1.05f) {
                        remainingItems.add(item.copy(y = newY))
                    }
                }

                if (nextTime <= 0f) {
                    val won = score >= 6
                    val coins = 12 + score * 2
                    _starGame.value = state.copy(score = score, missed = missed, timeLeftSeconds = 0f, items = emptyList(), finished = true, lastCatchFlash = 0)
                    if (won) soundPlayer.playHappy() else soundPlayer.playClean()
                    applyMiniGameReward(won = won, score = score, coins = coins, gameName = "Atrapa Estrellas")
                    break
                } else {
                    _starGame.value = state.copy(score = score, missed = missed, timeLeftSeconds = nextTime, items = remainingItems, lastCatchFlash = flash)
                }
            }
        }
    }

    private fun startMemoryGame() {
        memoryJob?.cancel()
        val firstSeq = listOf(Random.nextInt(0, 4), Random.nextInt(0, 4))
        _memoryGame.value = MemoryGameState(sequence = firstSeq, round = 1, maxRounds = 4, isShowingSequence = true)
        playMemorySequence(firstSeq)
    }

    private fun playMemorySequence(seq: List<Int>) {
        memoryJob?.cancel()
        memoryJob = viewModelScope.launch {
            _memoryGame.value = _memoryGame.value?.copy(isShowingSequence = true, showingIndex = -1, statusText = "¡Observa la secuencia!")
            delay(450L)
            for (tile in seq) {
                _memoryGame.value = _memoryGame.value?.copy(showingIndex = tile)
                soundPlayer.playClick()
                delay(420L)
                _memoryGame.value = _memoryGame.value?.copy(showingIndex = -1)
                delay(200L)
            }
            _memoryGame.value = _memoryGame.value?.copy(isShowingSequence = false, playerInput = emptyList(), statusText = "¡Tu turno!")
        }
    }

    fun tapMemoryTile(tile: Int) {
        val m = _memoryGame.value ?: return
        if (m.finished || m.isShowingSequence) return
        val expected = m.sequence.getOrNull(m.playerInput.size) ?: return
        if (tile == expected) {
            soundPlayer.playClick()
            val newInput = m.playerInput + tile
            if (newInput.size == m.sequence.size) {
                if (m.round >= m.maxRounds) {
                    soundPlayer.playHappy()
                    _memoryGame.value = m.copy(playerInput = newInput, won = true, finished = true, statusText = "¡Memoria perfecta!")
                    viewModelScope.launch {
                        applyMiniGameReward(won = true, score = m.maxRounds, coins = 32, gameName = "Memoria Pixel")
                    }
                } else {
                    val nextSeq = m.sequence + Random.nextInt(0, 4)
                    _memoryGame.value = m.copy(sequence = nextSeq, playerInput = emptyList(), round = m.round + 1, statusText = "¡Bien! Siguiente nivel...")
                    playMemorySequence(nextSeq)
                }
            } else {
                _memoryGame.value = m.copy(playerInput = newInput)
            }
        } else {
            soundPlayer.playMiss()
            val coins = 8 + (m.round - 1) * 5
            _memoryGame.value = m.copy(won = false, finished = true, statusText = "¡Casi! Llegaste a ronda ${m.round}")
            viewModelScope.launch {
                applyMiniGameReward(won = m.round >= 3, score = m.round, coins = coins, gameName = "Memoria Pixel")
            }
        }
    }

    private fun startJumpRunnerLoop() {
        runnerJob?.cancel()
        _runnerGame.value = JumpRunnerState()

        runnerJob = viewModelScope.launch {
            var spawnTimer = 0f
            var flashTimer = 0f
            val dt = 0.045f
            while (true) {
                delay(45L)
                val s = _runnerGame.value ?: break
                if (s.finished) break

                val nextTime = (s.timeLeftSeconds - dt).coerceAtLeast(0f)
                var petY = s.petY + s.velocityY
                var vel = s.velocityY - 0.0175f
                if (petY <= 0f) {
                    petY = 0f
                    vel = 0f
                }

                spawnTimer += dt
                val obs = s.obstacles.toMutableList()
                if (spawnTimer >= 1.15f) {
                    spawnTimer = 0f
                    val isCoin = Random.nextFloat() < 0.42f
                    obs.add(RunnerObstacle(id = nextFallingId++, x = 1.05f, isCoin = isCoin))
                }

                var score = s.score
                var coinsCaught = s.coinsCaught
                var lives = s.lives
                var flash = s.hitFlash
                if (flashTimer > 0f) {
                    flashTimer -= dt
                    if (flashTimer <= 0f) flash = 0
                }

                val remaining = mutableListOf<RunnerObstacle>()
                for (ob in obs) {
                    val nx = ob.x - 0.033f
                    val hitsPet = nx in 0.14f..0.29f
                    if (hitsPet) {
                        if (ob.isCoin && petY >= 0.25f) {
                            coinsCaught += 1
                            score += 2
                            flash = 1
                            flashTimer = 0.16f
                            soundPlayer.playHappy()
                            continue
                        } else if (!ob.isCoin && petY < 0.22f) {
                            lives -= 1
                            flash = -1
                            flashTimer = 0.22f
                            soundPlayer.playMiss()
                            continue
                        }
                    }
                    if (nx > -0.1f) {
                        remaining.add(ob.copy(x = nx))
                    } else if (!ob.isCoin) {
                        score += 1
                    }
                }

                if (nextTime <= 0f || lives <= 0) {
                    val won = lives > 0
                    val earnedCoins = 10 + coinsCaught * 4 + score
                    _runnerGame.value = s.copy(
                        petY = petY, velocityY = vel, score = score, coinsCaught = coinsCaught,
                        lives = lives.coerceAtLeast(0), timeLeftSeconds = nextTime,
                        obstacles = emptyList(), hitFlash = 0, finished = true
                    )
                    if (won) soundPlayer.playHappy() else soundPlayer.playMiss()
                    applyMiniGameReward(won = won, score = score, coins = earnedCoins, gameName = "Carrera Saltos")
                    break
                } else {
                    _runnerGame.value = s.copy(
                        petY = petY, velocityY = vel, score = score, coinsCaught = coinsCaught,
                        lives = lives, timeLeftSeconds = nextTime, obstacles = remaining, hitFlash = flash
                    )
                }
            }
        }
    }

    private suspend fun applyMiniGameReward(won: Boolean, score: Int, coins: Int, gameName: String) {
        val current = _activePetEntity.value ?: return
        val updated = PetSimulationEngine.applyGameReward(current, won, score, coins, System.currentTimeMillis())
        _activePetEntity.value = updated
        repository.savePet(updated)
        repository.addLog("play", "${updated.name} jugó $gameName (+$coins monedas).")
        showBanner(
            if (won) "¡Victoria!" else "¡Buen intento!",
            "Ganaste +$coins monedas y subió su felicidad."
        )
    }

    fun dismissOverlay() {
        starGameJob?.cancel()
        memoryJob?.cancel()
        runnerJob?.cancel()
        _starGame.value = null
        _guessGame.value = null
        _memoryGame.value = null
        _runnerGame.value = null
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
            val egg = PetEntity.createNewEgg(
                name = name.trim().ifEmpty { "Pixo" }.take(12),
                carryCoins = prev?.coins ?: 60,
                carryOwnedFurnitureCsv = prev?.ownedFurnitureCsv ?: "",
                carryEquippedFurnitureCsv = prev?.equippedFurnitureCsv ?: "",
                carryRoomThemeId = prev?.activeRoomThemeId ?: RoomTheme.MEADOW.id,
                carryOwnedRoomThemesCsv = prev?.ownedRoomThemesCsv ?: RoomTheme.MEADOW.id
            )
            repository.clearLogs()
            repository.savePet(egg)
            repository.addLog("egg", "Un nuevo huevo ha comenzado a incubarse.")
            _activePetEntity.value = egg
            _currentTab.value = AppTab.PET
            showBanner("¡Nuevo huevo!", "Conservas tus monedas y muebles. ¡Dale calor!")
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
        if (!enabled) PetNotificationHelper.cancelReminders(getApplication()) else scheduleBackgroundReminder()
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
        if (!soundPlayer.enabled) setSoundEnabled(true)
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
        PetNotificationHelper.scheduleReminder(getApplication(), delayMins, "¡${pet.name} necesita atención!", message)
    }

    private fun showBanner(title: String, message: String, isUrgent: Boolean = false, isEvolution: Boolean = false) {
        bannerJob?.cancel()
        _banner.value = ActiveBanner(title, message, isUrgent, isEvolution)
        bannerJob = viewModelScope.launch {
            delay(3600L)
            _banner.value = null
        }
    }

    private fun showSpeech(text: String) {
        speechJob?.cancel()
        _speechBubble.value = text
        speechJob = viewModelScope.launch {
            delay(2800L)
            _speechBubble.value = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}
