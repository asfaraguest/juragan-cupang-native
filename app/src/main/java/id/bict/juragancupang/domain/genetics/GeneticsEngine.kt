package id.bict.juragancupang.domain.genetics

import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.grading.GradeInheritancePrediction
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.model.BettaGenome
import id.bict.juragancupang.domain.model.ColorDef
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.GeneticQuality
import id.bict.juragancupang.domain.model.SpeciesDef
import id.bict.juragancupang.domain.model.TailDef
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class FictionalVariantDef(
    val id: String,
    val name: String,
    val sci: String,
    val origin: String,
    val baseSpriteId: String,
    val tail: String,
    val pri: String,
    val sec: String,
    val pat: String,
    val irid: Float,
    val bodyScale: Float,
    val price: Int,
    val recipeHint: String,
    val scienceNote: String,
    val pec: String = "NORMAL",
    val isMythic: Boolean = false,
    val elementId: String = ""
)

data class OffspringPrediction(
    val compatibilityLabel: String,
    val isBioLabCross: Boolean,
    val isWildDomestic: Boolean,
    val pTurq: Int,
    val pRoyal: Int,
    val pSteel: Int,
    val pCrown: Int,
    val pHalfsun: Int,
    val pDoubletail: Int,
    val pDumbo: Int,
    val mutPct: Int,
    val fictionalChance: Double,
    val fictionalPct: Double,
    val maxPotentialRarity: String,
    val potentialFictionals: List<FictionalVariantDef>,
    val gradeInheritance: GradeInheritancePrediction,
    val potentialMythics: List<FictionalVariantDef> = emptyList(),
    val mythicChance: Double = 0.0,
    val mythicPct: Double = 0.0,
    val mythicBlockerHint: String? = null,
    val nextGeneration: Int = 2
)

data class BredOffspringSpec(
    val speciesId: String,
    val baseRarity: String,
    val name: String,
    val tail: String,
    val pec: String,
    val pri: String,
    val sec: String,
    val pat: String,
    val genome: BettaGenome,
    val geneticQuality: GeneticQuality,
    val colorIntensity: Float,
    val mental: Float,
    val mutationId: String?,
    val isFictional: Boolean,
    val isMutantColor: Boolean,
    val isMutantTail: Boolean,
    val isMutantFin: Boolean,
    val inbreedingRisk: Boolean,
    val scienceNote: String,
    val irid: Float,
    val heterosisHealth: Float,
    val isMythic: Boolean = false,
    val generation: Int = 1
)

object GeneticsEngine {

    val MUTANT_TAIL_DEFS: Map<String, TailDef> = linkedMapOf(
        "LYRETAIL" to TailDef("LYRETAIL", "Ekor Lir Sabit (Mutasi)", 25, 1.28f, true),
        "SERAPHIM_CROWN" to TailDef("SERAPHIM_CROWN", "Seraphim Renda Mahkota (Mutasi)", 28, 1.36f, true),
        "TRILOBATA" to TailDef("TRILOBATA", "Trilobata zic1/zic4 (Mutasi)", 27, 1.34f, true),
        "PLUME_RIBBON" to TailDef("PLUME_RIBBON", "Pita Sutra Hiper-kcnj15 (Mutasi)", 24, 1.32f, true),
        "FEATHER_OVERHM" to TailDef("FEATHER_OVERHM", "Over-Halfmoon Renda 220° (Mutasi)", 29, 1.40f, true),
        "SPADE_DRAGONSPIKE" to TailDef("SPADE_DRAGONSPIKE", "Tombak Naga Wild-Serit (Mutasi)", 26, 1.24f, true),
        "ROYAL_CRESCENT_COMB" to TailDef("ROYAL_CRESCENT_COMB", "Sisir Sabit Mahkota (Mutasi)", 25, 1.28f, true)
    )

    val MUTANT_COLOR_DEFS: Map<String, ColorDef> = linkedMapOf(
        "PRISM_NACRE" to ColorDef("PRISM_NACRE", "Nacre Prisma Guanin", "#7eeae0", intArrayOf(126, 234, 224), true),
        "AMETHYST_IRID" to ColorDef("AMETHYST_IRID", "Lembayung Ametis", "#8c47e8", intArrayOf(140, 71, 232), true),
        "OBSIDIAN_AURORA" to ColorDef("OBSIDIAN_AURORA", "Obsidian Aurora", "#143d48", intArrayOf(20, 61, 72), true),
        "CELLOPHANE_OPAL" to ColorDef("CELLOPHANE_OPAL", "Selofan Opal Kaca", "#dceef2", intArrayOf(220, 238, 242), true),
        "SOLAR_AMBER" to ColorDef("SOLAR_AMBER", "Amber Xantofil", "#ff981a", intArrayOf(255, 152, 26), true),
        "BIOLUM_CYAN" to ColorDef("BIOLUM_CYAN", "Sian Kristal Dalam", "#1ee8ff", intArrayOf(30, 232, 255), true),
        "COPPER_GALAXY" to ColorDef("COPPER_GALAXY", "Galaksi Tembaga Kosmik", "#b87344", intArrayOf(184, 115, 68), true),
        "ROSE_PASTEL_OPAL" to ColorDef("ROSE_PASTEL_OPAL", "Opal Sakura Pastelis", "#f497b8", intArrayOf(244, 151, 184), true),
        "VIPER_TOXIC_LIME" to ColorDef("VIPER_TOXIC_LIME", "Klorofil Neon Smaragdina", "#3be87a", intArrayOf(59, 232, 122), true),
        "IMPERIAL_GOLD_FOIL" to ColorDef("IMPERIAL_GOLD_FOIL", "Emas Foil 24K Guanin", "#facc15", intArrayOf(250, 204, 21), true)
    )

    val FICTIONAL_VARIANTS: List<FictionalVariantDef> = listOf(
        FictionalVariantDef(
            id = "fictional_seraphim",
            name = "Betta Seraphim Nacre",
            sci = "B. splendens var. seraphim (Fiksi)",
            origin = "Bio-Seleksi OHM × Crowntail × Doubletail",
            baseSpriteId = "splendens_rosetail",
            tail = "SERAPHIM_CROWN",
            pri = "PRISM_NACRE",
            sec = "PLATINUM_WHITE",
            pat = "BUTTERFLY",
            irid = 0.98f,
            bodyScale = 1.04f,
            price = 1150,
            recipeHint = "Silangkan sirip panjang (Halfmoon/Rosetail) dengan Crowntail/Halfsun atau pembawa alel dt.",
            scienceNote = "Sinergi ekspresi berlebih kcnj15 (percabangan 32-ray), semi-dominansi Ct, dan penumpukan kristal guanin Bragg (Nacre)."
        ),
        FictionalVariantDef(
            id = "fictional_phantom",
            name = "Betta Selofan Hantu",
            sci = "B. splendens var. hyalina (Fiksi)",
            origin = "Mutasi Resesif Ganda ca/ca + nr/nr",
            baseSpriteId = "splendens_dumbo",
            tail = "HALFMOON",
            pri = "CELLOPHANE_OPAL",
            sec = "PRISM_NACRE",
            pat = "BUTTERFLY",
            irid = 0.94f,
            bodyScale = 0.98f,
            price = 980,
            recipeHint = "Silangkan varian Platinum/Koi/Nemo/Gold yang membawa alel Cambodian (ca) dan Non-Red (nr).",
            scienceNote = "Mutasi resesif ganda jalur slc2a15b (Cambodian) dan blokade eritrofora (nr/nr) membuat tubuh tembus kaca berkilau opal."
        ),
        FictionalVariantDef(
            id = "fictional_chimera",
            name = "Betta Mosaik Chimera",
            sci = "B. splendens Mb^X Transposon (Fiksi)",
            origin = "Aktivasi Transposon Ganda Lini Koi/Marble",
            baseSpriteId = "splendens_koi_plakat",
            tail = "PLAKAT",
            pri = "AMETHYST_IRID",
            sec = "SOLAR_AMBER",
            pat = "KOI",
            irid = 0.92f,
            bodyScale = 1.02f,
            price = 1050,
            recipeHint = "Silangkan dua indukan lini Marble/Koi/Nemo/Avatar/Samurai (transposon Mb aktif).",
            scienceNote = "Eksisi-insersi transposon Marble (Mb) secara somatik memicu ekspresi mosaik ametis dan xantofora amber."
        ),
        FictionalVariantDef(
            id = "fictional_aurora",
            name = "Betta Abyssal Aurora",
            sci = "B. splendens × mahachaiensis var. aurora (Fiksi)",
            origin = "Introgresi Kompleks Rawa Gelap + Melano",
            baseSpriteId = "alien_emerald",
            tail = "LYRETAIL",
            pri = "OBSIDIAN_AURORA",
            sec = "BIOLUM_CYAN",
            pat = "ALIEN_WEB",
            irid = 0.99f,
            bodyScale = 1.05f,
            price = 1050,
            recipeHint = "Silangkan Wild Bubble (Mahachaiensis/Smaragdina/Persephone) dengan Domestic Melano/Avatar/Alien.",
            scienceNote = "Introgresi sub-spesies air hitam (heterosis) memadukan melanofora pekat (M/M) dengan jarak kisi iridofora sian terang."
        ),
        FictionalVariantDef(
            id = "fictional_trilobata",
            name = "Betta Phoenix Trilobata",
            sci = "B. splendens dt^3 (zic1/zic4) (Fiksi)",
            origin = "Mutasi Duplikasi Kaudal Garis Doubletail",
            baseSpriteId = "splendens_doubletail",
            tail = "TRILOBATA",
            pri = "SOLAR_AMBER",
            sec = "AMETHYST_IRID",
            pat = "BUTTERFLY",
            irid = 0.95f,
            bodyScale = 1.00f,
            price = 1150,
            recipeHint = "Silangkan indukan Doubletail atau pembawa alel dt dengan Gold/Copper/Nemo (dibantu Katalis Lab).",
            scienceNote = "Mutasi penguat ko-enhancer zic1/zic4 menduplikasi sumbu ekor ke-3 membentuk tiga lobus simetris berlapis xantofil."
        ),
        FictionalVariantDef(
            id = "fictional_valkyrie",
            name = "Betta Valkyrie Pita",
            sci = "B. imbellis × splendens kcnj15+ (Fiksi)",
            origin = "Hibrida Imbellis × Long-Fin Sutra",
            baseSpriteId = "splendens_veiltail",
            tail = "PLUME_RIBBON",
            pri = "BIOLUM_CYAN",
            sec = "RED",
            pat = "CRESCENT_RIM",
            irid = 0.96f,
            bodyScale = 0.98f,
            price = 950,
            recipeHint = "Silangkan Betta imbellis / Siamorientalis dengan Veiltail / Halfmoon / Delta.",
            scienceNote = "Hibridisasi sub-kompleks fertil memadukan margin merah sabit B. imbellis dengan pemanjangan ekstrem lokus kcnj15."
        )
    )

    val FICTIONAL_BY_ID: Map<String, FictionalVariantDef> = FICTIONAL_VARIANTS.associateBy { it.id }

    val MYTHIC_VARIANTS: List<FictionalVariantDef> = listOf(
        FictionalVariantDef(
            id = "mythic_leviathan",
            name = "Betta Leviathan Abyssal",
            sci = "B. × leviathan (Mitos · Armor Abyssal)",
            origin = "Breeding Legendary F4+ × Introgresi Wild/Alien",
            baseSpriteId = "alien_emerald",
            tail = "FEATHER_OVERHM",
            pri = "OBSIDIAN_AURORA",
            sec = "BIOLUM_CYAN",
            pat = "ALIEN_WEB",
            irid = 1.00f,
            bodyScale = 1.16f,
            price = 2200,
            recipeHint = "Silangkan 2 Indukan Legendary F3+ (Grade S & S+) dengan garis Wild/Alien (air >=90%, ketapang 35–65%).",
            scienceNote = "Sisik zirah guanin-obsidian berlapis baja memancarkan aura petir & arus palung samudra.",
            isMythic = true,
            elementId = "ABYSSAL"
        ),
        FictionalVariantDef(
            id = "mythic_celestial",
            name = "Betta Seraphim Celestial",
            sci = "B. × caelestis (Mitos · Armor Surgawi)",
            origin = "Breeding Legendary F4+ × Galur Dumbo/Doubletail",
            baseSpriteId = "splendens_rosetail",
            tail = "SERAPHIM_CROWN",
            pri = "PRISM_NACRE",
            sec = "IMPERIAL_GOLD_FOIL",
            pat = "BUTTERFLY",
            irid = 1.00f,
            bodyScale = 1.10f,
            price = 2400,
            recipeHint = "Silangkan 2 Indukan Legendary F3+ (Grade S & S+) pembawa gen Dumbo (pe) atau Doubletail (dt).",
            scienceNote = "Pelat zirah nacre-emas berukir menyalurkan aura cahaya aether di tepi mahkota Seraphim.",
            pec = "DUMBO_EAR",
            isMythic = true,
            elementId = "CELESTIAL"
        ),
        FictionalVariantDef(
            id = "mythic_chronos",
            name = "Betta Naga Kronos",
            sci = "B. × draco-chronos (Mitos · Armor Naga)",
            origin = "Breeding Legendary F4+ × Transposon Ganda Marble",
            baseSpriteId = "splendens_giant",
            tail = "SPADE_DRAGONSPIKE",
            pri = "AMETHYST_IRID",
            sec = "SOLAR_AMBER",
            pat = "SAMURAI",
            irid = 1.00f,
            bodyScale = 1.24f,
            price = 2600,
            recipeHint = "Silangkan 2 Indukan Legendary F3+ (Grade S & S+) dengan kedua induk membawa transposon Marble/Samurai/Avatar.",
            scienceNote = "Zirah naga ametis-emas bermutasi dengan kobaran aura api waktu di sirip tombaknya.",
            isMythic = true,
            elementId = "CHRONOS"
        )
    )

    val MYTHIC_BY_ID: Map<String, FictionalVariantDef> = MYTHIC_VARIANTS.associateBy { it.id }
    val ALL_SPECIAL_BY_ID: Map<String, FictionalVariantDef> = FICTIONAL_BY_ID + MYTHIC_BY_ID

    private val SPLENDENS_COMPLEX_IDS = setOf(
        "wild_splendens", "wild_imbellis", "wild_smaragdina", "wild_mahachaiensis",
        "wild_stiktos", "wild_siamorientalis", "alien_emerald", "alien_royal", "alien_mahachai_cobalt"
    )

    fun getTaxonomicComplex(species: SpeciesDef?): String {
        if (species == null) return "DOMESTIC"
        if (species.group == "DOMESTIC_SHOW" || species.group == "HYBRID_ALIEN" || species.id in SPLENDENS_COMPLEX_IDS) {
            return "SPLENDENS_COMPLEX"
        }
        if (species.group == "WILD_BUBBLE") return "COCCINA_BELLICA"
        return "MOUTHBROODER"
    }

    fun assignInitialGenome(
        speciesId: String,
        pri: String,
        sec: String,
        tail: String,
        pec: String,
        pat: String,
        iridScore: Float = 0.65f
    ): BettaGenome {
        val bl = when {
            pri == "TURQUOISE" || pri == "EMERALD_GREEN" || sec == "TURQUOISE" || sec == "EMERALD_GREEN" -> mutableListOf("T", "T")
            pri == "STEEL_BLUE" || sec == "STEEL_BLUE" -> mutableListOf("s", "s")
            else -> mutableListOf("T", "s")
        }
        val ct = when {
            tail == "CROWNTAIL" -> mutableListOf("Ct", "Ct")
            tail == "HALFSUN" || tail == "SERAPHIM_CROWN" -> mutableListOf("Ct", "+")
            else -> mutableListOf("+", "+")
        }
        val dt = when {
            tail == "DOUBLETAIL" || tail == "TRILOBATA" -> mutableListOf("dt", "dt")
            tail == "ROSETAIL" -> mutableListOf("dt", "+")
            else -> mutableListOf("+", "+")
        }
        val longFin = when {
            tail == "PLAKAT" || tail == "SPADETAIL" || tail == "ROUNDTAIL" -> mutableListOf("pk", "pk")
            tail == "DELTA" -> mutableListOf("L", "pk")
            else -> mutableListOf("L", "L")
        }
        val melanin = when {
            pri == "PLATINUM_WHITE" || pri == "GOLD" || pri == "ORANGE_NEMO" || pri == "CELLOPHANE_OPAL" -> mutableListOf("ca", "ca")
            pat == "KOI" || pat == "BUTTERFLY" -> mutableListOf("M", "ca")
            else -> mutableListOf("M", "M")
        }
        val pigment = when {
            pri == "YELLOW" || pri == "GOLD" || pri == "PLATINUM_WHITE" || pri == "CELLOPHANE_OPAL" || pri == "SOLAR_AMBER" -> mutableListOf("nr", "nr")
            pri == "ORANGE_NEMO" || sec == "GOLD" -> mutableListOf("R", "nr")
            else -> mutableListOf("R", "R")
        }
        val pectoral = when {
            pec == "DUMBO_EAR" || "dumbo" in speciesId -> mutableListOf("pe", "pe")
            "platinum" in speciesId || pat == "BUTTERFLY" -> mutableListOf("pe", "+")
            else -> mutableListOf("+", "+")
        }
        val mb = if (pat in setOf("KOI", "MARBLE", "AVATAR", "SAMURAI") || "nemo" in speciesId) 1 else 0
        val iridTier = if (iridScore >= 0.84f) 2 else if (iridScore >= 0.65f) 1 else 0
        return BettaGenome(bl, ct, dt, longFin, melanin, pigment, pectoral, mb, iridTier)
    }

    fun assignInitialGenome(sp: SpeciesDef): BettaGenome =
        assignInitialGenome(sp.id, sp.pri, sp.sec, sp.tail, sp.pec, sp.pat, sp.irid)

    fun ensureGenome(fish: FishEntity, sp: SpeciesDef): BettaGenome {
        val g = fish.genome
        if (g != null && g.bl.size >= 2) {
            if (g.pectoral.size < 2) {
                g.pectoral = if (fish.pec == "DUMBO_EAR" || "dumbo" in fish.speciesId) mutableListOf("pe", "pe") else mutableListOf("+", "+")
            }
            return g
        }
        val created = assignInitialGenome(
            fish.speciesId,
            fish.pri.ifEmpty { sp.pri },
            fish.sec.ifEmpty { sp.sec },
            fish.tail.ifEmpty { sp.tail },
            fish.pec.ifEmpty { sp.pec },
            fish.pat.ifEmpty { sp.pat },
            sp.irid
        )
        fish.genome = created
        return created
    }

    fun formatGenotype(g: BettaGenome?): String {
        if (g == null) return "N/A"
        val blStr = if (g.bl[0] == g.bl[1]) (if (g.bl[0] == "T") "Bl^T/Bl^T" else "bl^s/bl^s") else "Bl^T/bl^s"
        val ctStr = if ("Ct" in g.ct) (if (g.ct[0] == g.ct[1]) "Ct/Ct" else "Ct/+") else "+/+"
        val dtStr = if ("dt" in g.dt) (if (g.dt[0] == g.dt[1]) "dt/dt" else "dt/+") else "+/+"
        val lfStr = if ("L" in g.longFin) (if (g.longFin[0] == g.longFin[1]) "kcnj15^L" else "L/pk") else "pk/pk"
        val caStr = if (g.melanin[0] == "ca" && g.melanin[1] == "ca") "ca/ca" else if ("ca" in g.melanin) "M/ca" else "M/M"
        val nrStr = if (g.pigment[0] == "nr" && g.pigment[1] == "nr") "nr/nr" else if ("nr" in g.pigment) "R/nr" else "R/R"
        val peStr = if (g.pectoral.size >= 2 && g.pectoral[0] == "pe" && g.pectoral[1] == "pe") " · pe/pe" else if ("pe" in g.pectoral) " · pe/+" else ""
        val mbStr = if (g.mb != 0) " · Mb+" else ""
        return "$blStr · $ctStr · $dtStr · $lfStr · $caStr · $nrStr$peStr$mbStr"
    }

    private fun pickAllele(pair: List<String>, rng: () -> Double): String =
        pair[if (rng() < 0.5) 0 else 1]

    private fun crossLocus(pA: List<String>, pB: List<String>, rng: () -> Double): MutableList<String> =
        mutableListOf(pickAllele(pA, rng), pickAllele(pB, rng))

    fun resolveBluePhenotype(blPair: List<String>): Pair<String, String> {
        val countT = (if (blPair.getOrNull(0) == "T") 1 else 0) + (if (blPair.getOrNull(1) == "T") 1 else 0)
        return when (countT) {
            2 -> "TURQUOISE" to "Turquoise (Bl^T/Bl^T)"
            1 -> "ROYAL_BLUE" to "Royal Blue (Bl^T/bl^s)"
            else -> "STEEL_BLUE" to "Steel Blue (bl^s/bl^s)"
        }
    }

    fun predictOffspringProfile(
        male: FishEntity,
        female: FishEntity,
        getSpeciesFn: (String?) -> SpeciesDef = SpeciesCatalog::getSpecies,
        useCatalyst: Boolean = false,
        mythicPityCount: Int = 0,
        mutationBonusMult: Float = 1.0f
    ): OffspringPrediction {
        val mSp = getSpeciesFn(male.speciesId)
        val fSp = getSpeciesFn(female.speciesId)
        val mG = ensureGenome(male, mSp)
        val fG = ensureGenome(female, fSp)

        val cM = getTaxonomicComplex(mSp)
        val cF = getTaxonomicComplex(fSp)
        val sameSpecies = mSp.id == fSp.id
        val isCrossComplex = cM != cF
        val isBioLabCross = isCrossComplex && !(cM == "SPLENDENS_COMPLEX" && cF == "SPLENDENS_COMPLEX")
        val isWildDomestic = (mSp.group == "DOMESTIC_SHOW" && fSp.group.startsWith("WILD")) ||
            (fSp.group == "DOMESTIC_SHOW" && mSp.group.startsWith("WILD"))

        var pTurq = 0.0
        var pRoyal = 0.0
        var pSteel = 0.0
        for (a in mG.bl) {
            for (b in fG.bl) {
                if (a == "T" && b == "T") pTurq += 0.25
                else if (a == "s" && b == "s") pSteel += 0.25
                else pRoyal += 0.25
            }
        }

        var pCrown = 0.0
        var pHalfsun = 0.0
        for (a in mG.ct) {
            for (b in fG.ct) {
                if (a == "Ct" && b == "Ct") pCrown += 0.25
                else if (a == "Ct" || b == "Ct") pHalfsun += 0.25
            }
        }

        var pDt = 0.0
        for (a in mG.dt) {
            for (b in fG.dt) {
                if (a == "dt" && b == "dt") pDt += 0.25
            }
        }
        var pDumbo = 0.0
        for (a in mG.pectoral) {
            for (b in fG.pectoral) {
                if (a == "pe" && b == "pe") pDumbo += 0.25
            }
        }

        val baseMutChance = ((if (sameSpecies) 0.14 else 0.22) +
            (if (isWildDomestic) 0.08 else 0.0) +
            (if (useCatalyst) 0.16 else 0.0)) * mutationBonusMult.toDouble()
        val mutPct = min(65, (baseMutChance * 100).roundToInt())

        val potentialFictionals = mutableListOf<FictionalVariantDef>()
        val tails = listOf(male.tail, female.tail)
        val ids = listOf(mSp.id, fSp.id)

        if (("HALFMOON" in tails || "ROSETAIL" in tails) &&
            ("CROWNTAIL" in tails || "HALFSUN" in tails || "DOUBLETAIL" in tails || "Ct" in mG.ct || "Ct" in fG.ct)
        ) {
            FICTIONAL_BY_ID["fictional_seraphim"]?.let { potentialFictionals.add(it) }
        }
        if ("ca" in mG.melanin && "ca" in fG.melanin && ("nr" in mG.pigment || "nr" in fG.pigment)) {
            FICTIONAL_BY_ID["fictional_phantom"]?.let { potentialFictionals.add(it) }
        }
        if (mG.mb != 0 && fG.mb != 0) {
            FICTIONAL_BY_ID["fictional_chimera"]?.let { potentialFictionals.add(it) }
        }
        if (cM != cF || mSp.group == "WILD_BUBBLE" || fSp.group == "WILD_BUBBLE" ||
            ids.any { "alien" in it || "avatar" in it }
        ) {
            FICTIONAL_BY_ID["fictional_aurora"]?.let { potentialFictionals.add(it) }
        }
        if (pDt > 0 || "DOUBLETAIL" in tails || "ROSETAIL" in tails) {
            FICTIONAL_BY_ID["fictional_trilobata"]?.let { potentialFictionals.add(it) }
        }
        if (("wild_imbellis" in ids || "wild_siamorientalis" in ids) &&
            ("L" in mG.longFin || "L" in fG.longFin)
        ) {
            FICTIONAL_BY_ID["fictional_valkyrie"]?.let { potentialFictionals.add(it) }
        }

        val mRank = GradingEngine.getGradeRank(GradingEngine.evaluateFishGrade(male).grade)
        val fRank = GradingEngine.getGradeRank(GradingEngine.evaluateFishGrade(female).grade)
        val parentGradeOk = mRank >= GradingEngine.getGradeRank("A") ||
            fRank >= GradingEngine.getGradeRank("A")
        val fictionalChance = if (potentialFictionals.isEmpty()) 0.0 else {
            (if (useCatalyst) 0.025 else 0.004) +
                (if (isWildDomestic) 0.005 else 0.0) +
                (if (isBioLabCross) 0.007 else 0.0) +
                (if (parentGradeOk) 0.005 else 0.0)
        }
        val fictionalPct = (fictionalChance * 1000.0).roundToInt() / 10.0

        val nextGeneration = maxOf(male.generation, female.generation) + 1
        val bothLegend = SpeciesCatalog.computeFishRarity(male) in setOf("LEGENDARY", "MYTHIC") &&
            SpeciesCatalog.computeFishRarity(female) in setOf("LEGENDARY", "MYTHIC")
        val mythicGradeOk = minOf(mRank, fRank) >= 3 && maxOf(mRank, fRank) >= 4
        val mythicGenOk = nextGeneration >= 4

        val potentialMythics = mutableListOf<FictionalVariantDef>()
        if (bothLegend && mythicGradeOk && mythicGenOk) {
            if (ids.any { "wild" in it || "alien" in it } || male.pat == "ALIEN_WEB" || female.pat == "ALIEN_WEB") {
                MYTHIC_BY_ID["mythic_leviathan"]?.let { potentialMythics.add(it) }
            }
            if ("pe" in mG.pectoral || "pe" in fG.pectoral || male.pec == "DUMBO_EAR" || female.pec == "DUMBO_EAR" ||
                "dt" in mG.dt || "dt" in fG.dt || "DOUBLETAIL" in tails || "ROSETAIL" in tails
            ) {
                MYTHIC_BY_ID["mythic_celestial"]?.let { potentialMythics.add(it) }
            }
            if (mG.mb != 0 && fG.mb != 0) {
                MYTHIC_BY_ID["mythic_chronos"]?.let { potentialMythics.add(it) }
            }
        }
        val mythicBlockerHint: String? = if (potentialMythics.isNotEmpty()) null else when {
            !bothLegend -> "Syarat Mitos: kedua indukan harus Legendary"
            !mythicGenOk -> "Syarat Mitos: perlu generasi F4+ (saat ini akan jadi F$nextGeneration)"
            !mythicGradeOk -> "Syarat Mitos: kedua induk min. Grade S & minimal 1 Grade S+"
            else -> "Syarat Mitos: padukan gen Wild/Alien, Dumbo/DT, atau Marble Ganda"
        }
        val mythicChance = if (potentialMythics.isEmpty()) 0.0 else if (mythicPityCount >= 30) 1.0 else {
            min(
                0.95,
                0.015 + (if (useCatalyst) 0.015 else 0.0) +
                    (if (minOf(mRank, fRank) >= 4) 0.010 else 0.0) +
                    mythicPityCount * 0.005
            )
        }
        val mythicPct = (mythicChance * 1000.0).roundToInt() / 10.0

        val baseOrder = SpeciesCatalog.RARITY_ORDER
        val maxParentIdx = maxOf(
            baseOrder.indexOf(mSp.rarity).coerceAtLeast(0),
            baseOrder.indexOf(fSp.rarity).coerceAtLeast(0)
        )
        val maxPotentialRarity = when {
            potentialMythics.isNotEmpty() -> "MYTHIC"
            potentialFictionals.isNotEmpty() || maxParentIdx >= 4 -> "LEGENDARY"
            else -> baseOrder[min(4, maxParentIdx + 1)]
        }

        val gradeInheritance = GradingEngine.predictGradeInheritance(male, female)

        return OffspringPrediction(
            compatibilityLabel = when {
                isBioLabCross -> "Hibridisasi Bio-Lab Spekulatif (Lintas Kompleks)"
                isWildDomestic -> "Introgresi Kompleks Splendens (Fertil + Heterosis)"
                else -> "Mendelian Intra-Spesies (Stabil)"
            },
            isBioLabCross = isBioLabCross,
            isWildDomestic = isWildDomestic,
            pTurq = (pTurq * 100).roundToInt(),
            pRoyal = (pRoyal * 100).roundToInt(),
            pSteel = (pSteel * 100).roundToInt(),
            pCrown = (pCrown * 100).roundToInt(),
            pHalfsun = (pHalfsun * 100).roundToInt(),
            pDoubletail = (pDt * 100).roundToInt(),
            pDumbo = (pDumbo * 100).roundToInt(),
            mutPct = mutPct,
            fictionalChance = fictionalChance,
            fictionalPct = fictionalPct,
            maxPotentialRarity = maxPotentialRarity,
            potentialFictionals = potentialFictionals,
            gradeInheritance = gradeInheritance,
            potentialMythics = potentialMythics,
            mythicChance = mythicChance,
            mythicPct = mythicPct,
            mythicBlockerHint = mythicBlockerHint,
            nextGeneration = nextGeneration
        )
    }

    private val MUTANT_COLOR_KEYS: List<String> by lazy { MUTANT_COLOR_DEFS.keys.toList() }
    private val MUTANT_TAIL_KEYS: List<String> by lazy { MUTANT_TAIL_DEFS.keys.toList() }

    fun breedGenomes(
        male: FishEntity,
        female: FishEntity,
        getSpeciesFn: (String?) -> SpeciesDef = SpeciesCatalog::getSpecies,
        tankQuality: Float = 90f,
        ketapang: Float = 50f,
        useCatalyst: Boolean = false,
        rng: () -> Double = { Random.nextDouble() },
        mythicPityCount: Int = 0,
        mutationBonusMult: Float = 1.0f
    ): BredOffspringSpec {
        val mSp = getSpeciesFn(male.speciesId)
        val fSp = getSpeciesFn(female.speciesId)
        val mG = ensureGenome(male, mSp)
        val fG = ensureGenome(female, fSp)

        val childG = BettaGenome(
            bl = crossLocus(mG.bl, fG.bl, rng),
            ct = crossLocus(mG.ct, fG.ct, rng),
            dt = crossLocus(mG.dt, fG.dt, rng),
            longFin = crossLocus(mG.longFin, fG.longFin, rng),
            melanin = crossLocus(mG.melanin, fG.melanin, rng),
            pigment = crossLocus(mG.pigment, fG.pigment, rng),
            pectoral = crossLocus(mG.pectoral, fG.pectoral, rng),
            mb = if (mG.mb != 0 || fG.mb != 0) {
                val p = if (mG.mb != 0 && fG.mb != 0) 0.85 else 0.45
                if (rng() < p) 1 else 0
            } else 0,
            iridTier = min(2, ((mG.iridTier + fG.iridTier) * 0.5 + (if (rng() < 0.25) 1 else 0)).roundToInt())
        )

        var baseSpecies = if (rng() < 0.5) mSp else fSp
        val isWildDomestic = (mSp.group == "DOMESTIC_SHOW" && fSp.group.startsWith("WILD")) ||
            (fSp.group == "DOMESTIC_SHOW" && mSp.group.startsWith("WILD"))
        if (isWildDomestic && rng() < 0.55) {
            baseSpecies = getSpeciesFn(if (rng() < 0.5) "alien_emerald" else "alien_royal")
        }

        var tail = baseSpecies.tail
        var pri = baseSpecies.pri
        var sec = baseSpecies.sec
        var pat = baseSpecies.pat
        val peHomo = childG.pectoral[0] == "pe" && childG.pectoral[1] == "pe"
        var pec = if (peHomo) "DUMBO_EAR" else baseSpecies.pec

        val (blColor, _) = resolveBluePhenotype(childG.bl)
        if (pri in setOf("TURQUOISE", "ROYAL_BLUE", "STEEL_BLUE") ||
            sec in setOf("TURQUOISE", "ROYAL_BLUE", "STEEL_BLUE")
        ) {
            if (mG.bl[0] != fG.bl[0] || pri in setOf("ROYAL_BLUE", "STEEL_BLUE", "TURQUOISE")) {
                if (rng() < 0.78) pri = blColor
            }
        }

        val ctCount = childG.ct.count { it == "Ct" }
        val dtHomo = childG.dt[0] == "dt" && childG.dt[1] == "dt"
        val lfCount = childG.longFin.count { it == "L" }

        if (ctCount == 2) tail = "CROWNTAIL"
        else if (ctCount == 1 && (lfCount >= 1 || tail == "HALFMOON" || tail == "PLAKAT")) tail = "HALFSUN"
        else if (dtHomo) tail = "DOUBLETAIL"
        else if (lfCount == 2 && (male.tail in setOf("HALFMOON", "ROSETAIL") || female.tail in setOf("HALFMOON", "ROSETAIL"))) {
            tail = if (male.tail == "ROSETAIL" && female.tail == "ROSETAIL" && rng() < 0.55) "ROSETAIL" else "HALFMOON"
        } else if (lfCount == 0 && (male.tail == "PLAKAT" || female.tail == "PLAKAT")) {
            tail = "PLAKAT"
        }

        val caHomo = childG.melanin[0] == "ca" && childG.melanin[1] == "ca"
        val nrHomo = childG.pigment[0] == "nr" && childG.pigment[1] == "nr"
        if (caHomo && nrHomo && rng() < 0.72) {
            pri = "PLATINUM_WHITE"
        } else if (nrHomo && (pri == "RED" || pri == "CLARET_WINE")) {
            pri = if (rng() < 0.55) "GOLD" else "YELLOW"
        } else if ("nr" in childG.pigment && pri == "RED" && rng() < 0.45) {
            pri = "ORANGE_NEMO"
        }
        if (childG.mb != 0 && pat != "ALIEN_WEB" && rng() < 0.58) {
            pat = if (nrHomo) "KOI" else if (rng() < 0.5) "MARBLE" else "KOI"
        }

        val outcrossBonus = if (mSp.id != fSp.id) 6 else 0
        val envBoost = (if (tankQuality >= 88f) 0.05 else 0.0) + (if (ketapang >= 45f) 0.04 else 0.0)
        val mutRate = ((if (mSp.id == fSp.id) 0.14 else 0.22) +
            (if (isWildDomestic) 0.08 else 0.0) + envBoost +
            (if (useCatalyst) 0.16 else 0.0)) * mutationBonusMult.toDouble()

        var mutationId: String? = null
        var isFictional = false
        var isMythic = false
        var isMutantColor = false
        var isMutantTail = false
        var isMutantFin = false
        var scienceNote = "Segregasi Mendel normal (${formatGenotype(childG)})."
        var displayName = "${baseSpecies.name} F${maxOf(male.generation, female.generation) + 1}"
        var baseSpriteId = baseSpecies.id
        var irid = min(0.99f, (mSp.irid + fSp.irid) * 0.5f + (if (outcrossBonus > 0) 0.05f else 0f))

        val pred = predictOffspringProfile(male, female, getSpeciesFn, useCatalyst, mythicPityCount)
        val mythicEnvOk = tankQuality >= 90f && ketapang in 35f..65f
        if (mythicEnvOk && pred.potentialMythics.isNotEmpty() && rng() < pred.mythicChance) {
            val picked = pred.potentialMythics[(rng() * pred.potentialMythics.size).toInt().coerceIn(0, pred.potentialMythics.lastIndex)]
            mutationId = picked.id
            isMythic = true
            isFictional = true
            isMutantColor = true
            isMutantTail = true
            isMutantFin = true
            baseSpriteId = picked.baseSpriteId
            tail = picked.tail
            pec = picked.pec
            pri = picked.pri
            sec = picked.sec
            pat = picked.pat
            irid = picked.irid
            displayName = picked.name
            scienceNote = "[Kelahiran Mitos F${pred.nextGeneration}] ${picked.scienceNote}"
        } else if (pred.potentialFictionals.isNotEmpty() && rng() < pred.fictionalChance) {
            val picked = pred.potentialFictionals[(rng() * pred.potentialFictionals.size).toInt().coerceIn(0, pred.potentialFictionals.lastIndex)]
            mutationId = picked.id
            isFictional = true
            isMutantColor = true
            isMutantTail = true
            isMutantFin = true
            baseSpriteId = picked.baseSpriteId
            tail = picked.tail
            pri = picked.pri
            sec = picked.sec
            pat = picked.pat
            irid = picked.irid
            displayName = picked.name
            scienceNote = "[Gacha Fiksi Ultra-Langka] ${picked.scienceNote}"
        } else if (rng() < mutRate) {
            val roll = rng()
            val doColor = roll < 0.44 || roll > 0.76
            val doMorph = roll >= 0.44
            val parts = mutableListOf<String>()

            if (doColor) {
                isMutantColor = true
                pri = when {
                    caHomo && nrHomo -> if (rng() < 0.5) "CELLOPHANE_OPAL" else "ROSE_PASTEL_OPAL"
                    childG.melanin[0] == "M" && childG.melanin[1] == "M" && rng() < 0.48 ->
                        if (rng() < 0.5) "OBSIDIAN_AURORA" else "COPPER_GALAXY"
                    nrHomo -> if (rng() < 0.5) "SOLAR_AMBER" else "IMPERIAL_GOLD_FOIL"
                    isWildDomestic && rng() < 0.48 -> "VIPER_TOXIC_LIME"
                    childG.iridTier >= 2 -> if (rng() < 0.5) "PRISM_NACRE" else "AMETHYST_IRID"
                    else -> MUTANT_COLOR_KEYS[(rng() * MUTANT_COLOR_KEYS.size).toInt().coerceIn(0, MUTANT_COLOR_KEYS.lastIndex)]
                }
                sec = if (childG.bl[0] == "T" && childG.bl[1] == "T") {
                    if (rng() < 0.5) "BIOLUM_CYAN" else "VIPER_TOXIC_LIME"
                } else {
                    MUTANT_COLOR_KEYS[(rng() * MUTANT_COLOR_KEYS.size).toInt().coerceIn(0, MUTANT_COLOR_KEYS.lastIndex)]
                }
                if (childG.mb != 0 && rng() < 0.5) pat = "SAMURAI"
                parts.add("mutasi kromatofora -> ${MUTANT_COLOR_DEFS[pri]?.label ?: pri}")
            }

            if (doMorph) {
                if (pec != "DUMBO_EAR" && rng() < 0.34) {
                    pec = "DUMBO_EAR"
                    isMutantFin = true
                    childG.pectoral = mutableListOf("pe", "pe")
                    parts.add("mutasi sirip dada pe/pe -> Dumbo Big-Ear")
                }
                if (!isMutantFin || rng() < 0.68) {
                    isMutantTail = true
                    tail = when {
                        dtHomo || ("dt" in childG.dt && rng() < 0.45) -> "TRILOBATA"
                        ctCount >= 1 && lfCount >= 1 -> if (rng() < 0.5) "SERAPHIM_CROWN" else "ROYAL_CRESCENT_COMB"
                        baseSpecies.tail == "SPADETAIL" || isWildDomestic ->
                            if (rng() < 0.6) "SPADE_DRAGONSPIKE" else "LYRETAIL"
                        lfCount >= 1 && rng() < 0.6 -> if (rng() < 0.5) "FEATHER_OVERHM" else "PLUME_RIBBON"
                        else -> MUTANT_TAIL_KEYS[(rng() * MUTANT_TAIL_KEYS.size).toInt().coerceIn(0, MUTANT_TAIL_KEYS.lastIndex)]
                    }
                    parts.add("mutasi morfologi ekor -> ${MUTANT_TAIL_DEFS[tail]?.label ?: tail}")
                }
            }

            mutationId = listOfNotNull(
                if (isMutantColor) "C_$pri" else null,
                if (isMutantTail) "T_$tail" else null,
                if (isMutantFin) "F_DUMBO" else null
            ).joinToString("+")
            displayName = "${baseSpecies.name} (Mutasi)"
            scienceNote = "Terjadi ${parts.joinToString(" & ")} (${formatGenotype(childG)})."
            irid = min(0.98f, irid + 0.14f)
        }

        val breedQual = GradingEngine.rollBreedingQuality(
            male, female, tankQuality, ketapang, useCatalyst, rng
        )
        val inbreedingRisk = (dtHomo && "dt" in mG.dt && "dt" in fG.dt) ||
            (caHomo && mG.melanin[0] == "ca" && fG.melanin[0] == "ca") ||
            (mSp.id == fSp.id && tankQuality < 68f)

        return BredOffspringSpec(
            speciesId = baseSpriteId,
            baseRarity = if (isMythic) "MYTHIC" else baseSpecies.rarity,
            name = displayName,
            tail = tail,
            pec = pec,
            pri = pri,
            sec = sec,
            pat = pat,
            genome = childG,
            geneticQuality = breedQual.geneticQuality,
            colorIntensity = breedQual.initColorIntensity.toFloat(),
            mental = breedQual.initMental.toFloat(),
            mutationId = mutationId,
            isFictional = isFictional,
            isMutantColor = isMutantColor,
            isMutantTail = isMutantTail,
            isMutantFin = isMutantFin,
            inbreedingRisk = inbreedingRisk,
            scienceNote = "$scienceNote ${breedQual.inheritanceNote}",
            irid = irid,
            heterosisHealth = min(100f, (if (inbreedingRisk) 80f else 92f) + outcrossBonus),
            isMythic = isMythic,
            generation = pred.nextGeneration
        )
    }
}
