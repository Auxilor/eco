package com.willfp.eco.internal.spigot.anvil

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

internal class AnvilMathTests {
    @Test
    fun infiniteIfNegativeReturnsMaxForNonPositive() {
        Assertions.assertEquals(Int.MAX_VALUE, 0.infiniteIfNegative(), "0 -> infinite")
        Assertions.assertEquals(Int.MAX_VALUE, (-1).infiniteIfNegative(), "-1 -> infinite")
    }

    @Test
    fun infiniteIfNegativeKeepsPositive() {
        Assertions.assertEquals(5, 5.infiniteIfNegative(), "5 -> 5")
        Assertions.assertEquals(1, 1.infiniteIfNegative(), "1 -> 1")
    }

    @Test
    fun reworkPenaltyDoubles() {
        Assertions.assertEquals(1, applyReworkPenalty(0), "0 -> 1")
        Assertions.assertEquals(3, applyReworkPenalty(1), "1 -> 3")
        Assertions.assertEquals(7, applyReworkPenalty(3), "3 -> 7")
    }

    @Test
    fun xpCostUsesExponentPlusUnitRepair() {
        Assertions.assertEquals(5, computeXpCost(5, 0, 1.0), "linear diff")
        Assertions.assertEquals(7, computeXpCost(5, 2, 1.0), "plus unit repair")
        Assertions.assertEquals(0, computeXpCost(0, 0, 0.95), "no change -> 0")
        Assertions.assertEquals(2, computeXpCost(0, COMBINE_REPAIR_COST, 0.95), "durability merge only")
    }

    @Test
    fun anvilCostSumsPriorWorkRenameAndMerge() {
        Assertions.assertEquals(1, computeAnvilCost(0, 1, 0), "plain rename")
        Assertions.assertEquals(5, computeAnvilCost(3, 0, 2), "prior work plus merge")
        Assertions.assertEquals(0, computeAnvilCost(0, 0, 0), "no work -> free")
        Assertions.assertEquals(2, computeAnvilCost(0, 0, computeXpCost(0, COMBINE_REPAIR_COST, 0.95)), "fresh durability merge isn't free")
    }

    @Test
    fun levelDiffUsesEnchantCost() {
        val before = mapOf("sharpness" to 2)
        val after = mapOf("sharpness" to 3, "mending" to 1)

        Assertions.assertEquals(2, computeEnchantLevelDiff(before, after) { 1 }, "unweighted")
        Assertions.assertEquals(5, computeEnchantLevelDiff(before, after) { if (it == "mending") 4 else 1 }, "weighted")
        Assertions.assertEquals(0, computeEnchantLevelDiff(before, before) { 4 }, "no change -> 0")
    }

    @Test
    fun hugeCostsDoNotOverflow() {
        val levels = mapOf("sharpness" to 4, "mending" to 1)
        val levelDiff = computeEnchantLevelDiff(before = emptyMap(), after = levels) { Int.MAX_VALUE }
        val price = computeXpCost(levelDiff, 0, 1.0)

        Assertions.assertEquals(Int.MAX_VALUE, price, "merge price")
        Assertions.assertEquals(Int.MAX_VALUE, computeAnvilCost(3, 1, price), "with prior work and rename")
    }

    @Test
    fun mergeLevelRules() {
        Assertions.assertEquals(3, mergeEnchantLevel(2, 2, 5), "equal -> +1")
        Assertions.assertEquals(5, mergeEnchantLevel(5, 5, 5), "equal at max stays")
        Assertions.assertEquals(4, mergeEnchantLevel(4, 2, 5), "existing higher")
        Assertions.assertEquals(4, mergeEnchantLevel(2, 4, 5), "incoming higher")
    }
}
