package id.bict.juragancupang

import id.bict.juragancupang.domain.catalog.SpeciesCatalog
import id.bict.juragancupang.domain.genetics.GeneticsEngine
import id.bict.juragancupang.domain.grading.GradingEngine
import id.bict.juragancupang.domain.model.GeneticQuality
import id.bict.juragancupang.domain.sim.GameSimulation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GeneticsAndGradingTest {

    @Test
    fun `mendelian Bl locus resolves Turquoise, Royal Blue, and Steel Blue`() {
        assertEquals("TURQUOISE", GeneticsEngine.resolveBluePhenotype(listOf("T", "T")).first)
        assertEquals("ROYAL_BLUE", GeneticsEngine.resolveBluePhenotype(listOf("T", "s")).first)
        assertEquals("STEEL_BLUE", GeneticsEngine.resolveBluePhenotype(listOf("s", "s")).first)
    }

    @Test
    fun `breeding prediction detects fictional recipes and grade inheritance`() {
        val male = GameSimulation.makeFishFromSpecies("splendens_rosetail", "m1", sex = "MALE")
        val female = GameSimulation.makeFishFromSpecies("splendens_crowntail", "f1", sex = "FEMALE")
        val pred = GeneticsEngine.predictOffspringProfile(male, female, SpeciesCatalog::getSpecies, useCatalyst = true)
        assertTrue(pred.potentialFictionals.any { it.id == "fictional_seraphim" })
        assertTrue(pred.fictionalPct > 0.0)
        assertTrue(pred.mutPct in 1..54)
    }

    @Test
    fun `IBC grading separates fry DQ, standard B, and Grand Champion S+`() {
        val fry = GameSimulation.makeFishFromSpecies("splendens_halfmoon", "fry1", stage = "FRY")
        val fryEval = GradingEngine.evaluateFishGrade(fry)
        assertFalse(fryEval.contestEligible)
        assertEquals("C", fryEval.grade)

        val champ = GameSimulation.makeFishFromSpecies(
            "splendens_rosetail", "champ1", stage = "ADULT",
            geneticQualityOverride = GeneticQuality("BREEDING", 6.5f, 6.8f, 5.5f, 4.5f, listOf("S", "S"), "CONSISTENT_CHAMPION"),
            colorIntensityOverride = 98f,
            mentalOverride = 96f,
            heterosisHealthOverride = 100f,
            stressOverride = 4f
        ).apply {
            isMutantColor = true
            isFictional = true
        }
        val champEval = GradingEngine.evaluateFishGrade(champ)
        assertTrue(champEval.contestEligible)
        assertEquals("S+", champEval.grade)
        assertTrue(champEval.score >= 94)

        val heat = GradingEngine.evaluateContestHeat(champ, "DUNIA") { 0.5 }
        assertEquals(4, heat.contestants.size)
        assertEquals("LONGFIN_HM", heat.division.id)
    }
}
