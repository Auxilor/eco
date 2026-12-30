package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Mob
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Use item.
 *
 * @property item      The item.
 * @property sound     The namespaced key of the sound to play on use.
 * @property condition The condition when to use the item.
 */
data class EcoEntityGoalUseItem(
    val item: ItemStack,
    val sound: String,
    val condition: (LivingEntity) -> Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:use_item"
}
