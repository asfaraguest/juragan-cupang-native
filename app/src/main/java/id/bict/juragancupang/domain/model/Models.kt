package id.bict.juragancupang.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ColorDef(
    val id: String,
    val label: String,
    val hex: String,
    val rgb: IntArray? = null,
    val isMutant: Boolean = false
) {
    val resolvedRgb: IntArray
        get() {
            if (rgb != null && rgb.size >= 3) return rgb
            val clean = hex.removePrefix("#")
            val n = clean.toIntOrNull(16) ?: 0xFFFFFF
            return intArrayOf((n shr 16) and 0xFF, (n shr 8) and 0xFF, n and 0xFF)
        }

    override fun equals(other: Any?): Boolean = this === other || (other is ColorDef && id == other.id)
    override fun hashCode(): Int = id.hashCode()
}

@Serializable
data class TailDef(
    val id: String,
    val label: String,
    val contestBonus: Int,
    val spread: Float,
    val isMutant: Boolean = false
)

@Serializable
data class RarityDef(
    val id: String,
    val label: String,
    val colorHex: String,
    val bgHex: String,
    val priceMult: Float,
    val contestBonus: Int,
    val auraLevel: Float
)

@Serializable
data class SpeciesDef(
    val id: String,
    val name: String,
    val sci: String,
    val origin: String,
    val group: String,
    val rarity: String,
    val tail: String,
    val pec: String,
    val pri: String,
    val sec: String,
    val pat: String,
    val bodyScale: Float,
    val slenderness: Float,
    val finScale: Float,
    val irid: Float,
    val price: Int
)

@Serializable
data class BettaGenome(
    var bl: MutableList<String> = mutableListOf("T", "s"),
    var ct: MutableList<String> = mutableListOf("+", "+"),
    var dt: MutableList<String> = mutableListOf("+", "+"),
    var longFin: MutableList<String> = mutableListOf("L", "L"),
    var melanin: MutableList<String> = mutableListOf("M", "M"),
    var pigment: MutableList<String> = mutableListOf("R", "R"),
    var pectoral: MutableList<String> = mutableListOf("+", "+"),
    var mb: Int = 0,
    var iridTier: Int = 1
)

@Serializable
data class GeneticQuality(
    val source: String = "STANDARD",
    val formPotential: Float = 0f,
    val finPotential: Float = 0f,
    val colorPotential: Float = 0f,
    val deportPotential: Float = 0f,
    val parentGrades: List<String>? = null,
    val inheritanceMode: String = "STANDARD"
)

@Serializable
data class FishEntity(
    val id: String,
    var name: String,
    val speciesId: String,
    val sex: String = "MALE",
    var stage: String = "ADULT",
    var tankId: String = "soliter_rack",
    var slot: Int = 0,
    var tail: String = "HALFMOON",
    var pec: String = "NORMAL",
    var pri: String = "RED",
    var sec: String = "ROYAL_BLUE",
    var pat: String = "BICOLOR",
    var favoriteFood: String = "WORMS",
    var dislikedFood: String = "PELLET",
    var genome: BettaGenome? = null,
    var geneticQuality: GeneticQuality = GeneticQuality(),
    var mutationId: String? = null,
    var baseRarity: String = "COMMON",
    var rarity: String = "COMMON",
    var isFictional: Boolean = false,
    var isMutantColor: Boolean = false,
    var isMutantTail: Boolean = false,
    var isMutantFin: Boolean = false,
    var inbreedingRisk: Boolean = false,
    var scienceNote: String? = null,
    var iridOverride: Float? = null,
    var customSpritePath: String? = null,
    var customDepthPath: String? = null,
    var customBodyScale: Float? = null,
    var hunger: Float = 82f,
    var health: Float = 88f,
    var stress: Float = 16f,
    var mental: Float = 32f,
    var colorIntensity: Float = 68f,
    var finDamage: Float = 0f,
    var finScar: Float = 0f,
    var disease: String? = null,
    var immuneTimer: Float = 0f,
    var mirrorStreak: Int = 0,
    var trophies: Int = 0,
    var spawnCooldown: Float = 0f,
    var mirrorCooldown: Float = 0f,
    var contestCooldown: Float = 0f,
    var ageSeconds: Float = 240f,
    var generation: Int = 1,
    var parentMaleName: String? = null,
    var parentFemaleName: String? = null,
    var x: Float = 0.5f,
    var y: Float = 0.5f,
    var z: Float = 0.45f,
    var vx: Float = 0.04f,
    var vy: Float = 0.01f,
    var vz: Float = 0f,
    var facing: Int = 1,
    var yaw: Float = -0.18f,
    var yawRate: Float = 0f,
    var pitch: Float = 0f,
    var pitchRate: Float = 0f,
    var forwardSpeed: Float = 0.04f,
    var glideFactor: Float = 0.65f,
    var gaitPhase: Float = 0f,
    var targetX: Float = 0.65f,
    var targetY: Float = 0.55f,
    var targetZ: Float = 0.45f,
    @kotlinx.serialization.Transient
    var smoothTx: Float = Float.NaN,
    @kotlinx.serialization.Transient
    var smoothTy: Float = Float.NaN,
    @kotlinx.serialization.Transient
    var smoothTz: Float = Float.NaN,
    var aiState: String = "PATROL",
    var airTimer: Float = 10f,
    var interestTimer: Float = 0f,
    var behaviorTimer: Float = 0f,
    var hoverHoldTimer: Float = 0f,
    var justPaused: Boolean = false,
    var isFlaring: Boolean = false,
    var gillFlare: Float = 0f,
    var finSpread: Float = 1f,
    var buccalSwell: Float = 0f,
    var stressPallor: Float = 0f,
    var swimCycle: Float = 0f
)

@Serializable
data class TankModel(
    val id: String,
    var capacity: Int = 6,
    var waterQuality: Float = 92f,
    var ketapang: Float = 30f,
    var temp: Float = 27.2f,
    var heater: Boolean = false,
    var breedingPhase: String = "NONE",
    var breedingStrategy: String = "BUBBLE_NESTER",
    var nestSize: Float = 0f,
    var phaseTimer: Float = 0f,
    var eggCount: Int = 0,
    var femalePulledSafely: Boolean = false,
    var pendingUsingCatalyst: Boolean = false,
    var parentMaleId: String? = null,
    var parentFemaleId: String? = null
)

@Serializable
data class NpcMemoryEntry(
    var dealsDone: Int = 0,
    var trust: Int = 0
)

@Serializable
data class LabelValue(
    val label: String,
    val value: String
)

@Serializable
data class ShopCustomer(
    val id: String,
    val profileId: String,
    val npcName: String,
    val title: String,
    val gaze: String = "right",
    val avatarPath: String,
    val fishId: String,
    val fishName: String,
    val grade: String,
    val gradeScore: Int = 60,
    val rarity: String,
    val trendMatch: Boolean = false,
    val trendLabel: String = "",
    var offer: Int,
    val baseOffer: Int,
    val maxOffer: Int,
    val isPreferred: Boolean = false,
    var disease: String? = null,
    var diseaseName: String = "",
    var flawNote: String = "",
    val inspectionTags: List<String> = emptyList(),
    val valuationReasons: List<LabelValue> = emptyList(),
    val dealsDone: Int = 0,
    val trustLevel: Int = 0,
    var patience: Int,
    val maxPatience: Int,
    var negoCount: Int = 0,
    var mood: String = "ARRIVE",
    var speech: String = "",
    var lastDelta: Int = 0,
    var repDelta: Int = 0,
    var animNonce: Int = 1
)

@Serializable
data class ContractMission(
    val id: String,
    val templateId: String,
    val title: String,
    val desc: String,
    val field: String,
    val startVal: Int,
    val targetDelta: Int,
    val reward: Int,
    val xp: Int
)

@Serializable
data class PlayerStats(
    var fedCount: Int = 0,
    var trainedCount: Int = 0,
    var bredCount: Int = 0,
    var contestsWon: Int = 0,
    var mutationsCount: Int = 0,
    var expeditionsCount: Int = 0,
    var curedCount: Int = 0,
    var nationalWins: Int = 0,
    var worldWins: Int = 0,
    var salesCount: Int = 0,
    var mythicCount: Int = 0,
    var mythicPityCount: Int = 0
)

@Serializable
data class GameState(
    var version: String = "1.0.8-native",
    var coins: Int = 150,
    var xp: Int = 0,
    var speedMultiplier: Int = 1,
    var soundEnabled: Boolean = true,
    var musicEnabled: Boolean = true,
    var hapticEnabled: Boolean = true,
    var betaUnlockAll: Boolean = false,
    var betaUnlimitedCoins: Boolean = false,
    var tutorialDone: Boolean = false,
    var activeTankId: String = "soliter_rack",
    var selectedFishId: String? = null,
    var selectedFoodType: String = "PELLET",
    var mirrorActive: Boolean = false,
    var labCatalystStock: Int = 1,
    var useLabCatalyst: Boolean = false,
    var ownedItems: MutableList<String> = mutableListOf(),
    var soliterLevel: Int = 0,
    var ownedPlants: MutableList<String> = mutableListOf(),
    var ownedTankMates: MutableMap<String, Int> = mutableMapOf(),
    var shopReputation: Int = 20,
    var shopCustomers: MutableList<ShopCustomer> = mutableListOf(),
    var npcMemory: MutableMap<String, NpcMemoryEntry> = mutableMapOf(),
    var customerSpawnTimer: Float = 1.5f,
    var salesCompleted: Int = 0,
    var marketTrend: String = "TREN_KOI_MARBLE",
    var marketTrendTimer: Float = 180f,
    var unlockedSpecies: MutableList<String> = mutableListOf(
        "splendens_halfmoon",
        "splendens_crowntail",
        "splendens_veiltail",
        "splendens_koi_plakat"
    ),
    var expeditionsWon: MutableList<String> = mutableListOf(),
    var discoveredMutations: MutableList<String> = mutableListOf(),
    var foodStock: MutableMap<String, Int> = mutableMapOf("PELLET" to 20, "MOSQUITO" to 6, "WORMS" to 4),
    var medStock: MutableMap<String, Int> = mutableMapOf(
        "med_acriflavine" to 1,
        "med_methylene" to 1,
        "med_velvet" to 0,
        "med_antibiotic" to 0
    ),
    var trophies: Int = 0,
    var stats: PlayerStats = PlayerStats(),
    var missionsClaimed: MutableList<String> = mutableListOf(),
    var chaptersClaimed: MutableList<String> = mutableListOf(),
    var activeContracts: MutableList<ContractMission> = mutableListOf(),
    var lastSavedAt: Long = 0L,
    var nextIdCounter: Int = 5,
    var researchLevels: MutableMap<String, Int> = mutableMapOf(),
    var tanks: MutableMap<String, TankModel> = mutableMapOf(),
    var fishes: MutableList<FishEntity> = mutableListOf()
)

data class OfflineReport(
    val elapsedMinutes: Int,
    val grownToJuvenile: Int,
    val grownToAdult: Int,
    val cooldownsRecovered: Int
)

data class PelletEntity(
    val tankId: String,
    val type: String,
    var x: Float,
    var y: Float,
    var z: Float,
    var vy: Float = -0.06f
)

data class FxEvent(
    val type: String,
    val tankId: String,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val z: Float = 0.45f,
    val facing: Int = 1,
    val msg: String? = null
)
