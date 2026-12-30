package wiki.ecohub.modules.effectssystem.internal.effect.combat

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Instantly kills the victim entity.
 */
object EffectKill : Effect<NoCompileData>("kill") {
    override val description = "Instantly kills the victim entity."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        victim.health = 0.0

        return true
    }
}
