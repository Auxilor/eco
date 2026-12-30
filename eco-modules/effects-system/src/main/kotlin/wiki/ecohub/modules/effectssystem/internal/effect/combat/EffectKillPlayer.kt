package wiki.ecohub.modules.effectssystem.internal.effect.combat

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Kills the player.
 */
object EffectKillPlayer : Effect<NoCompileData>("kill_player") {
    override val description = "Kills the player."
    override val categories = setOf("combat", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        player.health = 0.0

        return true
    }
}
