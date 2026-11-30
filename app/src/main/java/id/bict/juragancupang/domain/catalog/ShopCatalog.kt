package id.bict.juragancupang.domain.catalog

import id.bict.juragancupang.domain.grading.GradingEngine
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
    val soliterStressMult: Float,
    val finHealPerSec: Float,
    val nestSpeedMult: Float,
    val waterDecayMult: Float,
    val fryHealthBonus: Int,
    val plantStressMult: Float,
    val perchStressHealPerSec: Float,
    val airDrainMult: Float,
    val shopPriceBonusMult: Float,
    val collectorChanceBoost: Float
)

data class AppraisalResult(
    val isPreferred: Boolean,
    val trendMatch: Boolean,
    val trendLabel: String,
    val flawNote: String,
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
        MedicineItemDef("med_acriflavine", "Acriflavine Cair", "ACR", 40, listOf("FIN_ROT"), "Antiseptik sirip untuk menghentikan Busuk Sirip (Fin Rot) & regenerasi sirip."),
        MedicineItemDef("med_methylene", "Methylene Blue", "MBL", 55, listOf("ICH"), "Obat biru anti-parasit pembasmi White Spot (Ich) di kulit & insang."),
        MedicineItemDef("med_velvet", "Kapsul Anti-Velvet", "VLV", 85, listOf("VELVET"), "Formula tembaga ringan penghancur parasit Velvet / Bintik Emas."),
        MedicineItemDef("med_antibiotic", "Antibiotik Spektrum", "ABX", 130, listOf("FIN_ROT", "ICH", "VELVET", "DROPSY"), "Terapi intensif penyembuh Dropsy serta seluruh penyakit lain + kebal 240 dtk.")
    )

    fun getDiseaseDef(id: String?): DiseaseDef? = if (id != null) DISEASE_DEFS[id] else null

    fun getMedicineItem(id: String?): MedicineItemDef? = MEDICINE_ITEMS.find { it.id == id }

    val SOLITER_ITEMS: List<SoliterItemDef> = listOf(
        SoliterItemDef("soliter_rack_expand", "Ekspansi Rak Soliter (+2 Slot)", "Menambah 2 toples kaca baru di Rak Soliter (maks. 12 slot total).", "+2 Kapasitas Soliter", 280, 3, "RAK"),
        SoliterItemDef("soliter_divider", "Sekat Akrilik Anti-Agresif", "Sekat buram di antara toples soliter menjaga ikan tetap tenang.", "-40% Stres Soliter", 220, 1, "SKT"),
        SoliterItemDef("soliter_heater", "Mini Heater Presisi 27.5°C", "Menjaga suhu hangat stabil agar sirip pulih cepat & cepat siap pijah.", "+0.35/s Pulih Sirip · +25% Pijah", 320, 1, "HTR"),
        SoliterItemDef("shop_led_display", "Lampu LED Show & Branding", "Sorot warna ikan makin berkilau di Etalase, menarik Kolektor & menaikkan tawaran.", "+10% Harga Nego & Peluang Sultan", 420, 1, "LED")
    )

    val AQUATIC_PLANTS: List<AquaticPlantDef> = listOf(
        AquaticPlantDef("plant_pistia", "Kiambang (Pistia stratiotes)", "Pistia stratiotes", "Tanaman apung alami tempat menempelnya sarang busa pejantan.", "+45% Sarang Busa · -25% Stres", 150, "#63b84d"),
        AquaticPlantDef("plant_javamoss", "Java Moss (Taxiphyllum)", "Taxiphyllum barbieri", "Biofilter lumut alami penstabil amonia & pelindung burayak menetas.", "-35% Kotor Air · +15% Sehat Burayak", 190, "#2f823f"),
        AquaticPlantDef("plant_anubias", "Anubias Nana (Wood-Mounted)", "Anubias barteri var. nana", "Daun tebal tempat cupang bertengger istirahat dekat permukaan.", "+0.20/s Pulih Stres Bertengger", 240, "#267844"),
        AquaticPlantDef("plant_vallisneria", "Vallisneria Spiralis", "Vallisneria spiralis", "Pita rumput oksigenator terlarut agar napas labirin lebih awet.", "-20% Kuras O2 Labirin", 210, "#48a856")
    )

    val CUSTOMER_PROFILES: List<CustomerProfileDef> = listOf(
        CustomerProfileDef(
            "hobbyist", "Raka", "Raka · Bocil Penghobi", "left", "game/npcs/npc_hobbyist.png",
            0, 42, 0.88f to 1.03f, 2, 0.12f, 0.45f, 0.45f,
            "Wah warnanya cakep banget! Saya tawar segini ya, Bang?",
            "Sip, tambah dikit masih masuk uang jajan! Deal!",
            "Waduh, uang jajan saya pas-pasan nih, Bang...",
            "Asyik! Makasih Bang, saya rawat baik-baik!"
        ) { f, grade, rarity ->
            f.stage == "ADULT" && (rarity == "COMMON" || rarity == "UNCOMMON" || grade == "B" || grade == "A")
        },
        CustomerProfileDef(
            "reseller", "Bang Jaya", "Bang Jaya · Reseller", "right", "game/npcs/npc_reseller.png",
            5, 28, 0.85f to 1.02f, 2, 0.16f, 0.90f, 0.78f,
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
            20, 16, 1.16f to 1.56f, 3, 0.34f, 0.76f, 0.84f,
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

    fun computeEcosystemBonuses(state: GameState?): EcosystemBonuses {
        val items = state?.ownedItems?.toSet() ?: emptySet()
        val plants = state?.ownedPlants?.toSet() ?: emptySet()
        val hasLed = "shop_led_display" in items
        return EcosystemBonuses(
            hasDivider = "soliter_divider" in items,
            hasHeater = "soliter_heater" in items,
            hasLedDisplay = hasLed,
            soliterStressMult = if ("soliter_divider" in items) 0.60f else 1.0f,
            finHealPerSec = if ("soliter_heater" in items) 0.35f else 0.0f,
            nestSpeedMult = (if ("soliter_heater" in items) 1.25f else 1.0f) * (if ("plant_pistia" in plants) 1.45f else 1.0f),
            waterDecayMult = if ("plant_javamoss" in plants) 0.65f else 1.0f,
            fryHealthBonus = if ("plant_javamoss" in plants) 12 else 0,
            plantStressMult = if ("plant_pistia" in plants) 0.75f else 1.0f,
            perchStressHealPerSec = if ("plant_anubias" in plants) 0.20f else 0.0f,
            airDrainMult = if ("plant_vallisneria" in plants) 0.80f else 1.0f,
            shopPriceBonusMult = if (hasLed) 1.10f else 1.0f,
            collectorChanceBoost = if (hasLed) 1.55f else 1.0f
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

        when {
            fish.disease != null -> {
                conditionMult -= 0.44f * maxOf(0.75f, strict)
                flawNote = "diseased_fault"
            }
            finDam >= 10f -> {
                conditionMult -= 0.16f * strict
                flawNote = "fin_damaged"
            }
            health < 65f || stress > 60f -> {
                conditionMult -= 0.14f * strict
                flawNote = "stressed_sick"
            }
            grade == "C" -> {
                conditionMult -= 0.14f * strict
                flawNote = "grade_c_fault"
            }
            waterQ < 55f -> {
                conditionMult -= 0.10f * strict
                flawNote = "cloudy_tank"
            }
            health >= 90f && mental >= 80f && finDam <= 2f -> {
                conditionMult += if (grade == "S+" || grade == "S") 0.12f else 0.08f
                flawNote = "prime_show"
            }
        }

        when (profile.id) {
            "collector" -> {
                if (grade == "C" || grade == "B") conditionMult -= 0.14f
                if ((grade == "S" || grade == "S+") && mental >= 75f && finDam <= 2f) conditionMult += 0.10f
            }
            "geneticist" -> {
                if (!isWildOrMutant && rarity == "COMMON") conditionMult -= 0.10f
                if (isWildOrMutant) conditionMult += 0.12f
            }
            "creator" -> {
                if ((waterQ < 68f || colorInt < 70f) && flawNote.isEmpty()) flawNote = "aesthetic_dull"
                if (waterQ < 68f || colorInt < 70f) conditionMult -= 0.10f
                if (colorInt >= 84f && waterQ >= 78f) conditionMult += 0.08f
            }
            "reseller" -> {
                if (grade == "C" || finDam >= 8f) conditionMult -= 0.12f
            }
            "hobbyist" -> {
                if (grade == "S+" || rarity == "LEGENDARY") conditionMult -= 0.12f
            }
        }

        if (fish.trophies > 0) conditionMult += (fish.trophies * 0.06f).coerceAtMost(0.18f)
        if (bonuses.hasLedDisplay) conditionMult += 0.05f

        val repBonus = 1.0f + state.shopReputation * 0.0022f
        val trustBonus = 1.0f + ((mem?.trust ?: 0) * 0.025f).coerceAtMost(0.18f)
        val matchBoost = if (isPreferred) 1.12f else 0.94f
        val trendDef = getMarketTrendDef(state.marketTrend)
        val trendMatch = trendDef.matchFn(fish, grade, rarity)
        val trendMult = if (trendMatch) trendDef.mult else 1.0f

        val gradeFlexScale = when (grade) {
            "S+" -> 1.22f
            "S" -> 1.05f
            "A" -> 0.80f
            "B" -> 0.48f
            else -> 0.20f
        }
        val minRoom = when (grade) {
            "C" -> 4
            "B" -> 7
            else -> 12
        }

        val (mMin, mMax) = profile.priceMult
        val midMult = (mMin + mMax) * 0.5f
        val ceilingMult = mMax + profile.flexibility * gradeFlexScale * (if (isPreferred) 1.15f else 0.60f)

        val appraisedMid = maxOf(
            35,
            (basePrice * midMult * conditionMult * matchBoost * trendMult * bonuses.shopPriceBonusMult * repBonus).roundToInt()
        )
        val maxOffer = maxOf(
            appraisedMid + minRoom,
            (basePrice * ceilingMult * maxOf(0.78f, conditionMult) * matchBoost * trendMult * bonuses.shopPriceBonusMult * repBonus * trustBonus).roundToInt()
        )

        val dealsDone = mem?.dealsDone ?: 0
        return AppraisalResult(
            isPreferred = isPreferred,
            trendMatch = trendMatch,
            trendLabel = if (trendMatch) trendDef.label else "",
            flawNote = flawNote,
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
                flaw == "diseased_fault" -> "Waduh, $fishName lagi terinfeksi penyakit! Saya cuma berani tawar miring ${cust.offer} Koin."
                flaw == "fin_damaged" -> "Corak $fishName bagus, tapi siripnya agak geripis nih—saya tawar ${cust.offer} Koin dulu."
                flaw == "stressed_sick" -> "$fishName tampak agak lemas/stres di etalase. Saya berani buka di ${cust.offer} Koin."
                flaw == "grade_c_fault" -> "Spesimen $fishName masih Grade C (skor ${cust.gradeScore}), jadi taksiran saya ${cust.offer} Koin dulu ya."
                flaw == "aesthetic_dull" -> "Warna $fishName atau airnya kurang bening nih buat konten—saya buka ${cust.offer} Koin dulu ya~"
                flaw == "cloudy_tank" -> "Air etalasenya agak keruh ya? $fishName sementara saya taksir ${cust.offer} Koin."
                tLabel.isNotEmpty() -> "Pas banget lagi $tLabel! $fishName (Grade ${cust.grade}) saya buka tawar ${cust.offer} Koin!"
                deals >= 2 -> "Ketemu lagi Bos! Karena langganan, $fishName (${cust.grade}) ini langsung saya tawar ${cust.offer} Koin!"
                flaw == "prime_show" && cust.isPreferred -> "Wah $fishName (Grade ${cust.grade}) prima banget & pas incaran saya! Gimana ${cust.offer} Koin?"
                else -> profile.greetLine
            }
            "COUNTER" -> "Waduh mepet banget! Maksimal di kantong saya mentok ${cust.offer} Koin nih, deal?"
            "REJECT" -> if (flaw in setOf("diseased_fault", "fin_damaged", "stressed_sick")) {
                "Dengan kondisi $fishName sekarang, harga segitu ketinggian sih."
            } else {
                profile.rejectLine
            }
            "WALKOUT" -> "Belum jodoh sama $fishName, saya cari ke kios sebelah dulu ya!"
            "PACK" -> profile.packLine
            else -> profile.agreeLine
        }
    }
}
