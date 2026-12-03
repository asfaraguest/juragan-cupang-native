package id.bict.juragancupang

import id.bict.juragancupang.audio.BgmCatalog
import id.bict.juragancupang.data.SaveRepository
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.model.CurrencyFmt
import id.bict.juragancupang.domain.model.GeneticQuality
import id.bict.juragancupang.domain.sim.ExpeditionFoodLoot
import id.bict.juragancupang.domain.sim.GameSimulation
import id.bict.juragancupang.render.Fish25DMeshBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Files
import kotlin.math.abs

class SimulationAndPersistenceTest {

    @Test
    fun `smart Betta AI responds to glass tap and surfaces for air`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val fish = st.fishes.first()
        fish.tankId = "display_tank"
        sim.notifyTankTap("display_tank", 0.81f, 0.42f)
        sim.step(0.1f)
        assertEquals("CURIOUS", fish.aiState)
        assertTrue(abs(fish.targetX - 0.81f) < 0.02f)

        fish.interestTimer = 0f
        fish.airTimer = -0.1f
        sim.step(0.1f)
        assertEquals("SURFACING", fish.aiState)
        assertEquals(0.85f, fish.targetY)
    }

    @Test
    fun `breeding wild imbellis with domestic splendens hatches fry`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val male = GameSimulation.makeFishFromSpecies("wild_imbellis", "test_m", "Imbellis M", "MALE", "breeding_tank", 0)
        val female = GameSimulation.makeFishFromSpecies("splendens_halfmoon", "test_f", "HM F", "FEMALE", "breeding_tank", 0)
        st.fishes.add(male)
        st.fishes.add(female)

        val res = sim.releaseBarrierAndSpawn(rng = { 0.5 }, immediate = true)
        assertTrue(res.ok)
        assertTrue(res.count >= 4)
        val fry = st.fishes.filter { it.tankId == "breeding_tank" && it.stage == "FRY" }
        assertEquals(res.count, fry.size)
        assertEquals("FRY_FREE_SWIM", st.tanks["breeding_tank"]!!.breedingPhase)

        // Graduating all fry resets nestSize and breedingPhase when pair is incomplete or starting fresh
        val grad = sim.graduateBreedingOffspring()
        assertTrue(grad.ok)
        assertEquals(0f, st.tanks["breeding_tank"]!!.nestSize, 0.01f)
    }

    @Test
    fun `breeding nest is inactive by default and clears when pair is removed`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val bTank = st.tanks["breeding_tank"]!!
        assertEquals("NONE", bTank.breedingPhase)
        assertEquals(0f, bTank.nestSize, 0.01f)

        val male = GameSimulation.makeFishFromSpecies("splendens_halfmoon", "bm", "Male", "MALE", "display_tank", 0)
        val female = GameSimulation.makeFishFromSpecies("splendens_halfmoon", "bf", "Female", "FEMALE", "display_tank", 0)
        st.fishes.addAll(listOf(male, female))

        assertTrue(sim.moveFish(male, "breeding_tank").ok)
        assertEquals("NONE", bTank.breedingPhase)
        assertTrue(sim.moveFish(female, "breeding_tank").ok)
        assertEquals("SEPARATED_CHIMNEY", bTank.breedingPhase)

        sim.step(3f)
        assertTrue(bTank.nestSize > 0f)

        assertTrue(sim.moveFish(female, "display_tank").ok)
        assertEquals("NONE", bTank.breedingPhase)
        assertEquals(0f, bTank.nestSize, 0.01f)
    }

    @Test
    fun `medicine cures matching pathogen and rejects wrong cure`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val fish = st.fishes.first()
        fish.disease = "ICH"

        val wrong = sim.treatFish(fish, "med_acriflavine")
        assertFalse(wrong.ok)
        assertEquals("ICH", fish.disease)

        val right = sim.treatFish(fish, "med_methylene")
        assertTrue(right.ok)
        assertNull(fish.disease)
        assertEquals(1, st.stats.curedCount)
    }

    @Test
    fun `Kios NPC appraisal, negotiation, and deal completion update coins and reputation`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val fish = st.fishes.first()
        sim.moveFish(fish, "sell_tank")
        val cust = sim.spawnShopCustomer { 0.3 }
        assertNotNull(cust)
        val startCoins = st.coins
        val deal = sim.acceptCustomerOffer(cust!!.id)
        assertTrue(deal.ok)
        assertEquals(startCoins + cust.offer, st.coins)
        assertEquals(1, st.salesCompleted)
    }

    @Test
    fun `habitat expedition progression and pond scoop resolution work deterministically`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        assertTrue(HabitatCatalog.isHabitatUnlocked("wild_splendens", st))
        assertFalse(HabitatCatalog.isHabitatUnlocked("wild_macrostoma", st))

        val scoop = HabitatCatalog.resolvePondScoopOutcome("wild_splendens", "BETTA") { 0.1 }
        assertEquals("BETTA", scoop.kind)

        val done = sim.completeHabitatExpedition("wild_splendens", ExpeditionFoodLoot(mosquitoes = 3, worms = 2))
        assertTrue(done.ok)
        assertTrue("wild_splendens" in st.expeditionsWon)
        assertTrue(SpeciesCatalog.getSpecies("wild_splendens").id in st.unlockedSpecies)
    }

    @Test
    fun `2_5D mesh builder and BGM scene resolver are deterministic`() {
        val mesh = Fish25DMeshBuilder.buildFallbackData()
        assertTrue(mesh.positions.isNotEmpty())
        assertEquals(mesh.positions.size / 3, mesh.depths.size)
        assertEquals("CONTEST", BgmCatalog.resolveSceneBgmKey("playing", "soliter_rack", "CONTEST"))
        assertEquals("EXPEDITION_TRAVEL", BgmCatalog.resolveSceneBgmKey("expedition", "soliter_rack", null, "play", "TRAVEL"))
    }

    @Test
    fun `SaveRepository persists and restores GameState atomically`() {
        val tmpDir = Files.createTempDirectory("betta_save_test").toFile()
        try {
            val repo = SaveRepository(tmpDir)
            val st = GameSimulation.createNewState().apply {
                coins = 1337
                betaUnlockAll = true
            }
            repo.save(st)
            val loaded = repo.load()
            assertNotNull(loaded)
            assertEquals(1337, loaded!!.coins)
            assertTrue(loaded.betaUnlockAll)
            assertEquals(st.fishes.size, loaded.fishes.size)
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun `Kios summon buyer and wholesale sell enforce queue cap and keep last studio fish`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        // Move two starter fish to sell_tank
        val movers = st.fishes.take(2)
        movers.forEach { sim.moveFish(it, "sell_tank") }

        val b1 = sim.summonKiosBuyer()
        val b2 = sim.summonKiosBuyer()
        val b3 = sim.summonKiosBuyer()
        assertTrue(b1.ok)
        assertTrue(b2.ok)
        assertFalse(b3.ok) // Default queue cap 2 without shop_led_display

        val prevCoins = st.coins
        val ws = sim.sellAllKiosWholesale()
        assertTrue(ws.ok)
        assertTrue(st.coins > prevCoins)
        assertTrue(st.fishes.isNotEmpty())
        assertEquals(0, st.fishes.count { it.tankId == "sell_tank" })
    }

    @Test
    fun `Expert NPCs inspect detailed fish parameters according to their capacity`() {
        val st = GameSimulation.createNewState()
        st.shopReputation = 30
        val bonuses = id.bict.juragancupang.domain.catalog.ShopCatalog.computeEcosystemBonuses(st)
        val fish = st.fishes.first().copy(
            speciesId = "wild_splendens",
            stage = "ADULT",
            health = 95f,
            hunger = 80f,
            mental = 85f,
            finDamage = 4f,
            colorIntensity = 86f
        )

        val collector = id.bict.juragancupang.domain.catalog.ShopCatalog.CUSTOMER_PROFILES.first { it.id == "collector" }
        val colAppraisal = id.bict.juragancupang.domain.catalog.ShopCatalog.appraiseFishForCustomer(
            fish, collector, st, 250, "S", "RARE", bonuses
        )
        assertTrue(colAppraisal.inspectionTags.contains("Sirip Geripis"))
        assertEquals("fin_damaged", colAppraisal.flawNote)

        val geneticist = id.bict.juragancupang.domain.catalog.ShopCatalog.CUSTOMER_PROFILES.first { it.id == "geneticist" }
        val genHealthy = id.bict.juragancupang.domain.catalog.ShopCatalog.appraiseFishForCustomer(
            fish.copy(finDamage = 0f), geneticist, st, 250, "S", "RARE", bonuses
        )
        val genUnfit = id.bict.juragancupang.domain.catalog.ShopCatalog.appraiseFishForCustomer(
            fish.copy(finDamage = 0f, health = 55f), geneticist, st, 250, "S", "RARE", bonuses
        )
        assertTrue(genHealthy.inspectionTags.contains("Gen Langka"))
        assertTrue(genHealthy.appraisedMid > genUnfit.appraisedMid)

        val reseller = id.bict.juragancupang.domain.catalog.ShopCatalog.CUSTOMER_PROFILES.first { it.id == "reseller" }
        val resThin = id.bict.juragancupang.domain.catalog.ShopCatalog.appraiseFishForCustomer(
            fish.copy(finDamage = 0f, hunger = 30f), reseller, st, 250, "A", "COMMON", bonuses
        )
        assertTrue(resThin.inspectionTags.contains("Kurus/Lapar"))
    }

    @Test
    fun `Hobbyist tantrum and expert disease catch apply Kios reputation penalties`() {
        val st = GameSimulation.createNewState()
        st.shopReputation = 25
        val sim = GameSimulation(st)
        val fish = st.fishes.first().apply {
            tankId = "sell_tank"
            stage = "ADULT"
        }

        // Hobbyist BOLD negotiation failure triggers Tantrum (-8 Rep)
        val hobbyistCust = id.bict.juragancupang.domain.model.ShopCustomer(
            id = "c_hob",
            profileId = "hobbyist",
            npcName = "Raka",
            title = "Raka · Bocil Penghobi",
            avatarPath = "game/npcs/npc_hobbyist.png",
            fishId = fish.id,
            fishName = fish.name,
            grade = "B",
            rarity = "COMMON",
            offer = 100,
            baseOffer = 100,
            maxOffer = 140,
            patience = 2,
            maxPatience = 2
        )
        st.shopCustomers.add(hobbyistCust)
        val failNego = sim.negotiateCustomerOffer("c_hob", rng = { 0.99 }, strategy = "BOLD")
        assertTrue(failNego.walkedOut)
        assertEquals(17, st.shopReputation)
        assertEquals(-8, failNego.cust?.repDelta)

        // Expert catches diseased fish on accept (-5 Rep, deal cancelled)
        fish.disease = "FIN_ROT"
        val collectorCust = hobbyistCust.copy(
            id = "c_col",
            profileId = "collector",
            npcName = "Pak Hendra",
            title = "Pak Hendra · Kolektor IBCA",
            patience = 3,
            maxPatience = 3
        )
        st.shopCustomers.add(collectorCust)
        val scamRes = sim.acceptCustomerOffer("c_col")
        assertTrue(scamRes.walkedOut)
        assertFalse(scamRes.accepted)
        assertEquals(12, st.shopReputation)
        assertTrue(st.fishes.any { it.id == fish.id })
    }

    @Test
    fun `Expedition loot grants ketapang tannin and biome medicine stock`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val prevKetapang = st.tanks["display_tank"]!!.ketapang
        val prevVelvet = st.medStock["med_velvet"] ?: 0

        val granted = sim.grantExpeditionFoodLoot(
            id.bict.juragancupang.domain.sim.ExpeditionFoodLoot(
                mosquitoes = 3,
                worms = 2,
                ketapangLeaves = 1,
                meds = mapOf("med_velvet" to 1)
            )
        )
        assertEquals(1, granted.ketapangLeaves)
        assertEquals(prevKetapang + 18f, st.tanks["display_tank"]!!.ketapang, 0.01f)
        assertEquals(prevVelvet + 1, st.medStock["med_velvet"])
    }

    @Test
    fun `Automation equipment, tank mates, and ketapang affect water quality`() {
        val st = GameSimulation.createNewState().apply { coins = 10000 }
        val sim = GameSimulation(st)

        // Buy Tank Mate up to cap
        val rcs1 = sim.buyTankMate("mate_rcs")
        assertTrue(rcs1.ok)
        assertEquals(1, st.ownedTankMates["mate_rcs"])

        // Buy Auto-Canister UV-C & Auto-Doser
        assertTrue(sim.buySoliterItem("auto_canister").ok)
        assertTrue(sim.buySoliterItem("auto_doser").ok)

        val dTank = st.tanks["display_tank"]!!
        dTank.waterQuality = 70f
        dTank.ketapang = 15f
        repeat(10) { sim.step(1f) }

        // Auto-Canister + Tank Mate actively improve waterQuality, Auto-Doser raises ketapang
        assertTrue(dTank.waterQuality > 70f)
        assertTrue(dTank.ketapang > 15f)
    }

    @Test
    fun `sellTankMate refunds coins and removes entry at zero`() {
        val st = GameSimulation.createNewState().apply { coins = 2000 }
        val sim = GameSimulation(st)

        assertFalse(sim.sellTankMate("mate_rcs").ok)
        assertTrue(sim.buyTankMate("mate_rcs").ok)
        assertTrue(sim.buyTankMate("mate_rcs").ok)
        assertEquals(2, st.ownedTankMates["mate_rcs"])
        val coinsAfterBuy = st.coins

        val res1 = sim.sellTankMate("mate_rcs")
        assertTrue(res1.ok)
        assertEquals(1, st.ownedTankMates["mate_rcs"])
        assertTrue(st.coins > coinsAfterBuy)

        val res2 = sim.sellTankMate("mate_rcs")
        assertTrue(res2.ok)
        assertFalse("mate_rcs" in st.ownedTankMates)
        assertFalse(sim.sellTankMate("mate_rcs").ok)
    }

    @Test
    fun `Ecological tank mate loss triggers on hungry betta or poor water unless protected`() {
        // 1) Hungry betta without Java Moss predates unprotected shrimp
        val st1 = GameSimulation.createNewState().apply { coins = 2000 }
        val sim1 = GameSimulation(st1)
        assertTrue(sim1.buyTankMate("mate_rcs").ok)
        st1.fishes.first { it.tankId == "display_tank" }.apply {
            stage = "ADULT"
            hunger = 5f
        }
        st1.tanks["display_tank"]!!.waterQuality = 90f
        repeat(300) {
            st1.fishes.firstOrNull { it.tankId == "display_tank" }?.hunger = 5f
            st1.tanks["display_tank"]!!.waterQuality = 90f
            sim1.step(1f)
        }
        assertFalse("mate_rcs" in st1.ownedTankMates)

        // 2) Java Moss protects shrimp from hungry betta when waterQuality is healthy
        val st2 = GameSimulation.createNewState().apply { coins = 2000 }
        val sim2 = GameSimulation(st2)
        assertTrue(sim2.buyTankMate("mate_rcs").ok)
        st2.ownedPlants.add("plant_javamoss")
        st2.fishes.first { it.tankId == "display_tank" }.apply {
            stage = "ADULT"
            hunger = 5f
        }
        repeat(60) {
            st2.fishes.firstOrNull { it.tankId == "display_tank" }?.hunger = 5f
            st2.tanks["display_tank"]!!.waterQuality = 90f
            sim2.step(1f)
        }
        assertEquals(1, st2.ownedTankMates["mate_rcs"])

        // 3) Poor waterQuality (<32) causes delicate tank mate loss
        val st3 = GameSimulation.createNewState().apply { coins = 2000 }
        val sim3 = GameSimulation(st3)
        assertTrue(sim3.buyTankMate("mate_oto").ok)
        repeat(300) {
            st3.fishes.firstOrNull { it.tankId == "display_tank" }?.hunger = 90f
            st3.tanks["display_tank"]!!.waterQuality = 24f
            sim3.step(1f)
        }
        assertFalse("mate_oto" in st3.ownedTankMates)
    }

    @Test
    fun `Mythic breeding requires Legendary F4+ Grade S-S+ and guarantees 1 Legendary per Legendary batch`() {
        val st = GameSimulation.createNewState().apply { coins = 50000 }
        val sim = GameSimulation(st)

        // Create two Legendary F1 parents -> breeding guarantees at least 1 Legendary F2, but NOT Mythic yet (< F4)
        val m1 = GameSimulation.makeFishFromSpecies("alien_emerald", "leg_m1", sex = "MALE", tankId = "breeding_tank").apply {
            baseRarity = "LEGENDARY"
            rarity = "LEGENDARY"
            isFictional = true
            isMutantColor = true
            isMutantTail = true
            generation = 1
            ageSeconds = 420f
            colorIntensity = 100f
            mental = 100f
            health = 100f
            stress = 0f
            geneticQuality = GeneticQuality("SELECTIVE", 6f, 6f, 6f, 6f, listOf("S+", "S+"), "CONSISTENT_CHAMPION")
        }
        val f1 = GameSimulation.makeFishFromSpecies("splendens_rosetail", "leg_f1", sex = "FEMALE", tankId = "breeding_tank").apply {
            baseRarity = "LEGENDARY"
            rarity = "LEGENDARY"
            generation = 1
            ageSeconds = 420f
            colorIntensity = 98f
            mental = 98f
            health = 100f
            stress = 0f
            geneticQuality = GeneticQuality("SELECTIVE", 5f, 5f, 5f, 5f, listOf("S", "S+"), "CONSISTENT_CHAMPION")
        }
        st.fishes.clear()
        st.fishes.addAll(listOf(m1, f1))
        st.tanks["breeding_tank"]!!.apply {
            waterQuality = 95f
            ketapang = 50f
            nestSize = 100f
            breedingPhase = "READY_TO_RELEASE"
        }

        val predF2 = GeneticsEngine.predictOffspringProfile(m1, f1)
        assertTrue(predF2.potentialMythics.isEmpty())
        assertEquals(2, predF2.nextGeneration)

        val hatchF2 = sim.releaseBarrierAndSpawn(rng = { 0.99 }, immediate = true)
        assertTrue(hatchF2.ok)
        assertTrue(hatchF2.spawned.all { it.generation == 2 })
        assertTrue(hatchF2.spawned.any { SpeciesCatalog.computeFishRarity(it) == "LEGENDARY" })

        // Now test F3 x F3 -> F4+ with pity >= 30 guarantees Mythic
        m1.generation = 3
        f1.generation = 3
        m1.spawnCooldown = 0f
        f1.spawnCooldown = 0f
        st.fishes.removeAll { it.stage == "FRY" }
        st.tanks["breeding_tank"]!!.breedingPhase = "READY_TO_RELEASE"
        st.stats.mythicPityCount = 30

        val predF4 = GeneticsEngine.predictOffspringProfile(m1, f1, mythicPityCount = 30)
        assertTrue(predF4.potentialMythics.isNotEmpty())
        assertEquals("MYTHIC", predF4.maxPotentialRarity)
        assertEquals(1.0, predF4.mythicChance, 0.001)

        val hatchMythic = sim.releaseBarrierAndSpawn(rng = { 0.5 }, immediate = true)
        assertTrue(hatchMythic.ok)
        assertTrue(hatchMythic.spawned.any { SpeciesCatalog.computeFishRarity(it) == "MYTHIC" })
        assertTrue(st.stats.mythicCount >= 1)
        assertEquals(0, st.stats.mythicPityCount)
        assertEquals(7, GameSimulation.MISSION_CHAPTERS.size)
    }

    @Test
    fun `Life cycle senior threshold and lineage valuation bonus are balanced`() {
        val st = GameSimulation.createNewState()
        val sim = GameSimulation(st)
        val fish = st.fishes.first().apply {
            stage = "ADULT"
            ageSeconds = 1100f
            generation = 1
        }
        sim.step(1f)
        // Must remain ADULT past old 950s threshold until 1800s
        assertEquals("ADULT", fish.stage)

        val f1Val = GradingEngine.getFishValuationBreakdown(fish).finalPrice
        fish.generation = 4
        val f4Val = GradingEngine.getFishValuationBreakdown(fish).finalPrice
        assertTrue(f4Val > f1Val)

        fish.ageSeconds = 1805f
        sim.step(1f)
        assertEquals("SENIOR", fish.stage)
    }

    @Test
    fun `Methylene Blue supports preventive quarantine and breeding tank sterilization`() {
        val st = GameSimulation.createNewState().apply {
            coins = 2000
            medStock["med_methylene"] = 2
        }
        val sim = GameSimulation(st)
        val fish = st.fishes.first().apply {
            disease = null
            stress = 45f
            health = 80f
            immuneTimer = 0f
        }

        // Scenario 1: Preventive quarantine bath on healthy fish
        val qRes = sim.treatFish(fish, "med_methylene")
        assertTrue(qRes.ok)
        assertEquals(1, st.medStock["med_methylene"])
        assertEquals(23f, fish.stress, 0.01f)
        assertEquals(92f, fish.health, 0.01f)
        assertEquals(180f, fish.immuneTimer, 0.01f)

        // Scenario 2: Sterilizing breeding tank water & protecting fish/eggs
        val bTank = st.tanks["breeding_tank"]!!
        bTank.waterQuality = 70f
        fish.tankId = "breeding_tank"
        fish.immuneTimer = 0f
        val sRes = sim.sterilizeBreedingWithMethylene()
        assertTrue(sRes.ok)
        assertEquals(0, st.medStock["med_methylene"])
        assertEquals(90f, bTank.waterQuality, 0.01f)
        assertEquals(180f, fish.immuneTimer, 0.01f)
    }

    @Test
    fun `CurrencyFmt formats Indonesian Rupiah full and compact strings`() {
        assertEquals("Rp 420.000", CurrencyFmt.full(420))
        assertEquals("Rp 1.250.000", CurrencyFmt.full(1250))
        assertEquals("Rp 30rb", CurrencyFmt.compact(30))
        assertEquals("Rp 4jt", CurrencyFmt.compact(4000))
        assertEquals("Rp 1,2jt", CurrencyFmt.compact(1250))
    }

    @Test
    fun `game economy balance normalizes market prices, ensures positive contest runner-up payout, and blocks instant flip exploit`() {
        val st = GameSimulation.createNewState()
        assertEquals(150, st.coins)
        assertEquals(10, GameSimulation.FOOD_SPECS.getValue("PELLET").cost)
        assertEquals(55, SpeciesCatalog.getSpecies("splendens_halfmoon").price)

        // All contest tiers must yield positive runner-up payout above registration fee
        for (tier in GradingEngine.CONTEST_TIERS.values) {
            val runnerUpReward = kotlin.math.round(tier.reward * 0.45f).toInt()
            assertTrue(runnerUpReward > tier.fee, "Runner-up for ${tier.id} ($runnerUpReward) must exceed fee (${tier.fee})")
        }

        // Buying a fish from the shop and immediately quick-selling or un-groomed grading must not yield instant profit
        val sim = GameSimulation(st).apply { st.coins = 5000 }
        val sp = SpeciesCatalog.getSpecies("splendens_halfmoon")
        val bought = sim.buySpecies(sp.id)
        assertTrue(bought.ok)
        val boughtFish = bought.fish!!
        val valPrice = GameSimulation.computeSellPrice(boughtFish)
        val quickSell = GameSimulation.getQuickSellPrice(boughtFish)
        assertTrue(valPrice < sp.price, "Ungroomed shop fish base valuation ($valPrice) should stay below retail (${sp.price})")
        assertTrue(quickSell < sp.price, "Quick sell ($quickSell) must never exceed shop price (${sp.price})")

        // Progressive XP level curve requires more XP per higher level
        st.xp = 100
        assertEquals(2, GameSimulation.getJuraganLevel(st))
        st.xp = 500
        assertTrue(GameSimulation.getJuraganLevel(st) < 6, "Lv.6 should require >500 XP")
        st.xp = 1200
        assertTrue(GameSimulation.getJuraganLevel(st) >= 6)
    }

    @Test
    fun `realistic growth pace, safe offline catch-up, research, blackmarket burayak, and mythic buffs work`() {
        val st = GameSimulation.createNewState().apply { coins = 5000 }
        val sim = GameSimulation(st)

        // 1. Blackmarket burayak spawns as FRY and unlocks species
        val bmRes = sim.buyBlackmarketBurayak("bm_smuggler", rng = { 0.15 })
        assertTrue(bmRes.ok)
        val fry = bmRes.fish!!
        assertEquals("FRY", fry.stage)
        assertTrue(fry.speciesId in st.unlockedSpecies)

        // 2. Realistic growth pace: FRY stays FRY at 150s, promotes at 240s, ADULT at 660s
        fry.ageSeconds = 150f
        sim.step(1f)
        assertEquals("FRY", fry.stage)

        fry.ageSeconds = 245f
        sim.step(1f)
        assertEquals("JUVENILE", fry.stage)

        fry.ageSeconds = 665f
        sim.step(1f)
        assertEquals("ADULT", fry.stage)

        // 3. Research Lv 1..3 updates bonuses
        val resFeed = sim.upgradeResearch("FEED")
        assertTrue(resFeed.ok)
        assertEquals(1, st.researchLevels["FEED"])
        assertTrue(ShopCatalog.computeEcosystemBonuses(st).growthBonusMult > 1.10f)

        // 4. Safe offline catch-up grows fry & recovers cooldowns without killing or dropping below safe floors
        val offlineFry = GameSimulation.makeFishFromSpecies(
            "splendens_halfmoon", "betta_off_1", stage = "FRY", tankId = "display_tank"
        ).apply {
            ageSeconds = 10f
            spawnCooldown = 80f
            hunger = 40f
        }
        st.fishes.add(offlineFry)
        val now = System.currentTimeMillis()
        st.lastSavedAt = now - (4L * 3600L * 1000L) // 4 hours offline
        val rep = sim.applyOfflineProgress(now)
        assertNotNull(rep)
        assertTrue(offlineFry.stage in setOf("JUVENILE", "ADULT"))
        assertEquals(0f, offlineFry.spawnCooldown, 0.01f)
        assertTrue(offlineFry.hunger >= 28f)
        assertTrue(st.tanks["display_tank"]!!.waterQuality >= 38f)

        // 5. Mythic passive aura summary & tank buff
        assertNotNull(ShopCatalog.getMythicAuraSummary("mythic_leviathan"))
        assertNotNull(ShopCatalog.getMythicAuraSummary("mythic_celestial"))
        assertNotNull(ShopCatalog.getMythicAuraSummary("mythic_obsidian"))

        // 6. Clean genetic origin formatting & superscript genotype
        assertEquals("Toko (Bibit Mentah)", GradingEngine.formatGeneticOrigin(GeneticQuality("SHOP", inheritanceMode = "SHOP_UNGROOMED")))
        assertEquals("Galur Champion (S × A)", GradingEngine.formatGeneticOrigin(GeneticQuality("BREEDING", parentGrades = listOf("S", "A"), inheritanceMode = "CONSISTENT_CHAMPION")))
        val fmtGeno = GeneticsEngine.formatGenotype(GeneticsEngine.ensureGenome(fry, SpeciesCatalog.getSpecies(fry.speciesId)))
        assertFalse("^" in fmtGeno, "Genotype must not contain raw caret notation: $fmtGeno")

        // 7. Economy balance: non-unique fish below Grade S cannot reach 1,000,000+ (1000+ units)
        val legSp = SpeciesCatalog.SPECIES_LIST.first { it.rarity == "LEGENDARY" }
        val nonEliteLeg = GameSimulation.makeFishFromSpecies(
            legSp.id, "betta_leg_a", stage = "ADULT", tankId = "sell_tank",
            colorIntensityOverride = 74f, mentalOverride = 65f, heterosisHealthOverride = 88f
        ).apply { trophies = 3; generation = 4 }
        val nonEliteEval = GradingEngine.evaluateFishGrade(nonEliteLeg)
        if (nonEliteEval.grade !in setOf("S", "S+")) {
            val valBrk = GradingEngine.getFishValuationBreakdown(nonEliteLeg)
            assertTrue(valBrk.finalPrice < 1000, "Sub-S non-unique valuation (${valBrk.finalPrice}) must stay < 1000")
            val collector = ShopCatalog.CUSTOMER_PROFILES.first { it.id == "collector" }
            val app = ShopCatalog.appraiseFishForCustomer(
                nonEliteLeg, collector, st, valBrk.finalPrice, nonEliteEval.grade, legSp.rarity,
                ShopCatalog.computeEcosystemBonuses(st)
            )
            assertTrue(app.maxOffer < 1000, "Sub-S non-unique Kios maxOffer (${app.maxOffer}) must stay < 1000")
        }

        // 8. Blindbox Tier 3 can roll Mythic on high roll (>= 0.92)
        st.coins = 5000
        val mythicRollRes = sim.buyBlackmarketBurayak("bm_syndicate", rng = { 0.95 })
        assertTrue(mythicRollRes.ok)
        assertEquals("MYTHIC", mythicRollRes.fish?.rarity)
        assertEquals("FRY", mythicRollRes.fish?.stage)
    }
}
