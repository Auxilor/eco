package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes (despawns) the victim entity. Has no effect if the victim is a player.
 */
object EffectRemoveVictim : Effect<NoCompileData>("remove_victim") {
    override val description = "Removes (despawns) the victim entity. Has no effect if the victim is a player."
    override val categories = setOf("combat", "entity")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        if (victim is Player) {
            return false
        }

        victim.remove()

        return true
    }
}
