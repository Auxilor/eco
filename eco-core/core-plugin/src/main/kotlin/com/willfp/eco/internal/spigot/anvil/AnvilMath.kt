package com.willfp.eco.internal.spigot.anvil

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Vanilla's flat level charge for merging two damageable items' durability.
 *
 * Without it, combining two items with no prior work and no enchants prices at 0 and the
 * merge is dropped as a no-op.
 */
const val COMBINE_REPAIR_COST = 2

/** Treat any value below 1 as effectively unlimited. */
fun Int.infiniteIfNegative() = if (this < 1) Int.MAX_VALUE else this

/**
 * Vanilla-style prior-work penalty: (cost + 1) * 2 - 1.
 *
 * Applied each time an item is used as an input on an anvil, so the "repair cost"
 * (level cost shown in the anvil UI) escalates the more an item has been worked on.
 *
 * Examples: repairCost=0 -> 1, repairCost=1 -> 3, repairCost=3 -> 7.
 */
fun applyReworkPenalty(repairCost: Int): Int = (repairCost + 1) * 2 - 1

/**
 * Enchant levels changed between [before] and [after], each counted [costPerLevel] times.
 *
 * Every key of [before] must also be in [after], as anvil merges never remove an enchant.
 *
 * Examples: {} -> {sharpness=3} at cost 1 -> 3, and at cost 4 -> 12.
 */
fun <T> computeEnchantLevelDiff(before: Map<T, Int>, after: Map<T, Int>, costPerLevel: (T) -> Int): Long =
    abs(after.entries.sumOf { (enchant, level) -> (level - (before[enchant] ?: 0)).toLong() * costPerLevel(enchant) })

/**
 * XP cost = enchantLevelDiff^costExponent + unitRepairCost, rounded.
 *
 * [enchantLevelDiff] is the total enchant-level sum added/changed by the merge, weighted per enchant,
 * [unitRepairCost] is the repair charge: units (e.g. ingots) consumed, or [COMBINE_REPAIR_COST]
 * for a durability merge, and
 * [costExponent] controls how steeply cost scales with enchant level diff (vanilla uses 1.0).
 *
 * Examples: enchantLevelDiff=2, unitRepairCost=0, costExponent=1.0 -> 2.
 * enchantLevelDiff=3, unitRepairCost=1, costExponent=1.0 -> 4.
 */
fun computeXpCost(enchantLevelDiff: Long, unitRepairCost: Int, costExponent: Double): Int =
    (enchantLevelDiff.toDouble().pow(costExponent) + unitRepairCost).roundToInt()

/**
 * Level cost shown in the anvil UI: the prior-work penalties carried by the inputs, plus vanilla's
 * flat charge for a rename, plus the merge price from [computeXpCost].
 *
 * Vanilla prices the merge itself too, so its own cost can't be reused as the base - that charges
 * twice for the same enchant levels and repair units.
 *
 * Examples: priorWork=0, renameCost=1, mergePrice=0 -> 1 (a plain rename).
 * priorWork=3, renameCost=0, mergePrice=2 -> 5.
 */
fun computeAnvilCost(priorWork: Int, renameCost: Int, mergePrice: Int): Int =
    (priorWork.toLong() + renameCost + mergePrice).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

/**
 * Per-enchant merge rule for an enchant already present on the target.
 * Equal levels bump by one (capped at [maxLevel]); otherwise take the higher.
 */
fun mergeEnchantLevel(existing: Int, incoming: Int, maxLevel: Int): Int =
    if (incoming == existing) min(maxLevel, incoming + 1) else max(incoming, existing)
