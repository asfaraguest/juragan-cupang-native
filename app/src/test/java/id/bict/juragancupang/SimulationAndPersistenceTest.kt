package id.bict.juragancupang

import id.bict.juragancupang.audio.BgmCatalog
import id.bict.juragancupang.data.SaveRepository
import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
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
}
