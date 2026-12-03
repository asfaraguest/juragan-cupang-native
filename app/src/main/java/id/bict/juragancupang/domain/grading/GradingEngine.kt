package id.bict.juragancupang.domain.grading

import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.model.CurrencyFmt
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.GeneticQuality
import id.bict.juragancupang.domain.model.LabelValue
import id.bict.juragancupang.domain.model.SpeciesDef
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.random.Random

data class GradeTierDef(
    val id: String,
    val rank: Int,
    val minScore: Int,
    val label: String,
    val colorHex: String,
    val priceMult: Float,
    val desc: String
)

data class ContestTierDef(
    val id: String,
    val label: String,
    val desc: String,
    val minGrade: String,
    val minScore: Int,
    val maxFinDamage: Float,
    val minHealth: Float,
    val maxStress: Float,
    val cooldownSec: Float,
    val stressCost: Float,
    val xpWin: Int,
    val winThreshold: Int,
    val fee: Int,
    val reward: Int
)

data class IbcPillars(
    val form: Float,
    val finnage: Float,
    val color: Float,
    val deportment: Float
)

data class GradeEvaluation(
    val grade: String,
    val score: Int,
    val gradeDef: GradeTierDef,
    val pillars: IbcPillars,
    val faults: List<String>,
    val dqReasons: List<String>,
    val contestEligible: Boolean,
    val potentialAdultGrade: String,
    val potentialAdultScore: Int,
    val geneticQuality: GeneticQuality
)

data class ContestEligibilityResult(
    val eligible: Boolean,
    val tier: ContestTierDef,
    val evalRes: GradeEvaluation,
    val reasons: List<String>
)

data class ValuationBreakdown(
    val finalPrice: Int,
    val speciesBase: Int,
    val rarityId: String,
    val rarityLabel: String,
    val rarityMult: Float,
    val grade: String,
    val gradeLabel: String,
    val score: Int,
    val gradeMult: Float,
    val scorePrecisionMult: Float,
    val mutMult: Float,
    val ageMult: Float,
    val trophyBonus: Int,
    val reasons: List<LabelValue>,
    val evalRes: GradeEvaluation?
)

data class WildQualityRoll(
    val geneticQuality: GeneticQuality,
    val initColorIntensity: Int,
    val initMental: Int,
    val initFinDamage: Int
)

data class BreedingQualityRoll(
    val geneticQuality: GeneticQuality,
    val initColorIntensity: Int,
    val initMental: Int,
    val inheritanceNote: String
)

data class GradeInheritancePrediction(
    val mode: String,
    val maleGrade: String,
    val femaleGrade: String,
    val expectedRange: String,
    val label: String
)

data class ContestDivisionDef(val id: String, val label: String)

data class OpponentDifficultyDef(
    val id: String,
    val label: String,
    val weightByTier: Map<String, Double>,
    val scoreRange: Map<String, Pair<Double, Double>>,
    val flavor: String
)

data class ContestEntry(
    val id: String,
    val isPlayer: Boolean,
    val name: String,
    val speciesId: String,
    val handler: String,
    val difficulty: String,
    val difficultyLabel: String,
    val flavor: String,
    val score: Float,
    val grade: String,
    val pillars: IbcPillars
)

data class ContestHeatResult(
    val tier: ContestTierDef,
    val division: ContestDivisionDef,
    val evalRes: GradeEvaluation,
    val playerScore: Float,
    val topScore: Float,
    val rank: Int,
    val win: Boolean,
    val runnerUp: Boolean,
    val toughestDifficulty: String,
    val toughestDifficultyLabel: String,
    val contestants: List<ContestEntry>,
    val opponents: List<ContestEntry>,
    val judgeNote: String
)

object GradingEngine {

    val GRADE_ORDER = listOf("C", "B", "A", "S", "S+")

    val GRADE_TIERS: Map<String, GradeTierDef> = linkedMapOf(
        "C" to GradeTierDef("C", 0, 0, "Pet / Fault Grade", "#64748b", 0.48f, "Belum layak kontes (burayak di bawah ukuran IBC atau terdapat cacat/stres serius)."),
        "B" to GradeTierDef("B", 1, 58, "Standard Grade", "#16a34a", 0.72f, "Standar hobi & siap turun di Kontes Lokal; latih cermin dan pakan hidup untuk naik ke A."),
        "A" to GradeTierDef("A", 2, 74, "Superior / Breeder", "#2563eb", 1.00f, "Unggul untuk Kejuaraan Nasional IBCA & indukan pemuliaan dengan keturunan konsisten."),
        "S" to GradeTierDef("S", 3, 86, "Show Quality", "#7c3aed", 1.65f, "Kualitas panggung internasional & Grand Champion Dunia; membutuhkan seleksi galur indukan & perawatan prima."),
        "S+" to GradeTierDef("S+", 4, 94, "Grand Champion", "#d97706", 2.35f, "Puncak standar IBC: simetri sirip penuh, pigmen & guanin murni dari seleksi multi-generasi, serta flare sempurna.")
    )

    val CONTEST_TIERS: Map<String, ContestTierDef> = linkedMapOf(
        "LOKAL" to ContestTierDef("LOKAL", "Kelas LOKAL", "Kompetisi Komunitas Daerah", "B", 58, 24f, 50f, 75f, 50f, 10f, 40, 60, 50, 180),
        "NASIONAL" to ContestTierDef("NASIONAL", "Kelas NASIONAL", "Kejuaraan Nasional IBCA", "A", 74, 14f, 65f, 60f, 75f, 12f, 70, 76, 100, 450),
        "DUNIA" to ContestTierDef("DUNIA", "Kelas DUNIA", "World Grand Champion IBCA", "S", 86, 7f, 80f, 45f, 100f, 15f, 120, 88, 200, 1500)
    )

    val DEFAULT_GENETIC_QUALITY = GeneticQuality()

    fun formatGeneticOrigin(gq: GeneticQuality): String {
        val base = when {
            gq.source == "WILD_CATCH" -> when (gq.inheritanceMode) {
                "WILD_ROUGH" -> "Alam Liar (Kasar)"
                "WILD_STANDARD" -> "Alam Liar (Standar)"
                "WILD_PRIME" -> "Alam Liar (Unggul)"
                "WILD_ALPHA" -> "Alam Liar (Alfa)"
                else -> "Alam Liar"
            }
            gq.source == "SHOP" || gq.inheritanceMode == "SHOP_UNGROOMED" -> "Toko (Bibit Mentah)"
            gq.inheritanceMode == "CONSISTENT_CHAMPION" -> "Galur Champion"
            gq.inheritanceMode == "CONSISTENT_ELITE" -> "Galur Selektif"
            gq.inheritanceMode == "MODERATE_VARIANCE" -> "Galur Menengah"
            gq.inheritanceMode == "HIGH_VARIANCE" -> "Galur Acak"
            gq.inheritanceMode == "STANDARD" -> "Galur Standar"
            else -> "Galur Pilihan"
        }
        val parents = gq.parentGrades
        return if (!parents.isNullOrEmpty() && gq.source == "BREEDING") {
            "$base (${parents.joinToString(" × ")})"
        } else base
    }

    fun getGradeRank(gradeId: String?): Int = GRADE_TIERS[gradeId]?.rank ?: 0

    fun getGradeDef(gradeId: String?): GradeTierDef = GRADE_TIERS[gradeId] ?: GRADE_TIERS.getValue("C")

    private fun clamp(v: Float, lo: Float, hi: Float): Float = v.coerceIn(lo, hi)

    private fun scoreToGrade(score: Float): String = when {
        score >= GRADE_TIERS.getValue("S+").minScore -> "S+"
        score >= GRADE_TIERS.getValue("S").minScore -> "S"
        score >= GRADE_TIERS.getValue("A").minScore -> "A"
        score >= GRADE_TIERS.getValue("B").minScore -> "B"
        else -> "C"
    }

    private fun computeRawEvaluation(fish: FishEntity, sp: SpeciesDef, gq: GeneticQuality): GradeEvaluation {
        val genome = fish.genome?.takeIf { it.bl.size >= 2 }
        val stage = fish.stage.ifEmpty { "ADULT" }
        val health = fish.health
        val stress = fish.stress
        val colorIntensity = fish.colorIntensity
        val mental = fish.mental
        val finDamage = fish.finDamage
        val iridVal = fish.iridOverride ?: sp.irid
        val tDef = SpeciesCatalog.TAILS[fish.tail] ?: SpeciesCatalog.TAILS.getValue("HALFMOON")
        val isWild = sp.group.startsWith("WILD")

        // Pillar 1: Form (0..25)
        val maturityPts = when (stage) {
            "FRY" -> 3.5f
            "JUVENILE" -> 7.8f
            else -> 12.0f
        }
        val slend = sp.slenderness
        val proportionIdeal = if (isWild) {
            if (slend >= 1.10f) 4.2f else 3.4f
        } else {
            if (slend in 0.85f..1.08f) 4.3f else 3.6f
        }
        val vitalityPts = (clamp(health, 0f, 100f) / 100f) * 4.6f
        val formPts = clamp(maturityPts + proportionIdeal + vitalityPts + gq.formPotential, 0f, 25f)

        // Pillar 2: Finnage (0..25)
        val wildAuthenticity = if (isWild && (fish.tail == "ROUNDTAIL" || fish.tail == "SPADETAIL")) 2.8f else 0f
        val archPts = (tDef.contestBonus / 29f) * 8.2f + (tDef.spread / 1.40f) * 2.8f + wildAuthenticity
        val damageFault = finDamage * 0.85f + fish.finScar * 0.45f
        val clampFault = (stress - 45f).coerceAtLeast(0f) * 0.16f
        val finPts = clamp(10.8f + archPts + gq.finPotential - damageFault - clampFault, 0f, 25f)

        // Pillar 3: Color (0..25)
        val pigPts = (clamp(colorIntensity, 0f, 100f) / 100f) * 12.6f
        val guaninPts = clamp(iridVal, 0f, 1f) * 5.0f
        var geneticPurity = 0f
        if (genome != null) {
            geneticPurity += if (genome.bl[0] == genome.bl[1]) 1.3f else 0.5f
            if ((genome.melanin[0] == "ca" && genome.melanin[1] == "ca") ||
                (genome.pigment[0] == "nr" && genome.pigment[1] == "nr")
            ) {
                geneticPurity += 0.8f
            }
            if (genome.mb != 0) geneticPurity += 0.7f
        } else {
            geneticPurity += 0.5f
        }
        if (fish.isMutantColor || fish.isMutantTail || fish.isMutantFin) geneticPurity += 0.9f
        if (fish.isFictional) geneticPurity += 1.4f
        val colorPts = clamp(pigPts + guaninPts + geneticPurity.coerceAtMost(4.6f) + gq.colorPotential, 0f, 25f)

        // Pillar 4: Deportment (0..25)
        val flarePts = (clamp(mental, 0f, 100f) / 100f) * 15.0f
        val calmPts = (clamp(100f - stress, 0f, 100f) / 100f) * 6.0f
        val deportPts = clamp(flarePts + calmPts + gq.deportPotential, 0f, 25f)

        val rawScore = formPts + finPts + colorPts + deportPts

        val dqReasons = mutableListOf<String>()
        val faults = mutableListOf<String>()
        if (fish.disease != null) {
            dqReasons.add("Terinfeksi penyakit (${fish.disease}) — karantina & obati di Soliter dulu")
        }
        if (stage == "FRY") {
            dqReasons.add("Masih Burayak (< 1.5 inci standar panjang minimum IBC)")
        } else if (stage == "JUVENILE") {
            dqReasons.add("Masih Remaja (Juvenile) — tumbuhkan dulu ke fase Dewasa sebelum kontes")
        }
        if (finDamage >= 25f) {
            dqReasons.add("Kerusakan sirip berat (${finDamage.roundToInt()}%) — obati Ekstrak Ketapang dulu")
        } else if (finDamage >= 5f) {
            faults.add("Tepi sirip sedikit geripis (-${String.format("%.1f", finDamage * 0.85f)} poin Finnage)")
        }
        if (health < 50f) {
            dqReasons.add("Kondisi kesehatan kritis (${health.roundToInt()}%) — gagal uji kebugaran apung")
        } else if (health < 75f) {
            faults.add("Vitalitas tubuh belum prima — berikan pakan favorit bernutrisi")
        }
        if (stress > 75f) {
            dqReasons.add("Stres terlalu tinggi (${stress.roundToInt()}%) — sirip menguncup & menolak flare")
        } else if (stress > 45f) {
            faults.add("Ikan agak tegang sehingga bukaan sirip belum maksimal")
        }
        if ((stage == "ADULT" || stage == "SENIOR") && mental < 65f) {
            faults.add("Deportment/mental flare masih rendah — gunakan Latih Cermin")
        }
        if (colorIntensity < 75f) {
            faults.add("Saturasi warna kromatofora belum pekat — beri pakan Jentik/Cacing")
        }
        if (gq.formPotential + gq.finPotential <= -5f) {
            faults.add("Potensi anatomi/simetri genetik bawaan memiliki cacat ringan")
        }

        var finalScore = rawScore
        when {
            stage == "FRY" -> finalScore = finalScore.coerceAtMost(52f)
            stage == "JUVENILE" -> finalScore = finalScore.coerceAtMost(57f)
            fish.disease != null || finDamage >= 25f || health < 50f -> finalScore = finalScore.coerceAtMost(54f)
            stress > 75f -> finalScore = finalScore.coerceAtMost(57f)
        }

        val rounded = clamp(finalScore, 0f, 100f).roundToInt()
        val grade = scoreToGrade(rounded.toFloat())
        val round1 = { v: Float -> (v * 10f).roundToInt() / 10f }

        return GradeEvaluation(
            grade = grade,
            score = rounded,
            gradeDef = getGradeDef(grade),
            pillars = IbcPillars(round1(formPts), round1(finPts), round1(colorPts), round1(deportPts)),
            faults = faults,
            dqReasons = dqReasons,
            contestEligible = dqReasons.isEmpty() && getGradeRank(grade) >= 1,
            potentialAdultGrade = grade,
            potentialAdultScore = rounded,
            geneticQuality = gq
        )
    }

    fun evaluateFishGrade(fish: FishEntity?): GradeEvaluation {
        if (fish == null) {
            return GradeEvaluation(
                grade = "C",
                score = 0,
                gradeDef = GRADE_TIERS.getValue("C"),
                pillars = IbcPillars(0f, 0f, 0f, 0f),
                faults = listOf("Tidak ada ikan terpilih"),
                dqReasons = listOf("Spesimen kosong"),
                contestEligible = false,
                potentialAdultGrade = "C",
                potentialAdultScore = 0,
                geneticQuality = DEFAULT_GENETIC_QUALITY
            )
        }
        val sp = SpeciesCatalog.getSpecies(fish.speciesId)
        val gq = fish.geneticQuality
        val current = computeRawEvaluation(fish, sp, gq)
        var potGrade = current.grade
        var potScore = current.score
        if (fish.stage == "FRY" || fish.stage == "JUVENILE") {
            val adultSim = fish.copy(
                stage = "ADULT",
                health = maxOf(94f, fish.health),
                stress = minOf(10f, fish.stress),
                finDamage = 0f,
                colorIntensity = maxOf(92f, fish.colorIntensity),
                mental = maxOf(88f, fish.mental)
            )
            val adultEval = computeRawEvaluation(adultSim, sp, gq)
            potGrade = adultEval.grade
            potScore = adultEval.score
        }
        return current.copy(potentialAdultGrade = potGrade, potentialAdultScore = potScore)
    }

    fun checkContestEligibility(fish: FishEntity, tierId: String = "LOKAL"): ContestEligibilityResult {
        val tier = CONTEST_TIERS[tierId] ?: CONTEST_TIERS.getValue("LOKAL")
        val evalRes = evaluateFishGrade(fish)
        val reasons = evalRes.dqReasons.toMutableList()

        if (fish.contestCooldown > 0f) {
            reasons.add("Ikan butuh istirahat pasca kontes (${ceil(fish.contestCooldown).toInt()} dtk)")
        }
        if (getGradeRank(evalRes.grade) < getGradeRank(tier.minGrade)) {
            reasons.add("Butuh minimal Grade ${tier.minGrade} (skor ${tier.minScore}+); ikan ini Grade ${evalRes.grade} (${evalRes.score})")
        }
        if (fish.finDamage > tier.maxFinDamage && evalRes.dqReasons.none { "sirip" in it }) {
            reasons.add("Kerusakan sirip terlalu tinggi (maks ${tier.maxFinDamage.toInt()}% untuk ${tier.label})")
        }
        if (fish.health < tier.minHealth && evalRes.dqReasons.none { "kesehatan" in it }) {
            reasons.add("Kesehatan harus >= ${tier.minHealth.toInt()}% untuk ${tier.label}")
        }
        if (fish.stress > tier.maxStress && evalRes.dqReasons.none { "Stres" in it }) {
            reasons.add("Stres terlalu tinggi (maks ${tier.maxStress.toInt()}% untuk ${tier.label})")
        }

        return ContestEligibilityResult(reasons.isEmpty(), tier, evalRes, reasons)
    }

    fun getFishValuationBreakdown(fish: FishEntity?): ValuationBreakdown {
        if (fish == null) {
            return ValuationBreakdown(
                finalPrice = 45, speciesBase = 0, rarityId = "COMMON", rarityLabel = "Umum",
                rarityMult = 1f, grade = "C", gradeLabel = GRADE_TIERS.getValue("C").label,
                score = 0, gradeMult = 0.65f, scorePrecisionMult = 1f, mutMult = 1f,
                ageMult = 1f, trophyBonus = 0, reasons = emptyList(), evalRes = null
            )
        }
        val sp = SpeciesCatalog.getSpecies(fish.speciesId)
        val evalRes = evaluateFishGrade(fish)
        val grade = evalRes.grade
        val gradeDef = evalRes.gradeDef
        val rarityId = SpeciesCatalog.computeFishRarity(fish)
        val rarDef = SpeciesCatalog.getRarityDef(rarityId)

        val speciesBase = (sp.price * 0.52f).roundToInt()
        val baseSpRarMult = maxOf(1f, SpeciesCatalog.getRarityDef(sp.rarity).priceMult)
        val rarityMult = ((maxOf(1f, rarDef.priceMult / baseSpRarMult)) * 100f).roundToInt() / 100f
        val gradeMult = gradeDef.priceMult
        val scorePrecisionMult = ((0.96f + (evalRes.score / 100f) * 0.09f) * 1000f).roundToInt() / 1000f
        val mutMult = when {
            fish.isFictional -> 1.25f
            fish.isMutantColor && (fish.isMutantTail || fish.isMutantFin) -> 1.18f
            fish.isMutantColor || fish.isMutantTail || fish.isMutantFin -> 1.10f
            else -> 1.0f
        }
        val ageMult = when (fish.stage) {
            "FRY" -> 0.25f
            "JUVENILE" -> 0.60f
            "SENIOR" -> 0.90f
            else -> 1.0f
        }
        val genMult = 1.0f + ((fish.generation - 1).coerceIn(0, 4) * 0.05f)
        val effTrophies = fish.trophies.coerceAtMost(3)
        val trophyBonus = effTrophies * 35

        val rawComputed = speciesBase * rarityMult * gradeMult * scorePrecisionMult * mutMult * ageMult * genMult + trophyBonus
        val isEliteOrUnique = grade in setOf("S", "S+") ||
            fish.isFictional ||
            fish.mutationId?.startsWith("mythic_") == true ||
            (fish.isMutantColor && (fish.isMutantTail || fish.isMutantFin))
        val nonEliteCap = when {
            isEliteOrUnique -> Int.MAX_VALUE
            grade == "A" -> 620
            grade == "B" -> 300
            else -> 120
        }
        val finalPrice = minOf(nonEliteCap, maxOf(18, rawComputed.roundToInt()))

        val reasons = mutableListOf(
            LabelValue("Basis Spesies (${sp.name})", CurrencyFmt.full(speciesBase)),
            if (rarityMult > 1f) {
                LabelValue("Evolusi Rarity Mutasi (${rarDef.label})", "×${String.format("%.2f", rarityMult)}")
            } else {
                LabelValue("Kelangkaan Katalog (${rarDef.label} · dlm basis)", "×1.00")
            },
            LabelValue("Grade IBC $grade (${evalRes.score}/100 · ${gradeDef.label})", "×${String.format("%.2f", gradeMult)}")
        )
        if (mutMult > 1f) {
            reasons.add(LabelValue(if (fish.isFictional) "Temuan Fiksi Ilmiah" else "Mutasi Genetika", "×${String.format("%.2f", mutMult)}"))
        }
        if (genMult > 1f) {
            reasons.add(LabelValue("Silsilah Pemuliaan (F${fish.generation})", "×${String.format("%.2f", genMult)}"))
        }
        when (fish.stage) {
            "FRY" -> reasons.add(LabelValue("Usia Burayak (Belum Dewasa)", "×${String.format("%.2f", ageMult)}"))
            "JUVENILE" -> reasons.add(LabelValue("Usia Remaja / Pembesaran", "×${String.format("%.2f", ageMult)}"))
            "SENIOR" -> reasons.add(LabelValue("Usia Senior Veteran (Pensiun Pijah)", "×${String.format("%.2f", ageMult)}"))
        }
        if (trophyBonus > 0) {
            val capTxt = if (fish.trophies > 3) " (maks 3/${fish.trophies})" else ""
            reasons.add(LabelValue("Prestasi Piala IBCA$capTxt", "+${CurrencyFmt.full(trophyBonus)}"))
        }
        if (evalRes.dqReasons.isNotEmpty()) {
            reasons.add(LabelValue("Catatan Fault: ${evalRes.dqReasons[0]}", "Diskon Grade C"))
        }

        return ValuationBreakdown(
            finalPrice = finalPrice,
            speciesBase = speciesBase,
            rarityId = rarityId,
            rarityLabel = rarDef.label,
            rarityMult = rarityMult,
            grade = grade,
            gradeLabel = gradeDef.label,
            score = evalRes.score,
            gradeMult = gradeMult,
            scorePrecisionMult = scorePrecisionMult,
            mutMult = mutMult,
            ageMult = ageMult,
            trophyBonus = trophyBonus,
            reasons = reasons,
            evalRes = evalRes
        )
    }

    fun rollWildCatchQuality(rng: () -> Double = { Random.nextDouble() }): WildQualityRoll {
        val r = rng()
        val round1 = { v: Double -> (v * 10.0).roundToInt() / 10f }
        return when {
            r < 0.34 -> WildQualityRoll(
                GeneticQuality("WILD_CATCH", round1(-4.5 + rng() * 2.5), round1(-4.5 + rng() * 2.5), round1(-3.0 + rng() * 2.0), round1(-3.0 + rng() * 2.0), null, "WILD_ROUGH"),
                (54.0 + rng() * 14.0).roundToInt(), (22.0 + rng() * 16.0).roundToInt(), (5.0 + rng() * 8.0).roundToInt()
            )
            r < 0.80 -> WildQualityRoll(
                GeneticQuality("WILD_CATCH", round1(-1.0 + rng() * 2.5), round1(-1.0 + rng() * 2.5), round1(-0.5 + rng() * 2.0), round1(-1.0 + rng() * 2.0), null, "WILD_STANDARD"),
                (70.0 + rng() * 12.0).roundToInt(), (36.0 + rng() * 20.0).roundToInt(), (rng() * 4.0).roundToInt()
            )
            r < 0.98 -> WildQualityRoll(
                GeneticQuality("WILD_CATCH", round1(1.5 + rng() * 2.2), round1(1.5 + rng() * 2.2), round1(1.2 + rng() * 2.0), round1(1.0 + rng() * 1.8), null, "WILD_PRIME"),
                (82.0 + rng() * 9.0).roundToInt(), (58.0 + rng() * 16.0).roundToInt(), (rng() * 2.0).roundToInt()
            )
            else -> WildQualityRoll(
                GeneticQuality("WILD_CATCH", round1(4.0 + rng() * 2.2), round1(4.0 + rng() * 2.2), round1(3.4 + rng() * 2.0), round1(2.8 + rng() * 1.6), null, "WILD_ALPHA"),
                (92.0 + rng() * 6.0).roundToInt(), (82.0 + rng() * 10.0).roundToInt(), 0
            )
        }
    }

    fun predictGradeInheritance(male: FishEntity, female: FishEntity): GradeInheritancePrediction {
        val mEval = evaluateFishGrade(male)
        val fEval = evaluateFishGrade(female)
        val minRank = minOf(getGradeRank(mEval.grade), getGradeRank(fEval.grade))
        return when {
            minRank >= 3 -> GradeInheritancePrediction("CONSISTENT_CHAMPION", mEval.grade, fEval.grade, "S – S+", "Galur Champion (${mEval.grade} × ${fEval.grade}): Konsisten S s/d berpeluang S+")
            minRank >= 2 -> GradeInheritancePrediction("CONSISTENT_ELITE", mEval.grade, fEval.grade, "A – S+", "Galur Selektif (${mEval.grade} × ${fEval.grade}): Konsisten Grade A+ & peluang meningkat")
            minRank == 1 -> GradeInheritancePrediction("MODERATE_VARIANCE", mEval.grade, fEval.grade, "B – A (Acak Terbatas)", "Galur Menengah (${mEval.grade} × ${fEval.grade}): Bervariasi C/B hingga A")
            else -> GradeInheritancePrediction("RANDOM_POOR", mEval.grade, fEval.grade, "C – A (Acak Lebar)", "Indukan Kurang Selektif (${mEval.grade} × ${fEval.grade}): Hasil Grade anakan acak")
        }
    }

    fun rollBreedingQuality(
        male: FishEntity,
        female: FishEntity,
        tankQuality: Float = 90f,
        ketapang: Float = 45f,
        useCatalyst: Boolean = false,
        rng: () -> Double = { Random.nextDouble() }
    ): BreedingQualityRoll {
        val mEval = evaluateFishGrade(male)
        val fEval = evaluateFishGrade(female)
        val mGq = male.geneticQuality
        val fGq = female.geneticQuality
        val pred = predictGradeInheritance(male, female)

        val avgForm = (mGq.formPotential + fGq.formPotential) * 0.5
        val avgFin = (mGq.finPotential + fGq.finPotential) * 0.5
        val avgColor = (mGq.colorPotential + fGq.colorPotential) * 0.5
        val avgDeport = (mGq.deportPotential + fGq.deportPotential) * 0.5

        val envBonus = (if (tankQuality >= 85f) 0.6 else 0.0) + (if (ketapang >= 40f) 0.5 else 0.0) + (if (useCatalyst) 1.4 else 0.0)

        val formPotential: Double
        val finPotential: Double
        val colorPotential: Double
        val deportPotential: Double
        val initColorIntensity: Int
        val initMental: Int

        if (pred.mode == "CONSISTENT_CHAMPION" || pred.mode == "CONSISTENT_ELITE") {
            val minRank = minOf(getGradeRank(mEval.grade), getGradeRank(fEval.grade))
            val eliteBase = if (minRank >= 3) 2.6 else 1.1
            val stepUpChance = if (minRank >= 3) 0.42 else 0.28
            val transgressive = if (rng() < stepUpChance + (if (useCatalyst) 0.16 else 0.0)) 1.1 + rng() * 1.9 else 0.1 + rng() * 0.9

            formPotential = maxOf(if (minRank >= 3) 3.8 else 1.7, avgForm + eliteBase * 0.34 + transgressive * 0.34 + envBonus * 0.22)
            finPotential = maxOf(if (minRank >= 3) 3.8 else 1.7, avgFin + eliteBase * 0.34 + transgressive * 0.38 + envBonus * 0.22)
            colorPotential = maxOf(if (minRank >= 3) 3.2 else 1.5, avgColor + eliteBase * 0.30 + transgressive * 0.30 + envBonus * 0.18)
            deportPotential = maxOf(if (minRank >= 3) 2.6 else 1.2, avgDeport + eliteBase * 0.26 + transgressive * 0.26 + envBonus * 0.14)

            initColorIntensity = ((if (minRank >= 3) 88.0 else 80.0) + rng() * 10.0).roundToInt()
            initMental = ((if (minRank >= 3) 76.0 else 64.0) + rng() * 16.0).roundToInt()
        } else if (pred.mode == "MODERATE_VARIANCE") {
            formPotential = avgForm + (rng() - 0.52) * 6.5 + envBonus * 0.12
            finPotential = avgFin + (rng() - 0.52) * 6.5 + envBonus * 0.12
            colorPotential = avgColor + (rng() - 0.50) * 5.0
            deportPotential = avgDeport + (rng() - 0.50) * 4.5
            initColorIntensity = (66.0 + rng() * 22.0).roundToInt()
            initMental = (40.0 + rng() * 34.0).roundToInt()
        } else {
            val bothPoor = maxOf(getGradeRank(mEval.grade), getGradeRank(fEval.grade)) == 0
            val meanShift = if (bothPoor) -2.6 else -1.2
            formPotential = avgForm * 0.5 + meanShift + (rng() - 0.5) * 11.0
            finPotential = avgFin * 0.5 + meanShift + (rng() - 0.5) * 11.0
            colorPotential = avgColor * 0.5 + meanShift * 0.7 + (rng() - 0.5) * 8.5
            deportPotential = avgDeport * 0.5 + meanShift * 0.5 + (rng() - 0.5) * 7.5
            initColorIntensity = (56.0 + rng() * 38.0).roundToInt()
            initMental = (28.0 + rng() * 58.0).roundToInt()
        }

        val r1 = { v: Double, lo: Double, hi: Double -> (v.coerceIn(lo, hi) * 10.0).roundToInt() / 10f }
        return BreedingQualityRoll(
            geneticQuality = GeneticQuality(
                source = "BREEDING",
                formPotential = r1(formPotential, -6.0, 7.5),
                finPotential = r1(finPotential, -6.0, 7.5),
                colorPotential = r1(colorPotential, -5.0, 6.5),
                deportPotential = r1(deportPotential, -4.0, 5.0),
                parentGrades = listOf(mEval.grade, fEval.grade),
                inheritanceMode = pred.mode
            ),
            initColorIntensity = initColorIntensity,
            initMental = initMental,
            inheritanceNote = pred.label
        )
    }

    val CONTEST_DIVISIONS = mapOf(
        "LONGFIN_HM" to ContestDivisionDef("LONGFIN_HM", "Divisi Halfmoon & Long-Fin"),
        "PLAKAT" to ContestDivisionDef("PLAKAT", "Divisi Plakat HMPK"),
        "CROWNTAIL" to ContestDivisionDef("CROWNTAIL", "Divisi Crowntail & Halfsun"),
        "CLASSIC_VEIL" to ContestDivisionDef("CLASSIC_VEIL", "Divisi Veiltail & Super Delta"),
        "WILD_ALIEN" to ContestDivisionDef("WILD_ALIEN", "Divisi Wild Betta & Alien")
    )

    val OPPONENT_DIFFICULTIES = linkedMapOf(
        "EASY" to OpponentDifficultyDef(
            "EASY", "Mudah Sekali",
            mapOf("LOKAL" to 0.28, "NASIONAL" to 0.24, "DUNIA" to 0.20),
            mapOf("LOKAL" to (48.0 to 57.0), "NASIONAL" to (64.0 to 72.0), "DUNIA" to (76.0 to 83.0)),
            "Kurang optimal flare saat di-card"
        ),
        "NORMAL" to OpponentDifficultyDef(
            "NORMAL", "Seimbang",
            mapOf("LOKAL" to 0.42, "NASIONAL" to 0.42, "DUNIA" to 0.40),
            mapOf("LOKAL" to (59.0 to 69.0), "NASIONAL" to (74.0 to 81.0), "DUNIA" to (85.0 to 90.0)),
            "Spesimen standar kelas lomba"
        ),
        "HARD" to OpponentDifficultyDef(
            "HARD", "Sulit",
            mapOf("LOKAL" to 0.20, "NASIONAL" to 0.22, "DUNIA" to 0.25),
            mapOf("LOKAL" to (70.0 to 77.0), "NASIONAL" to (82.0 to 87.0), "DUNIA" to (91.0 to 94.0)),
            "Gacoan kolektor berpengalaman"
        ),
        "EXTREME" to OpponentDifficultyDef(
            "EXTREME", "Sangat Sulit",
            mapOf("LOKAL" to 0.10, "NASIONAL" to 0.12, "DUNIA" to 0.15),
            mapOf("LOKAL" to (78.0 to 84.0), "NASIONAL" to (88.0 to 93.0), "DUNIA" to (95.0 to 98.0)),
            "Kuda hitam / Juara bertahan panggung!"
        )
    )

    private val OPPONENT_HANDLERS_BY_TIER = mapOf(
        "LOKAL" to listOf("Mas Raka (Bekasi)", "Mbak Nia (Depok)", "Bang Dedi (Bogor)", "Kios Sari Jaya", "Studio Taufik", "Bro Kevin (Malang)"),
        "NASIONAL" to listOf("Farm Hendra IBCA", "Galeri Bintang Sby", "Nusantara Betta Club", "Bandung Royal Line", "Jatim Show Stable", "Om Wahyu (Solo)"),
        "DUNIA" to listOf("Bangkok Prime Lab", "Singapore Grand Line", "KL Show House", "Jakarta World Team", "Osaka Betta Studio", "Manila Master Farm")
    )

    fun getContestDivision(fish: FishEntity): ContestDivisionDef {
        val sp = SpeciesCatalog.getSpecies(fish.speciesId)
        val tail = fish.tail.ifEmpty { sp.tail }
        return resolveDivision(tail, sp.group)
    }

    fun getContestDivision(sp: SpeciesDef): ContestDivisionDef = resolveDivision(sp.tail, sp.group)

    private fun resolveDivision(tail: String, group: String): ContestDivisionDef = when {
        group.startsWith("WILD") || group == "HYBRID_ALIEN" || tail == "ROUNDTAIL" || tail == "SPADETAIL" ->
            CONTEST_DIVISIONS.getValue("WILD_ALIEN")
        tail == "PLAKAT" -> CONTEST_DIVISIONS.getValue("PLAKAT")
        tail == "CROWNTAIL" || tail == "HALFSUN" -> CONTEST_DIVISIONS.getValue("CROWNTAIL")
        tail == "VEILTAIL" || tail == "DELTA" -> CONTEST_DIVISIONS.getValue("CLASSIC_VEIL")
        else -> CONTEST_DIVISIONS.getValue("LONGFIN_HM")
    }

    private fun splitScoreIntoPillars(totalScore: Float, rng: () -> Double): IbcPillars {
        val w = doubleArrayOf(0.26 + rng() * 0.04, 0.26 + rng() * 0.04, 0.24 + rng() * 0.04, 0.24 + rng() * 0.04)
        val wSum = w.sum()
        val cp = { v: Double -> ((v.coerceIn(5.0, 25.0)) * 10.0).roundToInt() / 10f }
        return IbcPillars(
            cp((totalScore * w[0]) / wSum),
            cp((totalScore * w[1]) / wSum),
            cp((totalScore * w[2]) / wSum),
            cp((totalScore * w[3]) / wSum)
        )
    }

    private fun rollOpponentDifficulty(tierKey: String, rng: () -> Double): OpponentDifficultyDef {
        var roll = rng()
        for (k in listOf("EASY", "NORMAL", "HARD", "EXTREME")) {
            val d = OPPONENT_DIFFICULTIES.getValue(k)
            roll -= (d.weightByTier[tierKey] ?: 0.25)
            if (roll <= 0) return d
        }
        return OPPONENT_DIFFICULTIES.getValue("NORMAL")
    }

    fun generateContestOpponents(fish: FishEntity, tierId: String = "LOKAL", rng: () -> Double = { Random.nextDouble() }): List<ContestEntry> {
        val tierKey = if (tierId in CONTEST_TIERS) tierId else "LOKAL"
        val division = getContestDivision(fish)
        val matching = SpeciesCatalog.SPECIES_LIST.filter { getContestDivision(it).id == division.id }
        val pool = matching.ifEmpty { SpeciesCatalog.SPECIES_LIST }
        val handlers = (OPPONENT_HANDLERS_BY_TIER[tierKey] ?: OPPONENT_HANDLERS_BY_TIER.getValue("LOKAL")).toMutableList()

        return (0 until 3).map { i ->
            val sp = pool[(rng() * pool.size).toInt().coerceIn(0, pool.lastIndex)]
            val handler = if (handlers.isNotEmpty()) {
                handlers.removeAt((rng() * handlers.size).toInt().coerceIn(0, handlers.lastIndex))
            } else "Kontestan #${i + 1}"
            val diff = rollOpponentDifficulty(tierKey, rng)
            val (lo, hi) = diff.scoreRange.getValue(tierKey)
            val score = ((lo + rng() * (hi - lo)) * 10.0).roundToInt() / 10f
            ContestEntry(
                id = "opp_${tierKey}_$i",
                isPlayer = false,
                name = sp.name,
                speciesId = sp.id,
                handler = handler,
                difficulty = diff.id,
                difficultyLabel = diff.label,
                flavor = diff.flavor,
                score = score,
                grade = scoreToGrade(score),
                pillars = splitScoreIntoPillars(score, rng)
            )
        }
    }

    private val RARITY_SHOW_POISE = mapOf(
        "COMMON" to 0.0f, "UNCOMMON" to 0.4f, "RARE" to 0.9f, "EPIC" to 1.5f, "LEGENDARY" to 2.2f, "MYTHIC" to 3.0f
    )

    fun evaluateContestHeat(fish: FishEntity, tierId: String = "LOKAL", rng: () -> Double = { Random.nextDouble() }): ContestHeatResult {
        val tierKey = if (tierId in CONTEST_TIERS) tierId else "LOKAL"
        val tier = CONTEST_TIERS.getValue(tierKey)
        val division = getContestDivision(fish)
        val evalRes = evaluateFishGrade(fish)
        val rarityId = SpeciesCatalog.computeFishRarity(fish)
        val rarPoise = RARITY_SHOW_POISE[rarityId] ?: 0f

        val stageFitness = when {
            fish.health >= 85f && fish.stress <= 20f && fish.hunger >= 60f -> 1.5f
            fish.hunger < 35f || fish.stress > 45f -> -2.2f
            else -> 0.3f
        }
        val trophyComposure = (fish.trophies * 0.4f).coerceAtMost(1.6f)
        val jitterSpan = when {
            fish.mental >= 85f -> 2.2
            fish.mental >= 65f -> 3.4
            else -> 4.6
        }
        val stageJitter = ((rng() - 0.5) * jitterSpan).toFloat()

        val playerScore = (clamp(evalRes.score + stageFitness + rarPoise + trophyComposure + stageJitter, 0f, 100f) * 10f).roundToInt() / 10f
        val playerEntry = ContestEntry(
            id = fish.id,
            isPlayer = true,
            name = fish.name,
            speciesId = fish.speciesId,
            handler = "Studio Kamu",
            difficulty = "PLAYER",
            difficultyLabel = "Ikanmu",
            flavor = "Pilar IBC (${evalRes.grade})",
            score = playerScore,
            grade = evalRes.grade,
            pillars = evalRes.pillars
        )

        val opponents = generateContestOpponents(fish, tierKey, rng)
        val contestants = (listOf(playerEntry) + opponents).sortedWith(
            compareByDescending<ContestEntry> { it.score }.thenByDescending { it.pillars.deportment }
        )

        val rank = contestants.indexOfFirst { it.isPlayer } + 1
        val winner = contestants.first()
        val win = rank == 1
        val runnerUp = rank == 2

        val diffRanks = mapOf("EASY" to 0, "NORMAL" to 1, "HARD" to 2, "EXTREME" to 3)
        val toughestOpp = opponents.maxByOrNull { diffRanks[it.difficulty] ?: 0 } ?: opponents.first()

        val judgeNote = if (win) {
            val leadPillar = if (evalRes.pillars.finnage >= evalRes.pillars.form) "simetri sirip" else "proporsi anatomi"
            "Tampil dominan di ${division.label}! Juri mengunggulkan kestabilan flare & $leadPillar melawan ${toughestOpp.handler} (${toughestOpp.difficultyLabel})."
        } else {
            val gaps = listOf(
                "Form" to (winner.pillars.form - evalRes.pillars.form),
                "Finnage" to (winner.pillars.finnage - evalRes.pillars.finnage),
                "Warna" to (winner.pillars.color - evalRes.pillars.color),
                "Deportment/Flare" to (winner.pillars.deportment - evalRes.pillars.deportment)
            ).sortedByDescending { it.second }
            "Juara meja diraih ${winner.name} (${winner.handler} · ${winner.difficultyLabel}) dengan skor ${winner.score}. Selisih terbesar ada pada pilar ${gaps.first().first}."
        }

        return ContestHeatResult(
            tier = tier,
            division = division,
            evalRes = evalRes,
            playerScore = playerScore,
            topScore = winner.score,
            rank = rank,
            win = win,
            runnerUp = runnerUp,
            toughestDifficulty = toughestOpp.difficulty,
            toughestDifficultyLabel = toughestOpp.difficultyLabel,
            contestants = contestants,
            opponents = opponents,
            judgeNote = judgeNote
        )
    }
}
