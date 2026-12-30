package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Immediately extinguishes any fire on the player.
 */
object EffectExtinguish : Effect<NoCompileData>("extinguish") {
    override val description = "Immediately extinguishes any fire on the player."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        player.fireTicks = 0

        return true
    }
}
