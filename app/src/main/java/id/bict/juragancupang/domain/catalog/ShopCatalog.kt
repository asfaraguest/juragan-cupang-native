package id.bict.juragancupang.domain.catalog

import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.model.CurrencyFmt
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.GameState
import id.bict.juragancupang.domain.model.LabelValue
import id.bict.juragancupang.domain.model.ShopCustomer
import kotlin.math.roundToInt

data class MarketTrendDef(
    val id: String,
    val label: String,
    val bonusPct: Int,
    val mult: Float,
    val matchFn: (FishEntity, String, String) -> Boolean
)

data class DiseaseDef(
    val id: String,
    val name: String,
    val tag: String,
    val cureMedId: String,
    val severity: Int,
    val healthDrain: Float,
    val finDrain: Float,
    val contagionRate: Float,
    val symptom: String
)

data class MedicineItemDef(
    val id: String,
    val name: String,
    val tag: String,
    val price: Int,
    val cures: List<String>,
    val desc: String
)

data class SoliterItemDef(
    val id: String,
    val name: String,
    val desc: String,
    val effectLabel: String,
    val price: Int,
    val maxQty: Int,
    val tag: String
)

data class AquaticPlantDef(
    val id: String,
    val name: String,
    val sci: String,
    val desc: String,
    val effectLabel: String,
    val price: Int,
    val colorHex: String
)

data class TankMateDef(
    val id: String,
    val name: String,
    val category: String,
    val desc: String,
    val effectLabel: String,
    val price: Int,
    val maxQty: Int,
    val colorHex: String,
    val waterDecayReduction: Float,
    val waterCleanPerSec: Float,
    val stressReduction: Float
)

data class CustomerProfileDef(
    val id: String,
    val npcName: String,
    val title: String,
    val gaze: String,
    val avatarPath: String,
    val minRep: Int,
    val weight: Int,
    val priceMult: Pair<Float, Float>,
    val patience: Int,
    val flexibility: Float,
    val bargainSkill: Float,
    val inspectStrictness: Float,
    val greetLine: String,
    val agreeLine: String,
    val rejectLine: String,
    val packLine: String,
    val preferFn: (FishEntity, String, String) -> Boolean
)

data class EcosystemBonuses(
    val hasDivider: Boolean,
    val hasHeater: Boolean,
    val hasLedDisplay: Boolean,
    val hasAutoFeeder: Boolean,
    val hasAutoCanister: Boolean,
    val hasAutoDoser: Boolean,
    val hasAutoSkimmer: Boolean,
    val soliterStressMult: Float,
    val finHealPerSec: Float,
    val nestSpeedMult: Float,
    val waterDecayMult: Float,
    val waterCleanPerSec: Float,
    val wasteCleanMult: Float,
    val diseaseSpreadMult: Float,
    val fryHealthBonus: Int,
    val plantStressMult: Float,
    val perchStressHealPerSec: Float,
    val airDrainMult: Float,
    val shopPriceBonusMult: Float,
    val collectorChanceBoost: Float,
    val researchFeedLevel: Int = 0,
    val researchEnvLevel: Int = 0,
    val researchPromoLevel: Int = 0,
    val researchGeneticsLevel: Int = 0,
    val growthBonusMult: Float = 1.0f,
    val promoSpawnSpeedMult: Float = 1.0f,
    val geneticsMutationMult: Float = 1.0f
)

data class ResearchTopicDef(
    val id: String,
    val name: String,
    val desc: String,
    val levelCosts: List<Int>,
    val levelEffects: List<String>
)

data class BlackmarketBoxDef(
    val id: String,
    val name: String,
    val tag: String,
    val price: Int,
    val desc: String,
    val oddsHint: String,
    val mutationChance: Double
)

data class AppraisalResult(
    val isPreferred: Boolean,
    val trendMatch: Boolean,
    val trendLabel: String,
    val flawNote: String,
    val inspectionTags: List<String> = emptyList(),
    val gradeScore: Int,
    val valuationReasons: List<LabelValue>,
    val trustLevel: Int,
    val dealsDone: Int,
    val conditionMult: Float,
    val appraisedMid: Int,
    val maxOffer: Int
)

object ShopCatalog {

    val MARKET_TRENDS: List<MarketTrendDef> = listOf(
        MarketTrendDef("TREN_KOI_MARBLE", "Demam Koi & Marble", 22, 1.22f) { f, _, _ ->
            f.pat in setOf("KOI", "SAMURAI", "AVATAR") || "koi" in f.speciesId || "nemo" in f.speciesId
        },
        MarketTrendDef("TREN_LONGFIN", "Musim Kontes Halfmoon & Rosetail", 20, 1.20f) { f, _, _ ->
            f.tail in setOf("HALFMOON", "ROSETAIL", "DOUBLETAIL")
        },
        MarketTrendDef("TREN_WILD_NUSANTARA", "Pekan Koleksi Wild Betta", 25, 1.25f) { f, _, _ ->
            f.speciesId.startsWith("wild_") || f.speciesId.startsWith("alien_")
        },
        MarketTrendDef("TREN_CROWNTAIL", "Pesona Crowntail Serit & Halfsun", 22, 1.22f) { f, _, _ ->
            f.tail == "CROWNTAIL" || f.tail == "HALFSUN"
        },
        MarketTrendDef("TREN_MUTATION", "Buruan Genetika & Mutasi", 25, 1.25f) { f, _, _ ->
            f.isFictional || f.isMutantColor || f.isMutantTail
        }
    )

    fun getMarketTrendDef(trendId: String?): MarketTrendDef =
        MARKET_TRENDS.find { it.id == trendId } ?: MARKET_TRENDS.first()

    val DISEASE_DEFS: Map<String, DiseaseDef> = linkedMapOf(
        "FIN_ROT" to DiseaseDef(
            "FIN_ROT", "Fin Rot (Busuk Sirip)", "FIN", "med_acriflavine", 1,
            0.42f, 0.38f, 0.018f,
            "Ujung sirip menggeripis & memutih akibat infeksi bakteri air kotor."
        ),
        "ICH" to DiseaseDef(
            "ICH", "White Spot (Ich)", "ICH", "med_methylene", 1,
            0.36f, 0.08f, 0.032f,
            "Bintik parasit putih menyebar di badan; amat menular di tank bersama!"
        ),
        "VELVET" to DiseaseDef(
            "VELVET", "Velvet (Bintik Emas)", "VLV", "med_velvet", 2,
            0.50f, 0.14f, 0.036f,
            "Selaput karat keemasan yang menekan insang & memudarkan kilau sisik."
        ),
        "DROPSY" to DiseaseDef(
            "DROPSY", "Dropsy (Sisik Nanas)", "DRP", "med_antibiotic", 3,
            0.65f, 0.18f, 0.008f,
            "Perut membengkak & sisik terangkat akibat infeksi organ atau inbreeding berat."
        )
    )

    val MEDICINE_ITEMS: List<MedicineItemDef> = listOf(
        MedicineItemDef("med_acriflavine", "Acriflavine Cair", "ACR", 15, listOf("FIN_ROT"), "Antiseptik sirip untuk menghentikan Busuk Sirip (Fin Rot) & regenerasi sirip."),
        MedicineItemDef("med_methylene", "Methylene Blue", "MBL", 20, listOf("ICH"), "Pembasmi White Spot (Ich), mandi karantina ikan sehat (kebal 180 dtk), & anti-jamur telur breeding."),
        MedicineItemDef("med_velvet", "Kapsul Anti-Velvet", "VLV", 35, listOf("VELVET"), "Formula tembaga ringan penghancur parasit Velvet / Bintik Emas."),
        MedicineItemDef("med_antibiotic", "Antibiotik Spektrum", "ABX", 55, listOf("FIN_ROT", "ICH", "VELVET", "DROPSY"), "Terapi intensif penyembuh Dropsy serta seluruh penyakit lain + kebal 240 dtk.")
    )

    fun getDiseaseDef(id: String?): DiseaseDef? = if (id != null) DISEASE_DEFS[id] else null

    fun getMedicineItem(id: String?): MedicineItemDef? = MEDICINE_ITEMS.find { it.id == id }

    val SOLITER_ITEMS: List<SoliterItemDef> = listOf(
        SoliterItemDef("soliter_rack_expand", "Ekspansi Rak Soliter (+2 Slot)", "Menambah 2 toples kaca baru di Rak Soliter (maks. 12 slot total).", "+2 Kapasitas Soliter", 120, 3, "RAK"),
        SoliterItemDef("soliter_divider", "Sekat Akrilik Anti-Agresif", "Sekat buram di antara toples soliter menjaga ikan tetap tenang.", "-40% Stres Soliter", 45, 1, "SKT"),
        SoliterItemDef("soliter_heater", "Mini Heater Presisi 27.5°C", "Menjaga suhu hangat stabil agar sirip pulih cepat & cepat siap pijah.", "+0.35/s Pulih Sirip · +25% Pijah", 85, 1, "HTR"),
        SoliterItemDef("shop_led_display", "Lampu LED Show & Branding", "Sorot warna ikan makin berkilau di Etalase, menarik Kolektor & menaikkan tawaran.", "+10% Harga Nego & Peluang Sultan", 160, 1, "LED"),
        SoliterItemDef("auto_skimmer", "Smart Bio-Skimmer & Aerator", "Menyedot sisa pelet membusuk & menjaga oksigen permukaan otomatis.", "Otomatis Bersih Sisa Pakan · -30% Kotor", 450, 1, "SKM"),
        SoliterItemDef("auto_feeder", "Auto-Feeder Digital Pro", "Memberi pakan otomatis dari stok saat cupang mulai lapar (<42%).", "Auto-Pakan Otomatis", 550, 1, "AUT"),
        SoliterItemDef("auto_doser", "Auto-Doser Ketapang & Mineral", "Menjaga kadar tanin ketapang optimal (35%–55%) tanpa khawatir berlebih.", "Auto-Stabil Ketapang 35–55%", 750, 1, "DOS"),
        SoliterItemDef("auto_canister", "Filter Canister Pro UV-C", "Filtrasi biologis + sterilisasi UV-C berkapasitas tinggi untuk seluruh tank.", "+0.14/s Jernih Air · -50% Penularan", 1200, 1, "FLT")
    )

    val TANK_MATES: List<TankMateDef> = listOf(
        TankMateDef("mate_rcs", "Udang Red Cherry (RCS)", "Udang Hias", "Udang merah mungil pembersih sisa pelet & lumut halus di dasar.", "-7% Kotor/ekor · Makan Sisa Pelet", 15, 5, "#EF4444", 0.07f, 0.010f, 0.02f),
        TankMateDef("mate_amano", "Udang Amano", "Udang Hias", "Pengurai lumut & daun ketapang busuk paling rajin di Aquascape.", "-10% Kotor/ekor · +0.02/s Air", 30, 4, "#CBD5E1", 0.10f, 0.020f, 0.02f),
        TankMateDef("mate_nerite", "Keong Tanduk (Nerite)", "Keong Hias", "Menggosok biofilm kaca & batu agar air tetap bening tanpa beranak-pinak.", "-9% Kotor/ekor · Kaca Bersih", 20, 4, "#F59E0B", 0.09f, 0.015f, 0.01f),
        TankMateDef("mate_oto", "Otocinclus Mini", "Ikan Pembersih", "Pembersih daun tanaman yang damai & disukai cupang.", "-11% Kotor/ekor · -4% Stres", 45, 3, "#64748B", 0.11f, 0.022f, 0.04f),
        TankMateDef("mate_cory", "Corydoras Panda", "Ikan Dasar", "Menyapu bersih sisa pakan tenggelam di pasir sebelum membusuk.", "-12% Kotor/ekor · Cepat Bersih Sisa", 55, 3, "#E2E8F0", 0.12f, 0.025f, 0.03f)
    )

    val AQUATIC_PLANTS: List<AquaticPlantDef> = listOf(
        AquaticPlantDef("plant_pistia", "Kiambang (Pistia stratiotes)", "Pistia stratiotes", "Tanaman apung alami tempat menempelnya sarang busa pejantan.", "+45% Sarang Busa · -25% Stres", 15, "#63b84d"),
        AquaticPlantDef("plant_javamoss", "Java Moss (Taxiphyllum)", "Taxiphyllum barbieri", "Biofilter lumut alami penstabil amonia & pelindung burayak menetas.", "-35% Kotor Air · +15% Sehat Burayak", 25, "#2f823f"),
        AquaticPlantDef("plant_anubias", "Anubias Nana (Wood-Mounted)", "Anubias barteri var. nana", "Daun tebal tempat cupang bertengger istirahat dekat permukaan.", "+0.20/s Pulih Stres Bertengger", 35, "#267844"),
        AquaticPlantDef("plant_vallisneria", "Vallisneria Spiralis", "Vallisneria spiralis", "Pita rumput oksigenator terlarut agar napas labirin lebih awet.", "-20% Kuras O2 Labirin", 20, "#48a856")
    )

    val CUSTOMER_PROFILES: List<CustomerProfileDef> = listOf(
        CustomerProfileDef(
            "hobbyist", "Raka", "Raka · Bocil Penghobi", "left", "game/npcs/npc_hobbyist.png",
            0, 42, 0.88f to 1.04f, 2, 0.34f, 0.28f, 0.25f,
            "Wah warnanya cakep banget! Saya tawar segini ya, Bang?",
            "Sip, tambah dikit masih masuk uang jajan! Deal!",
            "Waduh, uang jajan saya pas-pasan nih, Bang...",
            "Asyik! Makasih Bang, saya rawat baik-baik!"
        ) { f, grade, rarity ->
            f.stage == "ADULT" && (rarity == "COMMON" || rarity == "UNCOMMON" || grade == "B" || grade == "A")
        },
        CustomerProfileDef(
            "reseller", "Bang Jaya", "Bang Jaya · Reseller", "right", "game/npcs/npc_reseller.png",
            5, 28, 0.85f to 1.02f, 2, 0.14f, 0.92f, 0.85f,
            "Buat stok toko cabang nih, Bos. Segitu masuk modalnya?",
            "Oke Bos, saya naikkan dikit! Masih bisa muter di pasar!",
            "Wah tipis banget margin jualnya, Bos. Turunin dikit dong!",
            "Mantap! Packing dobel oksigen ya, Bos!"
        ) { f, _, _ -> f.stage == "ADULT" },
        CustomerProfileDef(
            "creator", "Neng Dira", "Neng Dira · Kreator", "left", "game/npcs/npc_creator.png",
            8, 24, 1.04f to 1.24f, 3, 0.24f, 0.65f, 0.72f,
            "Auto masuk konten vlog cupang! Boleh segini kak?",
            "Gas kak! Demi konten estetik, harga naik oke!",
            "Hmm agak kemahalan buat konten harian kak~",
            "Lucu pol! Makasih kak, langsung kubikin video!"
        ) { f, _, rarity ->
            f.colorIntensity >= 78f || rarity != "COMMON" || f.tail in setOf("HALFMOON", "ROSETAIL") ||
                f.speciesId in setOf("splendens_koi_plakat", "splendens_nemo_candy")
        },
        CustomerProfileDef(
            "collector", "Pak Hendra", "Pak Hendra · Kolektor IBCA", "right", "game/npcs/npc_collector.png",
            15, 22, 1.12f to 1.40f, 3, 0.30f, 0.86f, 0.96f,
            "Form ekor dan mentalnya layak panggung kontes IBCA!",
            "Baik, kualitas juara memang sepadan. Saya setuju!",
            "Mohon maaf, tawaran itu melampaui taksiran juri.",
            "Luar biasa! Spesimen hebat untuk akuarium kontes saya."
        ) { f, grade, rarity ->
            rarity in setOf("RARE", "EPIC", "LEGENDARY") || grade in setOf("S", "S+") ||
                f.trophies > 0 || f.tail in setOf("HALFMOON", "CROWNTAIL", "ROSETAIL")
        },
        CustomerProfileDef(
            "geneticist", "Kak Sinta", "Kak Sinta · Pemburu Genetika", "right", "game/npcs/npc_geneticist.png",
            20, 16, 1.16f to 1.56f, 3, 0.34f, 0.78f, 0.90f,
            "Menarik! Pola sisik dan gennya langka untuk riset silangan!",
            "Oke deal! Spesimen genetik ini wajib masuk lab!",
            "Hmm rasio genetiknya belum cukup buat harga segitu.",
            "Terima kasih! Siap dikirim aman pakai kantong oksigen!"
        ) { f, _, rarity ->
            rarity in setOf("EPIC", "LEGENDARY") || f.isFictional || f.isMutantColor || f.isMutantTail ||
                f.speciesId.startsWith("wild_") || f.speciesId.startsWith("alien_")
        }
    )

    fun getSoliterItem(id: String?): SoliterItemDef? = SOLITER_ITEMS.find { it.id == id }

    fun getPlantItem(id: String?): AquaticPlantDef? = AQUATIC_PLANTS.find { it.id == id }

    fun getTankMate(id: String?): TankMateDef? = TANK_MATES.find { it.id == id }

    val RESEARCH_TOPICS: List<ResearchTopicDef> = listOf(
        ResearchTopicDef(
            id = "FEED",
            name = "Riset Nutrisi & Pakan",
            desc = "Formula pakan mikro mempercepat pembesaran burayak & efisiensi nutrisi.",
            levelCosts = listOf(180, 420, 900),
            levelEffects = listOf("+15% Tumbuh Burayak", "+30% Tumbuh Burayak", "+45% Tumbuh Burayak & Hemat Lapar")
        ),
        ResearchTopicDef(
            id = "ENV",
            name = "Riset Ekologi & Bio-Air",
            desc = "Menstabilkan bakteri pengurai di semua tank dan menekan penularan penyakit.",
            levelCosts = listOf(220, 520, 1100),
            levelEffects = listOf("-10% Kotor Air · -12% Penularan", "-20% Kotor Air · -24% Penularan", "-30% Kotor Air · -36% Penularan")
        ),
        ResearchTopicDef(
            id = "PROMO",
            name = "Riset Promosi & Branding Kios",
            desc = "Menarik lebih banyak pembeli ke Etalase dan mendongkrak taksiran nilai.",
            levelCosts = listOf(200, 480, 1000),
            levelEffects = listOf("+12% Pembeli · +4% Harga Kios", "+24% Pembeli · +8% Harga Kios", "+36% Pembeli · +12% Harga Kios")
        ),
        ResearchTopicDef(
            id = "GENETICS",
            name = "Riset Genetika & Pijah",
            desc = "Mempercepat kesiapan sarang busa dan meningkatkan peluang mutasi langka.",
            levelCosts = listOf(260, 600, 1350),
            levelEffects = listOf("+15% Cepat Sarang · +10% Mutasi", "+30% Cepat Sarang · +20% Mutasi", "+45% Cepat Sarang · +30% Mutasi")
        )
    )

    val BLACKMARKET_BOXES: List<BlackmarketBoxDef> = listOf(
        BlackmarketBoxDef(
            id = "bm_street",
            name = "Blindbox Perunggu (Klandestin)",
            tag = "TIER 1",
            price = 350,
            desc = "Peti rahasia tingkat awal berisi burayak acak dengan gen tak terduga.",
            oddsHint = "55% Rare · 36% Epic · 8,5% Legendary · 0,5% Mitos · 22% Mutasi",
            mutationChance = 0.22
        ),
        BlackmarketBoxDef(
            id = "bm_smuggler",
            name = "Blindbox Perak (Sindikat)",
            tag = "TIER 2",
            price = 950,
            desc = "Kontainer sindikat kolektor gelap berpeluang tinggi mencetak galur langka.",
            oddsHint = "22% Rare · 52% Epic · 23,5% Legendary · 2,5% Mitos · 38% Mutasi",
            mutationChance = 0.38
        ),
        BlackmarketBoxDef(
            id = "bm_syndicate",
            name = "Blindbox Emas (Lelang VVIP)",
            tag = "TIER 3",
            price = 2500,
            desc = "Lotere pasar gelap paling mahal dengan peluang burayak Legendary hingga Mitos.",
            oddsHint = "42% Epic · 50% Legendary · 8% Mitos · 60% Mutasi/Fiksi",
            mutationChance = 0.60
        )
    )

    fun getResearchTopic(id: String?): ResearchTopicDef? = RESEARCH_TOPICS.find { it.id == id }

    fun getBlackmarketBox(id: String?): BlackmarketBoxDef? = BLACKMARKET_BOXES.find { it.id == id }

    fun getMythicAuraSummary(mutationId: String?): String? = when (mutationId) {
        "mythic_leviathan" -> "Aura Abyssal: -25% kotor air & -40% penularan di tank ini"
        "mythic_celestial" -> "Aura Celestial: +35% tumbuh burayak & +0.25/s pulih sirip"
        "mythic_obsidian" -> "Aura Kronos: -30% cooldown pijah/kontes & +20% mutasi"
        else -> null
    }

    fun computeEcosystemBonuses(state: GameState?): EcosystemBonuses {
        val items = state?.ownedItems?.toSet() ?: emptySet()
        val plants = state?.ownedPlants?.toSet() ?: emptySet()
        val mates = state?.ownedTankMates ?: emptyMap()
        val rFeed = (state?.researchLevels?.get("FEED") ?: 0).coerceIn(0, 3)
        val rEnv = (state?.researchLevels?.get("ENV") ?: 0).coerceIn(0, 3)
        val rPromo = (state?.researchLevels?.get("PROMO") ?: 0).coerceIn(0, 3)
        val rGen = (state?.researchLevels?.get("GENETICS") ?: 0).coerceIn(0, 3)
        val hasLed = "shop_led_display" in items
        val hasFeeder = "auto_feeder" in items
        val hasCanister = "auto_canister" in items
        val hasDoser = "auto_doser" in items
        val hasSkimmer = "auto_skimmer" in items

        var mateDecayRed = 0f
        var mateCleanSec = 0f
        var mateStressRed = 0f
        for ((mId, qty) in mates) {
            if (qty <= 0) continue
            val def = getTankMate(mId) ?: continue
            mateDecayRed += def.waterDecayReduction * qty
            mateCleanSec += def.waterCleanPerSec * qty
            mateStressRed += def.stressReduction * qty
        }
        val plantWaterMult = if ("plant_javamoss" in plants) 0.65f else 1.0f
        val canisterMult = if (hasCanister) 0.65f else 1.0f
        val skimmerMult = if (hasSkimmer) 0.70f else 1.0f
        val mateWaterMult = (1.0f - mateDecayRed).coerceIn(0.35f, 1.0f)
        val envResearchMult = 1.0f - rEnv * 0.10f
        val diseaseResearchMult = 1.0f - rEnv * 0.12f

        return EcosystemBonuses(
            hasDivider = "soliter_divider" in items,
            hasHeater = "soliter_heater" in items,
            hasLedDisplay = hasLed,
            hasAutoFeeder = hasFeeder,
            hasAutoCanister = hasCanister,
            hasAutoDoser = hasDoser,
            hasAutoSkimmer = hasSkimmer,
            soliterStressMult = if ("soliter_divider" in items) 0.60f else 1.0f,
            finHealPerSec = if ("soliter_heater" in items) 0.35f else 0.0f,
            nestSpeedMult = (if ("soliter_heater" in items) 1.25f else 1.0f) * (if ("plant_pistia" in plants) 1.45f else 1.0f) * (1.0f + rGen * 0.15f),
            waterDecayMult = (plantWaterMult * canisterMult * skimmerMult * mateWaterMult * envResearchMult).coerceAtLeast(0.15f),
            waterCleanPerSec = (if (hasCanister) 0.14f else 0f) + mateCleanSec,
            wasteCleanMult = (if (hasSkimmer) 0.35f else 1.0f) * (1.0f - (mates.values.sum() * 0.05f).coerceAtMost(0.45f)),
            diseaseSpreadMult = (if (hasCanister) 0.50f else 1.0f) * diseaseResearchMult,
            fryHealthBonus = if ("plant_javamoss" in plants) 12 else 0,
            plantStressMult = (if ("plant_pistia" in plants) 0.75f else 1.0f) * (1.0f - mateStressRed).coerceIn(0.65f, 1.0f),
            perchStressHealPerSec = if ("plant_anubias" in plants) 0.20f else 0.0f,
            airDrainMult = if ("plant_vallisneria" in plants) 0.80f else 1.0f,
            shopPriceBonusMult = (if (hasLed) 1.10f else 1.0f) * (1.0f + rPromo * 0.04f),
            collectorChanceBoost = (if (hasLed) 1.55f else 1.0f) * (1.0f + rPromo * 0.10f),
            researchFeedLevel = rFeed,
            researchEnvLevel = rEnv,
            researchPromoLevel = rPromo,
            researchGeneticsLevel = rGen,
            growthBonusMult = 1.0f + rFeed * 0.15f,
            promoSpawnSpeedMult = 1.0f + rPromo * 0.12f,
            geneticsMutationMult = 1.0f + rGen * 0.10f
        )
    }

    fun appraiseFishForCustomer(
        fish: FishEntity,
        profile: CustomerProfileDef,
        state: GameState,
        basePrice: Int,
        grade: String,
        rarity: String,
        bonuses: EcosystemBonuses
    ): AppraisalResult {
        val gradeEval = GradingEngine.evaluateFishGrade(fish)
        val valuation = GradingEngine.getFishValuationBreakdown(fish)
        val strict = profile.inspectStrictness
        val waterQ = state.tanks["sell_tank"]?.waterQuality ?: 90f
        val mem = state.npcMemory[profile.id]

        val isPreferred = profile.preferFn(fish, grade, rarity)
        val finDam = fish.finDamage
        val health = fish.health
        val stress = fish.stress
        val mental = fish.mental
        val colorInt = fish.colorIntensity
        val isWildOrMutant = fish.isFictional || fish.isMutantColor || fish.isMutantTail ||
            fish.speciesId.startsWith("wild_") || fish.speciesId.startsWith("alien_")

        var conditionMult = 1.0f
        var flawNote = ""
        val inspectionTags = mutableListOf<String>()
        val isHobbyist = profile.id == "hobbyist"

        // General health & tank condition checks (hobbyist is far less observant)
        when {
            fish.disease != null && !isHobbyist -> {
                conditionMult -= 0.46f * maxOf(0.80f, strict)
                flawNote = "diseased_fault"
                inspectionTags.add("Sakit!")
            }
            fish.disease != null && isHobbyist -> {
                // Hobbyist barely notices early sickness
                conditionMult -= 0.08f
                inspectionTags.add("Kurang Teliti")
            }
            finDam >= (if (profile.id == "collector") 3f else if (isHobbyist) 18f else 8f) -> {
                val sev = if (profile.id == "collector") 0.22f else 0.16f
                conditionMult -= sev * strict
                flawNote = "fin_damaged"
                inspectionTags.add("Sirip Geripis")
            }
            (health < 65f || stress > 60f) && !isHobbyist -> {
                conditionMult -= 0.15f * strict
                flawNote = "stressed_sick"
                inspectionTags.add("Stres/Lemas")
            }
            grade == "C" && !isHobbyist -> {
                conditionMult -= 0.15f * strict
                flawNote = "grade_c_fault"
                inspectionTags.add("Grade Rendah")
            }
            waterQ < 55f && !isHobbyist -> {
                conditionMult -= 0.12f * strict
                flawNote = "cloudy_tank"
                inspectionTags.add("Air Keruh")
            }
            health >= 90f && mental >= 80f && finDam <= 2f -> {
                conditionMult += if (grade == "S+" || grade == "S") 0.12f else 0.08f
                flawNote = "prime_show"
            }
        }

        val hasRarePattern = fish.pat !in setOf("NORMAL", "SOLID", "")
        val hasShowTail = fish.tail in setOf("HALFMOON", "CROWNTAIL", "ROSETAIL", "OVER_HALFMOON")

        when (profile.id) {
            "collector" -> {
                // IBCA show judge: scrutinizes grade, fin integrity, mental flare, stress, color & trophies
                if (grade == "C" || grade == "B") {
                    conditionMult -= 0.16f
                    if (flawNote.isEmpty()) flawNote = "collector_low_grade"
                    inspectionTags.add("Bukan Standar IBCA")
                }
                if (mental < 65f || stress > 40f) {
                    conditionMult -= 0.12f
                    if (flawNote.isEmpty()) flawNote = "collector_weak_mental"
                    inspectionTags.add("Mental Kurang")
                }
                if (finDam <= 1f && (grade == "S" || grade == "S+") && mental >= 80f && colorInt >= 80f) {
                    conditionMult += 0.14f
                    inspectionTags.add("Siap Kontes")
                }
                if (hasShowTail && finDam <= 2f) {
                    conditionMult += 0.05f
                    inspectionTags.add("Form Ekor Bagus")
                }
            }
            "geneticist" -> {
                // Geneticist: inspects wild/alien lineage, mutations, rare patterns & breeding viability (health >= 70)
                if (health < 70f && fish.disease == null) {
                    conditionMult -= 0.24f
                    if (flawNote.isEmpty()) flawNote = "geneticist_unfit_breed"
                    inspectionTags.add("Tak Layak Pijah")
                }
                if (!isWildOrMutant && !hasRarePattern && rarity == "COMMON") {
                    conditionMult -= 0.18f
                    if (flawNote.isEmpty()) flawNote = "geneticist_common"
                    inspectionTags.add("Gen Umum")
                } else {
                    if (isWildOrMutant) {
                        conditionMult += if (fish.mutationId != null || fish.isFictional) 0.22f else 0.14f
                        inspectionTags.add("Gen Langka")
                    }
                    if (hasRarePattern) {
                        conditionMult += 0.06f
                        inspectionTags.add("Pola Unik")
                    }
                }
            }
            "creator" -> {
                if ((waterQ < 70f || colorInt < 72f) && flawNote.isEmpty()) flawNote = "aesthetic_dull"
                if (waterQ < 70f || colorInt < 72f) {
                    conditionMult -= 0.12f
                    inspectionTags.add("Kurang Estetik")
                }
                if (colorInt >= 82f && waterQ >= 75f) {
                    conditionMult += 0.10f
                    inspectionTags.add("Visual Konten")
                }
            }
            "reseller" -> {
                // Reseller: calculates flip margin, hunger/thinness, fin damage & market trend liquidity
                if (fish.hunger < 45f) {
                    conditionMult -= 0.10f
                    if (flawNote.isEmpty()) flawNote = "reseller_thin"
                    inspectionTags.add("Kurus/Lapar")
                }
                if (grade == "C" || finDam >= 5f) {
                    conditionMult -= 0.14f
                    if (flawNote.isEmpty()) flawNote = "reseller_slow_stock"
                    inspectionTags.add("Susah Laku")
                }
                if (health >= 80f && getMarketTrendDef(state.marketTrend).matchFn(fish, grade, rarity)) {
                    conditionMult += 0.08f
                    inspectionTags.add("Cepat Putar")
                }
            }
            "hobbyist" -> {
                // Bocil Penghobi: easily impressed by color, overlooks low grade/minor flaws, rawan tantrum
                if (colorInt >= 70f) {
                    conditionMult += 0.10f
                    inspectionTags.add("Suka Warna")
                }
                inspectionTags.add("Mudah Dikibuli")
            }
        }

        if (fish.trophies > 0) conditionMult += (fish.trophies * 0.06f).coerceAtMost(0.18f)
        if (bonuses.hasLedDisplay) conditionMult += 0.05f

        val repBonus = 1.0f + state.shopReputation * 0.0016f
        val trustBonus = 1.0f + ((mem?.trust ?: 0) * 0.022f).coerceAtMost(0.16f)
        val matchBoost = if (isPreferred) 1.12f else 0.94f
        val trendDef = getMarketTrendDef(state.marketTrend)
        val trendMatch = trendDef.matchFn(fish, grade, rarity)
        val trendMult = if (trendMatch) trendDef.mult else 1.0f

        val gradeFlexScale = when {
            profile.id == "hobbyist" -> 1.25f // mudah terbujuk naik harga
            profile.id == "reseller" && !trendMatch -> 0.35f // reseller ketat margin jika bukan tren
            grade == "S+" -> 1.22f
            grade == "S" -> 1.05f
            grade == "A" -> 0.80f
            grade == "B" -> 0.48f
            else -> 0.20f
        }
        val (mMin, mMax) = profile.priceMult
        val midMult = (mMin + mMax) * 0.5f
        val ceilingMult = mMax + profile.flexibility * gradeFlexScale * (if (isPreferred || profile.id == "hobbyist") 1.15f else 0.60f)

        val appraisedMid = maxOf(
            15,
            (basePrice * midMult * conditionMult * matchBoost * trendMult * bonuses.shopPriceBonusMult * repBonus).roundToInt()
        )
        val minRoom = maxOf(3, (appraisedMid * 0.06f).roundToInt())
        val rawMaxOffer = (basePrice * ceilingMult * maxOf(0.78f, conditionMult) * matchBoost * trendMult * bonuses.shopPriceBonusMult * repBonus * trustBonus).roundToInt()
        val isEliteOrUnique = grade in setOf("S", "S+") ||
            fish.isFictional ||
            fish.mutationId?.startsWith("mythic_") == true ||
            (fish.isMutantColor && (fish.isMutantTail || fish.isMutantFin))
        val nonEliteCap = when {
            isEliteOrUnique -> Int.MAX_VALUE
            grade == "A" -> 780
            grade == "B" -> 360
            else -> 140
        }
        val maxOfferCap = minOf((basePrice * 2.25f).roundToInt(), nonEliteCap)
        val maxOffer = minOf(
            maxOfferCap,
            maxOf(appraisedMid + minRoom, rawMaxOffer)
        )

        val dealsDone = mem?.dealsDone ?: 0
        return AppraisalResult(
            isPreferred = isPreferred,
            trendMatch = trendMatch,
            trendLabel = if (trendMatch) trendDef.label else "",
            flawNote = flawNote,
            inspectionTags = inspectionTags.distinct(),
            gradeScore = gradeEval.score,
            valuationReasons = valuation.reasons,
            trustLevel = dealsDone / 2,
            dealsDone = dealsDone,
            conditionMult = conditionMult,
            appraisedMid = appraisedMid,
            maxOffer = maxOffer
        )
    }

    fun buildNpcSpeech(phase: String, profile: CustomerProfileDef, cust: ShopCustomer, appraisal: AppraisalResult? = null): String {
        val fishName = cust.fishName.ifEmpty { "cupang ini" }
        val flaw = appraisal?.flawNote ?: cust.flawNote
        val deals = appraisal?.dealsDone ?: cust.dealsDone
        val tLabel = appraisal?.trendLabel ?: cust.trendLabel

        return when (phase) {
            "ARRIVE" -> when {
                flaw == "diseased_fault" -> "Waduh, $fishName lagi terinfeksi penyakit! Saya cuma berani tawar miring ${CurrencyFmt.full(cust.offer)}."
                flaw == "fin_damaged" -> "Corak $fishName bagus, tapi siripnya geripis nih—saya tawar ${CurrencyFmt.full(cust.offer)} dulu."
                flaw == "stressed_sick" -> "$fishName tampak agak lemas/stres di etalase. Saya berani buka di ${CurrencyFmt.full(cust.offer)}."
                flaw == "collector_low_grade" -> "Form $fishName (${cust.grade}) belum masuk standar kontes IBCA, taksiran saya ${CurrencyFmt.full(cust.offer)}."
                flaw == "collector_weak_mental" -> "Mental $fishName kurang ngedok saat dicek juri, saya tawar ${CurrencyFmt.full(cust.offer)} dulu."
                flaw == "geneticist_unfit_breed" -> "Kondisi fisik $fishName kurang fit untuk lab pijahan! Saya buka ${CurrencyFmt.full(cust.offer)}."
                flaw == "geneticist_common" -> "Genetika $fishName masih garis umum, bukan target riset. Saya tawar ${CurrencyFmt.full(cust.offer)}."
                flaw == "reseller_thin" -> "$fishName kelihatan kurang makan/kurus nih, Bos. Masuk modal saya di ${CurrencyFmt.full(cust.offer)}."
                flaw == "reseller_slow_stock" -> "Stok $fishName ini agak lama muternya di pasar, Bos. Saya buka ${CurrencyFmt.full(cust.offer)}."
                flaw == "grade_c_fault" -> "Spesimen $fishName masih Grade C (skor ${cust.gradeScore}), jadi taksiran saya ${CurrencyFmt.full(cust.offer)} dulu ya."
                flaw == "aesthetic_dull" -> "Warna $fishName atau airnya kurang bening nih buat konten—saya buka ${CurrencyFmt.full(cust.offer)} dulu ya~"
                flaw == "cloudy_tank" -> "Air etalasenya agak keruh ya? $fishName sementara saya taksir ${CurrencyFmt.full(cust.offer)}."
                tLabel.isNotEmpty() -> "Pas banget lagi $tLabel! $fishName (Grade ${cust.grade}) saya buka tawar ${CurrencyFmt.full(cust.offer)}!"
                deals >= 2 -> "Ketemu lagi Bos! Karena langganan, $fishName (${cust.grade}) ini langsung saya tawar ${CurrencyFmt.full(cust.offer)}!"
                flaw == "prime_show" && cust.isPreferred -> "Wah $fishName (Grade ${cust.grade}) prima banget & pas incaran saya! Gimana ${CurrencyFmt.full(cust.offer)}?"
                else -> profile.greetLine
            }
            "COUNTER" -> "Waduh mepet banget! Maksimal di kantong saya mentok ${CurrencyFmt.full(cust.offer)} nih, deal?"
            "REJECT" -> if (flaw in setOf("diseased_fault", "fin_damaged", "stressed_sick", "collector_low_grade", "collector_weak_mental", "geneticist_unfit_breed", "reseller_slow_stock")) {
                "Dengan catatan kondisi $fishName sekarang, harga segitu ketinggian sih."
            } else {
                profile.rejectLine
            }
            "TANTRUM" -> "HUWAA!! Penjualnya pelit & nipu!! Nanti aku bilangin ke temen-temen jangan beli di sini!!"
            "SCAM_CAUGHT" -> "Hei! $fishName ini ternyata sakit pas dicek dekat! Batal beli, reputasi kios bisa turun begini!"
            "WALKOUT" -> "Belum jodoh sama $fishName, saya cari ke kios sebelah dulu ya!"
            "PACK" -> profile.packLine
            else -> profile.agreeLine
        }
    }
}
