package id.bict.juragancupang.domain.catalog

import id.bict.juragancupang.domain.model.CurrencyFmt
import id.bict.juragancupang.domain.model.GameState
import id.bict.juragancupang.domain.model.RarityDef
import id.bict.juragancupang.domain.model.SpeciesDef
import kotlin.random.Random

data class BiomeThemeDef(
    val id: String,
    val label: String,
    val waterTopHex: String,
    val waterBotHex: String,
    val accentHex: String,
    val ph: String,
    val darkMask: Float,
    val travelKind: String,
    val panelBg: String,
    val pondBg: String,
    val waterlineRatio: Float,
    val hazardLabel: String
)

data class ExpeditionDifficultyDef(
    val fee: Int,
    val obstacleSpeed: Float,
    val spawnMs: Int,
    val catchesNeeded: Int,
    val targetSpeed: Float,
    val netDurability: Int,
    val bettaHitChance: Double,
    val openBettaChance: Double,
    val openLeechChance: Double,
    val bettaCount: Int,
    val leechCount: Int,
    val hitRadius: Float,
    val dashInterval: Float,
    val diffLabel: String,
    val xp: Int
)

data class HabitatMeta(val biome: String, val ph: String, val note: String)

data class HabitatInfo(
    val species: SpeciesDef,
    val biome: BiomeThemeDef,
    val rarity: String,
    val rarityDef: RarityDef,
    val diff: ExpeditionDifficultyDef,
    val ph: String,
    val note: String
)

data class RarityTierProgressRow(
    val tier: String,
    val def: RarityDef,
    val list: List<SpeciesDef>,
    val total: Int,
    val cleared: Int,
    val unlocked: Boolean
)

data class ScoopOutcome(
    val kind: String,
    val qty: Int,
    val durabilityCost: Int,
    val label: String,
    val msg: String,
    val itemId: String? = null
)

object HabitatCatalog {

    val BIOME_THEMES: Map<String, BiomeThemeDef> = linkedMapOf(
        "PADDY_MARSH" to BiomeThemeDef(
            "PADDY_MARSH", "Sawah & Parit Tropis", "#4c9c92", "#1d4d44", "#8de090",
            "pH 6.4–7.2", 0.0f, "BOAT_STREAM",
            "game/expedition/biome_paddy.webp", "game/expedition/biome_paddy.webp", 0.50f,
            "Lintah Sawah & Ranting"
        ),
        "NIPA_BRACKISH" to BiomeThemeDef(
            "NIPA_BRACKISH", "Rawa Nipah Payau", "#2c7065", "#133834", "#64d4aa",
            "pH 7.0–7.8 (Payau)", 0.12f, "BOAT_STREAM",
            "game/expedition/biome_nipa.webp", "game/expedition/biome_nipa.webp", 0.50f,
            "Lintah Payau & Pelepah"
        ),
        "BLACKWATER_PEAT" to BiomeThemeDef(
            "BLACKWATER_PEAT", "Rawa Gambut Hitam", "#6b3e1b", "#211207", "#e0a958",
            "pH 4.0–5.2 (Gambut)", 0.24f, "BOAT_PEAT",
            "game/expedition/biome_peat.webp", "game/expedition/biome_peat.webp", 0.51f,
            "Lintah Gambut & Akar"
        ),
        "FOREST_STREAM_KARST" to BiomeThemeDef(
            "FOREST_STREAM_KARST", "Sungai Hutan & Gua Kapur", "#2d7ea3", "#103447", "#91e5ff",
            "pH 6.2–7.6 (Berarus)", 0.08f, "BOAT_STREAM",
            "game/expedition/biome_karst.webp", "game/expedition/biome_karst.webp", 0.50f,
            "Lintah & Batu Jeram"
        )
    )

    val EXPEDITION_DIFFICULTY: Map<String, ExpeditionDifficultyDef> = linkedMapOf(
        "COMMON" to ExpeditionDifficultyDef(45, 1.00f, 1150, 1, 0.86f, 7, 0.92, 0.24, 0.10, 2, 1, 0.160f, 0f, "Mudah", 45),
        "UNCOMMON" to ExpeditionDifficultyDef(95, 1.25f, 950, 1, 1.12f, 6, 0.84, 0.18, 0.15, 2, 2, 0.145f, 3.8f, "Sedang", 70),
        "RARE" to ExpeditionDifficultyDef(175, 1.45f, 800, 1, 1.42f, 6, 0.74, 0.12, 0.20, 2, 2, 0.132f, 2.7f, "Sulit", 105),
        "EPIC" to ExpeditionDifficultyDef(280, 1.70f, 650, 1, 1.75f, 5, 0.64, 0.08, 0.24, 1, 3, 0.120f, 2.0f, "Ekstrem", 150),
        "LEGENDARY" to ExpeditionDifficultyDef(440, 1.95f, 540, 1, 2.10f, 5, 0.54, 0.05, 0.28, 1, 3, 0.110f, 1.55f, "Sangat Sulit", 240)
    )

    val HABITAT_MAP: Map<String, HabitatMeta> = mapOf(
        "wild_splendens" to HabitatMeta("PADDY_MARSH", "pH 6.5–7.2", "Parit dangkal & rumpun eceng gondok Thailand Tengah."),
        "wild_pugnax" to HabitatMeta("FOREST_STREAM_KARST", "pH 6.0–7.0", "Aliran sungai hutan teduh di bawah daun tumbang."),
        "wild_imbellis" to HabitatMeta("PADDY_MARSH", "pH 6.2–7.0", "Rawa dangkal berumput tenang di Sumatra & Semenanjung."),
        "wild_siamorientalis" to HabitatMeta("PADDY_MARSH", "pH 6.3–7.1", "Lahan basah musiman di perbatasan Thailand Timur."),
        "wild_brownorum" to HabitatMeta("BLACKWATER_PEAT", "pH 4.2–5.0", "Hutan gambut tanin pekat penuh serasah daun di Sarawak."),
        "wild_rutilans" to HabitatMeta("BLACKWATER_PEAT", "pH 4.0–4.8", "Rawa gambut asam Anjungan Kalimantan Barat."),
        "wild_picta" to HabitatMeta("FOREST_STREAM_KARST", "pH 6.2–7.2", "Anak sungai berbatu jernih di lereng perbukitan Jawa."),
        "wild_smaragdina" to HabitatMeta("PADDY_MARSH", "pH 6.4–7.4", "Rawa dataran banjir Cekungan Sungai Mekong."),
        "wild_mahachaiensis" to HabitatMeta("NIPA_BRACKISH", "pH 7.0–7.8", "Celah pelepah palem nipah payau Samut Sakhon."),
        "wild_stiktos" to HabitatMeta("PADDY_MARSH", "pH 6.2–7.0", "Laguna bervegetasi lebat di Stung Treng Kamboja."),
        "wild_coccina" to HabitatMeta("BLACKWATER_PEAT", "pH 4.0–5.0", "Rawa gambut merah tua Jambi yang kaya serasah daun."),
        "wild_hendra" to HabitatMeta("BLACKWATER_PEAT", "pH 4.0–4.9", "Rawa gambut dangkal berlumut di Palangka Raya."),
        "wild_bellica" to HabitatMeta("BLACKWATER_PEAT", "pH 4.3–5.4", "Lubuk rawa dalam berakar bakau hutan dataran rendah."),
        "wild_simorum" to HabitatMeta("BLACKWATER_PEAT", "pH 4.2–5.2", "Aliran lambat hutan rawa gambut Jambi & Sumsel."),
        "wild_foerschi" to HabitatMeta("BLACKWATER_PEAT", "pH 4.5–5.5", "Sungai hutan hitam DAS Mentaya Kalimantan Tengah."),
        "wild_akarensis" to HabitatMeta("FOREST_STREAM_KARST", "pH 5.5–6.6", "Anak sungai teduh Sungai Akar Sarawak & Kalimantan."),
        "wild_persephone" to HabitatMeta("BLACKWATER_PEAT", "pH 3.8–4.6", "Rawa gambut ekstrem sangat gelap di Ayer Hitam Johor."),
        "wild_livida" to HabitatMeta("BLACKWATER_PEAT", "pH 4.0–4.8", "Hutan gambut langka Selangor di sela akar pakis."),
        "wild_unimaculata" to HabitatMeta("FOREST_STREAM_KARST", "pH 6.4–7.4", "Sungai berbatu hulu Howong Kalimantan Timur."),
        "wild_patoti" to HabitatMeta("FOREST_STREAM_KARST", "pH 6.0–7.0", "Aliran hutan perbukitan berbatu dekat Balikpapan."),
        "wild_albimarginata" to HabitatMeta("FOREST_STREAM_KARST", "pH 6.0–6.8", "Celah batu & daun di tepian sungai tenang Sebuku."),
        "wild_channoides" to HabitatMeta("FOREST_STREAM_KARST", "pH 5.8–6.6", "Tepian sungai hutan dangkal berdasar pasir Samarinda."),
        "wild_rubra" to HabitatMeta("FOREST_STREAM_KARST", "pH 5.6–6.5", "Rawa & aliran tepi hutan Aceh hingga Danau Toba."),
        "wild_simplex" to HabitatMeta("FOREST_STREAM_KARST", "pH 7.0–7.8", "Mata air kapur (karst) bermineral tinggi di Krabi."),
        "wild_waseri" to HabitatMeta("BLACKWATER_PEAT", "pH 4.8–5.8", "Rawa hutan rimba terpencil di Pahang Malaysia."),
        "wild_dimidiata" to HabitatMeta("BLACKWATER_PEAT", "pH 4.6–5.6", "Rawa teduh lembah Sungai Kapuas Kalimantan Barat."),
        "wild_uberis" to HabitatMeta("BLACKWATER_PEAT", "pH 4.0–4.8", "Rawa gambut dangkal berdaun tebal di Kubu Kalimantan Barat."),
        "wild_burdigala" to HabitatMeta("BLACKWATER_PEAT", "pH 3.9–4.7", "Genangan gambut asam hutan rawa Kepulauan Bangka."),
        "wild_spilotogena" to HabitatMeta("FOREST_STREAM_KARST", "pH 5.6–6.6", "Anak sungai berkanopi Pulau Bintan Kepulauan Riau."),
        "wild_gladiator" to HabitatMeta("FOREST_STREAM_KARST", "pH 6.0–7.0", "Aliran jernih berbatu Lembah Maliau Kalimantan Utara."),
        "wild_macrostoma" to HabitatMeta("FOREST_STREAM_KARST", "pH 5.8–6.8", "Kolam bawah air terjun dangkal hutan hujan Brunei & Sarawak.")
    )

    fun isWildSpecies(sp: SpeciesDef?): Boolean =
        sp != null && (sp.group == "WILD_BUBBLE" || sp.group == "WILD_MOUTHBROODER")

    fun getWildSpeciesOrdered(): List<SpeciesDef> =
        SpeciesCatalog.SPECIES_LIST
            .filter { isWildSpecies(it) }
            .sortedWith(
                compareBy<SpeciesDef> { SpeciesCatalog.RARITY_ORDER.indexOf(it.rarity).coerceAtLeast(0) }
                    .thenBy { it.price }
            )

    fun getHabitatInfo(speciesId: String): HabitatInfo {
        val sp = SpeciesCatalog.getSpecies(speciesId)
        val meta = HABITAT_MAP[speciesId] ?: HabitatMeta("PADDY_MARSH", "pH 6.5", sp.origin)
        val biome = BIOME_THEMES[meta.biome] ?: BIOME_THEMES.getValue("PADDY_MARSH")
        val rarity = sp.rarity
        val diff = EXPEDITION_DIFFICULTY[rarity] ?: EXPEDITION_DIFFICULTY.getValue("COMMON")
        return HabitatInfo(sp, biome, rarity, SpeciesCatalog.getRarityDef(rarity), diff, meta.ph, meta.note)
    }

    fun getExpeditionFee(speciesId: String): Int {
        val sp = SpeciesCatalog.getSpecies(speciesId)
        return (EXPEDITION_DIFFICULTY[sp.rarity] ?: EXPEDITION_DIFFICULTY.getValue("COMMON")).fee
    }

    fun isExpeditionWon(speciesId: String, state: GameState?): Boolean {
        if (state == null) return false
        if (state.betaUnlockAll) return true
        return speciesId in state.expeditionsWon || speciesId in state.unlockedSpecies
    }

    fun getRarityTierProgress(state: GameState?): List<RarityTierProgressRow> {
        val wilds = getWildSpeciesOrdered()
        val rows = mutableListOf<RarityTierProgressRow>()
        var prevClearedAll = true
        for (tier in SpeciesCatalog.RARITY_ORDER) {
            val list = wilds.filter { it.rarity == tier }
            val cleared = list.count { isExpeditionWon(it.id, state) }
            val unlocked = (state?.betaUnlockAll == true) || prevClearedAll
            rows.add(RarityTierProgressRow(tier, SpeciesCatalog.getRarityDef(tier), list, list.size, cleared, unlocked))
            prevClearedAll = unlocked && cleared >= list.size
        }
        return rows
    }

    fun isHabitatUnlocked(speciesId: String, state: GameState?): Boolean {
        if (state?.betaUnlockAll == true) return true
        val sp = SpeciesCatalog.getSpecies(speciesId)
        if (!isWildSpecies(sp)) return false
        val row = getRarityTierProgress(state).find { it.tier == sp.rarity }
        return row?.unlocked == true
    }

    fun resolvePondScoopOutcome(
        speciesId: String,
        spotKind: String = "OPEN",
        perfectCatch: Boolean = false,
        rng: () -> Double = { Random.nextDouble() }
    ): ScoopOutcome {
        val info = getHabitatInfo(speciesId)
        val sp = info.species
        val hitChance = info.diff.bettaHitChance
        val r = rng()

        return when (spotKind) {
            "BETTA" -> when {
                perfectCatch -> ScoopOutcome("BETTA", 1, 0, "PERFECT! +1 ${sp.name}", "Perfect Catch! ${sp.name} tertangkap mulus (0 serok)!")
                r < hitChance -> ScoopOutcome("BETTA", 1, 1, "+1 ${sp.name}", "Terserok ${sp.name}!")
                r < hitChance + 0.14 -> {
                    val qty = 2 + (rng() * 2).toInt()
                    ScoopOutcome("MOSQUITO", qty, 1, "+$qty Jentik", "${sp.name} melesat, terambil $qty Jentik!")
                }
                else -> ScoopOutcome("EMPTY", 0, 1, "Melesat!", "${sp.name} kabur ke balik akar! (-1 Jaring)")
            }
            "LOOT" -> when {
                r < 0.28 -> {
                    val coins = 20 + (rng() * 16).toInt()
                    ScoopOutcome("LOOT_COINS", coins, 0, "+${CurrencyFmt.compact(coins)}", "Harta Rawa! Menemukan +${CurrencyFmt.full(coins)}!")
                }
                r < 0.54 -> ScoopOutcome("LOOT_REPAIR", 1, 0, "+1 Perbaikan Jaring", "Menemukan tambalan jaring (+1 Serok)!")
                r < 0.78 -> ScoopOutcome("LOOT_KETAPANG", 1, 0, "+1 Daun Ketapang", "Menemukan Daun Ketapang Liar (+18% Tannin Tank)!")
                else -> {
                    val medId = when (info.biome.id) {
                        "BLACKWATER_PEAT" -> "med_velvet"
                        "FOREST_STREAM_KARST" -> "med_methylene"
                        else -> "med_acriflavine"
                    }
                    val medLabel = when (medId) {
                        "med_velvet" -> "Anti-Velvet"
                        "med_methylene" -> "Methylene Blue"
                        else -> "Acriflavine"
                    }
                    ScoopOutcome("LOOT_MED", 1, 0, "+1 $medLabel", "Herbal Bioma! Dapat +1 $medLabel!", itemId = medId)
                }
            }
            "MOSQUITO" -> when {
                r < 0.74 -> {
                    val qty = 2 + (rng() * 3).toInt()
                    ScoopOutcome("MOSQUITO", qty, 1, "+$qty Jentik", "Dapat $qty Jentik nyamuk segar!")
                }
                r < 0.89 -> {
                    val qty = 1 + (rng() * 2).toInt()
                    ScoopOutcome("WORMS", qty, 1, "+$qty Cacing", "Terambil $qty Cacing sutera!")
                }
                else -> ScoopOutcome("LEECH", 1, 2, "Lintah! -2 Jaring", "Waduh, Lintah tersangkut & merobek jaring (-2)!")
            }
            "WORMS" -> when {
                r < 0.72 -> {
                    val qty = 2 + (rng() * 2).toInt()
                    ScoopOutcome("WORMS", qty, 1, "+$qty Cacing", "Dapat $qty Cacing alami!")
                }
                r < 0.88 -> ScoopOutcome("MOSQUITO", 2, 1, "+2 Jentik", "Dapat +2 Jentik di sela lumut!")
                else -> ScoopOutcome("LEECH", 1, 2, "Lintah! -2 Jaring", "Lintah menggigit jaring serok (-2)!")
            }
            "LEECH" -> {
                if (r < 0.84) {
                    ScoopOutcome("LEECH", 1, 2, "Lintah! -2 Jaring", "Kena Lintah rawa! Jaring rusak parah (-2)!")
                } else {
                    ScoopOutcome("WORMS", 1, 1, "+1 Cacing", "Berhasil hindari lintah, dapat +1 Cacing!")
                }
            }
            else -> {
                val openBetta = info.diff.openBettaChance
                val openLeech = info.diff.openLeechChance
                val mosqCut = openBetta + 0.30
                val wormCut = mosqCut + 0.24
                val leechCut = wormCut + openLeech
                when {
                    r < openBetta -> ScoopOutcome("BETTA", 1, 1, "+1 ${sp.name}!", "Hoki! ${sp.name} ikut terserok di perairan!")
                    r < mosqCut -> {
                        val qty = 1 + (rng() * 3).toInt()
                        ScoopOutcome("MOSQUITO", qty, 1, "+$qty Jentik", "Menyerok $qty Jentik nyamuk!")
                    }
                    r < wormCut -> {
                        val qty = 1 + (rng() * 2).toInt()
                        ScoopOutcome("WORMS", qty, 1, "+$qty Cacing", "Menyerok $qty Cacing darah!")
                    }
                    r < leechCut -> ScoopOutcome("LEECH", 1, 2, "Lintah! -2 Jaring", "Aduh! Lintah tersangkut di jaring (-2)!")
                    else -> ScoopOutcome("EMPTY", 0, 1, "Daun/Ranting", "Hanya terserok serasah daun & ranting (-1 Jaring).")
                }
            }
        }
    }
}
