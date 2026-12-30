package wiki.ecohub.modules.recipe.anvil

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.math.infiniteIfNegative

internal class AnvilMathTests {
    @Test
    @DisplayName("infinite if negative returns max for non positive")
    fun `infinite if negative returns`() {
        Assertions.assertEquals(Int.MAX_VALUE, 0.infiniteIfNegative(), "0 -> infinite")
        Assertions.assertEquals(Int.MAX_VALUE, (-1).infiniteIfNegative(), "-1 -> infinite")
    }

    @Test
    @DisplayName("infinite if negative keeps positive")
    fun `infinite if negative keeps`() {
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
    @DisplayName("xp cost uses exponent plus unit repair")
    fun `xp cost uses exponent plus`() {
        Assertions.assertEquals(5, computeXpCost(enchantLevelDiff = 5, unitRepairCost = 0, costExponent = 1.0), "linear diff")
        Assertions.assertEquals(7, computeXpCost(enchantLevelDiff = 5, unitRepairCost = 2, costExponent = 1.0), "plus unit repair")
        Assertions.assertEquals(0, computeXpCost(0, 0, 0.95), "no change -> 0")
        Assertions.assertEquals(2, computeXpCost(enchantLevelDiff = 0, unitRepairCost = COMBINE_REPAIR_COST, costExponent = 0.95), "durability merge only")
    }

    @Test
    @DisplayName("anvil cost sums prior work rename and merge")
    fun `anvil cost sums prior work`() {
        Assertions.assertEquals(1, computeAnvilCost(priorWork = 0, renameCost = 1, mergePrice = 0), "plain rename")
        Assertions.assertEquals(5, computeAnvilCost(priorWork = 3, renameCost = 0, mergePrice = 2), "prior work plus merge")
        Assertions.assertEquals(0, computeAnvilCost(0, 0, 0), "no work -> free")
        Assertions.assertEquals(2, computeAnvilCost(priorWork = 0, renameCost = 0, computeXpCost(enchantLevelDiff = 0, unitRepairCost = COMBINE_REPAIR_COST, costExponent = 0.95)), "fresh durability merge isn't free")
    }

    @Test
    fun mergeLevelRules() {
        Assertions.assertEquals(3, mergeEnchantLevel(existing = 2, incoming = 2, maxLevel = 5), "equal -> +1")
        Assertions.assertEquals(5, mergeEnchantLevel(5, 5, 5), "equal at max stays")
        Assertions.assertEquals(4, mergeEnchantLevel(existing = 4, incoming = 2, maxLevel = 5), "existing higher")
        Assertions.assertEquals(4, mergeEnchantLevel(existing = 2, incoming = 4, maxLevel = 5), "incoming higher")
    }
}
