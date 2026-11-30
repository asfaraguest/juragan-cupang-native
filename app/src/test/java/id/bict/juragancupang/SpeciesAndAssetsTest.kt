package id.bict.juragancupang

import id.bict.juragancupang.domain.catalog.HabitatCatalog
import id.bict.juragancupang.domain.catalog.ShopCatalog
import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.sim.GameSimulation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class SpeciesAndAssetsTest {

    private fun assetsRoot(): File {
        val direct = File("src/main/assets")
        if (direct.exists()) return direct
        return File("app/src/main/assets")
    }

    @Test
    fun `all 50 Betta species and fry have matching HD sprite and depth map assets`() {
        assertEquals(50, SpeciesCatalog.SPECIES_LIST.size)
        val root = assetsRoot()
        assertTrue(root.exists(), "Assets directory must exist at ${root.absolutePath}")

        for (sp in SpeciesCatalog.SPECIES_LIST) {
            val spriteRel = GameSimulation.getTexturePath(sp.id, "ADULT")
            val spriteFile = File(root, spriteRel)
            assertTrue(spriteFile.exists(), "Missing sprite for ${sp.id}: $spriteRel")

            val depthRel = "game/bettas/depth/${sp.id}.png"
            val depthFile = File(root, depthRel)
            assertTrue(depthFile.exists(), "Missing depth map for ${sp.id}: $depthRel")
        }

        assertTrue(File(root, GameSimulation.getTexturePath("splendens_halfmoon", "FRY")).exists())
        assertTrue(File(root, "game/bettas/depth/betta_fry_realistic.png").exists())
    }

    @Test
    fun `all NPC expression portraits, biomes, and env assets exist`() {
        val root = assetsRoot()
        for (npc in ShopCatalog.CUSTOMER_PROFILES) {
            assertTrue(File(root, npc.avatarPath).exists(), "Missing NPC neutral: ${npc.avatarPath}")
            for (suffix in listOf("_happy.png", "_counter.png", "_annoyed.png")) {
                val p = npc.avatarPath.replace(".png", suffix)
                assertTrue(File(root, p).exists(), "Missing NPC expression: $p")
            }
        }
        for (biome in HabitatCatalog.BIOME_THEMES.values) {
            assertTrue(File(root, biome.panelBg).exists(), "Missing biome panel: ${biome.panelBg}")
            assertTrue(File(root, biome.pondBg).exists(), "Missing biome pond: ${biome.pondBg}")
        }
        assertTrue(File(root, "game/ui/mascot_crowntail_abyssal_alien.png").exists())
        assertTrue(File(root, "game/ui/mascot_crowntail_abyssal_alien_depth.png").exists())
    }
}
