package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Swaps the item in the player's main hand with whatever they are wearing on their head.
 */
object EffectWearHeldItem : Effect<NoCompileData>("wear_held_item") {
    override val description = "Swaps the item in the player's main hand with whatever they are wearing on their head."
    override val categories = setOf("player", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val inventory = player.inventory

        val held = inventory.itemInMainHand.takeUnless { it.type.isAir }
        val helmet = inventory.helmet?.takeUnless { it.type.isAir }

        if (held == null && helmet == null) {
            return false
        }

        inventory.setItem(EquipmentSlot.HEAD, held)
        inventory.setItem(EquipmentSlot.HAND, helmet)

        return true
    }
}
