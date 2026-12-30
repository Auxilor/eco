package wiki.ecohub.modules.progression.item

import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.progression.level.LevelType

/**
 * Called when an item reaches a new level.
 *
 * @param who   The player.
 * @property item  The item.
 * @property level The new level.
 * @property type  The level type.
 */
class ItemLevelUpEvent(
    who: Player,
    val item: ItemStack,
    val level: Int,
    val type: LevelType
) : PlayerEvent(who) {
    override fun getHandlers() = handlerList

    /**
     * Bukkit handler list holder.
     */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the Bukkit handler list for this event.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}
