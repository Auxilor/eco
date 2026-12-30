package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.Monster
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Forces the victim monster to target the player.
 */
object EffectTargetPlayer : Effect<NoCompileData>("target_player") {
    override val description = "Forces the victim monster to target the player."
    override val categories = setOf("meta", "entity")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val victim = data.victim as? Monster ?: return false

        victim.target = player

        return true
    }
}
