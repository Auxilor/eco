package wiki.ecohub.modules.effectssystem.internal.trigger.item

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerItemConsumeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `drink`, which fires when the player drinks a potion, honey bottle, milk bucket or stew.
 */
object TriggerDrink : Trigger("drink") {
    override val description = "Fires when the player drinks a potion, honey bottle, milk bucket or stew."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item that was consumed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [PlayerItemConsumeEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerItemConsumeEvent) {
        if (!isDrink(event.item.type)) {
            return
        }
        val player = event.player
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                item = event.item
            )
        )
    }

    private fun isDrink(material: Material): Boolean {
        return material == materialOf("minecraft:beetroot_soup") ||
            material == materialOf("minecraft:mushroom_stew") ||
            material == materialOf("minecraft:suspicious_stew") ||
            material == materialOf("minecraft:rabbit_stew") ||
            material == materialOf("minecraft:potion") ||
            material == materialOf("minecraft:honey_bottle") ||
            material == materialOf("minecraft:glass_bottle")
    }
}
