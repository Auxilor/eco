package wiki.ecohub.game.drop

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.concurrent.ConcurrentHashMap

/**
 * A drop queue that merges every push for a player into one batch, delivered later by the collation task.
 *
 * Direct queues are pushed straight away.
 *
 * @param player The player the drops are for.
 */
class EcoFastCollatedDropQueue(player: Player) : EcoDropQueue(player) {
    override fun push() {
        if (isDirect) {
            super.push()
            return
        }

        val fetched = COLLATED_MAP[player]

        if (fetched == null) {
            COLLATED_MAP[player] = CollatedDrops(items, location, xp, hasTelekinesis)
        } else {
            fetched.addDrops(items)
            fetched.location = location
            fetched.addXp(xp)
            if (this.hasTelekinesis) {
                fetched.forceTelekinesis()
            }

            COLLATED_MAP[player] = fetched
        }
    }

    /**
     * The drops collated for a player so far.
     *
     * @property drops The items.
     * @property location Where the drops land, taken from the latest push.
     * @property xp The experience.
     * @property telekinetic Whether the drops go straight into the player's inventory.
     */
    class CollatedDrops(
        val drops: MutableList<ItemStack>,
        var location: Location,
        var xp: Int,
        var telekinetic: Boolean
    ) {
        /**
         * Add items.
         *
         * @param toAdd The items.
         * @return This batch.
         */
        fun addDrops(toAdd: List<ItemStack>): CollatedDrops {
            drops.addAll(toAdd)
            return this
        }

        /**
         * Add experience.
         *
         * @param xp The experience.
         * @return This batch.
         */
        fun addXp(xp: Int): CollatedDrops {
            this.xp += xp
            return this
        }

        /**
         * Send the drops straight into the player's inventory.
         */
        fun forceTelekinesis() {
            telekinetic = true
        }
    }

    /**
     * Holds the pending batches.
     */
    companion object {
        /**
         * The batch waiting to be delivered for each player.
         */
        val COLLATED_MAP: MutableMap<Player, CollatedDrops> = ConcurrentHashMap()
    }
}
