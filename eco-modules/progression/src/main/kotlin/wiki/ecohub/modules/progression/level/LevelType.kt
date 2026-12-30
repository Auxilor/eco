package wiki.ecohub.modules.progression.level

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.modules.progression.item.ItemLevelUpEvent
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.modules.progression.curve.CurveProblem
import wiki.ecohub.modules.progression.curve.LevelCurves

/**
 * A type of item level, with its own XP curve and max level.
 *
 * Item levels start at 1.
 *
 * @property id           The ID.
 * @param xpFormula    The `xp-formula`, or null if not set.
 * @param requirements The `requirements`, or null if not set.
 * @param maxLevel     The `max-level`, or null if not set.
 * @param evaluate     Evaluates [xpFormula] for a level.
 */
open class LevelType(
    override val id: String,
    xpFormula: String?,
    requirements: List<Double>?,
    maxLevel: Int?,
    evaluate: (String, Int) -> Double
) : KRegistrable {
    private val parsedCurve = LevelCurves.parse(
        xpFormula,
        requirements,
        maxLevel,
        startLevel = 1,
        freeFirstLevel = false,
        evaluate = evaluate
    )

    /**
     * The XP curve.
     */
    val curve: LevelCurve = parsedCurve.curve

    /**
     * The problems found while parsing the curve.
     */
    val problems: List<CurveProblem> = parsedCurve.problems

    /**
     * The highest level this type can reach.
     */
    val maxLevel: Int
        get() = curve.maxLevel

    /**
     * The XP needed to go from [level] to [level] + 1.
     *
     * @param level The current level.
     * @return The XP required.
     */
    fun getXPRequired(level: Int): Double =
        curve.xpToReach(level + 1)

    /**
     * Handle an item reaching a level: call [ItemLevelUpEvent], then [onLevelUp].
     *
     * @param level     The new level.
     * @param itemStack The item.
     * @param player    The player, or null to do nothing.
     */
    fun handleLevelUp(level: Int, itemStack: ItemStack, player: Player?) {
        player ?: return

        Bukkit.getPluginManager().callEvent(ItemLevelUpEvent(player, itemStack, level, this))

        onLevelUp(level, itemStack, player)
    }

    /**
     * Called after [ItemLevelUpEvent] when an item reaches a level.
     *
     * @param level     The new level.
     * @param itemStack The item.
     * @param player    The player.
     */
    protected open fun onLevelUp(level: Int, itemStack: ItemStack, player: Player) {
    }
}
