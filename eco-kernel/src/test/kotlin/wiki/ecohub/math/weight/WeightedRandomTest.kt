package wiki.ecohub.math.weight

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class WeightedRandomTest {
    @Test
    fun emptyIsNull() {
        assertNull(emptyList<String>().weightedRandom { 1.0 })
    }

    @Test
    fun zeroWeightsStillPick() {
        val result = listOf("a", "b").weightedRandom { 0.0 }
        assertTrue(result == "a" || result == "b")
    }

    @Test
    fun negativeWeightsCountAsZero() {
        repeat(50) {
            assertEquals("b", listOf("a", "b").weightedRandom { element -> if (element == "a") -5.0 else 1.0 })
        }
    }

    @Test
    fun onlyPositiveWeightWins() {
        repeat(50) {
            assertEquals("heavy", listOf("heavy", "zero").weightedRandom { element -> if (element == "heavy") 10.0 else 0.0 })
        }
    }

    @Test
    fun followsWeights() {
        val random = Random(seed = 1234)
        val counts = mutableMapOf("common" to 0, "rare" to 0)

        repeat(10_000) {
            val picked = listOf("common", "rare").weightedRandom(random) { element -> if (element == "common") 9.0 else 1.0 }!!
            counts[picked] = counts.getValue(picked) + 1
        }

        assertTrue(counts.getValue("common") in 8500..9500, "common was ${counts["common"]}")
        assertTrue(counts.getValue("rare") in 500..1500, "rare was ${counts["rare"]}")
    }
}
