package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to be tempted by a set item.
 *
 * @property speed       The speed at which the entity follows the item.
 * @property items       The items that the entity will be attracted by.
 * @property canBeScared If the entity can be scared and lose track of the item.
 */
data class EcoEntityGoalTempt(
    val speed: Double,
    val items: Collection<(ItemStack) -> Boolean>,
    val canBeScared: Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:tempt"
}
