package com.example.model

enum class LifeStage(val order: Int, val label: String) {
    EGG(0, "Huevo"),
    BABY(1, "Bebé"),
    CHILD(2, "Infante"),
    ADULT(3, "Adulto"),
    ELDER(4, "Anciano"),
    DECEASED(5, "Estrella")
}

enum class PetSpecies(
    val id: String,
    val displayName: String,
    val stage: LifeStage,
    val carePathLabel: String,
    val hint: String,
    val bio: String
) {
    EGG(
        id = "egg",
        displayName = "Huevo Moteado",
        stage = LifeStage.EGG,
        carePathLabel = "Inicio",
        hint = "Mantenlo calentito y tócalo para acelerar la eclosión.",
        bio = "Un pequeño huevo retro que late suavemente esperando conocerte."
    ),
    PIPO(
        id = "pipo",
        displayName = "Pipo",
        stage = LifeStage.BABY,
        carePathLabel = "Primera etapa",
        hint = "Nace al eclosionar el huevo.",
        bio = "Una bolita curiosa llena de energía. Le encanta saltar y comer onigiris."
    ),
    SOLI(
        id = "soli",
        displayName = "Soli",
        stage = LifeStage.CHILD,
        carePathLabel = "Cuidado Radiante",
        hint = "Evoluciona desde Bebé con hambre y salud altas (≥ 65%).",
        bio = "Un pequeño brote solar muy alegre que sonríe cuando está bien alimentado."
    ),
    NUBI(
        id = "nubi",
        displayName = "Nubi",
        stage = LifeStage.CHILD,
        carePathLabel = "Cuidado Tranquilo",
        hint = "Evoluciona desde Bebé con cuidados moderados o descansando mucho.",
        bio = "Una criatura esponjosa y serena que adora las siestas largas bajo la luna."
    ),
    AURELIO(
        id = "aurelio",
        displayName = "Aurelio",
        stage = LifeStage.ADULT,
        carePathLabel = "Excelencia Total",
        hint = "Hambre, felicidad y salud ≥ 75%, con 0-1 descuidos.",
        bio = "Un dragón solar legendario de escamas doradas, fruto de un cuidado impecable."
    ),
    BAMBU(
        id = "bambu",
        displayName = "Bambú",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Alegre",
        hint = "Mucha felicidad y juegos ganados con salud estable.",
        bio = "Un compañero travieso y deportista que ama jugar atrapando estrellas."
    ),
    NOCTULO(
        id = "noctulo",
        displayName = "Nóctulo",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Sereno",
        hint = "Buena energía y descanso constante, con cuidado equilibrado.",
        bio = "Un búho estelar tranquilo que cuida tus sueños desde la pantalla LCD."
    ),
    CHISPA(
        id = "chispa",
        displayName = "Chispa",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Rebelde",
        hint = "Evoluciona si sobrevivió a varios descuidos, suciedad o enfermedad.",
        bio = "Un dino punk resistente y leal que aprendió a valerse por sí mismo."
    ),
    SABIO(
        id = "sabio",
        displayName = "Sabio",
        stage = LifeStage.ELDER,
        carePathLabel = "Vida Plena",
        hint = "Mantén sano a tu adulto hasta alcanzar la etapa de anciano.",
        bio = "Un guardián coronado lleno de sabiduría que recuerda cada aventura contigo."
    );

    companion object {
        fun fromId(id: String): PetSpecies = entries.firstOrNull { it.id == id } ?: PIPO
    }
}

enum class CareSpeed(
    val id: String,
    val label: String,
    val description: String,
    val decayMultiplier: Float,
    val ageMultiplier: Float,
    val eggHatchSeconds: Long,
    val babyToChildSeconds: Long,
    val childToAdultSeconds: Long,
    val adultToElderSeconds: Long
) {
    CLASSIC(
        id = "classic",
        label = "Clásico",
        description = "Ritmo real por horas",
        decayMultiplier = 0.25f,
        ageMultiplier = 1f,
        eggHatchSeconds = 30L,
        babyToChildSeconds = 1800L,   // 30 min
        childToAdultSeconds = 7200L,  // 2 h
        adultToElderSeconds = 21600L  // 6 h
    ),
    ACTIVE(
        id = "active",
        label = "Activo",
        description = "Ideal para cada día",
        decayMultiplier = 1.0f,
        ageMultiplier = 1f,
        eggHatchSeconds = 20L,
        babyToChildSeconds = 240L,    // 4 min
        childToAdultSeconds = 660L,   // 11 min
        adultToElderSeconds = 1500L   // 25 min
    ),
    FAST_DEMO(
        id = "fast_demo",
        label = "Rápido",
        description = "Evolución acelerada",
        decayMultiplier = 3.2f,
        ageMultiplier = 2.0f,
        eggHatchSeconds = 10L,
        babyToChildSeconds = 60L,     // 30s real
        childToAdultSeconds = 150L,   // 45s real
        adultToElderSeconds = 300L    // 75s real
    );

    companion object {
        fun fromId(id: String): CareSpeed = entries.firstOrNull { it.id == id } ?: ACTIVE
    }
}

enum class FoodItem(
    val id: String,
    val label: String,
    val hungerGain: Int,
    val happinessGain: Int,
    val healthDelta: Int,
    val energyGain: Int,
    val note: String
) {
    ONIGIRI("onigiri", "Onigiri", 30, 8, 2, 4, "+30 Hambre • Nutritivo"),
    APPLE("apple", "Manzana", 18, 10, 12, 6, "+12 Salud • Fresca"),
    RAMEN("ramen", "Ramen", 42, 14, -2, 8, "+42 Hambre • Abundante"),
    CAKE("cake", "Pastel", 10, 28, -6, 4, "+28 Feliz • ¡Golosina!")
}

enum class PetMood {
    HAPPY,
    NEUTRAL,
    HUNGRY,
    SAD,
    SLEEPING,
    SICK,
    CRITICAL,
    EATING,
    PLAYING,
    CLEANING,
    HEALING,
    EVOLVING,
    DECEASED
}

enum class PetAction {
    FEED,
    PLAY,
    CLEAN,
    MEDICINE,
    SLEEP,
    STATS
}

enum class MiniGameType(val label: String, val subtitle: String) {
    GUESS_DIRECTION("¿Izq o Der?", "Adivina hacia dónde saltará"),
    STAR_CATCHER("Atrapa Estrellas", "Esquiva piedras y junta brillo")
}

enum class AppTab(val label: String) {
    PET("Mascota"),
    DEX("Evolución"),
    MEMORIAL("Recuerdos"),
    SETTINGS("Ajustes")
}

data class ActiveBanner(
    val title: String,
    val message: String,
    val isUrgent: Boolean = false,
    val isEvolution: Boolean = false
)

enum class LcdOverlay {
    NONE,
    FOOD_MENU,
    PLAY_MENU,
    GUESS_GAME,
    STAR_GAME,
    STATS_SHEET,
    EVOLUTION_SPLASH,
    NAME_PET
}

data class GuessGameState(
    val round: Int = 1,
    val totalRounds: Int = 5,
    val wins: Int = 0,
    val petDirection: Int = 0, // -1 left, 1 right, 0 waiting
    val lastGuessCorrect: Boolean? = null,
    val finished: Boolean = false
)

data class FallingItem(
    val id: Long,
    val lane: Int, // 0..4
    val y: Float,  // 0f..1f
    val isStar: Boolean
)

data class StarGameState(
    val petLane: Int = 2,
    val score: Int = 0,
    val missed: Int = 0,
    val timeLeftSeconds: Float = 18f,
    val items: List<FallingItem> = emptyList(),
    val finished: Boolean = false,
    val lastCatchFlash: Int = 0 // 0 none, 1 star, -1 rock
)

data class AppSettings(
    val shellStyleId: String = "cream_solar",
    val careSpeedId: String = CareSpeed.ACTIVE.id,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notifPromptDismissed: Boolean = false
)

data class EvolutionMilestoneInfo(
    val nextSpecies: PetSpecies?,
    val predictedPathLabel: String,
    val progress: Float,
    val remainingLabel: String,
    val isMaxStage: Boolean
)

data class PetSnapshot(
    val id: Int,
    val name: String,
    val species: PetSpecies,
    val stage: LifeStage,
    val hunger: Float,
    val happiness: Float,
    val health: Float,
    val energy: Float,
    val cleanliness: Float,
    val bond: Float,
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
    val careScoreAvg: Float,
    val criticalSeconds: Float,
    val bornTimestamp: Long,
    val lastUpdatedTimestamp: Long,
    val passingCause: String?,
    val passedTimestamp: Long?
) {
    val mood: PetMood
        get() = when {
            !isAlive -> PetMood.DECEASED
            isSleeping -> PetMood.SLEEPING
            isSick -> PetMood.SICK
            health < 25f || (hunger < 12f && criticalSeconds > 10f) -> PetMood.CRITICAL
            hunger < 30f -> PetMood.HUNGRY
            happiness < 30f -> PetMood.SAD
            hunger >= 65f && happiness >= 65f && health >= 65f -> PetMood.HAPPY
            else -> PetMood.NEUTRAL
        }

    val needsAttention: Boolean
        get() = isAlive && (hunger < 35f || happiness < 35f || health < 40f || cleanliness < 40f || poopCount > 0 || isSick)

    val isUrgent: Boolean
        get() = isAlive && (isSick || hunger < 20f || health < 25f || poopCount >= 3)
}
