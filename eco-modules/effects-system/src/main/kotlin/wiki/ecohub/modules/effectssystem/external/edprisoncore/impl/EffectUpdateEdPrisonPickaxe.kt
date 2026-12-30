package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.modules.pickaxe.PickaxeUtils
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `update_edprison_pickaxe`.
 *
 * Forces an update of the player's EdPrison pickaxe, refreshing its stats and enchantments.
 */
object EffectUpdateEdPrisonPickaxe : Effect<NoCompileData>("update_edprison_pickaxe") {
    override val description = "Forces an update of the player's EdPrison pickaxe, refreshing its stats and enchantments."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        PickaxeUtils.updatePickaxe(player)

        return true
    }
}
