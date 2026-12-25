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
    MOCHI(
        id = "mochi",
        displayName = "Mochi",
        stage = LifeStage.CHILD,
        carePathLabel = "Cuidado Dulce",
        hint = "Evoluciona desde Bebé con felicidad ≥ 75% y al menos 1 dulce o fruta.",
        bio = "Un conejito esponjoso y rosado que adora los abrazos y las fresas."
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
    ASTRO(
        id = "astro",
        displayName = "Astro",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Estelar",
        hint = "Alta felicidad y al menos 3 partidas ganadas con vínculo ≥ 35%.",
        bio = "Un gatito espacial aventurero que viaja entre las estrellas del LCD."
    ),
    KITSU(
        id = "kitsu",
        displayName = "Kitsu",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Mágico",
        hint = "Buena salud, vínculo alto y cuarto decorado con al menos 1 mueble.",
        bio = "Un zorrito místico de dos colas que adora descansar en una habitación bonita."
    ),
    BAMBU(
        id = "bambu",
        displayName = "Bambú",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Alegre",
        hint = "Mucha felicidad y juegos ganados con salud estable.",
        bio = "Un compañero travieso y deportista que ama jugar atrapando estrellas."
    ),
    PINGU(
        id = "pingu",
        displayName = "Pingu",
        stage = LifeStage.ADULT,
        carePathLabel = "Cuidado Fresco",
        hint = "Mantén una excelente limpieza y dale comidas saludables.",
        bio = "Un pingüino retro con bufanda amarilla que ama el orden y el agua limpia."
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
        babyToChildSeconds = 1800L,
        childToAdultSeconds = 7200L,
        adultToElderSeconds = 21600L
    ),
    ACTIVE(
        id = "active",
        label = "Activo",
        description = "Ideal para cada día",
        decayMultiplier = 1.0f,
        ageMultiplier = 1f,
        eggHatchSeconds = 20L,
        babyToChildSeconds = 240L,
        childToAdultSeconds = 660L,
        adultToElderSeconds = 1500L
    ),
    FAST_DEMO(
        id = "fast_demo",
        label = "Rápido",
        description = "Evolución acelerada",
        decayMultiplier = 3.2f,
        ageMultiplier = 2.0f,
        eggHatchSeconds = 10L,
        babyToChildSeconds = 60L,
        childToAdultSeconds = 150L,
        adultToElderSeconds = 300L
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
    val note: String,
    val isTreat: Boolean = false
) {
    ONIGIRI("onigiri", "Onigiri", 30, 8, 2, 4, "+30 Hambre • Nutritivo"),
    APPLE("apple", "Manzana", 18, 10, 12, 6, "+12 Salud • Fresca"),
    RAMEN("ramen", "Ramen", 42, 14, -2, 8, "+42 Hambre • Abundante"),
    SUSHI("sushi", "Sushi", 36, 20, 8, 8, "+36 Hambre • +8 Salud"),
    TACO("taco", "Taco", 38, 18, 2, 10, "+38 Hambre • ¡Crujiente!"),
    STRAWBERRY("strawberry", "Fresa", 14, 16, 14, 6, "+14 Salud • Dulce sana", isTreat = true),
    MATCHA("matcha", "Helado", 12, 32, -3, 14, "+32 Feliz • +14 Energía", isTreat = true),
    CAKE("cake", "Pastel", 10, 28, -6, 4, "+28 Feliz • ¡Golosina!", isTreat = true)
}

enum class FurnitureItem(
    val id: String,
    val displayName: String,
    val price: Int,
    val bonusLabel: String,
    val description: String,
    val slot: FurnitureSlot
) {
    PLANT(
        id = "plant",
        displayName = "Planta Monstera",
        price = 30,
        bonusLabel = "+Salud suave",
        description = "Purifica el aire del cuarto pixel y relaja a tu mascota.",
        slot = FurnitureSlot.LEFT_BACK
    ),
    CUSHION(
        id = "cushion",
        displayName = "Cojín Acogedor",
        price = 45,
        bonusLabel = "+Energía al dormir",
        description = "Hace que las siestas recuperen energía mucho más rápido.",
        slot = FurnitureSlot.RIGHT_FLOOR
    ),
    LAMP(
        id = "lamp",
        displayName = "Lámpara Retro",
        price = 55,
        bonusLabel = "Luz nocturna",
        description = "Ilumina suavemente la pantalla cuando tu mascota duerme.",
        slot = FurnitureSlot.RIGHT_BACK
    ),
    BOOKSHELF(
        id = "bookshelf",
        displayName = "Estantería Mini",
        price = 75,
        bonusLabel = "+Vínculo",
        description = "Llena de cuentos retro para compartir tardes tranquilas.",
        slot = FurnitureSlot.LEFT_WALL
    ),
    ARCADE(
        id = "arcade",
        displayName = "Consola Arcade",
        price = 110,
        bonusLabel = "+Felicidad",
        description = "Una maquinita pixel parpadeante que entretiene a tu mascota.",
        slot = FurnitureSlot.RIGHT_WALL
    ),
    AQUARIUM(
        id = "aquarium",
        displayName = "Pecera Burbujas",
        price = 140,
        bonusLabel = "+Paz y vínculo",
        description = "Con un pececito pixel que nada feliz todo el día.",
        slot = FurnitureSlot.CENTER_BACK
    );

    companion object {
        fun fromId(id: String): FurnitureItem? = entries.firstOrNull { it.id == id }
    }
}

enum class FurnitureSlot {
    LEFT_BACK,
    LEFT_WALL,
    CENTER_BACK,
    RIGHT_WALL,
    RIGHT_BACK,
    RIGHT_FLOOR
}

enum class RoomTheme(
    val id: String,
    val displayName: String,
    val price: Int,
    val description: String
) {
    MEADOW("meadow", "Pradera LCD", 0, "El clásico paisaje retro verde oliva."),
    PASTEL_ROOM("pastel_room", "Cuarto Pastel", 60, "Pared crema cálida con ventana al cielo."),
    SUNSET("sunset", "Atardecer Pixel", 85, "Brisa dorada con nubes melocotón."),
    COSMOS("cosmos", "Cielo Cósmico", 120, "Noche estrellada ideal para soñadores.");

    companion object {
        fun fromId(id: String): RoomTheme = entries.firstOrNull { it.id == id } ?: MEADOW
    }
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
    PET,
    CLEAN,
    MEDICINE,
    SLEEP
}

enum class MiniGameType(val label: String, val subtitle: String, val rewardHint: String) {
    GUESS_DIRECTION("¿Izq o Der?", "Adivina hacia dónde saltará", "+10-25 monedas"),
    STAR_CATCHER("Atrapa Estrellas", "Desliza o toca para atrapar", "+12-30 monedas"),
    MEMORY_PIXEL("Memoria Pixel", "Repite la secuencia retro", "+15-35 monedas"),
    JUMP_RUNNER("Carrera Saltos", "Toca para saltar las piedras", "+12-32 monedas")
}

enum class AppTab(val label: String) {
    PET("Mascota"),
    SHOP("Tienda"),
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
    MEMORY_GAME,
    RUNNER_GAME,
    STATS_SHEET,
    EVOLUTION_SPLASH,
    NAME_PET
}

data class GuessGameState(
    val round: Int = 1,
    val totalRounds: Int = 5,
    val wins: Int = 0,
    val petDirection: Int = 0,
    val lastGuessCorrect: Boolean? = null,
    val finished: Boolean = false
)

data class FallingItem(
    val id: Long,
    val lane: Int,
    val y: Float,
    val isStar: Boolean
)

data class StarGameState(
    val petLane: Int = 2,
    val score: Int = 0,
    val missed: Int = 0,
    val timeLeftSeconds: Float = 18f,
    val items: List<FallingItem> = emptyList(),
    val finished: Boolean = false,
    val lastCatchFlash: Int = 0
)

data class MemoryGameState(
    val sequence: List<Int> = emptyList(), // 0..3
    val playerInput: List<Int> = emptyList(),
    val showingIndex: Int = -1, // active tile flashing during playback
    val isShowingSequence: Boolean = false,
    val round: Int = 1,
    val maxRounds: Int = 4,
    val won: Boolean = false,
    val finished: Boolean = false,
    val statusText: String = "Observa la secuencia..."
)

data class RunnerObstacle(
    val id: Long,
    val x: Float, // 1f (right) -> 0f (left)
    val isCoin: Boolean
)

data class JumpRunnerState(
    val petY: Float = 0f, // 0f ground, >0f airborne
    val velocityY: Float = 0f,
    val score: Int = 0,
    val coinsCaught: Int = 0,
    val lives: Int = 3,
    val timeLeftSeconds: Float = 20f,
    val obstacles: List<RunnerObstacle> = emptyList(),
    val hitFlash: Int = 0, // -1 hit, 1 coin
    val finished: Boolean = false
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
    val coins: Int,
    val roomTheme: RoomTheme,
    val ownedFurniture: Set<String>,
    val equippedFurniture: Set<String>,
    val ownedRoomThemes: Set<String>,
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
