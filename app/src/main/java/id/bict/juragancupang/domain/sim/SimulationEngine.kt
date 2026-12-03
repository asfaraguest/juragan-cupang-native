package id.bict.juragancupang.domain.sim

import id.bict.juragancupang.domain.catalog.EcosystemBonuses
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.MarketTrendDef
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.BredOffspringSpec
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.ContestEntry
import id.bict.juragancupang.domain.grading.ContestDivisionDef
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.grading.IbcPillars
import id.bict.juragancupang.domain.model.BettaGenome
import id.bict.juragancupang.domain.model.ContractMission
import id.bict.juragancupang.domain.model.CurrencyFmt
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.FxEvent
import id.bict.juragancupang.domain.model.GameState
import id.bict.juragancupang.domain.model.GeneticQuality
import id.bict.juragancupang.domain.model.NpcMemoryEntry
import id.bict.juragancupang.domain.model.OfflineReport
import id.bict.juragancupang.domain.model.PelletEntity
import id.bict.juragancupang.domain.model.ShopCustomer
import id.bict.juragancupang.domain.model.SpeciesDef
import id.bict.juragancupang.domain.model.TankModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class FoodSpecDef(
    val id: String,
    val label: String,
    val cost: Int,
    val hungerGain: Float,
    val heal: Float,
    val colorBoost: Float
)

data class FoodAffinityResult(
    val tier: String,
    val mult: Float,
    val healMult: Float,
    val mentalDelta: Float,
    val stressDelta: Float,
    val badge: String,
    val note: String
)

data class HealthFactorItem(
    val label: String,
    val delta: String,
    val ok: Boolean
)

data class HealthFactorsResult(
    val netPerSec: Float,
    val temp: Float,
    val items: List<HealthFactorItem>
)

data class MissionChapterDef(
    val id: String,
    val chapter: Int,
    val title: String,
    val subtitle: String,
    val bonusReward: Int
)

data class MissionDef(
    val id: String,
    val chapter: Int,
    val title: String,
    val desc: String,
    val field: String,
    val target: Int,
    val reward: Int
)

data class MissionChapterStatus(
    val def: MissionChapterDef,
    val unlocked: Boolean,
    val completed: Boolean,
    val claimedCount: Int,
    val totalCount: Int,
    val claimableCount: Int,
    val missions: List<MissionDef>
)

data class ContractTemplateDef(
    val id: String,
    val title: String,
    val desc: String,
    val field: String,
    val delta: Int,
    val reward: Int,
    val xp: Int
)

data class ActionResult(
    val ok: Boolean,
    val msg: String,
    val locked: Boolean = false,
    val fish: FishEntity? = null,
    val cust: ShopCustomer? = null,
    val accepted: Boolean = false,
    val walkedOut: Boolean = false,
    val isPartialCounter: Boolean = false,
    val count: Int = 0,
    val mutHits: Int = 0,
    val fictionalHits: List<String> = emptyList(),
    val spawned: List<FishEntity> = emptyList()
)

data class ContestReport(
    val ok: Boolean,
    val win: Boolean = false,
    val runnerUp: Boolean = false,
    val rank: Int = 0,
    val podiumLabel: String = "",
    val fishId: String = "",
    val tier: String = "LOKAL",
    val grade: String = "C",
    val score: Int = 0,
    val playerScore: Float = 0f,
    val topScore: Float = 0f,
    val division: ContestDivisionDef? = null,
    val contestants: List<ContestEntry> = emptyList(),
    val toughestDifficulty: String = "",
    val toughestDifficultyLabel: String = "",
    val judgeNote: String = "",
    val reward: Int = 0,
    val reasons: List<String> = emptyList(),
    val msg: String
)

data class ExpeditionFoodLoot(
    val mosquitoes: Int = 0,
    val worms: Int = 0,
    val ketapangLeaves: Int = 0,
    val meds: Map<String, Int> = emptyMap()
)

data class ExpeditionCompletionResult(
    val ok: Boolean,
    val unlocked: Boolean = false,
    val firstCapture: Boolean = false,
    val caughtFish: FishEntity? = null,
    val caughtGrade: String? = null,
    val foodReward: ExpeditionFoodLoot = ExpeditionFoodLoot(),
    val msg: String
)

class GameSimulation(initialState: GameState) {

    var state: GameState = ensureStateSchema(initialState)
        private set

    val pellets: MutableList<PelletEntity> = mutableListOf()
    val fxEvents: MutableList<FxEvent> = mutableListOf()
    var paused: Boolean = false
    var lastContestReport: ContestReport? = null

    private var motherSnapshot: FishEntity? = null
    private var pendingBreedRng: (() -> Double)? = null
    private var autoFeedTimer: Float = 0f
    private var wasteCleanTimer: Float = 0f
    private var tankMateRiskTimer: Float = 12f

    companion object {
        const val CATALYST_COST = 120
        const val BREEDING_PREP_COST = 20
        const val KETAPANG_COST = 10
        const val EMERGENCY_AID_THRESHOLD = 10
        const val EMERGENCY_AID_COINS = 20

        fun getCleanWaterCost(tankId: String): Int = if (tankId == "soliter_rack") 5 else 10

        val FOOD_SPECS: Map<String, FoodSpecDef> = linkedMapOf(
            "PELLET" to FoodSpecDef("PELLET", "Pelet", 10, 28f, 2.5f, 2f),
            "MOSQUITO" to FoodSpecDef("MOSQUITO", "Jentik", 12, 34f, 5.5f, 6f),
            "WORMS" to FoodSpecDef("WORMS", "Cacing", 18, 45f, 8.5f, 8f)
        )
        private val FOOD_ORDER = listOf("PELLET", "MOSQUITO", "WORMS")

        val MISSION_CHAPTERS: List<MissionChapterDef> = listOf(
            MissionChapterDef("ch1", 1, "Bab 1: Peternak Pemula", "Kuasai perawatan harian, pijah pertama, & buka kios.", 60),
            MissionChapterDef("ch2", 2, "Bab 2: Karantina & Alam Liar", "Tangani biosekuriti penyakit & buru Wild Betta.", 120),
            MissionChapterDef("ch3", 3, "Bab 3: Laboratorium Genetika", "Lahirkan mutasi warna/ekor & cetak kelas Grade A.", 220),
            MissionChapterDef("ch4", 4, "Bab 4: Penjelajah & Dokter Farm", "Taklukkan habitat eksotis & kuasai pasar farm.", 360),
            MissionChapterDef("ch5", 5, "Bab 5: Juara Nasional & Grade S", "Raih piala Nasional IBCA & bina galur elit Grade S.", 580),
            MissionChapterDef("ch6", 6, "Bab 6: Legenda Juragan Dunia", "Kuasai Panggung Dunia, Grade S+, & 50 Spesies.", 1000),
            MissionChapterDef("ch7", 7, "Bab 7: Sang Pemulia Mitos", "Tempa galur Legendary F4+ demi melahirkan Cupang Mitos ber-Armor Elemental.", 1800)
        )

        val MISSIONS: List<MissionDef> = listOf(
            // Bab 1
            MissionDef("feed_3", 1, "Juragan Telaten", "Beri makan cupang 5 kali", "fedCount", 5, 30),
            MissionDef("train_2", 1, "Mental Baja", "Latih cermin cupang 3 kali", "trainedCount", 3, 40),
            MissionDef("sell_1", 1, "Transaksi Pertama", "Selesaikan 2 penjualan ke pembeli NPC di Kios", "salesCount", 2, 55),
            MissionDef("breed_1", 1, "Peternak Baru", "Tetaskan burayak 1 kali di Breeding", "bredCount", 1, 75),
            // Bab 2
            MissionDef("collect_6", 2, "Kolektor Pemula", "Buka minimal 8 spesies berbeda", "unlockedCount", 8, 90),
            MissionDef("cure_1", 2, "Klinik Karantina", "Sembuhkan 2 cupang sakit dengan obat yang tepat", "curedCount", 2, 100),
            MissionDef("explore_1", 2, "Penjelajah Rimba", "Taklukkan 2 habitat Wild Betta di Petualangan", "expeditionsCount", 2, 100),
            MissionDef("contest_1", 2, "Juara Panggung Lokal", "Menangkan Kontes IBCA minimal 2 kali", "contestsWon", 2, 120),
            // Bab 3
            MissionDef("mutate_1", 3, "Peneliti Mutasi", "Munculkan 2 mutasi genetik / warna langka", "mutationsCount", 2, 150),
            MissionDef("breed_4", 3, "Galur Selektif", "Tetaskan total 5 batch burayak F1/F2+", "bredCount", 5, 160),
            MissionDef("collect_rare", 3, "Kolektor Langka", "Miliki 2 cupang berstatus Rare/Epic/Legendary", "rareCount", 2, 175),
            MissionDef("grade_a_1", 3, "Standar Kontes Grade A", "Cetak minimal 2 cupang dewasa Grade A atau lebih tinggi", "gradeACount", 2, 200),
            // Bab 4
            MissionDef("explore_4", 4, "Kartografer Nusantara", "Selesaikan 6 ekspedisi habitat Wild Betta", "expeditionsCount", 6, 240),
            MissionDef("cure_3", 4, "Pakar Biosekuriti", "Sembuhkan total 4 kasus penyakit ikan di studio", "curedCount", 4, 220),
            MissionDef("collect_16", 4, "Ensiklopedia Hidup", "Buka minimal 22 spesies cupang berbeda", "unlockedCount", 22, 280),
            MissionDef("sell_6", 4, "Saudagar Kios", "Jual 10 ekor cupang melalui negosiasi NPC", "salesCount", 10, 260),
            // Bab 5
            MissionDef("mutate_4", 5, "Arsitek Fenotipe", "Temukan total 6 kejadian mutasi genetik", "mutationsCount", 6, 360),
            MissionDef("national_1", 5, "Kampiun Nasional", "Juara 1 Kelas NASIONAL minimal 2 kali di Kontes IBCA", "nationalWins", 2, 420),
            MissionDef("grade_s_1", 5, "Elit Kelas S", "Cetak 2 cupang dewasa berperingkat Grade S (>=86)", "gradeSCount", 2, 460),
            MissionDef("collect_30", 5, "Kurator Raksasa", "Buka 35 spesies cupang berbeda di Koleksi", "unlockedCount", 35, 520),
            // Bab 6
            MissionDef("world_1", 6, "Mahkota Dunia", "Juara 1 Kelas DUNIA (S/S+) minimal 2 kali di Kontes IBCA", "worldWins", 2, 750),
            MissionDef("grade_sp_1", 6, "Kesempurnaan S+", "Hasilkan 2 cupang Grand Champion Grade S+ (>=94)", "gradeSPlusCount", 2, 900),
            MissionDef("breed_12", 6, "Dinasti Pemuliaan", "Selesaikan total 16 pemijahan selektif", "bredCount", 16, 700),
            MissionDef("collect_all", 6, "Master 50 Spesies", "Buka seluruh ${SpeciesCatalog.SPECIES_LIST.size} spesies Betta di Koleksi", "unlockedCount", SpeciesCatalog.SPECIES_LIST.size, 1200),
            // Bab 7 (End-Game Mitos)
            MissionDef("legend_3", 7, "Kolektor Legendaris", "Miliki minimal 3 cupang berstatus Legendary/Mitos", "legendaryCount", 3, 900),
            MissionDef("gen_f4", 7, "Dinasti Silsilah F4+", "Cetak minimal 2 cupang dewasa generasi F4 atau lebih tinggi", "gen4Count", 2, 1100),
            MissionDef("mythic_1", 7, "Kelahiran Mitos", "Lahirkan 1 Cupang Mitos ber-Armor Elemental lewat breeding Legendary F4+", "mythicCount", 1, 1600),
            MissionDef("mythic_all", 7, "Penguasa 3 Elemen", "Ungkap seluruh 3 Garis Mitos End-Game di Lab Mutasi", "mythicDiscoveredCount", 3, 2500)
        )

        val CONTRACT_TEMPLATES: List<ContractTemplateDef> = listOf(
            ContractTemplateDef("c_feed", "Kontrak Nutrisi Harian", "Beri makan cupang {N} kali", "fedCount", 4, 35, 25),
            ContractTemplateDef("c_train", "Kontrak Mental Juara", "Latih cermin {N} kali", "trainedCount", 3, 45, 30),
            ContractTemplateDef("c_sell", "Pasok Kios Pelanggan", "Jual {N} cupang ke NPC di Kios", "salesCount", 2, 75, 45),
            ContractTemplateDef("c_breed", "Target Penetasan F1", "Tetaskan {N} batch burayak", "bredCount", 1, 80, 45),
            ContractTemplateDef("c_explore", "Misi Eksplorasi Wild", "Selesaikan {N} ekspedisi habitat", "expeditionsCount", 1, 90, 50),
            ContractTemplateDef("c_contest", "Kontrak Panggung", "Menangkan {N} heat Kontes IBCA", "contestsWon", 1, 120, 60),
            ContractTemplateDef("c_cure", "Kontrak Klinik Sehat", "Sembuhkan {N} ikan sakit", "curedCount", 1, 85, 50)
        )

        fun assignFoodPreference(fishId: String, stage: String, tail: String?, speciesId: String?, sp: SpeciesDef? = null): Pair<String, String> {
            val species = sp ?: SpeciesCatalog.getSpecies(speciesId)
            if (stage == "FRY") return "WORMS" to "PELLET"
            val t = tail ?: species.tail
            val idStr = fishId.ifEmpty { species.id }
            var hash = 0L
            for (ch in idStr) hash = (hash * 31L + ch.code) and 0xFFFFFFFFL

            if (species.group == "WILD_BUBBLE" || species.group == "WILD_MOUTHBROODER" || t == "PLAKAT" ||
                species.id == "splendens_giant" || species.id == "splendens_samurai"
            ) {
                return "MOSQUITO" to "PELLET"
            }
            if (t in setOf("HALFMOON", "ROSETAIL", "OVOHALFMOON", "DOUBLETAIL", "VEILTAIL") || species.id == "splendens_dumbo") {
                val dis = if (species.id == "splendens_veiltail" || (hash % 2L) == 1L) "PELLET" else "MOSQUITO"
                return "WORMS" to dis
            }
            if (t in setOf("CROWNTAIL", "DELTA", "HALFSUN") || species.id == "splendens_nemo_candy") {
                return "PELLET" to "WORMS"
            }
            val fav = FOOD_ORDER[(hash % 3L).toInt()]
            val dis = FOOD_ORDER[((hash + 1L) % 3L).toInt()]
            return fav to dis
        }

        fun getFoodAffinity(fish: FishEntity?, foodType: String): FoodAffinityResult {
            if (fish == null) {
                return FoodAffinityResult("NEUTRAL", 1.0f, 1.0f, 0f, -2f, "", "Standar")
            }
            val (defFav, defDis) = assignFoodPreference(fish.id, fish.stage, fish.tail, fish.speciesId)
            val fav = fish.favoriteFood.ifEmpty { defFav }
            val dis = fish.dislikedFood.ifEmpty { defDis }
            if (fish.stage == "FRY" && foodType == "WORMS") {
                return FoodAffinityResult("FAVORITE", 1.5f, 1.5f, 4f, -6f, "Favorit!", "Sangat cocok untuk tumbuh burayak")
            }
            return when (foodType) {
                fav -> FoodAffinityResult("FAVORITE", 1.45f, 1.45f, 4f, -6f, "Favorit!", "Pakan paling disukai & serap nutrisi maksimal")
                dis -> FoodAffinityResult("DISLIKED", 0.60f, 0.0f, -2f, 4f, "Kurang Suka", "Kurang cocok untuk selera ikan ini")
                else -> FoodAffinityResult("NEUTRAL", 1.0f, 1.0f, 1f, -2f, "Cocok", "Nutrisi seimbang harian")
            }
        }

        fun computeHealthFactors(fish: FishEntity?, tank: TankModel?, bonuses: EcosystemBonuses? = null): HealthFactorsResult {
            if (fish == null) return HealthFactorsResult(0f, 27f, emptyList())
            val wq = tank?.waterQuality ?: 90f
            val ket = tank?.ketapang ?: 25f
            val temp = tank?.temp ?: 27.0f
            val hunger = fish.hunger
            val stress = fish.stress
            val finDmg = fish.finDamage

            var net = 0f
            val items = mutableListOf<HealthFactorItem>()

            when {
                wq >= 80f -> {
                    net += 0.22f
                    items.add(HealthFactorItem("Air Jernih (${wq.roundToInt()}%)", "+0.22", true))
                }
                wq < 40f -> {
                    net -= 0.72f
                    items.add(HealthFactorItem("Amonia Bahaya (${wq.roundToInt()}%)", "-0.72", false))
                }
                wq < 55f -> {
                    net -= 0.36f
                    items.add(HealthFactorItem("Air Keruh (${wq.roundToInt()}%)", "-0.36", false))
                }
            }

            if (ket >= 25f) {
                net += 0.16f
                items.add(HealthFactorItem("Tannin Ketapang (${ket.roundToInt()}%)", "+0.16", true))
            } else if (ket < 10f) {
                net -= 0.08f
                items.add(HealthFactorItem("Minim Ketapang", "-0.08", false))
            }

            if (hunger >= 65f) {
                net += 0.15f
                items.add(HealthFactorItem("Nutrisi Cukup", "+0.15", true))
            } else if (hunger < 35f) {
                net -= 0.42f
                items.add(HealthFactorItem("Kelaparan!", "-0.42", false))
            }

            if (stress <= 20f) {
                net += 0.12f
                items.add(HealthFactorItem("Mental Tenang", "+0.12", true))
            } else if (stress >= 50f) {
                net -= 0.35f
                items.add(HealthFactorItem("Stres Tinggi!", "-0.35", false))
            }

            if (temp in 26.5f..28.5f) {
                net += 0.12f
                items.add(HealthFactorItem("Suhu Ideal (${String.format("%.1f", temp)}°C)", "+0.12", true))
            } else if (temp < 25.8f) {
                net -= 0.10f
                items.add(HealthFactorItem("Air Dingin (${String.format("%.1f", temp)}°C)", "-0.10", false))
            }

            if (finDmg > 10f) {
                net -= 0.25f
                items.add(HealthFactorItem("Sirip Luka (${finDmg.roundToInt()}%)", "-0.25", false))
            }

            val hasEco = bonuses != null && (
                (fish.tankId == "soliter_rack" && bonuses.hasDivider) ||
                    ((fish.tankId == "display_tank" || fish.tankId == "breeding_tank") && (bonuses.waterDecayMult < 1f || bonuses.airDrainMult < 1f))
                )
            if (hasEco) {
                net += 0.10f
                items.add(HealthFactorItem("Ekosistem Mendukung", "+0.10", true))
            }

            val dis = ShopCatalog.getDiseaseDef(fish.disease)
            if (dis != null) {
                net -= dis.healthDrain
                items.add(HealthFactorItem(dis.name, "-${String.format("%.2f", dis.healthDrain)}", false))
            }

            return HealthFactorsResult(net, temp, items)
        }

        private fun getStatFieldValue(state: GameState, field: String): Int = when (field) {
            "salesCount" -> max(state.salesCompleted, state.stats.salesCount)
            "fedCount" -> state.stats.fedCount
            "trainedCount" -> state.stats.trainedCount
            "bredCount" -> state.stats.bredCount
            "contestsWon" -> state.stats.contestsWon
            "mutationsCount" -> state.stats.mutationsCount
            "expeditionsCount" -> state.stats.expeditionsCount
            "curedCount" -> state.stats.curedCount
            "nationalWins" -> state.stats.nationalWins
            "worldWins" -> state.stats.worldWins
            "mythicCount" -> state.stats.mythicCount
            else -> 0
        }

        private fun makeContractFromTemplate(state: GameState, tpl: ContractTemplateDef, idxSalt: Int = 0): ContractMission {
            val startVal = getStatFieldValue(state, tpl.field)
            return ContractMission(
                id = "ctr_${tpl.id}_${System.currentTimeMillis()}_$idxSalt",
                templateId = tpl.id,
                title = tpl.title,
                desc = tpl.desc.replace("{N}", tpl.delta.toString()),
                field = tpl.field,
                startVal = startVal,
                targetDelta = tpl.delta,
                reward = tpl.reward,
                xp = tpl.xp
            )
        }

        fun ensureActiveContracts(state: GameState) {
            if (state.activeContracts.size > 3) {
                state.activeContracts = state.activeContracts.take(3).toMutableList()
            }
            val usedIds = state.activeContracts.map { it.templateId }.toMutableSet()
            var idx = 0
            while (state.activeContracts.size < 3) {
                val candidates = CONTRACT_TEMPLATES.filter { it.id !in usedIds }
                val pool = candidates.ifEmpty { CONTRACT_TEMPLATES }
                val picked = pool[(idx + state.salesCompleted + state.stats.fedCount) % pool.size]
                usedIds.add(picked.id)
                state.activeContracts.add(makeContractFromTemplate(state, picked, idx++))
            }
        }

        fun ensureStateSchema(state: GameState?): GameState {
            if (state == null) return createNewState()
            if (state.tanks.isEmpty()) return createNewState()
            for (m in ShopCatalog.MEDICINE_ITEMS) {
                if (m.id !in state.medStock) state.medStock[m.id] = 0
            }
            if (state.stats.salesCount == 0 && state.salesCompleted > 0) {
                state.stats.salesCount = state.salesCompleted
            }
            if (state.stats.expeditionsCount == 0 && state.expeditionsWon.isNotEmpty()) {
                state.stats.expeditionsCount = state.expeditionsWon.size
            }
            ensureActiveContracts(state)
            state.soliterLevel = state.soliterLevel.coerceIn(0, 3)
            state.shopReputation = state.shopReputation.coerceIn(0, 100)
            if (ShopCatalog.MARKET_TRENDS.none { it.id == state.marketTrend }) {
                state.marketTrend = ShopCatalog.MARKET_TRENDS.first().id
            }
            state.tanks["soliter_rack"]?.let { it.capacity = 6 + state.soliterLevel * 2 }
            for (f in state.fishes) {
                val sp = SpeciesCatalog.getSpecies(f.speciesId)
                GeneticsEngine.ensureGenome(f, sp)
                if (f.baseRarity.isEmpty()) f.baseRarity = sp.rarity
                f.rarity = SpeciesCatalog.computeFishRarity(f)
                if (f.favoriteFood.isEmpty() || f.dislikedFood.isEmpty()) {
                    val (fav, dis) = assignFoodPreference(f.id, f.stage, f.tail, f.speciesId, sp)
                    if (f.favoriteFood.isEmpty()) f.favoriteFood = fav
                    if (f.dislikedFood.isEmpty()) f.dislikedFood = dis
                }
            }
            return state
        }

        fun createNewState(): GameState {
            var idCounter = 1
            fun nextId(): String = "betta_${idCounter++}"

            val tanks = linkedMapOf(
                "soliter_rack" to TankModel("soliter_rack", capacity = 6, waterQuality = 92f, ketapang = 35f, temp = 27.2f, heater = true, breedingPhase = "NONE"),
                "display_tank" to TankModel("display_tank", capacity = 8, waterQuality = 94f, ketapang = 28f, temp = 26.8f, heater = true, breedingPhase = "NONE"),
                "breeding_tank" to TankModel("breeding_tank", capacity = 2, waterQuality = 90f, ketapang = 55f, temp = 28.0f, heater = true, breedingPhase = "NONE"),
                "sell_tank" to TankModel("sell_tank", capacity = 6, waterQuality = 91f, ketapang = 20f, temp = 27.0f, heater = false, breedingPhase = "NONE")
            )

            val fishes = mutableListOf(
                makeFishFromSpecies("splendens_halfmoon", nextId(), "Halfmoon Red Blue", "MALE", "soliter_rack", 0, 0.50f, 0.52f, 0.40f),
                makeFishFromSpecies("splendens_crowntail", nextId(), "Crowntail Royal Blue", "MALE", "soliter_rack", 1, 0.45f, 0.56f, 0.50f),
                makeFishFromSpecies("splendens_veiltail", nextId(), "Veiltail Classic Cobalt", "MALE", "soliter_rack", 2, 0.52f, 0.50f, 0.46f),
                makeFishFromSpecies("splendens_koi_plakat", nextId(), "Koi Galaxy HMPK", "FEMALE", "display_tank", 0, 0.48f, 0.52f, 0.45f)
            )

            val st = GameState(
                tanks = tanks,
                fishes = fishes,
                nextIdCounter = idCounter,
                selectedFishId = fishes.first().id,
                lastSavedAt = System.currentTimeMillis()
            )
            ensureActiveContracts(st)
            return st
        }

        fun makeFishFromSpecies(
            speciesId: String,
            id: String,
            customName: String? = null,
            sex: String? = null,
            tankId: String = "soliter_rack",
            slot: Int = 0,
            x: Float = 0.5f,
            y: Float = 0.5f,
            z: Float = 0.45f,
            stage: String = "ADULT",
            bredSpec: BredOffspringSpec? = null,
            geneticQualityOverride: GeneticQuality? = null,
            colorIntensityOverride: Float? = null,
            mentalOverride: Float? = null,
            heterosisHealthOverride: Float? = null,
            stressOverride: Float? = null,
            finDamageOverride: Float? = null,
            diseaseOverride: String? = null,
            scienceNoteOverride: String? = null,
            spawnCooldownOverride: Float? = null,
            customSpritePath: String? = null,
            customDepthPath: String? = null,
            customBodyScale: Float? = null
        ): FishEntity {
            val sp = SpeciesCatalog.getSpecies(speciesId)
            val tail = bredSpec?.tail ?: sp.tail
            val pec = bredSpec?.pec ?: sp.pec
            val pri = bredSpec?.pri ?: sp.pri
            val sec = bredSpec?.sec ?: sp.sec
            val pat = bredSpec?.pat ?: sp.pat
            val (fav, dis) = assignFoodPreference(id, stage, tail, sp.id, sp)
            val resolvedSex = sex ?: if (Random.nextDouble() < 0.72) "MALE" else "FEMALE"

            val fish = FishEntity(
                id = id,
                name = customName ?: bredSpec?.name ?: sp.name,
                speciesId = sp.id,
                sex = resolvedSex,
                stage = stage,
                tankId = tankId,
                slot = slot,
                tail = tail,
                pec = pec,
                pri = pri,
                sec = sec,
                pat = pat,
                favoriteFood = fav,
                dislikedFood = dis,
                genome = bredSpec?.genome ?: GeneticsEngine.assignInitialGenome(sp),
                geneticQuality = geneticQualityOverride ?: bredSpec?.geneticQuality ?: GeneticQuality(),
                mutationId = bredSpec?.mutationId,
                baseRarity = bredSpec?.baseRarity ?: sp.rarity,
                rarity = when {
                    bredSpec?.isMythic == true -> "MYTHIC"
                    bredSpec?.isFictional == true -> "LEGENDARY"
                    else -> sp.rarity
                },
                isFictional = bredSpec?.isFictional == true,
                isMutantColor = bredSpec?.isMutantColor == true,
                isMutantTail = bredSpec?.isMutantTail == true,
                isMutantFin = bredSpec?.isMutantFin == true,
                inbreedingRisk = bredSpec?.inbreedingRisk == true,
                scienceNote = scienceNoteOverride ?: bredSpec?.scienceNote ?: "Galur murni ${sp.sci}",
                iridOverride = bredSpec?.irid ?: sp.irid,
                customSpritePath = customSpritePath,
                customDepthPath = customDepthPath,
                customBodyScale = customBodyScale,
                hunger = 82f,
                health = heterosisHealthOverride ?: bredSpec?.heterosisHealth ?: 88f,
                stress = stressOverride ?: 16f,
                mental = mentalOverride ?: bredSpec?.mental ?: 32f,
                colorIntensity = colorIntensityOverride ?: bredSpec?.colorIntensity ?: 68f,
                finDamage = finDamageOverride ?: 0f,
                disease = diseaseOverride,
                spawnCooldown = spawnCooldownOverride ?: 0f,
                generation = bredSpec?.generation ?: 1,
                ageSeconds = when (stage) {
                    "FRY" -> 0f
                    "JUVENILE" -> 55f
                    "SENIOR" -> 980f
                    else -> 240f
                },
                x = x,
                y = y,
                z = z,
                gaitPhase = Random.nextFloat(),
                airTimer = 8f + Random.nextFloat() * 8f,
                swimCycle = Random.nextFloat() * 6.28f
            )
            fish.rarity = SpeciesCatalog.computeFishRarity(fish)
            return fish
        }

        fun computeFishGrade(f: FishEntity): String = GradingEngine.evaluateFishGrade(f).grade
        fun computeSellPrice(f: FishEntity): Int = GradingEngine.getFishValuationBreakdown(f).finalPrice
        fun getQuickSellPrice(f: FishEntity): Int = max(15, (computeSellPrice(f) * 0.65f).roundToInt())
        fun getJuraganLevel(state: GameState): Int {
            var lvl = 1
            var req = 100
            var rem = state.xp
            while (rem >= req) {
                rem -= req
                lvl++
                req += 70
            }
            return lvl
        }

        fun getAiLabel(aiState: String): String = when (aiState) {
            "PATROL" -> "Berpatroli Anggun"
            "FORAGE" -> "Memburu Pakan"
            "SURFACING" -> "Menanjak Ambil Napas"
            "GULP_AIR" -> "Meneguk Udara Labirin"
            "CURIOUS" -> "Mengamati Sentuhan Kaca"
            "RESTING_PERCH" -> "Bertengger di Tanaman/Kayu"
            "RESTING" -> "Beristirahat Tenang"
            "FLARE_FRONTAL" -> "Ngedok Frontal (Mekar Janggut)"
            "FLARE_LATERAL" -> "Display Lateral & Kibas Ekor"
            "FLARING" -> "Ngedok Agresif!"
            "RETREAT" -> "Menghindar (Kalah Dominansi)"
            "NEST_WEAVE" -> "Menenun Sarang Busa"
            "NESTING" -> "Membangun Sarang Busa"
            "COURTSHIP_DANCE" -> "Tarian Pikat & Pelukan Pijah"
            "MOUTHBROODING" -> "Pengeraman Telur di Mulut"
            else -> "Berenang"
        }

        fun getReproStrategy(speciesOrId: SpeciesDef): String =
            if (speciesOrId.group == "WILD_MOUTHBROODER") "MOUTHBROODER" else "BUBBLE_NESTER"

        fun getReproStrategy(fish: FishEntity): String =
            getReproStrategy(SpeciesCatalog.getSpecies(fish.speciesId))

        fun computeDominanceScore(f: FishEntity): Float {
            val sp = SpeciesCatalog.getSpecies(f.speciesId)
            return f.mental + sp.bodyScale * 26f + f.health * 0.25f - f.stress * 0.35f
        }

        fun getTexturePath(speciesId: String, stage: String = "ADULT"): String =
            if (stage == "FRY") "game/bettas/betta_fry_realistic.png" else "game/bettas/$speciesId.png"

        fun getTexturePath(fish: FishEntity): String =
            fish.customSpritePath ?: if (fish.stage != "FRY" && fish.mutationId in GeneticsEngine.MYTHIC_BY_ID) {
                "game/bettas/${fish.mutationId}.png"
            } else {
                getTexturePath(fish.speciesId, fish.stage)
            }

        fun getDepthPath(fish: FishEntity): String =
            fish.customDepthPath ?: if (fish.stage != "FRY" && fish.mutationId in GeneticsEngine.MYTHIC_BY_ID) {
                "game/bettas/${fish.mutationId}_depth.png"
            } else if (fish.stage == "FRY") {
                "game/bettas/depth/betta_fry_realistic.png"
            } else {
                "game/bettas/depth/${fish.speciesId}.png"
            }
    }

    fun resetState(newState: GameState) {
        state = ensureStateSchema(newState)
        pellets.clear()
        fxEvents.clear()
        motherSnapshot = null
        pendingBreedRng = null
        lastContestReport = null
    }

    fun consumeFxEvents(tankId: String? = null): List<FxEvent> {
        val out = mutableListOf<FxEvent>()
        val it = fxEvents.iterator()
        while (it.hasNext()) {
            val ev = it.next()
            if (tankId == null || ev.tankId == tankId) {
                out.add(ev)
                it.remove()
            }
        }
        return out
    }

    fun hasCoins(amount: Int): Boolean = state.betaUnlimitedCoins || state.coins >= amount

    fun spendCoins(amount: Int): Boolean {
        if (state.betaUnlimitedCoins) return true
        if (state.coins < amount) return false
        state.coins -= amount
        return true
    }

    fun addCoins(amount: Int) {
        if (state.betaUnlimitedCoins) return
        state.coins += amount
    }

    fun addXp(amount: Int) {
        state.xp += amount
        checkProgressUnlocks()
    }

    fun unlockSpecies(speciesId: String) {
        if (speciesId !in state.unlockedSpecies) {
            state.unlockedSpecies.add(speciesId)
        }
    }

    fun checkProgressUnlocks(): List<String> {
        val lvl = getJuraganLevel(state)
        val newly = mutableListOf<String>()
        for ((spId, rule) in SpeciesCatalog.NONWILD_UNLOCK_RULES) {
            if (spId !in state.unlockedSpecies && rule.check(state, lvl)) {
                unlockSpecies(spId)
                newly.add(SpeciesCatalog.getSpecies(spId).name)
            }
        }
        if (newly.isNotEmpty()) {
            fxEvents.add(FxEvent("UNLOCK_SPECIES", state.activeTankId, msg = "Varian Toko Baru Terbuka: ${newly.first()}!"))
        }
        return newly
    }

    fun isSpeciesUnlocked(sp: SpeciesDef): Boolean {
        if (state.betaUnlockAll) return true
        if (HabitatCatalog.isWildSpecies(sp)) {
            return sp.id in state.unlockedSpecies || sp.id in state.expeditionsWon
        }
        if (sp.price <= 310) return true
        val rule = SpeciesCatalog.NONWILD_UNLOCK_RULES[sp.id]
        if (rule != null && rule.check(state, getJuraganLevel(state))) return true
        return sp.id in state.unlockedSpecies
    }

    fun isMissionChapterUnlocked(chapterNum: Int): Boolean {
        if (chapterNum <= 1) return true
        return MISSIONS.filter { it.chapter == chapterNum - 1 }.all { it.id in state.missionsClaimed }
    }

    fun getMissionChapterStatus(): List<MissionChapterStatus> = MISSION_CHAPTERS.map { ch ->
        val chMissions = MISSIONS.filter { it.chapter == ch.chapter }
        val unlocked = isMissionChapterUnlocked(ch.chapter)
        val claimedCount = chMissions.count { it.id in state.missionsClaimed }
        val claimableCount = if (unlocked) {
            chMissions.count { it.id !in state.missionsClaimed && getMissionProgress(it) >= it.target }
        } else 0
        MissionChapterStatus(ch, unlocked, claimedCount >= chMissions.size, claimedCount, chMissions.size, claimableCount, chMissions)
    }

    fun getMissionProgress(m: MissionDef): Int = when (m.field) {
        "unlockedCount" -> state.unlockedSpecies.size
        "rareCount" -> state.fishes.count { SpeciesCatalog.computeFishRarity(it) in setOf("RARE", "EPIC", "LEGENDARY", "MYTHIC") }
        "legendaryCount" -> state.fishes.count { SpeciesCatalog.computeFishRarity(it) in setOf("LEGENDARY", "MYTHIC") }
        "gen4Count" -> state.fishes.count { it.stage == "ADULT" && it.generation >= 4 }
        "mythicDiscoveredCount" -> GeneticsEngine.MYTHIC_VARIANTS.count { it.id in state.discoveredMutations }
        "gradeACount" -> state.fishes.count { it.stage == "ADULT" && GradingEngine.getGradeRank(GradingEngine.evaluateFishGrade(it).grade) >= GradingEngine.getGradeRank("A") }
        "gradeSCount" -> state.fishes.count { it.stage == "ADULT" && GradingEngine.getGradeRank(GradingEngine.evaluateFishGrade(it).grade) >= GradingEngine.getGradeRank("S") }
        "gradeSPlusCount" -> state.fishes.count { it.stage == "ADULT" && GradingEngine.getGradeRank(GradingEngine.evaluateFishGrade(it).grade) >= GradingEngine.getGradeRank("S+") }
        "salesCount" -> max(state.salesCompleted, state.stats.salesCount)
        else -> getStatFieldValue(state, m.field)
    }

    fun getContractProgress(c: ContractMission): Int {
        val cur = getStatFieldValue(state, c.field)
        return (cur - c.startVal).coerceIn(0, c.targetDelta)
    }

    fun getClaimableMissionCount(): Int {
        ensureActiveContracts(state)
        val chReady = MISSIONS.count {
            isMissionChapterUnlocked(it.chapter) && it.id !in state.missionsClaimed && getMissionProgress(it) >= it.target
        }
        val ctrReady = state.activeContracts.count { getContractProgress(it) >= it.targetDelta }
        return chReady + ctrReady
    }

    fun claimMission(id: String): ActionResult {
        val m = MISSIONS.find { it.id == id } ?: return ActionResult(false, "Misi tidak ditemukan.")
        if (!isMissionChapterUnlocked(m.chapter)) {
            return ActionResult(false, "Bab ${m.chapter} masih terkunci! Selesaikan Bab ${m.chapter - 1} terlebih dulu.")
        }
        if (id in state.missionsClaimed) return ActionResult(false, "Hadiah sudah diklaim.")
        if (getMissionProgress(m) < m.target) return ActionResult(false, "Target misi belum tercapai.")

        state.missionsClaimed.add(id)
        addCoins(m.reward)
        addXp(50)

        var chapterBonusMsg = ""
        val chDef = MISSION_CHAPTERS.find { it.chapter == m.chapter }
        val chMissions = MISSIONS.filter { it.chapter == m.chapter }
        if (chDef != null && chDef.id !in state.chaptersClaimed && chMissions.all { it.id in state.missionsClaimed }) {
            state.chaptersClaimed.add(chDef.id)
            addCoins(chDef.bonusReward)
            addXp(90)
            chapterBonusMsg = " + Bonus Tuntas ${chDef.title} (+${CurrencyFmt.full(chDef.bonusReward)})!"
        }
        return ActionResult(true, "Misi \"${m.title}\" selesai! +${CurrencyFmt.full(m.reward)}$chapterBonusMsg")
    }

    fun claimContract(contractId: String): ActionResult {
        ensureActiveContracts(state)
        val idx = state.activeContracts.indexOfFirst { it.id == contractId }
        if (idx < 0) return ActionResult(false, "Kontrak tidak ditemukan.")
        val c = state.activeContracts[idx]
        if (getContractProgress(c) < c.targetDelta) return ActionResult(false, "Progress kontrak belum penuh.")

        addCoins(c.reward)
        addXp(c.xp)
        val usedIds = state.activeContracts.filterIndexed { i, _ -> i != idx }.map { it.templateId }.toSet()
        val pool = CONTRACT_TEMPLATES.filter { it.id !in usedIds }.ifEmpty { CONTRACT_TEMPLATES }
        val nextTpl = pool[(idx + state.stats.fedCount + state.salesCompleted) % pool.size]
        state.activeContracts[idx] = makeContractFromTemplate(state, nextTpl, idx + 10)
        return ActionResult(true, "Kontrak \"${c.title}\" tuntas! +${CurrencyFmt.full(c.reward)} & kontrak baru aktif.")
    }

    fun notifyTankTap(tankId: String, nx: Float, ny: Float) {
        for (f in state.fishes) {
            if (f.tankId != tankId) continue
            f.aiState = "CURIOUS"
            f.targetX = nx.coerceIn(0.14f, 0.86f)
            f.targetY = ny.coerceIn(0.18f, 0.84f)
            f.targetZ = 0.28f + Random.nextFloat() * 0.25f
            f.interestTimer = 4.2f
        }
    }

    fun dropFood(tankId: String, type: String = state.selectedFoodType): ActionResult {
        val spec = FOOD_SPECS[type] ?: FOOD_SPECS.getValue("PELLET")
        val stock = state.foodStock[type] ?: 0
        if (stock <= 0) return ActionResult(false, "Stok ${spec.label} habis! Beli di Toko.")
        state.foodStock[type] = stock - 1
        repeat(3) {
            pellets.add(
                PelletEntity(
                    tankId = tankId,
                    type = type,
                    x = 0.30f + Random.nextFloat() * 0.40f,
                    y = 0.88f,
                    z = 0.35f + Random.nextFloat() * 0.30f,
                    vy = -0.055f - Random.nextFloat() * 0.025f
                )
            )
        }
        return ActionResult(true, "Menabur ${spec.label}.")
    }

    fun buyFood(type: String, qty: Int = 5): ActionResult {
        val spec = FOOD_SPECS[type] ?: return ActionResult(false, "Pakan tidak valid.")
        if (!spendCoins(spec.cost)) return ActionResult(false, "Saldo tidak cukup (butuh ${CurrencyFmt.full(spec.cost)}).")
        state.foodStock[type] = (state.foodStock[type] ?: 0) + qty
        addXp(4)
        return ActionResult(true, "Membeli +$qty ${spec.label} (-${CurrencyFmt.full(spec.cost)}).")
    }

    private fun applyFeedingNutrition(fish: FishEntity, type: String, portionMult: Float = 1.0f): FoodAffinityResult {
        val spec = FOOD_SPECS[type] ?: FOOD_SPECS.getValue("PELLET")
        val aff = getFoodAffinity(fish, type)
        fish.hunger = min(100f, fish.hunger + spec.hungerGain * aff.mult * portionMult)
        fish.health = min(100f, fish.health + spec.heal * aff.healMult * portionMult)
        fish.colorIntensity = min(100f, fish.colorIntensity + spec.colorBoost * aff.mult * portionMult)
        fish.mental = (fish.mental + aff.mentalDelta * portionMult).coerceIn(0f, 100f)
        fish.stress = (fish.stress + aff.stressDelta * portionMult).coerceIn(0f, 100f)
        state.stats.fedCount++
        addXp(max(3, (6f * portionMult).roundToInt()))
        return aff
    }

    fun feedDirect(fish: FishEntity, type: String): ActionResult {
        val spec = FOOD_SPECS[type] ?: FOOD_SPECS.getValue("PELLET")
        val stock = state.foodStock[type] ?: 0
        if (stock <= 0) return ActionResult(false, "Stok ${spec.label} habis! Beli di Toko.")
        state.foodStock[type] = stock - 1
        val aff = applyFeedingNutrition(fish, type, 1.0f)
        val favSpec = FOOD_SPECS[fish.favoriteFood] ?: FOOD_SPECS.getValue("PELLET")
        val msg = when (aff.tier) {
            "FAVORITE" -> "Favorit! ${fish.name} lahap menyantap ${spec.label} (+Kesehatan & Mental)!"
            "DISLIKED" -> "${fish.name} kurang suka ${spec.label} (lebih cocok ${favSpec.label})!"
            else -> "${fish.name} melahap ${spec.label}!"
        }
        return ActionResult(true, msg)
    }

    fun trainMirror(fish: FishEntity?): ActionResult {
        if (fish == null) return ActionResult(false, "Pilih ikan terlebih dulu.")
        if (fish.mirrorCooldown > 0f) {
            return ActionResult(false, "${fish.name} butuh istirahat cermin (${ceil(fish.mirrorCooldown).toInt()} dtk lagi).")
        }
        if (fish.stress > 65f) return ActionResult(false, "${fish.name} terlalu stres untuk latihan cermin! Beri Ketapang dulu.")
        if (fish.hunger < 25f) return ActionResult(false, "${fish.name} lapar! Beri pakan sebelum latihan flare.")
        if (fish.disease != null) {
            val disName = ShopCatalog.getDiseaseDef(fish.disease)?.name ?: fish.disease
            return ActionResult(false, "${fish.name} sedang sakit ($disName)! Obati dulu sebelum latihan.")
        }
        val streak = fish.mirrorStreak
        val mentalGain = when (streak) {
            0 -> 5; 1 -> 3; 2 -> 2; else -> 1
        }
        fish.isFlaring = true
        fish.aiState = "FLARING"
        fish.mental = min(100f, fish.mental + mentalGain)
        fish.hunger = max(10f, fish.hunger - 4f)
        fish.stress = min(100f, fish.stress + 3f + min(4, streak))
        fish.mirrorStreak = min(5, streak + 1)
        fish.mirrorCooldown = 8f
        state.stats.trainedCount++
        addXp(6)
        return ActionResult(true, "${fish.name} ngedok gagah! Mental +$mentalGain (jeda 8 dtk)")
    }

    fun buyMedicine(medId: String): ActionResult {
        val med = ShopCatalog.getMedicineItem(medId) ?: return ActionResult(false, "Obat tidak ditemukan.")
        if (!spendCoins(med.price)) return ActionResult(false, "Saldo tidak cukup (butuh ${CurrencyFmt.full(med.price)}).")
        state.medStock[med.id] = (state.medStock[med.id] ?: 0) + 1
        addXp(8)
        return ActionResult(true, "Membeli 1x ${med.name} (Stok: ${state.medStock[med.id]}).")
    }

    fun treatFish(fish: FishEntity?, medId: String): ActionResult {
        if (fish == null) return ActionResult(false, "Pilih ikan terlebih dulu.")
        val med = ShopCatalog.getMedicineItem(medId) ?: return ActionResult(false, "Obat tidak valid.")
        val disId = fish.disease
        if (disId == null) {
            if (medId == "med_methylene") {
                val stock = state.medStock[med.id] ?: 0
                if (stock <= 0) return ActionResult(false, "Stok Methylene Blue habis! Beli di Toko -> Obat & Karantina.")
                state.medStock[med.id] = stock - 1
                fish.health = min(100f, fish.health + 12f)
                fish.stress = max(0f, fish.stress - 22f)
                fish.finDamage = max(0f, fish.finDamage - 5f)
                fish.immuneTimer = max(fish.immuneTimer, 180f)
                addXp(12)
                fxEvents.add(FxEvent("FISH_CURED", fish.tankId, fish.x, fish.y, fish.z, msg = "${fish.name} mandi karantina Methylene Blue!"))
                return ActionResult(true, "Karantina ${fish.name} sukses: Stres turun, sirip bersih, kebal penyakit 180 dtk!")
            }
            return ActionResult(false, "${fish.name} dalam keadaan sehat, tidak perlu obat.")
        }
        val dis = ShopCatalog.getDiseaseDef(disId)
        if (disId !in med.cures) {
            val rightMed = dis?.cureMedId?.let { ShopCatalog.getMedicineItem(it) }
            return ActionResult(
                false,
                "${med.name} tidak ampuh untuk ${dis?.name ?: disId}! Gunakan ${rightMed?.name ?: "obat sesuai diagnosa"}."
            )
        }
        val stock = state.medStock[med.id] ?: 0
        if (stock <= 0) return ActionResult(false, "Stok ${med.name} habis! Beli di Toko -> Obat & Karantina.")

        state.medStock[med.id] = stock - 1
        val curedDiseaseName = dis?.name ?: disId
        fish.disease = null
        fish.health = min(100f, max(35f, fish.health + if (med.id == "med_antibiotic") 32f else 22f))
        fish.stress = max(0f, fish.stress - 18f)
        fish.immuneTimer = if (med.id == "med_antibiotic") 240f else 120f
        state.stats.curedCount++
        addXp(24)

        for (c in state.shopCustomers) {
            if (c.fishId == fish.id) {
                c.disease = null
                c.diseaseName = ""
                if (c.flawNote == "diseased_fault") c.flawNote = ""
            }
        }
        fxEvents.add(FxEvent("FISH_CURED", fish.tankId, fish.x, fish.y, fish.z, msg = "${fish.name} sembuh total!"))
        return ActionResult(true, "${fish.name} sembuh dari $curedDiseaseName! (Kebal ${fish.immuneTimer.roundToInt()} dtk)")
    }

    fun sterilizeBreedingWithMethylene(): ActionResult {
        val stock = state.medStock["med_methylene"] ?: 0
        if (stock <= 0) return ActionResult(false, "Stok Methylene Blue habis! Bisa didapat dari Ekspedisi Karst atau Toko.")
        val bTank = state.tanks["breeding_tank"] ?: return ActionResult(false, "Tank breeding tidak tersedia.")
        state.medStock["med_methylene"] = stock - 1
        bTank.waterQuality = min(100f, bTank.waterQuality + 20f)
        for (f in state.fishes) {
            if (f.tankId != "breeding_tank") continue
            f.stress = max(0f, f.stress - 12f)
            f.finDamage = max(0f, f.finDamage - 4f)
            f.health = min(100f, f.health + 10f)
            f.immuneTimer = max(f.immuneTimer, 180f)
        }
        addXp(15)
        return ActionResult(true, "Tetes Methylene Blue di Breeding: Air +20%, telur & burayak terlindungi anti-jamur!")
    }

    fun buySpecies(speciesId: String): ActionResult {
        val sp = SpeciesCatalog.getSpecies(speciesId)
        if (!isSpeciesUnlocked(sp)) {
            return ActionResult(false, "${sp.name} terkunci! Syarat: ${SpeciesCatalog.getSpeciesUnlockHint(sp)}.", locked = true)
        }
        if (!hasCoins(sp.price)) return ActionResult(false, "Saldo tidak cukup (butuh ${CurrencyFmt.full(sp.price)}).")
        val slot = findFreeSoliterSlot()
        val targetTank = if (slot >= 0) "soliter_rack" else "display_tank"
        val cap = state.tanks[targetTank]?.capacity ?: 6
        if (state.fishes.count { it.tankId == targetTank } >= cap) {
            return ActionResult(false, "Rak Soliter & Aquascape penuh! Jual ikan dulu.")
        }
        spendCoins(sp.price)
        unlockSpecies(sp.id)
        val id = "betta_${state.nextIdCounter++}"
        val sex = if (Random.nextDouble() < 0.65) "MALE" else "FEMALE"
        val fish = makeFishFromSpecies(
            speciesId = sp.id,
            id = id,
            customName = sp.name,
            sex = sex,
            tankId = targetTank,
            slot = max(0, slot),
            x = 0.3f + Random.nextFloat() * 0.4f,
            y = 0.45f + Random.nextFloat() * 0.2f,
            z = 0.45f,
            stage = "ADULT",
            colorIntensityOverride = 60f,
            mentalOverride = 24f,
            heterosisHealthOverride = 84f,
            stressOverride = 22f,
            geneticQualityOverride = GeneticQuality("SHOP", -1f, -1f, 0f, 0f, null, "SHOP_UNGROOMED")
        )
        state.fishes.add(fish)
        state.selectedFishId = fish.id
        return ActionResult(true, "Membeli ${sp.name}! Rawat & latih agar nilai jual & gradenya naik.", fish = fish)
    }

    fun buyBlackmarketBurayak(boxId: String, rng: () -> Double = { Random.nextDouble() }): ActionResult {
        val box = ShopCatalog.getBlackmarketBox(boxId) ?: return ActionResult(false, "Paket pasar gelap tidak ditemukan.")
        if (!hasCoins(box.price)) return ActionResult(false, "Saldo tidak cukup (butuh ${CurrencyFmt.full(box.price)}).")
        val slot = findFreeSoliterSlot()
        val targetTank = if (slot >= 0) "soliter_rack" else "display_tank"
        val cap = state.tanks[targetTank]?.capacity ?: 6
        if (state.fishes.count { it.tankId == targetTank } >= cap) {
            return ActionResult(false, "Rak Soliter & Aquascape penuh! Jual ikan dulu.")
        }

        spendCoins(box.price)
        val roll = rng()
        val rolledRarity = when (box.id) {
            "bm_street" -> when {
                roll < 0.55 -> "RARE"
                roll < 0.91 -> "EPIC"
                roll < 0.995 -> "LEGENDARY"
                else -> "MYTHIC"
            }
            "bm_smuggler" -> when {
                roll < 0.22 -> "RARE"
                roll < 0.74 -> "EPIC"
                roll < 0.975 -> "LEGENDARY"
                else -> "MYTHIC"
            }
            else -> when {
                roll < 0.42 -> "EPIC"
                roll < 0.92 -> "LEGENDARY"
                else -> "MYTHIC"
            }
        }

        val id = "betta_${state.nextIdCounter++}"
        val sex = if (rng() < 0.55) "MALE" else "FEMALE"

        if (rolledRarity == "MYTHIC" && GeneticsEngine.MYTHIC_VARIANTS.isNotEmpty()) {
            val mv = GeneticsEngine.MYTHIC_VARIANTS[(rng() * GeneticsEngine.MYTHIC_VARIANTS.size).toInt().coerceIn(0, GeneticsEngine.MYTHIC_VARIANTS.lastIndex)]
            unlockSpecies(mv.baseSpriteId)
            if (mv.id !in state.discoveredMutations) state.discoveredMutations.add(mv.id)
            state.stats.mutationsCount++
            state.stats.mythicCount++
            val mythicFry = makeFishFromSpecies(
                speciesId = mv.baseSpriteId,
                id = id,
                customName = "Burayak ${mv.name}",
                sex = sex,
                tankId = targetTank,
                slot = max(0, slot),
                x = 0.3f + rng().toFloat() * 0.4f,
                y = 0.55f + rng().toFloat() * 0.2f,
                z = 0.45f,
                stage = "FRY",
                colorIntensityOverride = 92f,
                mentalOverride = 78f,
                heterosisHealthOverride = 96f,
                stressOverride = 10f,
                geneticQualityOverride = GeneticQuality("BREEDING", 5.5f, 5.5f, 4.8f, 4.0f, listOf("S+", "S+"), "CONSISTENT_CHAMPION"),
                scienceNoteOverride = "Jackpot ${box.name}: ${mv.scienceNote}",
                customSpritePath = "game/bettas/${mv.id}.png",
                customDepthPath = "game/bettas/${mv.id}_depth.png",
                customBodyScale = mv.bodyScale
            ).apply {
                tail = mv.tail
                pec = mv.pec
                pri = mv.pri
                sec = mv.sec
                pat = mv.pat
                mutationId = mv.id
                isFictional = true
                isMutantColor = true
                isMutantTail = true
                isMutantFin = true
                rarity = "MYTHIC"
                baseRarity = "MYTHIC"
            }
            state.fishes.add(mythicFry)
            state.selectedFishId = mythicFry.id
            addXp(80)
            return ActionResult(true, "JACKPOT ${box.name}: mendapat ${mythicFry.name} [MITOS]!", fish = mythicFry)
        }

        val pool = SpeciesCatalog.SPECIES_LIST.filter { it.rarity == rolledRarity }
            .ifEmpty { SpeciesCatalog.SPECIES_LIST }
        val sp = pool[(rng() * pool.size).toInt().coerceIn(0, pool.lastIndex)]
        unlockSpecies(sp.id)

        val isMutated = rng() < box.mutationChance
        var mutId: String? = null
        var isFic = false
        var mutColor = false
        var mutTail = false
        var mutFin = false
        var customName = "Burayak ${sp.name}"
        var tailOverride = sp.tail
        var pecOverride = sp.pec
        var priOverride = sp.pri
        var secOverride = sp.sec
        var patOverride = sp.pat

        val colorKeys = SpeciesCatalog.COLORS.keys.toList()
        val tailKeys = SpeciesCatalog.TAILS.keys.toList()
        val patKeys = listOf("SOLID", "BICOLOR", "KOI", "MARBLE", "SAMURAI", "AVATAR")

        if (isMutated) {
            if (box.id != "bm_street" && rng() < 0.35 && GeneticsEngine.FICTIONAL_VARIANTS.isNotEmpty()) {
                val fv = GeneticsEngine.FICTIONAL_VARIANTS[(rng() * GeneticsEngine.FICTIONAL_VARIANTS.size).toInt().coerceIn(0, GeneticsEngine.FICTIONAL_VARIANTS.lastIndex)]
                mutId = fv.id
                isFic = true
                mutColor = true
                mutTail = true
                tailOverride = fv.tail
                priOverride = fv.pri
                secOverride = fv.sec
                patOverride = fv.pat
                customName = "Burayak ${fv.name}"
                if (fv.id !in state.discoveredMutations) state.discoveredMutations.add(fv.id)
                state.stats.mutationsCount++
            } else {
                mutColor = true
                if (colorKeys.isNotEmpty()) priOverride = colorKeys[(rng() * colorKeys.size).toInt().coerceIn(0, colorKeys.lastIndex)]
                if (colorKeys.isNotEmpty() && rng() < 0.70) secOverride = colorKeys[(rng() * colorKeys.size).toInt().coerceIn(0, colorKeys.lastIndex)]
                if (patKeys.isNotEmpty() && rng() < 0.65) patOverride = patKeys[(rng() * patKeys.size).toInt().coerceIn(0, patKeys.lastIndex)]
                if (tailKeys.isNotEmpty() && rng() < 0.60) {
                    tailOverride = tailKeys[(rng() * tailKeys.size).toInt().coerceIn(0, tailKeys.lastIndex)]
                    mutTail = true
                }
                if (rng() < 0.30) {
                    pecOverride = "DUMBO"
                    mutFin = true
                }
                customName = "Burayak ${sp.name} (Mutant)"
                state.stats.mutationsCount++
            }
        }

        val chaosRoll = GradingEngine.rollWildCatchQuality(rng)
        val fry = makeFishFromSpecies(
            speciesId = sp.id,
            id = id,
            customName = customName,
            sex = sex,
            tankId = targetTank,
            slot = max(0, slot),
            x = 0.3f + rng().toFloat() * 0.4f,
            y = 0.55f + rng().toFloat() * 0.2f,
            z = 0.45f,
            stage = "FRY",
            geneticQualityOverride = chaosRoll.geneticQuality.copy(source = "BREEDING"),
            colorIntensityOverride = if (isMutated) max(76f, chaosRoll.initColorIntensity.toFloat()) else chaosRoll.initColorIntensity.toFloat(),
            mentalOverride = chaosRoll.initMental.toFloat(),
            heterosisHealthOverride = 88f,
            stressOverride = 16f,
            scienceNoteOverride = "Didapat dari ${box.name} (${SpeciesCatalog.getRarityDef(rolledRarity).label}) — tumbuh menjadi ${sp.sci}."
        ).apply {
            tail = tailOverride
            pec = pecOverride
            pri = priOverride
            sec = secOverride
            pat = patOverride
            mutationId = mutId
            isFictional = isFic
            isMutantColor = mutColor
            isMutantTail = mutTail
            isMutantFin = mutFin
            rarity = rolledRarity
            baseRarity = rolledRarity
        }
        state.fishes.add(fry)
        state.selectedFishId = fry.id
        addXp(35)
        val rarLabel = SpeciesCatalog.getRarityDef(rolledRarity).label
        val mutNote = if (isMutated) " + Mutasi Langka!" else ""
        return ActionResult(true, "Membuka ${box.name}: mendapat $customName [$rarLabel$mutNote]!", fish = fry)
    }

    fun upgradeResearch(topicId: String): ActionResult {
        val topic = ShopCatalog.getResearchTopic(topicId) ?: return ActionResult(false, "Topik riset tidak ditemukan.")
        val curLv = (state.researchLevels[topicId] ?: 0).coerceIn(0, 3)
        if (curLv >= 3) return ActionResult(false, "${topic.name} sudah mencapai level maksimal (Lv.3)!")
        val cost = topic.levelCosts[curLv]
        if (!spendCoins(cost)) return ActionResult(false, "Saldo tidak cukup (butuh ${CurrencyFmt.full(cost)}).")
        val nextLv = curLv + 1
        state.researchLevels[topicId] = nextLv
        addXp(35 * nextLv)
        return ActionResult(true, "${topic.name} naik ke Lv.$nextLv (${topic.levelEffects[curLv]})!")
    }

    private fun advanceFishLifeStage(f: FishEntity): String? {
        val adultThreshold = if (f.tankId == "breeding_tank") 720f else 660f
        return when {
            f.stage == "FRY" && f.ageSeconds >= 240f -> {
                f.stage = "JUVENILE"
                "JUVENILE"
            }
            f.stage == "JUVENILE" && f.ageSeconds >= adultThreshold -> {
                f.stage = "ADULT"
                if (!f.isFictional && !f.isMutantColor && !f.isMutantTail && !f.isMutantFin) {
                    f.name = SpeciesCatalog.getSpecies(f.speciesId).name
                } else {
                    f.name = f.name
                        .replace(Regex("^Burayak\\s+", RegexOption.IGNORE_CASE), "")
                        .replace(Regex("\\s+F1$", RegexOption.IGNORE_CASE), "")
                        .ifEmpty { SpeciesCatalog.getSpecies(f.speciesId).name }
                }
                "ADULT"
            }
            f.stage == "ADULT" && f.ageSeconds >= 1800f -> {
                f.stage = "SENIOR"
                "SENIOR"
            }
            else -> null
        }
    }

    fun applyOfflineProgress(nowMs: Long = System.currentTimeMillis()): OfflineReport? {
        if (state.lastSavedAt <= 0L) {
            state.lastSavedAt = nowMs
            return null
        }
        val elapsedSec = ((nowMs - state.lastSavedAt) / 1000.0).toFloat()
        if (elapsedSec < 180f) {
            state.lastSavedAt = nowMs
            return null
        }
        val simSec = min(elapsedSec, 6f * 3600f)
        val bonuses = ShopCatalog.computeEcosystemBonuses(state)
        val mythicsByTank = state.fishes
            .filter { it.mutationId?.startsWith("mythic_") == true && it.stage != "FRY" }
            .groupBy { it.tankId }
            .mapValues { (_, list) -> list.mapNotNull { it.mutationId }.toSet() }

        var grownJuv = 0
        var grownAdult = 0
        var cooldownsRecovered = 0
        val offlineHours = simSec / 3600f

        for (t in state.tanks.values) {
            val abyssalMult = if ("mythic_leviathan" in (mythicsByTank[t.id] ?: emptySet())) 0.75f else 1.0f
            val waterLoss = offlineHours * 10f * bonuses.waterDecayMult * abyssalMult
            t.waterQuality = max(38f, t.waterQuality - waterLoss)
        }

        for (f in state.fishes) {
            val tankMythics = mythicsByTank[f.tankId] ?: emptySet()
            val hasCelestial = "mythic_celestial" in tankMythics
            val hasKronos = "mythic_obsidian" in tankMythics
            if (f.stage == "FRY" || f.stage == "JUVENILE") {
                val growthGain = simSec * 0.35f * bonuses.growthBonusMult * (if (hasCelestial) 1.35f else 1.0f)
                f.ageSeconds += growthGain
                when (advanceFishLifeStage(f)) {
                    "JUVENILE" -> grownJuv++
                    "ADULT" -> grownAdult++
                }
            }
            val cdRec = simSec * 0.50f * (if (hasKronos) 1.30f else 1.0f)
            var recoveredHere = false
            if (f.spawnCooldown > 0f) {
                f.spawnCooldown = max(0f, f.spawnCooldown - cdRec)
                if (f.spawnCooldown <= 0f) recoveredHere = true
            }
            if (f.contestCooldown > 0f) {
                f.contestCooldown = max(0f, f.contestCooldown - cdRec)
                if (f.contestCooldown <= 0f) recoveredHere = true
            }
            if (recoveredHere) cooldownsRecovered++
            f.hunger = max(28f, f.hunger - offlineHours * 14f)
        }

        state.lastSavedAt = nowMs
        return OfflineReport(
            elapsedMinutes = (simSec / 60f).toInt().coerceAtLeast(1),
            grownToJuvenile = grownJuv,
            grownToAdult = grownAdult,
            cooldownsRecovered = cooldownsRecovered
        )
    }

    fun startHabitatExpedition(speciesId: String): ActionResult {
        val sp = SpeciesCatalog.getSpecies(speciesId)
        if (!HabitatCatalog.isWildSpecies(sp)) return ActionResult(false, "Hanya spesies Wild Betta yang berada di habitat alam.")
        if (!HabitatCatalog.isHabitatUnlocked(speciesId, state)) {
            return ActionResult(false, "Habitat terkunci! Selesaikan semua ekspedisi Rarity sebelumnya dulu.")
        }
        val fee = HabitatCatalog.getExpeditionFee(speciesId)
        if (!spendCoins(fee)) return ActionResult(false, "Butuh ${CurrencyFmt.full(fee)} untuk biaya ekspedisi ke habitat ${sp.name}!")
        return ActionResult(true, "Berangkat ekspedisi ke ${sp.origin} (-${CurrencyFmt.full(fee)})!")
    }

    fun grantExpeditionFoodLoot(loot: ExpeditionFoodLoot?): ExpeditionFoodLoot {
        if (loot == null) return ExpeditionFoodLoot()
        val m = loot.mosquitoes.coerceAtLeast(0)
        val w = loot.worms.coerceAtLeast(0)
        val k = loot.ketapangLeaves.coerceAtLeast(0)
        if (m > 0) state.foodStock["MOSQUITO"] = (state.foodStock["MOSQUITO"] ?: 0) + m
        if (w > 0) state.foodStock["WORMS"] = (state.foodStock["WORMS"] ?: 0) + w
        if (k > 0) {
            listOf("display_tank", "soliter_rack").forEach { tid ->
                state.tanks[tid]?.let { t ->
                    t.ketapang = min(100f, t.ketapang + k * 18f)
                }
            }
        }
        val grantedMeds = mutableMapOf<String, Int>()
        for ((medId, qty) in loot.meds) {
            if (qty > 0) {
                state.medStock[medId] = (state.medStock[medId] ?: 0) + qty
                grantedMeds[medId] = qty
            }
        }
        return ExpeditionFoodLoot(m, w, k, grantedMeds)
    }

    fun completeHabitatExpedition(speciesId: String, loot: ExpeditionFoodLoot? = null): ExpeditionCompletionResult {
        val sp = SpeciesCatalog.getSpecies(speciesId)
        if (!HabitatCatalog.isWildSpecies(sp)) return ExpeditionCompletionResult(false, msg = "Bukan spesies habitat alam.")
        if (!HabitatCatalog.isHabitatUnlocked(speciesId, state)) {
            return ExpeditionCompletionResult(false, msg = "Habitat belum terbuka! Selesaikan tier Rarity sebelumnya.")
        }
        val info = HabitatCatalog.getHabitatInfo(speciesId)
        unlockSpecies(sp.id)
        val firstCapture = sp.id !in state.expeditionsWon
        if (firstCapture) state.expeditionsWon.add(sp.id)
        state.stats.expeditionsCount++
        addXp(info.diff.xp)

        val foodReward = grantExpeditionFoodLoot(loot)
        var caughtFish: FishEntity? = null
        var caughtGrade: String? = null

        val slot = findFreeSoliterSlot()
        val targetTank = if (slot >= 0) "soliter_rack" else "display_tank"
        val cap = state.tanks[targetTank]?.capacity ?: 6
        if (state.fishes.count { it.tankId == targetTank } < cap) {
            val id = "betta_${state.nextIdCounter++}"
            val sex = if (Random.nextDouble() < 0.6) "MALE" else "FEMALE"
            val wildRoll = GradingEngine.rollWildCatchQuality()
            val carrierChance = when (sp.rarity) {
                "COMMON" -> 0.30
                "UNCOMMON" -> 0.35
                "RARE" -> 0.38
                "EPIC" -> 0.44
                else -> 0.48
            }
            var carrierDisease: String? = null
            if (Random.nextDouble() < carrierChance) {
                carrierDisease = when (info.biome.id) {
                    "PADDY_MARSH" -> "FIN_ROT"
                    "FOREST_STREAM_KARST" -> "ICH"
                    else -> "VELVET"
                }
            }
            caughtFish = makeFishFromSpecies(
                speciesId = sp.id,
                id = id,
                customName = sp.name,
                sex = sex,
                tankId = targetTank,
                slot = max(0, slot),
                x = 0.35f + Random.nextFloat() * 0.3f,
                y = 0.5f,
                z = 0.45f,
                stage = "ADULT",
                geneticQualityOverride = wildRoll.geneticQuality,
                colorIntensityOverride = wildRoll.initColorIntensity.toFloat(),
                mentalOverride = wildRoll.initMental.toFloat(),
                finDamageOverride = max(wildRoll.initFinDamage, if (carrierDisease == "FIN_ROT") 12 else 0).toFloat(),
                heterosisHealthOverride = if (carrierDisease != null) 72f else 88f,
                diseaseOverride = carrierDisease,
                scienceNoteOverride = "Spesimen tangkapan alam (${sp.sci}) — kualitas genetik liar acak."
            )
            caughtGrade = GradingEngine.evaluateFishGrade(caughtFish).grade
            state.fishes.add(caughtFish)
            state.selectedFishId = caughtFish.id
        }

        val foodParts = buildList {
            if (foodReward.mosquitoes > 0) add("+${foodReward.mosquitoes} Jentik")
            if (foodReward.worms > 0) add("+${foodReward.worms} Cacing")
        }
        val foodNote = if (foodParts.isNotEmpty()) " Bonus: ${foodParts.joinToString(", ")}!" else ""
        val diseaseWarn = caughtFish?.disease?.let { disId ->
            val disDef = ShopCatalog.getDiseaseDef(disId)
            " KARANTINA: Terdeteksi ${disDef?.name ?: disId}! Segera obati di Soliter agar tidak menular."
        } ?: ""

        val msg = if (caughtFish != null) {
            "Berhasil menangkap ${sp.name} [Grade $caughtGrade]! Spesies terbuka & masuk ke ${if (targetTank == "soliter_rack") "Soliter" else "Aquascape"}!$foodNote$diseaseWarn"
        } else {
            "Berhasil! ${sp.name} kini terbuka di Toko (wadah studio sedang penuh).$foodNote"
        }

        return ExpeditionCompletionResult(true, true, firstCapture, caughtFish, caughtGrade, foodReward, msg)
    }

    fun findFreeSoliterSlot(): Int {
        val cap = state.tanks["soliter_rack"]?.capacity ?: 6
        val used = state.fishes.filter { it.tankId == "soliter_rack" }.map { it.slot }.toSet()
        for (i in 0 until cap) {
            if (i !in used) return i
        }
        return -1
    }

    fun buySoliterItem(itemId: String): ActionResult {
        val item = ShopCatalog.getSoliterItem(itemId) ?: return ActionResult(false, "Perlengkapan tidak ditemukan.")
        if (itemId == "soliter_rack_expand") {
            if (state.soliterLevel >= item.maxQty) return ActionResult(false, "Rak Soliter sudah mencapai kapasitas maksimal (12 Slot)!")
            if (!spendCoins(item.price)) return ActionResult(false, "Butuh ${CurrencyFmt.full(item.price)}!")
            state.soliterLevel++
            val cap = 6 + state.soliterLevel * 2
            state.tanks["soliter_rack"]?.capacity = cap
            addXp(25)
            return ActionResult(true, "Rak Soliter diperluas menjadi $cap toples!")
        }
        if (itemId in state.ownedItems) return ActionResult(false, "${item.name} sudah terpasang!")
        if (!spendCoins(item.price)) return ActionResult(false, "Butuh ${CurrencyFmt.full(item.price)}!")
        state.ownedItems.add(itemId)
        addXp(22)
        return ActionResult(true, "${item.name} dipasang! (${item.effectLabel})")
    }

    fun buyAquaticPlant(plantId: String): ActionResult {
        val plant = ShopCatalog.getPlantItem(plantId) ?: return ActionResult(false, "Tanaman air tidak ditemukan.")
        if (plantId in state.ownedPlants) return ActionResult(false, "${plant.name} sudah tumbuh di Aquascape!")
        if (!spendCoins(plant.price)) return ActionResult(false, "Butuh ${CurrencyFmt.full(plant.price)}!")
        state.ownedPlants.add(plantId)
        addXp(20)
        return ActionResult(true, "${plant.name} ditanam! (${plant.effectLabel})")
    }

    fun buyTankMate(mateId: String): ActionResult {
        val mate = ShopCatalog.getTankMate(mateId) ?: return ActionResult(false, "Teman tank tidak ditemukan.")
        val current = state.ownedTankMates[mateId] ?: 0
        if (current >= mate.maxQty) return ActionResult(false, "${mate.name} sudah mencapai batas (${mate.maxQty})!")
        if (!spendCoins(mate.price)) return ActionResult(false, "Butuh ${CurrencyFmt.full(mate.price)}!")
        state.ownedTankMates[mateId] = current + 1
        addXp(18)
        return ActionResult(true, "${mate.name} ditambahkan ke Aquascape! (${current + 1}/${mate.maxQty})")
    }

    private fun removeOneTankMate(mateId: String): Boolean {
        val current = state.ownedTankMates[mateId] ?: 0
        if (current <= 0) return false
        if (current == 1) {
            state.ownedTankMates.remove(mateId)
        } else {
            state.ownedTankMates[mateId] = current - 1
        }
        return true
    }

    fun sellTankMate(mateId: String): ActionResult {
        val mate = ShopCatalog.getTankMate(mateId) ?: return ActionResult(false, "Teman tank tidak ditemukan.")
        if (!removeOneTankMate(mateId)) return ActionResult(false, "Tidak ada ${mate.name} di Aquascape.")
        val refund = max(1, (mate.price * 0.65f).toInt())
        state.coins += refund
        return ActionResult(true, "${mate.name} dilepas/dijual (+${CurrencyFmt.full(refund)}).")
    }

    fun moveFish(fish: FishEntity, destTankId: String): ActionResult {
        if (fish.tankId == destTankId) return ActionResult(false, "Ikan sudah di wadah ini.")
        val tank = state.tanks[destTankId] ?: return ActionResult(false, "Wadah tidak valid.")
        val inDest = state.fishes.filter { it.tankId == destTankId }
        if (inDest.size >= tank.capacity) return ActionResult(false, "Kapasitas wadah tujuan penuh!")

        val prevTankId = fish.tankId
        if (destTankId == "soliter_rack") {
            val s = findFreeSoliterSlot()
            if (s < 0) return ActionResult(false, "Semua ${tank.capacity} soliter terisi!")
            fish.slot = s
        } else if (destTankId == "breeding_tank") {
            if (fish.disease != null) {
                val dis = ShopCatalog.getDiseaseDef(fish.disease)
                return ActionResult(false, "${fish.name} sedang terinfeksi ${dis?.name ?: fish.disease}! Karantina & obati di Soliter dulu.")
            }
            if (fish.stage == "FRY" || fish.stage == "JUVENILE") return ActionResult(false, "Burayak & Remaja belum matang kelamin untuk kawin.")
            if (fish.stage == "SENIOR") return ActionResult(false, "Cupang Senior sudah pensiun pijah — regenerasi dengan F1.")
            if (fish.spawnCooldown > 0f) return ActionResult(false, "${fish.name} sedang pemulihan pasca pijah (${ceil(fish.spawnCooldown).toInt()} dtk).")
            if (inDest.any { it.sex == fish.sex }) return ActionResult(false, "Harus 1 Jantan + 1 Betina di Breeding!")
            val willHavePair = inDest.any { it.stage == "ADULT" && it.sex != fish.sex }
            tank.breedingPhase = if (willHavePair) "SEPARATED_CHIMNEY" else "NONE"
            tank.phaseTimer = 0f
            tank.nestSize = if (willHavePair) min(tank.nestSize, 20f) else 0f
            tank.eggCount = 0
            tank.femalePulledSafely = false
        }
        fish.tankId = destTankId
        if (prevTankId == "breeding_tank" && destTankId != "breeding_tank") {
            state.tanks["breeding_tank"]?.let { bTank ->
                val remAdults = state.fishes.count { it.tankId == "breeding_tank" && it.stage == "ADULT" }
                val hasBrood = state.fishes.any { it.tankId == "breeding_tank" && (it.stage == "FRY" || it.stage == "JUVENILE") }
                if (remAdults < 2 && !hasBrood && bTank.breedingPhase in setOf("SEPARATED_CHIMNEY", "READY_TO_RELEASE")) {
                    bTank.breedingPhase = "NONE"
                    bTank.nestSize = 0f
                }
            }
        }
        return ActionResult(true, "${fish.name} dipindahkan.")
    }

    fun rotateMarketTrend(): MarketTrendDef {
        val trends = ShopCatalog.MARKET_TRENDS
        val curIdx = trends.indexOfFirst { it.id == state.marketTrend }.coerceAtLeast(0)
        val next = trends[(curIdx + 1) % trends.size]
        state.marketTrend = next.id
        state.marketTrendTimer = 180f
        return next
    }

    fun claimEmergencyAid(): ActionResult {
        val totalFood = state.foodStock.values.sum()
        if (state.coins >= EMERGENCY_AID_THRESHOLD || totalFood > 0) {
            return ActionResult(false, "Bantuan darurat hanya berlaku saat saldo < ${CurrencyFmt.full(EMERGENCY_AID_THRESHOLD)} dan seluruh pakan habis.")
        }
        state.foodStock["PELLET"] = (state.foodStock["PELLET"] ?: 0) + 8
        addCoins(EMERGENCY_AID_COINS)
        return ActionResult(true, "Bantuan Komunitas: +8 Pelet & +${CurrencyFmt.full(EMERGENCY_AID_COINS)} agar studio tetap berjalan!")
    }

    fun sellFish(fish: FishEntity): ActionResult {
        if (state.fishes.size <= 1) return ActionResult(false, "Sisakan minimal 1 cupang di studio.")
        val price = getQuickSellPrice(fish)
        state.fishes.removeAll { it.id == fish.id }
        state.shopCustomers.removeAll { it.fishId == fish.id }
        addCoins(price)
        state.selectedFishId = state.fishes.firstOrNull()?.id
        return ActionResult(true, "Jual cepat +${CurrencyFmt.full(price)} (72% harga pasar; jual di Kios untuk 100%+).")
    }

    fun spawnShopCustomer(rng: () -> Double = { Random.nextDouble() }): ShopCustomer? {
        val sellFishes = state.fishes.filter { it.tankId == "sell_tank" }
        if (sellFishes.isEmpty()) return null
        val bonuses = ShopCatalog.computeEcosystemBonuses(state)
        val rep = state.shopReputation
        val eligible = ShopCatalog.CUSTOMER_PROFILES.filter { rep >= it.minRep }.ifEmpty { listOf(ShopCatalog.CUSTOMER_PROFILES.first()) }
        val weighted = eligible.map { p ->
            val trust = state.npcMemory[p.id]?.trust ?: 0
            val trustWeight = 1.0 + (trust * 0.08).coerceIn(-0.25, 0.55)
            val boost = if (p.id == "collector" || p.id == "geneticist") bonuses.collectorChanceBoost.toDouble() else 1.0
            p to (p.weight * trustWeight * boost)
        }
        val totalW = weighted.sumOf { it.second }
        var pick = rng() * totalW
        var profile = weighted.first().first
        for ((p, w) in weighted) {
            pick -= w
            if (pick <= 0.0) {
                profile = p
                break
            }
        }

        val activeFishIds = state.shopCustomers.map { it.fishId }.toSet()
        val freshPool = sellFishes.filter { it.id !in activeFishIds }
        val candidatePool = freshPool.ifEmpty { sellFishes }
        val weightedPool = candidatePool.map { f ->
            val w = if (profile.preferFn(f, computeFishGrade(f), SpeciesCatalog.computeFishRarity(f))) 2.2 else 1.0
            f to w
        }
        val poolTotal = weightedPool.sumOf { it.second }
        var fishRoll = rng() * poolTotal
        var target = weightedPool.last().first
        for ((f, w) in weightedPool) {
            fishRoll -= w
            if (fishRoll <= 0.0) {
                target = f
                break
            }
        }

        val basePrice = computeSellPrice(target)
        val grade = computeFishGrade(target)
        val rarity = SpeciesCatalog.computeFishRarity(target)
        val appraisal = ShopCatalog.appraiseFishForCustomer(target, profile, state, basePrice, grade, rarity, bonuses)

        val openFactor = 0.90 + rng() * 0.10
        val offer = max(12, min(appraisal.maxOffer - 2, (appraisal.appraisedMid * openFactor).roundToInt()))

        val cust = ShopCustomer(
            id = "cust_${System.currentTimeMillis()}_${(rng() * 10000).toInt()}",
            profileId = profile.id,
            npcName = profile.npcName,
            title = profile.title,
            gaze = profile.gaze,
            avatarPath = profile.avatarPath,
            fishId = target.id,
            fishName = target.name,
            grade = grade,
            gradeScore = appraisal.gradeScore,
            rarity = rarity,
            trendMatch = appraisal.trendMatch,
            trendLabel = appraisal.trendLabel,
            offer = offer,
            baseOffer = offer,
            maxOffer = appraisal.maxOffer,
            isPreferred = appraisal.isPreferred,
            disease = target.disease,
            diseaseName = target.disease?.let { ShopCatalog.getDiseaseDef(it)?.name ?: it } ?: "",
            flawNote = appraisal.flawNote,
            inspectionTags = appraisal.inspectionTags,
            valuationReasons = appraisal.valuationReasons,
            dealsDone = appraisal.dealsDone,
            trustLevel = appraisal.trustLevel,
            patience = profile.patience,
            maxPatience = profile.patience,
            mood = "ARRIVE"
        )
        cust.speech = ShopCatalog.buildNpcSpeech("ARRIVE", profile, cust, appraisal)
        state.shopCustomers.add(cust)
        return cust
    }

    fun acceptCustomerOffer(custId: String): ActionResult {
        val cust = state.shopCustomers.find { it.id == custId } ?: return ActionResult(false, "Pembeli sudah pergi.")
        val fish = state.fishes.find { it.id == cust.fishId && it.tankId == "sell_tank" }
        if (fish == null) {
            dismissCustomer(custId)
            return ActionResult(false, "Ikan sudah tidak ada di Etalase.")
        }
        if (state.fishes.size <= 1) return ActionResult(false, "Sisakan minimal 1 cupang di studio.")

        val profile = ShopCatalog.CUSTOMER_PROFILES.find { it.id == cust.profileId } ?: ShopCatalog.CUSTOMER_PROFILES.first()
        val prevMem = state.npcMemory.getOrPut(cust.profileId) { NpcMemoryEntry() }

        // Expert NPCs catch visibly diseased fish at packing inspection and penalize reputation
        if (fish.disease != null && cust.profileId != "hobbyist") {
            prevMem.trust = max(-4, prevMem.trust - 2)
            state.shopReputation = max(0, state.shopReputation - 5)
            val caughtCust = cust.copy(
                mood = "WALKOUT",
                speech = ShopCatalog.buildNpcSpeech("SCAM_CAUGHT", profile, cust),
                lastDelta = 0,
                repDelta = -5,
                animNonce = cust.animNonce + 1
            )
            state.shopCustomers.removeAll { it.id == custId }
            return ActionResult(
                ok = true,
                accepted = false,
                walkedOut = true,
                msg = "Transaksi batal! ${cust.title} memergoki ${fish.name} sakit saat dicek (-5 Reputasi)!",
                cust = caughtCust
            )
        }

        val isSickHobbyistSale = fish.disease != null && cust.profileId == "hobbyist"
        val repChange = if (isSickHobbyistSale) -3 else 5
        if (isSickHobbyistSale) {
            prevMem.trust = max(-4, prevMem.trust - 1)
            state.shopReputation = max(0, state.shopReputation - 3)
        } else {
            prevMem.dealsDone += 1
            prevMem.trust = min(10, prevMem.trust + if (cust.negoCount == 0) 2 else 1)
            state.shopReputation = min(100, state.shopReputation + 5)
        }

        val packedCust = cust.copy(
            mood = "SOLD_PACK",
            speech = ShopCatalog.buildNpcSpeech("PACK", profile, cust),
            lastDelta = cust.offer,
            repDelta = repChange,
            animNonce = cust.animNonce + 1
        )

        state.fishes.removeAll { it.id == fish.id }
        state.shopCustomers.removeAll { it.id == custId || it.fishId == fish.id }
        addCoins(cust.offer)
        state.salesCompleted++
        state.stats.salesCount++
        if (state.salesCompleted % 3 == 0) rotateMarketTrend()
        addXp(12)
        state.selectedFishId = state.fishes.firstOrNull()?.id
        fxEvents.add(FxEvent("PACKING_DONE", "sell_tank", fish.x, fish.y, fish.z))
        val msg = if (isSickHobbyistSale) {
            "${fish.name} dibeli ${cust.title} (+${CurrencyFmt.full(cust.offer)}), tapi ketahuan sakit setelah dibawa pulang (-3 Reputasi)!"
        } else {
            "Packing oksigen selesai! ${fish.name} dibeli ${cust.title} (+${CurrencyFmt.full(cust.offer)}, +5 Rep)!"
        }
        return ActionResult(
            ok = true,
            msg = msg,
            cust = packedCust
        )
    }

    fun negotiateCustomerOffer(custId: String, rng: () -> Double = { Random.nextDouble() }, strategy: String = "STANDARD"): ActionResult {
        val cust = state.shopCustomers.find { it.id == custId } ?: return ActionResult(false, "Pembeli tidak ditemukan.")
        val profile = ShopCatalog.CUSTOMER_PROFILES.find { it.id == cust.profileId } ?: ShopCatalog.CUSTOMER_PROFILES.first()
        val (bump, chanceBonus, patienceLoss) = when (strategy) {
            "GENTLE" -> Triple(1.08, 0.22, 1)
            "BOLD" -> Triple(1.25, -0.16, 2)
            else -> Triple(1.15, 0.0, 1)
        }
        val rep = state.shopReputation
        val gradeMod = when (cust.grade) {
            "S+" -> 0.18
            "S" -> 0.10
            "A" -> -0.02
            "B" -> -0.18
            else -> -0.36
        }
        var npcSkillMod = 0.0
        if (cust.disease != null && profile.id != "hobbyist") npcSkillMod -= 0.40
        when (profile.id) {
            "hobbyist" -> npcSkillMod += 0.26 // paling mudah dikibuli saat negosiasi
            "collector" -> {
                if (cust.grade == "B" || cust.grade == "C") npcSkillMod -= 0.14
                if (cust.flawNote in setOf("fin_damaged", "collector_low_grade", "collector_weak_mental")) npcSkillMod -= 0.10
            }
            "reseller" -> {
                npcSkillMod -= 0.10
                if (strategy == "BOLD") npcSkillMod -= 0.16
            }
            "creator" -> if (cust.flawNote == "aesthetic_dull") npcSkillMod -= 0.10
            "geneticist" -> {
                if (!cust.isPreferred && (cust.grade == "B" || cust.grade == "C")) npcSkillMod -= 0.10
                if (cust.flawNote in setOf("geneticist_unfit_breed", "geneticist_common")) npcSkillMod -= 0.12
            }
        }

        val maxOffer = cust.maxOffer
        val targetAsk = (cust.offer * bump).roundToInt()
        val withinBudget = targetAsk <= maxOffer
        val matchBonus = if (cust.isPreferred) 0.08 else -0.04
        val trustBonus = min(0.08, cust.trustLevel * 0.025)
        val budgetFactor = if (withinBudget) 0.06 else -0.26

        val maxChance = if (profile.id == "hobbyist") 0.94 else 0.88
        val successChance = (0.44 + gradeMod + npcSkillMod + rep * 0.0025 + matchBonus + trustBonus + budgetFactor + chanceBonus - cust.negoCount * 0.18)
            .coerceIn(0.08, maxChance)

        val roll = rng()
        if (roll < successChance) {
            val prevOffer = cust.offer
            val clampedOffer = min(maxOffer, targetAsk)
            val isPartialCounter = clampedOffer < targetAsk && maxOffer > prevOffer + 2
            if (clampedOffer > prevOffer) {
                cust.offer = clampedOffer
                cust.negoCount++
                cust.patience = max(1, cust.patience - 1)
                cust.mood = if (isPartialCounter) "COUNTER" else "HAPPY_DEAL"
                cust.lastDelta = cust.offer - prevOffer
                cust.speech = ShopCatalog.buildNpcSpeech(if (isPartialCounter) "COUNTER" else "AGREE", profile, cust)
                cust.animNonce++
                return ActionResult(
                    ok = true,
                    accepted = true,
                    isPartialCounter = isPartialCounter,
                    cust = cust.copy(),
                    msg = if (isPartialCounter) "${cust.title} hanya sanggup naik mentok jadi ${CurrencyFmt.full(cust.offer)}!"
                    else "${cust.title} setuju naik harga jadi ${CurrencyFmt.full(cust.offer)}!"
                )
            }
        }

        if (cust.grade != "C" && cust.patience > patienceLoss && profile.bargainSkill >= 0.65f && maxOffer > cust.offer + 3 && roll < 0.60) {
            val prevOffer = cust.offer
            val midPoint = ((cust.offer + maxOffer) * 0.45).roundToInt()
            if (midPoint > prevOffer) {
                cust.offer = midPoint
                cust.negoCount++
                cust.patience = max(1, cust.patience - 1)
                cust.mood = "COUNTER"
                cust.lastDelta = cust.offer - prevOffer
                cust.speech = ShopCatalog.buildNpcSpeech("COUNTER", profile, cust)
                cust.animNonce++
                return ActionResult(
                    ok = true,
                    accepted = true,
                    isPartialCounter = true,
                    cust = cust.copy(),
                    msg = "${cust.title} menawar balik di titik tengah ${CurrencyFmt.full(cust.offer)}!"
                )
            }
        }

        cust.patience -= patienceLoss
        if (cust.patience <= 0) {
            val prevMem = state.npcMemory.getOrPut(cust.profileId) { NpcMemoryEntry() }
            val isTantrum = cust.profileId == "hobbyist"
            val repPenalty = when {
                isTantrum && strategy == "BOLD" -> 8
                isTantrum -> 6
                else -> 2
            }
            prevMem.trust = max(-4, prevMem.trust - if (isTantrum) 2 else 1)
            state.shopReputation = max(0, state.shopReputation - repPenalty)
            val leaving = cust.copy(
                mood = "WALKOUT",
                speech = ShopCatalog.buildNpcSpeech(if (isTantrum) "TANTRUM" else "WALKOUT", profile, cust),
                lastDelta = 0,
                repDelta = -repPenalty,
                animNonce = cust.animNonce + 1
            )
            state.shopCustomers.removeAll { it.id == custId }
            val msg = if (isTantrum) {
                "${cust.title} TANTRUM & merusak reputasi kios (-$repPenalty Rep)!"
            } else {
                "${cust.title} kehabisan kesabaran & batal membeli (-$repPenalty Rep)."
            }
            return ActionResult(true, msg, cust = leaving, accepted = false, walkedOut = true)
        }
        cust.mood = "ANNOYED"
        cust.lastDelta = 0
        cust.speech = ShopCatalog.buildNpcSpeech("REJECT", profile, cust)
        cust.animNonce++
        return ActionResult(true, "${cust.title} menolak kenaikan harga! (Kesabaran: ${cust.patience}/${cust.maxPatience})", cust = cust.copy(), accepted = false)
    }

    fun dismissCustomer(custId: String): ActionResult {
        val existing = state.shopCustomers.find { it.id == custId }
        state.shopCustomers.removeAll { it.id == custId }
        if (existing == null) return ActionResult(true, "Pembeli meninggalkan toko.")
        val isHobbyist = existing.profileId == "hobbyist"
        val repPenalty = if (isHobbyist) 3 else 1
        state.shopReputation = max(0, state.shopReputation - repPenalty)
        val leftCust = existing.copy(
            mood = "WALKOUT",
            repDelta = -repPenalty,
            speech = if (isHobbyist) "Dih diusir! Awas ya aku kasih ulasan jelek!!" else "Oke, lain kali mampir lagi ya!",
            animNonce = existing.animNonce + 1
        )
        val msg = if (isHobbyist) {
            "${existing.title} tantrum karena ditolak (-$repPenalty Rep)!"
        } else {
            "Pembeli meninggalkan toko (-$repPenalty Rep)."
        }
        return ActionResult(true, msg, cust = leftCust, walkedOut = true)
    }

    fun summonKiosBuyer(): ActionResult {
        val sellFishes = state.fishes.filter { it.tankId == "sell_tank" }
        if (sellFishes.isEmpty()) return ActionResult(false, "Pajang minimal 1 cupang di Kios dulu!")
        val bonuses = ShopCatalog.computeEcosystemBonuses(state)
        val maxQueue = if (bonuses.hasLedDisplay) 3 else 2
        if (state.shopCustomers.size >= maxQueue) {
            return ActionResult(false, "Antrean Kios penuh (maks $maxQueue pembeli)!")
        }
        val spawned = spawnShopCustomer() ?: return ActionResult(false, "Belum ada pembeli cocok saat ini.")
        return ActionResult(true, "${spawned.title} datang menghampiri etalase!", cust = spawned)
    }

    fun sellAllKiosWholesale(): ActionResult {
        val sellFishes = state.fishes.filter { it.tankId == "sell_tank" }
        if (sellFishes.isEmpty()) return ActionResult(false, "Tidak ada ikan di Kios Etalase.")
        val keepOneOut = if (state.fishes.size <= sellFishes.size) sellFishes.drop(1) else sellFishes
        if (keepOneOut.isEmpty()) return ActionResult(false, "Sisakan minimal 1 cupang di studio.")
        val total = keepOneOut.sumOf { getQuickSellPrice(it) }
        val soldIds = keepOneOut.map { it.id }.toSet()
        state.fishes.removeAll { it.id in soldIds }
        state.shopCustomers.removeAll { it.fishId in soldIds }
        addCoins(total)
        state.selectedFishId = state.fishes.firstOrNull()?.id
        return ActionResult(true, "Jual grosir ${keepOneOut.size} ekor Kios selesai (+${CurrencyFmt.full(total)}, 72% pasar).")
    }

    fun cleanWater(tankId: String): ActionResult {
        val cost = getCleanWaterCost(tankId)
        if (!spendCoins(cost)) return ActionResult(false, "Butuh ${CurrencyFmt.full(cost)} untuk kuras air.")
        state.tanks[tankId]?.waterQuality = 100f
        addXp(6)
        return ActionResult(true, "Air bersih 100% (-${CurrencyFmt.compact(cost)})!")
    }

    fun addKetapang(tankId: String): ActionResult {
        if (!spendCoins(KETAPANG_COST)) return ActionResult(false, "Butuh ${CurrencyFmt.full(KETAPANG_COST)} untuk daun ketapang.")
        state.tanks[tankId]?.let { t ->
            t.ketapang = min(100f, t.ketapang + 35f)
        }
        for (f in state.fishes) {
            if (f.tankId == tankId) {
                f.stress = max(0f, f.stress - 18f)
                f.health = min(100f, f.health + 8f)
            }
        }
        addXp(10)
        return ActionResult(true, "Ekstrak daun ketapang menenangkan cupang (-${CurrencyFmt.compact(KETAPANG_COST)})!")
    }

    fun runContest(fish: FishEntity, tier: String = "LOKAL", rng: () -> Double = { Random.nextDouble() }): ContestReport {
        val elig = GradingEngine.checkContestEligibility(fish, tier)
        val tCfg = elig.tier
        if (!elig.eligible) {
            return ContestReport(
                ok = false,
                grade = elig.evalRes.grade,
                score = elig.evalRes.score,
                reasons = elig.reasons,
                msg = "Tidak memenuhi syarat ${tCfg.label}: ${elig.reasons.firstOrNull() ?: ""}."
            )
        }
        if (!spendCoins(tCfg.fee)) {
            return ContestReport(ok = false, msg = "Biaya daftar ${CurrencyFmt.full(tCfg.fee)} tidak cukup.")
        }

        val heat = GradingEngine.evaluateContestHeat(fish, tCfg.id, rng)
        fish.stress = min(88f, fish.stress + tCfg.stressCost)
        fish.hunger = max(10f, fish.hunger - 8f)
        fish.contestCooldown = tCfg.cooldownSec

        var reward = 0
        val podiumLabel: String
        val msg: String
        when {
            heat.win -> {
                fish.trophies++
                fish.mental = min(100f, fish.mental + 3f)
                state.trophies++
                state.stats.contestsWon++
                if (tCfg.id == "NASIONAL") state.stats.nationalWins++
                if (tCfg.id == "DUNIA") state.stats.worldWins++
                reward = tCfg.reward
                addCoins(reward)
                addXp(tCfg.xpWin)
                podiumLabel = "JUARA 1 (${tCfg.id})"
                msg = "JUARA 1 ${tCfg.id}! Skor ${heat.playerScore} mengungguli 3 lawan se-divisi. +${CurrencyFmt.full(reward)} & Piala!"
            }
            heat.runnerUp -> {
                reward = (tCfg.reward * 0.45f).roundToInt()
                addCoins(reward)
                addXp(14)
                podiumLabel = "JUARA 2 (${tCfg.id})"
                msg = "Juara 2 ${tCfg.id} (Skor ${heat.playerScore} vs ${heat.topScore})! Hadiah pembinaan +${CurrencyFmt.full(reward)}."
            }
            else -> {
                addXp(6)
                podiumLabel = "Peringkat #${heat.rank}"
                msg = "Peringkat #${heat.rank} di ${tCfg.id} (Skor ${heat.playerScore} vs juara ${heat.topScore}). Cek evaluasi juri!"
            }
        }

        val report = ContestReport(
            ok = true,
            win = heat.win,
            runnerUp = heat.runnerUp,
            rank = heat.rank,
            podiumLabel = podiumLabel,
            fishId = fish.id,
            tier = tCfg.id,
            grade = heat.evalRes.grade,
            score = heat.playerScore.roundToInt(),
            playerScore = heat.playerScore,
            topScore = heat.topScore,
            division = heat.division,
            contestants = heat.contestants,
            toughestDifficulty = heat.toughestDifficulty,
            toughestDifficultyLabel = heat.toughestDifficultyLabel,
            judgeNote = heat.judgeNote,
            reward = reward,
            msg = msg
        )
        lastContestReport = report
        return report
    }

    fun buyCatalyst(): ActionResult {
        if (!spendCoins(CATALYST_COST)) return ActionResult(false, "Butuh ${CurrencyFmt.full(CATALYST_COST)} untuk Katalis Bio-Lab.")
        state.labCatalystStock++
        addXp(15)
        return ActionResult(true, "Membeli 1 Katalis Bio-Lab (UV + Mineral Guanin)!")
    }

    fun getBreedingPrediction(): Triple<FishEntity, FishEntity, id.bict.juragancupang.domain.genetics.OffspringPrediction>? {
        val pair = state.fishes.filter { it.tankId == "breeding_tank" && it.stage == "ADULT" }
        val male = pair.find { it.sex == "MALE" } ?: return null
        val female = pair.find { it.sex == "FEMALE" } ?: return null
        val usingCat = state.useLabCatalyst && state.labCatalystStock > 0
        val pred = GeneticsEngine.predictOffspringProfile(
            male, female, SpeciesCatalog::getSpecies, usingCat, state.stats.mythicPityCount
        )
        return Triple(male, female, pred)
    }

    fun releaseBarrierAndSpawn(rng: () -> Double = { Random.nextDouble() }, immediate: Boolean = false): ActionResult {
        val tank = state.tanks["breeding_tank"] ?: return ActionResult(false, "Tank breeding tidak tersedia.")
        val allInBreeding = state.fishes.filter { it.tankId == "breeding_tank" }
        if (allInBreeding.size >= 8) return ActionResult(false, "Tank Breeding penuh (maks 8 ekor)! Klik \"Pilah Anakan\" dulu.")
        if (!immediate && (tank.breedingPhase == "SPAWNING_EMBRACE" || tank.breedingPhase == "INCUBATING")) {
            return ActionResult(false, "Pemijahan sedang berlangsung! Tunggu hingga menetas.")
        }
        val pair = allInBreeding.filter { it.stage == "ADULT" }
        if (pair.size < 2) return ActionResult(false, "Masukkan 1 Jantan + 1 Betina dewasa produktif dulu!")
        val male = pair.find { it.sex == "MALE" }
        val female = pair.find { it.sex == "FEMALE" }
        if (male == null || female == null) return ActionResult(false, "Pasangan harus Jantan & Betina.")
        if (male.spawnCooldown > 0f || female.spawnCooldown > 0f) {
            val waitSec = ceil(max(male.spawnCooldown, female.spawnCooldown)).toInt()
            return ActionResult(false, "Indukan masih butuh pemulihan pasca pijah ($waitSec dtk lagi).")
        }
        if (male.health < 65f || female.health < 65f || male.hunger < 55f || female.hunger < 55f) {
            return ActionResult(false, "Pastikan kedua indukan kenyang (>=55%) & sehat (>=65%) sebelum memijah!")
        }

        val usingCatalyst = state.useLabCatalyst && state.labCatalystStock > 0
        if (usingCatalyst) {
            state.labCatalystStock--
            if (state.labCatalystStock <= 0) state.useLabCatalyst = false
        } else if (!spendCoins(BREEDING_PREP_COST)) {
            return ActionResult(false, "Butuh ${CurrencyFmt.full(BREEDING_PREP_COST)} untuk persiapan media sarang & pakan artemia pijah!")
        }

        val mStrat = getReproStrategy(male)
        tank.breedingStrategy = mStrat
        tank.pendingUsingCatalyst = usingCatalyst
        tank.femalePulledSafely = false
        tank.parentMaleId = male.id
        tank.parentFemaleId = female.id
        motherSnapshot = female.copy(genome = female.genome?.copy())
        pendingBreedRng = rng

        if (immediate) {
            tank.eggCount = 4 + (rng() * 3).toInt()
            return hatchBreedingClutch()
        }

        tank.breedingPhase = "SPAWNING_EMBRACE"
        tank.phaseTimer = 3.5f
        male.aiState = "COURTSHIP_DANCE"
        female.aiState = "COURTSHIP_DANCE"
        male.targetX = 0.47f
        female.targetX = 0.53f
        male.targetY = if (mStrat == "MOUTHBROODER") 0.36f else 0.68f
        female.targetY = if (mStrat == "MOUTHBROODER") 0.36f else 0.66f
        return ActionResult(true, "Sekat dibuka! Pasangan mulai tarian pikat & pelukan pijah...")
    }

    fun pullFemaleAfterSpawn(): ActionResult {
        val tank = state.tanks["breeding_tank"] ?: return ActionResult(false, "Tank tidak tersedia.")
        if (tank.breedingPhase != "INCUBATING") {
            return ActionResult(false, "Betina hanya perlu diangkat saat fase pengeraman telur!")
        }
        val female = state.fishes.find { it.tankId == "breeding_tank" && it.sex == "FEMALE" && it.stage == "ADULT" }
            ?: return ActionResult(false, "Induk betina sudah dipindahkan.")
        motherSnapshot = female.copy(genome = female.genome?.copy())
        val slot = findFreeSoliterSlot()
        when {
            slot >= 0 -> {
                female.tankId = "soliter_rack"
                female.slot = slot
            }
            state.fishes.count { it.tankId == "display_tank" } < (state.tanks["display_tank"]?.capacity ?: 8) -> {
                female.tankId = "display_tank"
            }
            else -> return ActionResult(false, "Soliter & Aquascape penuh! Tidak ada wadah istirahat betina.")
        }
        female.stress = max(0f, female.stress - 22f)
        female.health = min(100f, female.health + 10f)
        tank.femalePulledSafely = true
        tank.eggCount = min(8, (if (tank.eggCount > 0) tank.eggCount else 4) + 2)
        addXp(15)
        return ActionResult(true, "${female.name} diangkat aman! (+2 bonus ketahanan telur)")
    }

    private fun hatchBreedingClutch(): ActionResult {
        val tank = state.tanks["breeding_tank"] ?: return ActionResult(false, "Tank breeding tidak ada.")
        val rng = pendingBreedRng ?: { Random.nextDouble() }
        val bonuses = ShopCatalog.computeEcosystemBonuses(state)
        val male = state.fishes.find { it.id == tank.parentMaleId }
            ?: state.fishes.find { it.tankId == "breeding_tank" && it.sex == "MALE" && it.stage == "ADULT" }
        val female = state.fishes.find { it.id == tank.parentFemaleId }
            ?: state.fishes.find { it.tankId == "breeding_tank" && it.sex == "FEMALE" && it.stage == "ADULT" }
            ?: motherSnapshot

        if (male == null || female == null) {
            tank.breedingPhase = "SEPARATED_CHIMNEY"
            tank.eggCount = 0
            return ActionResult(false, "Indukan tidak lengkap untuk menetaskan telur.")
        }

        val usingCatalyst = tank.pendingUsingCatalyst
        tank.pendingUsingCatalyst = false
        val maxSlots = max(1, 8 - state.fishes.count { it.tankId == "breeding_tank" })
        val fryCount = min(maxSlots, max(4, if (tank.eggCount > 0) tank.eggCount else (4 + (rng() * 3).toInt())))
        val spawned = mutableListOf<FishEntity>()
        var mutHits = 0
        var mythicHits = 0
        val fictionalHits = mutableListOf<String>()
        val bothLegendParents = SpeciesCatalog.computeFishRarity(male) in setOf("LEGENDARY", "MYTHIC") &&
            SpeciesCatalog.computeFishRarity(female) in setOf("LEGENDARY", "MYTHIC")
        val mythicEligible = tank.waterQuality >= 90f &&
            tank.ketapang in 35f..65f &&
            GeneticsEngine.predictOffspringProfile(male, female, SpeciesCatalog::getSpecies, usingCatalyst, state.stats.mythicPityCount).potentialMythics.isNotEmpty()

        val hasKronos = state.fishes.any { it.tankId == "breeding_tank" && it.mutationId == "mythic_obsidian" && it.stage != "FRY" }
        val mutMult = bonuses.geneticsMutationMult * (if (hasKronos) 1.20f else 1.0f)

        for (i in 0 until fryCount) {
            val outcome = GeneticsEngine.breedGenomes(
                male, female, SpeciesCatalog::getSpecies,
                tank.waterQuality, tank.ketapang, usingCatalyst, rng,
                mythicPityCount = state.stats.mythicPityCount,
                mutationBonusMult = mutMult
            )
            unlockSpecies(outcome.speciesId)
            if (outcome.mutationId != null) {
                mutHits++
                state.stats.mutationsCount++
                if (outcome.mutationId !in state.discoveredMutations) {
                    state.discoveredMutations.add(outcome.mutationId)
                }
                if (outcome.isFictional) fictionalHits.add(outcome.name)
                if (outcome.isMythic) mythicHits++
            }

            val id = "betta_${state.nextIdCounter++}"
            val fry = makeFishFromSpecies(
                speciesId = outcome.speciesId,
                id = id,
                customName = outcome.name,
                sex = if (rng() < 0.5) "MALE" else "FEMALE",
                tankId = "breeding_tank",
                slot = 0,
                x = 0.24f + (i.toFloat() / max(1, fryCount - 1)) * 0.52f,
                y = 0.66f + (rng() * 0.16).toFloat(),
                z = 0.2f + (i * 0.14f) % 0.7f,
                stage = "FRY",
                bredSpec = outcome
            ).apply {
                parentMaleName = male.name
                parentFemaleName = female.name
            }
            fry.health = min(100f, fry.health + bonuses.fryHealthBonus)
            val dirtyBreed = tank.waterQuality < 62f
            if (outcome.inbreedingRisk || dirtyBreed) {
                val sickChance = if (outcome.inbreedingRisk && dirtyBreed) 0.42 else 0.22
                if (rng() < sickChance) {
                    fry.disease = if (outcome.inbreedingRisk && rng() < 0.65) "DROPSY" else "FIN_ROT"
                    fry.health = min(fry.health, 72f)
                }
            }
            state.fishes.add(fry)
            spawned.add(fry)
        }

        // Guarantee at least 1 Legendary offspring per batch when breeding Legendary x Legendary
        if (bothLegendParents && spawned.isNotEmpty() && spawned.none { SpeciesCatalog.computeFishRarity(it) in setOf("LEGENDARY", "MYTHIC") }) {
            val chosen = spawned[0]
            chosen.baseRarity = "LEGENDARY"
            chosen.rarity = "LEGENDARY"
        }

        if (mythicHits > 0) {
            state.stats.mythicCount += mythicHits
            state.stats.mythicPityCount = 0
        } else if (mythicEligible) {
            state.stats.mythicPityCount++
        }

        val mStrat = getReproStrategy(male)
        tank.breedingStrategy = mStrat
        tank.breedingPhase = "FRY_FREE_SWIM"
        tank.phaseTimer = 0f
        tank.eggCount = 0
        tank.nestSize = if (mStrat == "MOUTHBROODER") 0f else 100f
        if (mStrat == "MOUTHBROODER") {
            male.aiState = "MOUTHBROODING"
            male.behaviorTimer = 14.0f
            male.buccalSwell = 1.0f
            male.targetY = 0.30f
        } else {
            male.aiState = "PATROL"
            male.behaviorTimer = 2.5f
        }
        male.spawnCooldown = 90f
        male.hunger = max(15f, male.hunger - 12f)
        val liveFemale = state.fishes.find { it.id == female.id } ?: female
        liveFemale.spawnCooldown = 160f
        liveFemale.hunger = max(15f, liveFemale.hunger - 12f)
        state.stats.bredCount++
        addXp(40 + mutHits * 20)

        val msg = when {
            mythicHits > 0 -> "KELAHIRAN MITOS! Menetas ${fictionalHits.first()} ber-Armor Elemental!"
            fictionalHits.isNotEmpty() -> "PENEMUAN FIKSI! Menetas ${fictionalHits.first()} (+${fryCount - 1} saudara)!"
            mutHits > 0 -> "MUTASI GENETIK! $mutHits dari $fryCount burayak membawa mutasi warna/ekor baru!"
            else -> "Telur menetas! Lahir $fryCount burayak siap pilah."
        }
        fxEvents.add(FxEvent("FRY_HATCH", "breeding_tank", msg = msg))
        return ActionResult(true, msg, count = fryCount, mutHits = mutHits, fictionalHits = fictionalHits, spawned = spawned)
    }

    fun graduateBreedingOffspring(): ActionResult {
        val inBreeding = state.fishes.filter { it.tankId == "breeding_tank" }
        val maleParent = inBreeding.find { it.sex == "MALE" && it.stage == "ADULT" }
        val femaleParent = inBreeding.find { it.sex == "FEMALE" && it.stage == "ADULT" }
        val keepIds = setOfNotNull(maleParent?.id, femaleParent?.id)
        val extras = inBreeding.filter { it.id !in keepIds }
        if (extras.isEmpty()) return ActionResult(false, "Tidak ada anakan berlebih di Breeding.")

        var moved = 0
        for (f in extras) {
            val solSlot = findFreeSoliterSlot()
            when {
                solSlot >= 0 -> {
                    f.tankId = "soliter_rack"
                    f.slot = solSlot
                    moved++
                }
                state.fishes.count { it.tankId == "display_tank" } < (state.tanks["display_tank"]?.capacity ?: 8) -> {
                    f.tankId = "display_tank"
                    moved++
                }
                state.fishes.count { it.tankId == "sell_tank" } < (state.tanks["sell_tank"]?.capacity ?: 6) -> {
                    f.tankId = "sell_tank"
                    moved++
                }
            }
        }
        if (moved == 0) return ActionResult(false, "Soliter, Aquascape & Etalase penuh! Jual ikan dulu.")
        state.tanks["breeding_tank"]?.let { bTank ->
            val remAdults = state.fishes.count { it.tankId == "breeding_tank" && it.stage == "ADULT" }
            val remBrood = state.fishes.any { it.tankId == "breeding_tank" && (it.stage == "FRY" || it.stage == "JUVENILE") }
            if (!remBrood) {
                bTank.nestSize = 0f
                bTank.breedingPhase = if (remAdults == 2) "SEPARATED_CHIMNEY" else "NONE"
            }
        }
        return ActionResult(true, "Berhasil memindahkan $moved anakan ke Soliter/Aquascape/Etalase!", count = moved)
    }

    fun step(dt: Float, worldSpanX: Float = 4.6f, worldSpanY: Float = 2.6f) {
        if (paused) return
        val simDt = dt * max(1, state.speedMultiplier)
        val bonuses = ShopCatalog.computeEcosystemBonuses(state)

        val pIt = pellets.iterator()
        while (pIt.hasNext()) {
            val p = pIt.next()
            p.y += p.vy * simDt
            if (p.y < 0.12f) pIt.remove()
        }

        state.tanks["soliter_rack"]?.let {
            it.heater = bonuses.hasHeater
            it.temp = if (bonuses.hasHeater) 27.5f else 25.4f
        }
        state.tanks["sell_tank"]?.let {
            it.temp = if (bonuses.hasLedDisplay) 26.6f else 25.6f
        }

        val mythicsByTank = state.fishes
            .filter { it.mutationId?.startsWith("mythic_") == true && it.stage != "FRY" }
            .groupBy { it.tankId }
            .mapValues { (_, list) -> list.mapNotNull { it.mutationId }.toSet() }

        for (t in state.tanks.values) {
            val inTank = state.fishes.filter { it.tankId == t.id }
            val adultsLoad = inTank.count { it.stage == "ADULT" || it.stage == "SENIOR" }
            val juvLoad = inTank.count { it.stage == "JUVENILE" }
            val fryLoad = inTank.count { it.stage == "FRY" }
            val sickLoad = inTank.count { it.disease != null }
            val overcrowd = max(0, inTank.size - t.capacity)
            val pelletWaste = pellets.count { it.tankId == t.id }
            val abyssalTankMult = if ("mythic_leviathan" in (mythicsByTank[t.id] ?: emptySet())) 0.75f else 1.0f

            // Ketapang tannin stabilizes water in optimal range (20..68%), but excess decaying leaves (>78%) murk water
            val ketapangDecayMult = if (t.ketapang in 20f..68f) 0.82f else 1.0f
            val excessKetapangDecay = if (t.ketapang > 78f) 0.045f else 0f

            val bioloadRate = 0.03f +
                adultsLoad * 0.038f +
                juvLoad * 0.018f +
                fryLoad * 0.008f +
                pelletWaste * 0.035f * bonuses.wasteCleanMult +
                sickLoad * 0.055f +
                overcrowd * 0.08f +
                excessKetapangDecay

            t.waterQuality = (
                t.waterQuality - bioloadRate * bonuses.waterDecayMult * abyssalTankMult * ketapangDecayMult * simDt +
                    bonuses.waterCleanPerSec * simDt
                ).coerceIn(20f, 100f)

            if (bonuses.hasAutoDoser) {
                t.ketapang = when {
                    t.ketapang < 38f -> min(48f, t.ketapang + 0.35f * simDt)
                    t.ketapang > 62f -> max(50f, t.ketapang - 0.15f * simDt)
                    else -> t.ketapang
                }
            } else {
                t.ketapang = max(0f, t.ketapang - 0.04f * simDt)
            }
        }

        // Automation: Auto-Feeder Digital feeds hungry fish from available foodStock
        if (bonuses.hasAutoFeeder) {
            autoFeedTimer -= simDt
            if (autoFeedTimer <= 0f) {
                autoFeedTimer = 14f
                val hungry = state.fishes.filter { it.hunger < 42f }.take(2)
                for (hf in hungry) {
                    val fav = hf.favoriteFood
                    val chosen = when {
                        (state.foodStock[fav] ?: 0) > 0 -> fav
                        (state.foodStock["PELLET"] ?: 0) > 0 -> "PELLET"
                        (state.foodStock["MOSQUITO"] ?: 0) > 0 -> "MOSQUITO"
                        (state.foodStock["WORMS"] ?: 0) > 0 -> "WORMS"
                        else -> null
                    }
                    if (chosen != null) feedDirect(hf, chosen)
                }
            }
        }

        // Automation & Tank Mates: Skimmer + Shrimp/Cory clean uneaten sinking pellets
        val hasScavengers = bonuses.hasAutoSkimmer || state.ownedTankMates.values.sum() > 0
        if (hasScavengers && pellets.isNotEmpty()) {
            wasteCleanTimer -= simDt
            if (wasteCleanTimer <= 0f) {
                wasteCleanTimer = if (bonuses.hasAutoSkimmer) 3.5f else 5.5f
                val oldIdx = pellets.indexOfFirst { it.y <= 0.25f }
                if (oldIdx >= 0) pellets.removeAt(oldIdx)
            }
        }

        // Ecological tank mate loss: hungry Betta predation on unprotected shrimp, or poor water quality
        if (state.ownedTankMates.isNotEmpty()) {
            tankMateRiskTimer -= simDt
            if (tankMateRiskTimer <= 0f) {
                tankMateRiskTimer = 12f
                val displayTank = state.tanks["display_tank"]
                val hasJavaMoss = "plant_javamoss" in state.ownedPlants
                val hungryPredator = state.fishes.any {
                    it.tankId == "display_tank" &&
                        (it.stage == "ADULT" || it.stage == "SENIOR") &&
                        it.hunger < 28f
                }
                val shrimpId = listOf("mate_rcs", "mate_amano").firstOrNull { (state.ownedTankMates[it] ?: 0) > 0 }
                if (hungryPredator && !hasJavaMoss && shrimpId != null) {
                    if (Random.nextFloat() < 0.25f && removeOneTankMate(shrimpId)) {
                        val mateName = ShopCatalog.getTankMate(shrimpId)?.name ?: shrimpId
                        fxEvents.add(FxEvent("TANK_MATE_LOST", "display_tank", msg = "$mateName dimangsa cupang yang lapar! (Beri pakan / tanam Java Moss)"))
                    }
                } else if (displayTank != null && displayTank.waterQuality < 32f) {
                    val delicateId = listOf("mate_oto", "mate_rcs", "mate_amano", "mate_cory").firstOrNull {
                        (state.ownedTankMates[it] ?: 0) > 0
                    }
                    if (delicateId != null && Random.nextFloat() < 0.20f && removeOneTankMate(delicateId)) {
                        val mateName = ShopCatalog.getTankMate(delicateId)?.name ?: delicateId
                        fxEvents.add(FxEvent("TANK_MATE_LOST", "display_tank", msg = "$mateName tidak bertahan karena kualitas air buruk!"))
                    }
                }
            }
        } else {
            tankMateRiskTimer = 12f
        }

        state.marketTrendTimer -= simDt
        if (state.marketTrendTimer <= 0f) rotateMarketTrend()

        val sellFishes = state.fishes.filter { it.tankId == "sell_tank" }
        val sellIds = sellFishes.map { it.id }.toSet()
        state.shopCustomers.removeAll { it.fishId !in sellIds }
        if (sellFishes.isNotEmpty() && state.shopCustomers.size < 3) {
            state.customerSpawnTimer -= simDt
            if (state.customerSpawnTimer <= 0f) {
                spawnShopCustomer()
                state.customerSpawnTimer = max(2.0f, (6.0f - state.shopReputation * 0.03f) / bonuses.promoSpawnSpeedMult)
            }
        }

        val bTank = state.tanks["breeding_tank"]
        val bAdults = state.fishes.filter { it.tankId == "breeding_tank" && it.stage == "ADULT" }
        val bMale = bAdults.find { it.sex == "MALE" }
        val bFemale = bAdults.find { it.sex == "FEMALE" }
        val bStrat = bMale?.let { getReproStrategy(it) } ?: "BUBBLE_NESTER"
        if (bTank != null) {
            bTank.breedingStrategy = bStrat
            val bHasBrood = state.fishes.any { it.tankId == "breeding_tank" && (it.stage == "FRY" || it.stage == "JUVENILE") }
            when {
                bAdults.size == 2 && bTank.breedingPhase == "NONE" -> {
                    bTank.breedingPhase = "SEPARATED_CHIMNEY"
                }
                bAdults.size < 2 && bTank.breedingPhase in setOf("SEPARATED_CHIMNEY", "READY_TO_RELEASE") -> {
                    bTank.breedingPhase = "NONE"
                    bTank.nestSize = 0f
                }
                bTank.breedingPhase == "FRY_FREE_SWIM" && !bHasBrood -> {
                    bTank.nestSize = 0f
                    bTank.breedingPhase = if (bAdults.size == 2) "SEPARATED_CHIMNEY" else "NONE"
                }
                bAdults.size == 2 && bTank.breedingPhase == "SEPARATED_CHIMNEY" -> {
                    bTank.nestSize = min(100f, bTank.nestSize + 5.0f * bonuses.nestSpeedMult * simDt)
                    if (bTank.nestSize >= 65f) bTank.breedingPhase = "READY_TO_RELEASE"
                }
                bTank.breedingPhase == "SPAWNING_EMBRACE" -> {
                    bTank.phaseTimer = max(0f, bTank.phaseTimer - simDt)
                    if (bTank.phaseTimer <= 0f) {
                        bTank.breedingPhase = "INCUBATING"
                        bTank.phaseTimer = 7.5f
                        val rng = pendingBreedRng ?: { Random.nextDouble() }
                        bTank.eggCount = 4 + (rng() * 3).toInt()
                        if (bStrat == "MOUTHBROODER" && bMale != null) {
                            bMale.aiState = "MOUTHBROODING"
                            bMale.behaviorTimer = 9.0f
                            bMale.buccalSwell = 1.0f
                        }
                        fxEvents.add(FxEvent("SPAWN_EGGS", "breeding_tank", 0.5f, 0.78f, 0.45f))
                    }
                }
                bTank.breedingPhase == "INCUBATING" -> {
                    bTank.phaseTimer = max(0f, bTank.phaseTimer - simDt)
                    if (bFemale != null && bStrat != "MOUTHBROODER") {
                        bFemale.stress = min(75f, bFemale.stress + 0.9f * simDt)
                    }
                    if (bTank.phaseTimer <= 0f) hatchBreedingClutch()
                }
            }
        }

        val dispMales = state.fishes.filter { it.tankId == "display_tank" && it.sex == "MALE" && it.stage == "ADULT" }
        val maxDispDom = dispMales.maxOfOrNull { computeDominanceScore(it) } ?: -999f

        val communalSickByTank = listOf("display_tank", "breeding_tank", "sell_tank").associateWith { tid ->
            state.fishes.filter { it.tankId == tid && it.disease != null }
        }.filterValues { it.isNotEmpty() }

        for (f in state.fishes) {
            val fishTank = state.tanks[f.tankId]
            val tankMythics = mythicsByTank[f.tankId] ?: emptySet()
            val hasAbyssal = "mythic_leviathan" in tankMythics
            val hasCelestial = "mythic_celestial" in tankMythics
            val hasKronos = "mythic_obsidian" in tankMythics
            if (f.immuneTimer > 0f) f.immuneTimer = max(0f, f.immuneTimer - simDt)

            val carriers = communalSickByTank[f.tankId]
            if (f.disease == null && f.immuneTimer <= 0f && carriers != null) {
                val wq = fishTank?.waterQuality ?: 90f
                val envMult = if (wq < 55f) 1.55f else if (wq >= 82f) 0.65f else 1.0f
                val abyssalShield = if (hasAbyssal) 0.60f else 1.0f
                for (carrier in carriers) {
                    val def = ShopCatalog.getDiseaseDef(carrier.disease)
                    if (def != null && Random.nextDouble() < def.contagionRate * envMult * bonuses.diseaseSpreadMult * abyssalShield * simDt) {
                        f.disease = carrier.disease
                        break
                    }
                }
            }

            if (f.disease == null && f.immuneTimer <= 0f && fishTank != null) {
                val wq = fishTank.waterQuality
                val temp = fishTank.temp
                when {
                    wq < 45f && f.finDamage > 8f && Random.nextDouble() < 0.015 * simDt -> f.disease = "FIN_ROT"
                    temp < 25.8f && wq < 55f && Random.nextDouble() < 0.012 * simDt -> f.disease = "ICH"
                    wq < 36f && f.stress > 72f && Random.nextDouble() < 0.008 * simDt -> f.disease = "DROPSY"
                }
            }

            val isCriticallySick = f.disease != null && f.health <= 5.5f
            val goodEnv = f.hunger >= 65f && f.health >= 80f && (fishTank?.waterQuality ?: 90f) >= 80f && f.disease == null
            val poorEnv = f.hunger < 35f || (fishTank?.waterQuality ?: 90f) < 48f || f.disease != null
            val celestialGrowthMult = if (hasCelestial) 1.35f else 1.0f
            val growthMult = (if (goodEnv) 1.55f else if (poorEnv) 0.45f else 1.0f) * bonuses.growthBonusMult * celestialGrowthMult
            if (!isCriticallySick) {
                f.ageSeconds += simDt * (if (f.stage == "FRY" || f.stage == "JUVENILE") growthMult else 1.0f)
            }

            val recMult = (if ((fishTank?.ketapang ?: 0f) >= 25f && f.hunger >= 65f) 1.45f else 1.0f) * (if (hasKronos) 1.30f else 1.0f)
            if (f.spawnCooldown > 0f) f.spawnCooldown = max(0f, f.spawnCooldown - simDt * recMult)
            if (f.contestCooldown > 0f) f.contestCooldown = max(0f, f.contestCooldown - simDt * recMult)
            if (f.mirrorCooldown > 0f) {
                f.mirrorCooldown = max(0f, f.mirrorCooldown - simDt)
            } else if (f.mirrorStreak > 0 && Random.nextDouble() < 0.03 * simDt) {
                f.mirrorStreak = max(0, f.mirrorStreak - 1)
            }

            advanceFishLifeStage(f)

            val seniorHungerMult = (if (f.stage == "SENIOR") 0.85f else 1.0f) * (if (bonuses.researchFeedLevel >= 3) 0.85f else 1.0f)
            f.hunger = max(10f, f.hunger - 0.14f * seniorHungerMult * simDt)
            if (f.disease != null) {
                ShopCatalog.getDiseaseDef(f.disease)?.let { disDef ->
                    f.finDamage = min(60f, f.finDamage + disDef.finDrain * simDt)
                    if (f.disease == "FIN_ROT") {
                        f.finScar = min(18f, f.finScar + 0.04f * simDt)
                    } else if (f.disease == "VELVET") {
                        f.colorIntensity = max(20f, f.colorIntensity - 0.25f * simDt)
                    }
                }
            } else {
                val celestialHeal = if (hasCelestial) 0.25f else 0f
                f.finDamage = max(0f, f.finDamage - (0.04f + bonuses.finHealPerSec + celestialHeal) * simDt)
            }

            if (f.tankId == "soliter_rack") {
                f.stress = max(0f, f.stress - (0.18f * (2.0f - bonuses.soliterStressMult)) * simDt)
            } else if (f.tankId == "display_tank" || f.tankId == "breeding_tank") {
                f.stress = max(0f, f.stress - (0.12f * (2.0f - bonuses.plantStressMult)) * simDt)
            }
            if ((fishTank?.ketapang ?: 0f) >= 25f) f.stress = max(0f, f.stress - 0.08f * simDt)
            if ((fishTank?.waterQuality ?: 90f) < 50f) f.stress = min(100f, f.stress + 0.30f * simDt)
            if (f.hunger < 30f) f.stress = min(100f, f.stress + 0.25f * simDt)

            val hDiag = computeHealthFactors(f, fishTank, bonuses)
            f.health = (f.health + hDiag.netPerSec * simDt).coerceIn(5f, 100f)
            if (f.health < 55f || f.stress > 55f) {
                f.stressPallor = max(f.stressPallor, min(0.45f, ((60f - f.health) + max(0f, f.stress - 45f)) * 0.008f))
            }

            val isActiveDisplay = f.aiState in setOf("FLARE_FRONTAL", "FLARE_LATERAL", "FORAGE")
            val airDrainRate = (if (isActiveDisplay) 1.85f else if (f.aiState == "RESTING_PERCH") 0.65f else 1.0f) * bonuses.airDrainMult
            f.airTimer -= simDt * airDrainRate
            if (f.behaviorTimer > 0f) f.behaviorTimer = max(0f, f.behaviorTimer - simDt)

            when {
                f.aiState == "FLARE_FRONTAL" -> f.swimCycle += simDt * 6.5f
                f.aiState == "FLARE_LATERAL" -> f.swimCycle += simDt * 9.5f
                f.isFlaring -> f.swimCycle += simDt * 4.5f
            }

            val nearPellet = pellets.find { it.tankId == f.tankId }
            val mirrorFlare = state.mirrorActive && f.tankId == state.activeTankId
            val tankPeers = state.fishes.filter { it.tankId == f.tankId && it.id != f.id && it.stage != "FRY" }
            val maleRivalry = f.tankId == "display_tank" && dispMales.size > 1 && f.sex == "MALE"
            var nearestPeer: FishEntity? = null
            var nearestPeerDist = 99f
            for (peer in tankPeers) {
                val dPeer = hypot(peer.x - f.x, peer.y - f.y)
                if (dPeer < nearestPeerDist) {
                    nearestPeerDist = dPeer
                    nearestPeer = peer
                }
            }
            val socialEncounter = !mirrorFlare && !maleRivalry && nearestPeer != null && nearestPeerDist < 0.28f && f.stage != "FRY"
            var desiredFaceYaw: Float? = null
            f.gillFlare = 0f

            when {
                f.aiState == "MOUTHBROODING" && f.behaviorTimer > 0f -> {
                    f.isFlaring = false
                    f.buccalSwell = 0.85f + 0.15f * sin(f.ageSeconds * 2.4f)
                    f.finSpread = 0.96f
                    f.stressPallor = 0f
                    f.targetY = 0.28f + sin(f.ageSeconds * 0.6f) * 0.04f
                }
                f.aiState == "GULP_AIR" && f.behaviorTimer > 0f -> {
                    f.isFlaring = false
                    f.buccalSwell = 0.35f
                    f.targetY = 0.855f
                    if (f.behaviorTimer <= simDt * 1.5f) {
                        f.airTimer = 11f + Random.nextFloat() * 9f
                        f.targetY = 0.36f + Random.nextFloat() * 0.32f
                        f.aiState = "PATROL"
                        f.buccalSwell = 0f
                    }
                }
                f.interestTimer > 0f -> {
                    f.interestTimer -= simDt
                    f.aiState = "CURIOUS"
                    f.isFlaring = false
                    f.buccalSwell = 0f
                    f.finSpread = 1.04f
                    f.stressPallor = 0f
                }
                nearPellet != null -> {
                    f.aiState = "FORAGE"
                    f.targetX = nearPellet.x
                    f.targetY = nearPellet.y
                    f.targetZ = nearPellet.z
                    f.isFlaring = false
                    f.buccalSwell = 0f
                    f.finSpread = 1.02f
                    f.stressPallor = 0f
                    val dx = nearPellet.x - f.x
                    val dy = nearPellet.y - f.y
                    if (dx * dx + dy * dy < 0.008f) {
                        applyFeedingNutrition(f, nearPellet.type, 0.38f)
                        pellets.remove(nearPellet)
                    }
                }
                f.airTimer <= 0f && !mirrorFlare -> {
                    f.aiState = "SURFACING"
                    f.targetY = 0.85f
                    f.isFlaring = false
                    f.finSpread = 0.94f
                    f.buccalSwell = 0f
                    if (f.y >= 0.80f) {
                        f.aiState = "GULP_AIR"
                        f.behaviorTimer = 0.65f
                        fxEvents.add(FxEvent("AIR_GULP", f.tankId, f.x, f.y, f.z, f.facing))
                    }
                }
                mirrorFlare || maleRivalry || socialEncounter -> {
                    val myDom = computeDominanceScore(f)
                    val domGap = maxDispDom - myDom
                    if (maleRivalry && !mirrorFlare && domGap > 18f) {
                        f.aiState = "RETREAT"
                        f.isFlaring = false
                        f.gillFlare = 0f
                        f.finSpread = 0.78f
                        f.stressPallor = 0.24f
                        f.buccalSwell = 0f
                        val domFish = dispMales.find { it.id != f.id && computeDominanceScore(it) == maxDispDom }
                        if (domFish != null) {
                            f.targetX = if (domFish.x < 0.5f) 0.84f else 0.16f
                            f.targetY = 0.25f + ((f.id.lastOrNull()?.code ?: 0) % 3) * 0.12f
                        }
                    } else {
                        val phase = ((f.ageSeconds / 2.2f).toInt()) % 2
                        f.aiState = if (phase == 0) "FLARE_FRONTAL" else "FLARE_LATERAL"
                        f.isFlaring = true
                        f.gillFlare = if (socialEncounter) (if (phase == 0) 0.65f else 0.35f) else (if (phase == 0) 1.0f else 0.72f)
                        f.finSpread = if (socialEncounter) 1.12f else 1.18f
                        f.stressPallor = -0.08f
                        f.buccalSwell = 0f
                        f.mental = min(100f, f.mental + 0.65f * simDt)
                        if (phase == 1 && Random.nextDouble() < simDt * 1.4) {
                            fxEvents.add(FxEvent("TAIL_SHOCK", f.tankId, f.x, f.y, f.z, f.facing))
                        }
                        if (mirrorFlare) {
                            val slotIdx = tankPeers.indexOfFirst { it.id > f.id }
                            val yShift = (if (slotIdx >= 0) slotIdx else tankPeers.size) * 0.08f
                            f.targetX = 0.76f
                            f.targetY = (0.50f + sin(f.ageSeconds * 1.3f) * 0.07f + (yShift - 0.04f)).coerceIn(0.28f, 0.76f)
                            f.targetZ = 0.48f + cos(f.ageSeconds * 0.9f) * 0.08f
                            desiredFaceYaw = if (phase == 0) -0.12f else -0.82f
                        } else if (nearestPeer != null) {
                            val pdx = nearestPeer.x - f.x
                            val pdz = nearestPeer.z - f.z
                            val signX = if (pdx >= 0f) 1f else -1f
                            f.targetX = (nearestPeer.x - signX * 0.19f).coerceIn(0.16f, 0.84f)
                            f.targetY = (nearestPeer.y + sin(f.ageSeconds * 1.6f) * 0.04f).coerceIn(0.24f, 0.80f)
                            f.targetZ = (nearestPeer.z + if (signX > 0f) 0.08f else -0.08f).coerceIn(0.22f, 0.78f)
                            val baseYaw = atan2(-pdz * 0.5f, if (abs(pdx) > 1e-4f) pdx else signX * 0.01f)
                            desiredFaceYaw = if (phase == 0) baseYaw else baseYaw + signX * 0.72f
                        }
                    }
                }
                else -> {
                    f.isFlaring = false
                    f.buccalSwell = 0f
                    f.stressPallor = 0f
                    if (f.hoverHoldTimer > 0f) {
                        f.hoverHoldTimer = max(0f, f.hoverHoldTimer - simDt)
                        f.finSpread = 1.07f
                    } else if (abs(f.x - f.targetX) < 0.055f && abs(f.y - f.targetY) < 0.055f) {
                        if (f.tankId == "breeding_tank" && bAdults.isNotEmpty() && bTank != null) {
                            when {
                                (bTank.breedingPhase == "SEPARATED_CHIMNEY" || bTank.breedingPhase == "READY_TO_RELEASE") && bAdults.size == 2 -> {
                                    if (f.sex == "MALE") {
                                        f.aiState = if (bStrat == "BUBBLE_NESTER") "NEST_WEAVE" else "FLARE_FRONTAL"
                                        f.finSpread = 1.10f
                                        f.targetX = 0.24f + Random.nextFloat() * 0.18f
                                        f.targetY = if (bStrat == "BUBBLE_NESTER") 0.72f + Random.nextFloat() * 0.10f else 0.45f + Random.nextFloat() * 0.14f
                                        if (bStrat == "BUBBLE_NESTER" && Random.nextDouble() < 0.35) {
                                            fxEvents.add(FxEvent("BUBBLE_SPIT", f.tankId, f.x, f.y, f.z, f.facing))
                                        }
                                    } else {
                                        f.aiState = "CURIOUS"
                                        f.finSpread = 1.0f
                                        f.targetX = 0.58f + Random.nextFloat() * 0.22f
                                        f.targetY = 0.45f + Random.nextFloat() * 0.18f
                                    }
                                }
                                bTank.breedingPhase == "SPAWNING_EMBRACE" && f.stage == "ADULT" -> {
                                    f.aiState = "COURTSHIP_DANCE"
                                    f.finSpread = 1.14f
                                    f.targetX = 0.47f + (Random.nextFloat() - 0.5f) * 0.08f
                                    f.targetY = if (bStrat == "MOUTHBROODER") 0.36f else 0.67f
                                }
                                bTank.breedingPhase == "INCUBATING" && f.stage == "ADULT" -> {
                                    if (f.sex == "MALE" && bStrat == "BUBBLE_NESTER") {
                                        f.aiState = "NEST_WEAVE"
                                        f.targetX = 0.48f + (Random.nextFloat() - 0.5f) * 0.08f
                                        f.targetY = 0.78f
                                    } else if (f.sex == "FEMALE") {
                                        f.aiState = "RESTING_PERCH"
                                        f.finSpread = 0.85f
                                        f.targetX = 0.80f
                                        f.targetY = 0.26f
                                    }
                                }
                                else -> {
                                    f.aiState = "PATROL"
                                    f.finSpread = 1.0f
                                    f.targetX = 0.18f + Random.nextFloat() * 0.64f
                                    f.targetY = 0.26f + Random.nextFloat() * 0.50f
                                }
                            }
                        } else if (Random.nextDouble() < 0.16) {
                            f.aiState = "RESTING_PERCH"
                            f.finSpread = 1.04f
                            if (bonuses.perchStressHealPerSec > 0f) {
                                f.stress = max(0f, f.stress - bonuses.perchStressHealPerSec * 2.5f)
                            }
                            f.targetX = if (Random.nextDouble() < 0.5) (0.18f + Random.nextFloat() * 0.10f) else (0.72f + Random.nextFloat() * 0.10f)
                            f.targetY = 0.25f + Random.nextFloat() * 0.10f
                            f.behaviorTimer = 1.8f + Random.nextFloat() * 1.6f
                        } else if (Random.nextDouble() < 0.42 && !f.justPaused) {
                            f.aiState = "PATROL"
                            f.justPaused = true
                            f.hoverHoldTimer = 1.0f + Random.nextFloat() * 1.4f
                            f.finSpread = 1.07f
                        } else {
                            f.aiState = "PATROL"
                            f.justPaused = false
                            f.finSpread = 0.98f
                            f.gaitPhase = 0.02f
                            val turnDir = (if (Random.nextDouble() < 0.5) 1f else -1f) * (0.55f + Random.nextFloat() * 0.95f)
                            val nextH = f.yaw + turnDir
                            val hop = 0.24f + Random.nextFloat() * 0.20f
                            f.targetX = (f.x + cos(nextH) * hop).coerceIn(0.16f, 0.84f)
                            f.targetY = (f.y + (Random.nextFloat() - 0.48f) * 0.26f).coerceIn(0.22f, 0.80f)
                            f.targetZ = (f.z - sin(nextH) * hop * 0.85f).coerceIn(0.22f, 0.78f)
                        }
                    }
                    if (f.aiState == "PATROL" && f.hoverHoldTimer <= 0f) {
                        val wPhase = f.ageSeconds * 1.15f + (f.id.lastOrNull()?.code ?: 0) * 1.7f
                        f.targetX = (f.targetX + sin(wPhase) * 0.040f * simDt).coerceIn(0.14f, 0.86f)
                        f.targetY = (f.targetY + cos(wPhase * 1.35f) * 0.040f * simDt).coerceIn(0.20f, 0.82f)
                        f.targetZ = (f.targetZ + sin(wPhase * 0.8f) * 0.050f * simDt).coerceIn(0.20f, 0.80f)
                    }
                }
            }

            val sp = SpeciesCatalog.getSpecies(f.speciesId)
            val isUrgent = f.aiState in setOf("FORAGE", "RETREAT", "CURIOUS")
            val isHover = f.aiState in setOf("MOUTHBROODING", "GULP_AIR", "FLARE_FRONTAL") ||
                (f.aiState == "RESTING_PERCH" && f.behaviorTimer > 0f) ||
                (f.aiState == "PATROL" && f.hoverHoldTimer > 0f)
            val baseSpeed = when (f.aiState) {
                "FORAGE" -> 0.26f
                "RETREAT" -> 0.24f
                "CURIOUS" -> 0.20f
                "SURFACING" -> 0.19f
                "FLARE_FRONTAL", "FLARE_LATERAL" -> 0.145f
                else -> if (isHover) 0.032f else 0.145f
            }
            val speed = baseSpeed / max(0.85f, sp.bodyScale)
            SwimKinematics.stepSwimKinematics(
                f,
                SwimTarget(f.targetX, f.targetY, f.targetZ),
                simDt,
                SwimConfig(
                    maxSpeed = speed,
                    maxTurnRate = if (isUrgent) 3.8f else if (isHover) 1.5f else 2.55f,
                    isHover = isHover,
                    isUrgent = isUrgent,
                    faceYaw = desiredFaceYaw
                )
            )
        }

        for (tankId in listOf("display_tank", "breeding_tank", "sell_tank")) {
            if (tankId == "breeding_tank" && bTank?.breedingPhase == "SPAWNING_EMBRACE") continue
            val group = state.fishes.filter { it.tankId == tankId }
            SwimKinematics.resolveFishSeparation(group, simDt, worldSpanX, worldSpanY)
        }
        if (bTank != null && (bTank.breedingPhase == "SEPARATED_CHIMNEY" || bTank.breedingPhase == "READY_TO_RELEASE") && bAdults.size == 2) {
            if (bMale != null) bMale.x = min(0.43f, bMale.x)
            if (bFemale != null) bFemale.x = max(0.57f, bFemale.x)
        }
    }
}
