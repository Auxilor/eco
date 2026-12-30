package wiki.ecohub.modules.effectssystem.internal.effect.player.inventory

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Closes any open inventory GUI for the player.
 */
object EffectCloseInventory : Effect<NoCompileData>("close_inventory") {
    override val description = "Closes any open inventory GUI for the player."
    override val categories = setOf("inventory", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        player.closeInventory()

        return true
    }
}
