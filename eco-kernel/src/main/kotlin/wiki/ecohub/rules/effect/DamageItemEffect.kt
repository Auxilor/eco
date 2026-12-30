package wiki.ecohub.rules.effect

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.applyDamage
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.unbreakable
import wiki.ecohub.rules.trigger.TriggerData

/**
 * An effect that takes `damage` durability from the items [getItems] returns.
 *
 * Unbreakable items, carved pumpkins and player heads are skipped. For players, a
 * `PlayerItemDamageEvent` is called first and its damage is used unless it is cancelled.
 *
 * @param id The effect ID.
 */
abstract class DamageItemEffect(id: String) : Effect<NoCompileData>(id) {
    final override val arguments = arguments {
        require(
            name = "damage",
            message = "You must specify the amount of damage!",
            description = "The amount of durability damage to apply to the item. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    /**
     * Get the items to damage.
     *
     * @param data The trigger data.
     * @return The items.
     */
    abstract fun getItems(data: TriggerData): List<ItemStack>

    final override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: data.player ?: return false

        val damage = config.getIntFromExpression("damage", data)

        val items = getItems(data)
            .filterNot { it.type == materialOf("minecraft:carved_pumpkin") }
            .filterNot { it.type == materialOf("minecraft:player_head") }

        var success = false

        for (item in items) {
            val meta = item

            if (meta.unbreakable) {
                continue
            }

            if (victim is Player) {
                @Suppress("DEPRECATION")
                val event = PlayerItemDamageEvent(victim, item, damage)
                Bukkit.getPluginManager().callEvent(event)
                if (!event.isCancelled) {
                    item.applyDamage(event.damage, victim)
                    success = true
                }
            } else {
                item.applyDamage(damage, null)
                success = true
            }
        }

        return success
    }
}
