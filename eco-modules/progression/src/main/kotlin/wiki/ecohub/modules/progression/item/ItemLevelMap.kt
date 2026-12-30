package wiki.ecohub.modules.progression.item

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.progression.level.LevelData
import wiki.ecohub.modules.progression.curve.LevelProgression
import wiki.ecohub.modules.progression.level.LevelType

/**
 * The levels of an item, for every [LevelType].
 *
 * Subclasses store the data; this class handles levelling.
 *
 * @property itemStack The item.
 */
abstract class ItemLevelMap(
    protected val itemStack: ItemStack
) {
    /**
     * Get the data for a level type.
     *
     * @param level The level type.
     * @return The data, or [LevelData.BASE] if none is stored.
     */
    abstract operator fun get(level: LevelType?): LevelData

    /**
     * Store the data for a level type.
     *
     * @param level The level type.
     * @param value The data.
     */
    abstract operator fun set(level: LevelType, value: LevelData)

    /**
     * Give XP, or take it away when negative.
     *
     * Implementation notes:
     * - `break`: Cannot price this level down; stop rather than looping on a bad curve.
     *
     * @param level  The level type.
     * @param xp     The XP.
     * @param player The player, or null.
     */
    fun gainXP(level: LevelType, xp: Double, player: Player?) {
        val currentData = this[level]

        if (xp >= 0) {
            gainPositiveXP(level, xp, player)
            return
        }

        var remaining = currentData.xp + xp
        var currentLevel = currentData.level

        while (remaining < 0 && currentLevel > 1) {
            val refund = level.getXPRequired(currentLevel - 1)
            if (!refund.isFinite() || refund <= 0.0) {
                break
            }

            currentLevel--
            remaining += refund
        }

        this[level] = LevelData(maxOf(a = 1, b = currentLevel), maxOf(a = 0.0, b = remaining).takeIf { it.isFinite() } ?: 0.0)
    }

    /**
     * Give levels, or take them away when negative. Resets XP.
     *
     * @param level  The level type.
     * @param levels The levels.
     * @param player The player, or null.
     */
    fun gainLevels(level: LevelType, levels: Int, player: Player?) {
        val currentData = this[level]

        if (levels <= 0) {
            this[level] = LevelData(maxOf(a = 1, b = currentData.level + levels), 0.0)
            return
        }

        var data = LevelData(currentData.level, 0.0)
        repeat(levels) {
            val step = LevelData(data.level + 1, data.xp)
            this[level] = step
            level.handleLevelUp(step.level, itemStack, player)
            data = reread(level)
        }
    }

    /**
     * Give XP one level at a time, saving each level before its level-up effects run so that
     * effects changing the item are not overwritten.
     */
    private fun gainPositiveXP(level: LevelType, xp: Double, player: Player?) {
        var owed = xp
        var data = this[level]
        var progressing = true

        while (progressing) {
            val change = LevelProgression.progress(
                curve = level.curve,
                currentLevel = data.level,
                currentXp = data.xp,
                amount = owed
            )
            val nextLevel = change.levelsGained?.first
            progressing = nextLevel != null && nextLevel != change.newLevel

            if (nextLevel == null) {
                this[level] = LevelData(change.newLevel, change.newXp)
            } else {
                val cost = if (level.curve.freeLevel == nextLevel) 0.0 else level.curve.xpToReach(nextLevel)
                owed = (data.xp + owed - cost).coerceAtLeast(0.0)
                this[level] = LevelData(nextLevel, if (progressing) 0.0 else change.newXp)
                level.handleLevelUp(nextLevel, itemStack, player)
                data = reread(level)
            }
        }
    }

    /**
     * Reload the stored data from the item, as level-up effects can change it.
     */
    protected open fun refresh() {
    }

    private fun reread(level: LevelType): LevelData {
        refresh()
        return this[level]
    }

    /**
     * Set the level. Resets XP.
     *
     * @param level    The level type.
     * @param newLevel The new level.
     * @param player   The player, or null.
     */
    fun setLevel(level: LevelType, newLevel: Int, player: Player?) {
        require(newLevel >= 0) { "Level must be positive" }

        val currentLevel = this[level]
        this[level] = LevelData(newLevel, 0.0)

        if (newLevel > currentLevel.level) {
            level.handleLevelUp(newLevel, itemStack, player)
        }
    }
}
