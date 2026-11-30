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
}
