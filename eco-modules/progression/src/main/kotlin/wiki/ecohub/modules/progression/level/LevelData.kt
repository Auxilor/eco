package wiki.ecohub.modules.progression.level

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.progression.curve.LevelProgression

/**
 * The level and XP of an item for one [LevelType].
 *
 * @property level The level.
 * @property xp    The XP towards the next level.
 */
data class LevelData(
    val level: Int,
    val xp: Double
) {
    /**
     * Apply an XP gain, returning the new data.
     *
     * The previous implementation was `while (true) { ... }`, which never terminated when the
     * configured xp-formula evaluated to <= 0 at any level - a single bad config value hung
     * the main thread with no crash log. The shared progression loop cannot do that.
     *
     * @param type      The level type.
     * @param xp        The XP to gain.
     * @param itemStack The item.
     * @param player    The player, or null.
     * @return The new data.
     */
    fun gainXP(
        type: LevelType,
        xp: Double,
        itemStack: ItemStack,
        player: Player?
    ): LevelData {
        val change = LevelProgression.progress(curve = type.curve, currentLevel = this.level, currentXp = this.xp, amount = xp)

        change.levelsGained?.forEach { level ->
            type.handleLevelUp(level, itemStack, player)
        }

        return LevelData(change.newLevel, change.newXp)
    }

    /**
     * Constants for [LevelData].
     */
    companion object {
        /**
         * The data of an item that has never gained XP for a type.
         */
        @JvmField
        val BASE = LevelData(1, 0.0)
    }
}
