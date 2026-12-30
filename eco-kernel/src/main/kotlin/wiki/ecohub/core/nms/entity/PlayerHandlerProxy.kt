package wiki.ecohub.core.nms.entity

import org.bukkit.entity.Player

/**
 * Proxy for player experience handling.
 */
interface PlayerHandlerProxy {
    /**
     * Give a player experience points.
     *
     * @param player The player.
     * @param amount The amount of experience.
     * @param applyMending If the experience repairs mending items first.
     */
    fun giveExpAndApplyMending(player: Player, amount: Int, applyMending: Boolean)

    /**
     * Use experience to repair a random damaged item with mending, as vanilla does.
     *
     * @param amount The amount of experience.
     * @return The experience left after repairing.
     */
    fun Player.repairWithExp(amount: Int): Int
}
