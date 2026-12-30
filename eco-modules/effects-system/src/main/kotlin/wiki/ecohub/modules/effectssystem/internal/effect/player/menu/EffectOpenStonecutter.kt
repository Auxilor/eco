package wiki.ecohub.modules.effectssystem.internal.effect.player.menu

import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.menus.helper.openWorkstation
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.modules.menus.view.EcoWorkstation

/**
 * Opens a virtual stonecutter GUI for the player.
 */
@RequiresModule("menus")
object EffectOpenStonecutter : Effect<NoCompileData>("open_stonecutter") {
    override val description = "Opens a virtual stonecutter GUI for the player."
    override val categories = setOf("player", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        player.openWorkstation(EcoWorkstation.STONECUTTER)

        return true
    }
}
