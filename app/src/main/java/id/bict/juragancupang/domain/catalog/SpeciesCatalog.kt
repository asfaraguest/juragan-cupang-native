package id.bict.juragancupang.domain.catalog

import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.model.ColorDef
import id.bict.juragancupang.domain.model.FishEntity
import id.bict.juragancupang.domain.model.GameState
import id.bict.juragancupang.domain.model.RarityDef
import id.bict.juragancupang.domain.model.SpeciesDef
import id.bict.juragancupang.domain.model.TailDef

data class SpeciesGroupTab(val id: String, val label: String)

data class UnlockRule(
    val hint: String,
    val check: (GameState, Int) -> Boolean
)

object SpeciesCatalog {

    val SPECIES_GROUPS = listOf(
        SpeciesGroupTab("ALL", "Semua (50)"),
        SpeciesGroupTab("DOMESTIC_SHOW", "Show Kontes"),
        SpeciesGroupTab("HYBRID_ALIEN", "Alien Hybrid"),
        SpeciesGroupTab("WILD_BUBBLE", "Wild Bubble"),
        SpeciesGroupTab("WILD_MOUTHBROODER", "Wild Mouthbrooder")
    )

    val BASE_COLORS: Map<String, ColorDef> = linkedMapOf(
        "RED" to ColorDef("RED", "Merah Crimson", "#d92b36"),
        "ROYAL_BLUE" to ColorDef("ROYAL_BLUE", "Biru Royal", "#286fe0"),
        "STEEL_BLUE" to ColorDef("STEEL_BLUE", "Biru Baja", "#3e6d9c"),
        "TURQUOISE" to ColorDef("TURQUOISE", "Turquoise", "#1eb5a8"),
        "GOLD" to ColorDef("GOLD", "Emas Metalik", "#e8b028"),
        "YELLOW" to ColorDef("YELLOW", "Kuning Lemon", "#f2ce38"),
        "BLACK_MELANO" to ColorDef("BLACK_MELANO", "Hitam Melano", "#1e242e"),
        "PLATINUM_WHITE" to ColorDef("PLATINUM_WHITE", "Putih Platinum", "#eff4fa"),
        "COPPER_METALLIC" to ColorDef("COPPER_METALLIC", "Tembaga Metalik", "#b36b43"),
        "EMERALD_GREEN" to ColorDef("EMERALD_GREEN", "Hijau Zamrud", "#28cc88"),
        "CLARET_WINE" to ColorDef("CLARET_WINE", "Merah Anggur", "#8f2230"),
        "ORANGE_NEMO" to ColorDef("ORANGE_NEMO", "Oranye Nemo", "#f27222")
    )

    val COLORS: Map<String, ColorDef> by lazy {
        BASE_COLORS + GeneticsEngine.MUTANT_COLOR_DEFS
    }

    val BASE_TAILS: Map<String, TailDef> = linkedMapOf(
        "HALFMOON" to TailDef("HALFMOON", "Halfmoon 180°", 20, 1.25f),
        "ROSETAIL" to TailDef("ROSETAIL", "Rosetail Feathertail", 24, 1.32f),
        "DOUBLETAIL" to TailDef("DOUBLETAIL", "Doubletail", 21, 1.24f),
        "CROWNTAIL" to TailDef("CROWNTAIL", "Crowntail (Serit)", 19, 1.20f),
        "HALFSUN" to TailDef("HALFSUN", "Halfsun Combtail", 20, 1.22f),
        "DELTA" to TailDef("DELTA", "Super Delta", 14, 1.12f),
        "PLAKAT" to TailDef("PLAKAT", "Plakat HMPK", 18, 0.96f),
        "VEILTAIL" to TailDef("VEILTAIL", "Veiltail Klasik", 10, 1.15f),
        "SPADETAIL" to TailDef("SPADETAIL", "Spadetail", 16, 0.90f),
        "ROUNDTAIL" to TailDef("ROUNDTAIL", "Roundtail Alami", 15, 0.84f)
    )

    val TAILS: Map<String, TailDef> by lazy {
        BASE_TAILS + GeneticsEngine.MUTANT_TAIL_DEFS
    }

    val RARITY_ORDER = listOf("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC")

    val RARITY_TIERS: Map<String, RarityDef> = linkedMapOf(
        "COMMON" to RarityDef("COMMON", "Umum", "#64748b", "#eef2f6", 1.00f, 0, 0.00f),
        "UNCOMMON" to RarityDef("UNCOMMON", "Unik", "#16a34a", "#dcfce7", 1.15f, 3, 0.15f),
        "RARE" to RarityDef("RARE", "Langka", "#2563eb", "#dbeafe", 1.38f, 6, 0.40f),
        "EPIC" to RarityDef("EPIC", "Epik", "#9333ea", "#f3e8ff", 1.72f, 10, 0.72f),
        "LEGENDARY" to RarityDef("LEGENDARY", "Legendaris", "#d97706", "#fef3c7", 2.20f, 15, 1.00f),
        "MYTHIC" to RarityDef("MYTHIC", "Mitos", "#06b6d4", "#cffafe", 3.20f, 25, 1.40f)
    )

    fun getRarityDef(rarityId: String?): RarityDef = RARITY_TIERS[rarityId] ?: RARITY_TIERS.getValue("COMMON")

    fun escalateRarity(baseRarity: String?, steps: Int = 0, maxTier: String = "LEGENDARY"): String {
        val startIdx = RARITY_ORDER.indexOf(baseRarity ?: "COMMON").coerceAtLeast(0)
        val capIdx = RARITY_ORDER.indexOf(maxTier).coerceAtLeast(0)
        return RARITY_ORDER[(startIdx + steps.coerceAtLeast(0)).coerceAtMost(capIdx)]
    }

    val SPECIES_LIST: List<SpeciesDef> = listOf(
        // === DOMESTIC SHOW MORPHS ===
        SpeciesDef("splendens_halfmoon", "Halfmoon Red Blue", "Betta splendens (HM)", "Thailand / Global", "DOMESTIC_SHOW", "COMMON", "HALFMOON", "NORMAL", "RED", "ROYAL_BLUE", "BICOLOR", 1.00f, 1.00f, 1.25f, 0.60f, 280),
        SpeciesDef("splendens_rosetail", "Rosetail Gold Feathertail", "Betta splendens (OHM/RT)", "Show Line Asia", "DOMESTIC_SHOW", "RARE", "ROSETAIL", "NORMAL", "GOLD", "PLATINUM_WHITE", "BUTTERFLY", 1.02f, 0.96f, 1.42f, 0.78f, 680),
        SpeciesDef("splendens_koi_plakat", "Koi Galaxy Plakat", "Betta splendens (HMPK)", "Indonesia / Thailand", "DOMESTIC_SHOW", "COMMON", "PLAKAT", "NORMAL", "RED", "ROYAL_BLUE", "KOI", 1.00f, 0.90f, 0.92f, 0.68f, 340),
        SpeciesDef("splendens_nemo_candy", "Nemo Candy Plakat", "Betta splendens (HMPK)", "Indonesia Show Line", "DOMESTIC_SHOW", "UNCOMMON", "PLAKAT", "NORMAL", "ORANGE_NEMO", "PLATINUM_WHITE", "KOI", 0.98f, 0.90f, 0.90f, 0.72f, 440),
        SpeciesDef("splendens_samurai", "Black Samurai Plakat", "Betta splendens (Dragon)", "Indonesia", "DOMESTIC_SHOW", "RARE", "PLAKAT", "NORMAL", "BLACK_MELANO", "PLATINUM_WHITE", "SAMURAI", 1.02f, 0.88f, 0.90f, 0.85f, 600),
        SpeciesDef("splendens_crowntail", "Crowntail Royal Blue", "Betta splendens (CT Serit)", "Indonesia", "DOMESTIC_SHOW", "UNCOMMON", "CROWNTAIL", "NORMAL", "ROYAL_BLUE", "BLACK_MELANO", "GALAXY", 1.00f, 1.02f, 1.22f, 0.72f, 410),
        SpeciesDef("splendens_halfsun", "Halfsun Crimson Combtail", "Betta splendens (HS)", "Show Hybrid", "DOMESTIC_SHOW", "UNCOMMON", "HALFSUN", "NORMAL", "RED", "GOLD", "BICOLOR", 1.00f, 1.00f, 1.24f, 0.62f, 460),
        SpeciesDef("splendens_doubletail", "Doubletail Gold Phoenix", "Betta splendens (DT)", "Thailand", "DOMESTIC_SHOW", "RARE", "DOUBLETAIL", "NORMAL", "GOLD", "RED", "BUTTERFLY", 0.96f, 0.88f, 1.26f, 0.74f, 720),
        SpeciesDef("splendens_veiltail", "Veiltail Classic Cobalt", "Betta splendens (VT)", "Global Classic", "DOMESTIC_SHOW", "COMMON", "VEILTAIL", "NORMAL", "STEEL_BLUE", "RED", "SOLID", 0.98f, 1.02f, 1.38f, 0.45f, 220),
        SpeciesDef("splendens_delta", "Super Delta Turquoise", "Betta splendens (SDL)", "Thailand", "DOMESTIC_SHOW", "COMMON", "DELTA", "NORMAL", "TURQUOISE", "PLATINUM_WHITE", "BUTTERFLY", 1.00f, 1.00f, 1.15f, 0.65f, 300),
        SpeciesDef("splendens_dumbo", "Platinum Dumbo Halfmoon", "Betta splendens (Big Ear)", "Thailand", "DOMESTIC_SHOW", "UNCOMMON", "HALFMOON", "DUMBO_EAR", "PLATINUM_WHITE", "ROYAL_BLUE", "BUTTERFLY", 1.00f, 0.98f, 1.24f, 0.80f, 520),
        SpeciesDef("splendens_avatar", "Avatar Emerald Starlight", "Betta splendens (Avatar)", "Indonesia", "DOMESTIC_SHOW", "EPIC", "HALFMOON", "NORMAL", "BLACK_MELANO", "TURQUOISE", "AVATAR", 1.02f, 0.96f, 1.26f, 0.92f, 860),
        SpeciesDef("splendens_giant", "Giant Copper Samurai", "Betta splendens (Giant)", "Thailand Giant Line", "DOMESTIC_SHOW", "EPIC", "PLAKAT", "NORMAL", "COPPER_METALLIC", "BLACK_MELANO", "SAMURAI", 1.32f, 0.92f, 0.94f, 0.84f, 940),

        // === ALIEN HYBRIDS ===
        SpeciesDef("alien_emerald", "Alien Emerald Green", "B. splendens × smaragdina", "Thailand Lab Hybrid", "HYBRID_ALIEN", "EPIC", "SPADETAIL", "NORMAL", "EMERALD_GREEN", "BLACK_MELANO", "ALIEN_WEB", 1.04f, 1.14f, 0.95f, 0.96f, 920),
        SpeciesDef("alien_royal", "Alien Royal Steel Hybrid", "Betta Alien Blue Mask", "Thailand Lab Hybrid", "HYBRID_ALIEN", "EPIC", "SPADETAIL", "NORMAL", "ROYAL_BLUE", "BLACK_MELANO", "ALIEN_WEB", 1.04f, 1.14f, 0.96f, 0.95f, 960),

        // === SPLENDENS WILD COMPLEX ===
        SpeciesDef("wild_splendens", "Wild Splendens Asli", "Betta splendens (Wild)", "Thailand Tengah", "WILD_BUBBLE", "COMMON", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "TURQUOISE", "WILD_BARRED", 0.92f, 1.22f, 0.78f, 0.72f, 360),
        SpeciesDef("wild_imbellis", "Crescent Peaceful Betta", "Betta imbellis", "Sumatra & Malaysia", "WILD_BUBBLE", "UNCOMMON", "ROUNDTAIL", "NORMAL", "ROYAL_BLUE", "RED", "CRESCENT_RIM", 0.86f, 1.24f, 0.76f, 0.86f, 430),
        SpeciesDef("wild_smaragdina", "Emerald Mekong Betta", "Betta smaragdina", "Cekungan Mekong", "WILD_BUBBLE", "RARE", "SPADETAIL", "NORMAL", "EMERALD_GREEN", "COPPER_METALLIC", "ALIEN_WEB", 0.96f, 1.25f, 0.84f, 0.92f, 490),
        SpeciesDef("wild_mahachaiensis", "Mahachai Nipa Swamp", "Betta mahachaiensis", "Samut Sakhon Thailand", "WILD_BUBBLE", "RARE", "SPADETAIL", "NORMAL", "BLACK_MELANO", "EMERALD_GREEN", "ALIEN_WEB", 0.95f, 1.26f, 0.85f, 0.94f, 540),
        SpeciesDef("wild_stiktos", "Stiktos Cambodia Wild", "Betta stiktos", "Stung Treng Kamboja", "WILD_BUBBLE", "RARE", "ROUNDTAIL", "NORMAL", "TURQUOISE", "BLACK_MELANO", "WILD_BARRED", 0.92f, 1.24f, 0.80f, 0.88f, 510),
        SpeciesDef("wild_siamorientalis", "Siamorientalis Wild", "Betta siamorientalis", "Thailand Timur", "WILD_BUBBLE", "UNCOMMON", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "ROYAL_BLUE", "CRESCENT_RIM", 0.90f, 1.22f, 0.76f, 0.78f, 440),

        // === COCCINA COMPLEX ===
        SpeciesDef("wild_coccina", "Claret Wine Jewel", "Betta coccina", "Jambi Sumatra", "WILD_BUBBLE", "RARE", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "EMERALD_GREEN", "SOLID", 0.78f, 1.28f, 0.74f, 0.70f, 480),
        SpeciesDef("wild_persephone", "Persephone Sapphire Eye", "Betta persephone", "Johor Malaysia", "WILD_BUBBLE", "EPIC", "ROUNDTAIL", "NORMAL", "BLACK_MELANO", "ROYAL_BLUE", "CRESCENT_RIM", 0.74f, 1.30f, 0.72f, 0.88f, 680),
        SpeciesDef("wild_hendra", "Hendra Palangka Emerald", "Betta hendra", "Palangka Raya Kalimantan", "WILD_BUBBLE", "RARE", "ROUNDTAIL", "NORMAL", "EMERALD_GREEN", "CLARET_WINE", "CRESCENT_RIM", 0.78f, 1.28f, 0.76f, 0.85f, 590),
        SpeciesDef("wild_brownorum", "Brownorum Emerald Spot", "Betta brownorum", "Sarawak Borneo", "WILD_BUBBLE", "UNCOMMON", "ROUNDTAIL", "NORMAL", "RED", "TURQUOISE", "BICOLOR", 0.78f, 1.26f, 0.74f, 0.76f, 520),
        SpeciesDef("wild_rutilans", "Rutilans Anjungan Red", "Betta rutilans", "Kalimantan Barat", "WILD_BUBBLE", "UNCOMMON", "ROUNDTAIL", "NORMAL", "RED", "GOLD", "SOLID", 0.76f, 1.28f, 0.72f, 0.65f, 470),
        SpeciesDef("wild_livida", "Livida Selangor Jewel", "Betta livida", "Selangor Malaysia", "WILD_BUBBLE", "EPIC", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "EMERALD_GREEN", "CRESCENT_RIM", 0.78f, 1.28f, 0.76f, 0.80f, 610),

        // === BELLICA COMPLEX ===
        SpeciesDef("wild_bellica", "Bellica Slender Giant", "Betta bellica", "Malaysia & Sumatra", "WILD_BUBBLE", "RARE", "SPADETAIL", "NORMAL", "EMERALD_GREEN", "COPPER_METALLIC", "ALIEN_WEB", 1.22f, 1.52f, 0.88f, 0.86f, 560),
        SpeciesDef("wild_simorum", "Simorum Jambi Slim", "Betta simorum", "Jambi & Sumsel", "WILD_BUBBLE", "RARE", "SPADETAIL", "NORMAL", "TURQUOISE", "CLARET_WINE", "WILD_BARRED", 1.16f, 1.48f, 0.86f, 0.82f, 540),

        // === UNIMACULATA & ALBIMARGINATA COMPLEXES ===
        SpeciesDef("wild_macrostoma", "Brunei Beauty Macrostoma", "Betta macrostoma", "Brunei & Sarawak", "WILD_MOUTHBROODER", "LEGENDARY", "ROUNDTAIL", "NORMAL", "ORANGE_NEMO", "BLACK_MELANO", "CRESCENT_RIM", 1.20f, 1.20f, 0.82f, 0.75f, 950),
        SpeciesDef("wild_unimaculata", "Unimaculata Howong Giant", "Betta unimaculata", "Kalimantan Timur", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "COPPER_METALLIC", "TURQUOISE", "WILD_BARRED", 1.24f, 1.25f, 0.80f, 0.68f, 680),
        SpeciesDef("wild_patoti", "Patoti Balikpapan Tiger", "Betta patoti", "Balikpapan Kalimantan", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "COPPER_METALLIC", "GOLD", "WILD_BARRED", 1.20f, 1.22f, 0.78f, 0.62f, 640),
        SpeciesDef("wild_albimarginata", "Albimarginata Strawberry", "Betta albimarginata", "Sebuku Kaltim", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "RED", "PLATINUM_WHITE", "CRESCENT_RIM", 0.80f, 1.18f, 0.78f, 0.72f, 760),
        SpeciesDef("wild_channoides", "Channoides Snakehead", "Betta channoides", "Samarinda Kaltim", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "PLATINUM_WHITE", "CRESCENT_RIM", 0.78f, 1.20f, 0.76f, 0.70f, 740),

        // === OTHER WILD MOUTHBROODERS ===
        SpeciesDef("wild_rubra", "Rubra Aceh Barred Jewel", "Betta rubra", "Aceh & Danau Toba", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "RED", "BLACK_MELANO", "WILD_BARRED", 0.86f, 1.20f, 0.78f, 0.66f, 720),
        SpeciesDef("wild_foerschi", "Foerschi Mentaya Wild", "Betta foerschi", "Kalimantan Tengah", "WILD_MOUTHBROODER", "RARE", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "TURQUOISE", "WILD_BARRED", 0.96f, 1.24f, 0.76f, 0.72f, 660),
        SpeciesDef("wild_pugnax", "Pugnax Penang Forest", "Betta pugnax", "Malaysia & Riau", "WILD_MOUTHBROODER", "COMMON", "SPADETAIL", "NORMAL", "STEEL_BLUE", "EMERALD_GREEN", "ALIEN_WEB", 1.12f, 1.18f, 0.85f, 0.78f, 460),
        SpeciesDef("wild_picta", "Picta Javanese Spotted", "Betta picta", "Jawa Tengah & Barat", "WILD_MOUTHBROODER", "UNCOMMON", "ROUNDTAIL", "NORMAL", "COPPER_METALLIC", "ROYAL_BLUE", "CRESCENT_RIM", 0.84f, 1.16f, 0.74f, 0.68f, 490),
        SpeciesDef("wild_simplex", "Simplex Krabi Limestone", "Betta simplex", "Krabi Thailand", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "TURQUOISE", "GOLD", "CRESCENT_RIM", 0.88f, 1.16f, 0.78f, 0.82f, 670),
        SpeciesDef("wild_akarensis", "Akarensis Sarawak", "Betta akarensis", "Sungai Akar Kalimantan", "WILD_MOUTHBROODER", "RARE", "SPADETAIL", "NORMAL", "COPPER_METALLIC", "TURQUOISE", "WILD_BARRED", 1.14f, 1.24f, 0.86f, 0.72f, 580),
        SpeciesDef("wild_waseri", "Waseri Pahang Giant", "Betta waseri", "Pahang Malaysia", "WILD_MOUTHBROODER", "EPIC", "ROUNDTAIL", "NORMAL", "GOLD", "BLACK_MELANO", "WILD_BARRED", 1.28f, 1.18f, 0.78f, 0.60f, 690),
        SpeciesDef("wild_dimidiata", "Dimidiata Threadfin Blue", "Betta dimidiata", "Kapuas Kalbar", "WILD_MOUTHBROODER", "EPIC", "SPADETAIL", "NORMAL", "ROYAL_BLUE", "CLARET_WINE", "CRESCENT_RIM", 0.86f, 1.24f, 1.05f, 0.86f, 780),

        // === +8 DISCOVERIES (50 TOTAL) ===
        SpeciesDef("splendens_hellboy", "Hellboy Copper Red HMPK", "Betta splendens (Hellboy)", "Jakarta / Bangkok Show Line", "DOMESTIC_SHOW", "RARE", "PLAKAT", "NORMAL", "RED", "COPPER_METALLIC", "SAMURAI", 1.02f, 0.90f, 0.94f, 0.84f, 690),
        SpeciesDef("splendens_black_orchid", "Black Orchid Crowntail", "Betta splendens (Orchid CT)", "Indonesia Show Line", "DOMESTIC_SHOW", "EPIC", "CROWNTAIL", "NORMAL", "BLACK_MELANO", "ROYAL_BLUE", "GALAXY", 1.02f, 1.00f, 1.28f, 0.88f, 890),
        SpeciesDef("splendens_koi_copper", "Copper Galaxy Dumbo HM", "Betta splendens (Dumbo Koi)", "Bandung Show Stable", "DOMESTIC_SHOW", "EPIC", "HALFMOON", "DUMBO_EAR", "ORANGE_NEMO", "COPPER_METALLIC", "KOI", 1.02f, 0.96f, 1.26f, 0.86f, 940),
        SpeciesDef("alien_mahachai_cobalt", "Alien Mahachai Cobalt", "B. mahachaiensis × splendens", "Swamp Introgression Lab", "HYBRID_ALIEN", "LEGENDARY", "SPADETAIL", "NORMAL", "ROYAL_BLUE", "BIOLUM_CYAN", "ALIEN_WEB", 1.06f, 1.15f, 0.98f, 0.96f, 1350),
        SpeciesDef("wild_uberis", "Uberis Kubu Emerald Ruby", "Betta uberis", "Kubu Kalimantan Barat", "WILD_BUBBLE", "RARE", "ROUNDTAIL", "NORMAL", "CLARET_WINE", "TURQUOISE", "CRESCENT_RIM", 0.78f, 1.26f, 0.76f, 0.82f, 580),
        SpeciesDef("wild_burdigala", "Burdigala Bangka Jewel", "Betta burdigala", "Kepulauan Bangka", "WILD_BUBBLE", "EPIC", "ROUNDTAIL", "NORMAL", "RED", "EMERALD_GREEN", "CRESCENT_RIM", 0.78f, 1.28f, 0.78f, 0.85f, 710),
        SpeciesDef("wild_spilotogena", "Spilotogena Bintan Copper", "Betta spilotogena", "Pulau Bintan Kepri", "WILD_MOUTHBROODER", "RARE", "ROUNDTAIL", "NORMAL", "COPPER_METALLIC", "ROYAL_BLUE", "WILD_BARRED", 0.98f, 1.20f, 0.80f, 0.76f, 630),
        SpeciesDef("wild_gladiator", "Gladiator Blue Stream", "Betta gladiator", "Lembah Maliau Sabah", "WILD_MOUTHBROODER", "EPIC", "SPADETAIL", "NORMAL", "ROYAL_BLUE", "ORANGE_NEMO", "CRESCENT_RIM", 1.16f, 1.22f, 1.04f, 0.90f, 820)
    )

    val SPECIES_BY_ID: Map<String, SpeciesDef> = SPECIES_LIST.associateBy { it.id }

    fun getSpecies(id: String?): SpeciesDef = SPECIES_BY_ID[id] ?: SPECIES_LIST.first()

    fun computeFishRarity(f: FishEntity?): String {
        if (f == null) return "COMMON"
        if (f.mutationId?.startsWith("mythic_") == true || f.rarity == "MYTHIC") return "MYTHIC"
        if (f.isFictional) return "LEGENDARY"
        val sp = getSpecies(f.speciesId)
        val base = f.baseRarity.ifEmpty { sp.rarity }
        if (f.isMutantColor && (f.isMutantTail || f.isMutantFin)) {
            return escalateRarity(base, 2, "LEGENDARY")
        }
        if (f.isMutantColor || f.isMutantTail || f.isMutantFin) {
            return escalateRarity(base, 1, "EPIC")
        }
        return if (f.rarity in RARITY_ORDER) f.rarity else base
    }

    val NONWILD_UNLOCK_RULES: Map<String, UnlockRule> = mapOf(
        "splendens_nemo_candy" to UnlockRule("Capai Lv.2 Juragan") { _, lvl -> lvl >= 2 },
        "splendens_halfsun" to UnlockRule("Tetaskan 1x di Breeding") { st, _ -> st.stats.bredCount >= 1 },
        "splendens_dumbo" to UnlockRule("Capai Lv.3 Juragan") { _, lvl -> lvl >= 3 },
        "splendens_samurai" to UnlockRule("Menang 1x Kontes IBCA") { st, _ -> st.stats.contestsWon >= 1 },
        "splendens_rosetail" to UnlockRule("Jual 2 ikan di Kios (atau Lv.4)") { st, lvl -> st.salesCompleted >= 2 || lvl >= 4 },
        "splendens_doubletail" to UnlockRule("Tetaskan 2x di Breeding") { st, _ -> st.stats.bredCount >= 2 },
        "splendens_avatar" to UnlockRule("Reputasi Kios 30+ (atau Lv.5)") { st, lvl -> st.shopReputation >= 30 || lvl >= 5 },
        "splendens_giant" to UnlockRule("Menang 2x Kontes (atau Lv.5)") { st, lvl -> st.stats.contestsWon >= 2 || lvl >= 5 },
        "alien_emerald" to UnlockRule("Buka B. smaragdina atau Pijah Wild×Domestic") { st, _ ->
            "wild_smaragdina" in st.expeditionsWon || "alien_emerald" in st.unlockedSpecies
        },
        "alien_royal" to UnlockRule("Munculkan 1 Mutasi Genetik di Breeding") { st, _ ->
            st.stats.mutationsCount >= 1 || "alien_royal" in st.unlockedSpecies
        },
        "splendens_hellboy" to UnlockRule("Menang 3x Kontes IBCA (atau Jual 8 Ikan)") { st, _ ->
            st.stats.contestsWon >= 3 || st.salesCompleted >= 8
        },
        "splendens_black_orchid" to UnlockRule("Munculkan 3 Mutasi Genetik (atau Lv.6)") { st, lvl ->
            st.stats.mutationsCount >= 3 || lvl >= 6
        },
        "splendens_koi_copper" to UnlockRule("Sembuhkan 2 Ikan Sakit & Tetaskan 4x Breeding") { st, _ ->
            st.stats.curedCount >= 2 && st.stats.bredCount >= 4
        },
        "alien_mahachai_cobalt" to UnlockRule("Buka B. mahachaiensis & Menang Kontes Nasional") { st, _ ->
            "wild_mahachaiensis" in st.expeditionsWon && st.stats.nationalWins >= 1
        }
    )

    fun getSpeciesUnlockHint(sp: SpeciesDef?): String {
        if (sp == null) return "Terkunci"
        if (sp.group == "WILD_BUBBLE" || sp.group == "WILD_MOUTHBROODER") {
            val r = getRarityDef(sp.rarity).label
            return "Tangkap di Habitat ($r)"
        }
        return NONWILD_UNLOCK_RULES[sp.id]?.hint ?: "Terbuka otomatis lewat Progres Studio"
    }
}
