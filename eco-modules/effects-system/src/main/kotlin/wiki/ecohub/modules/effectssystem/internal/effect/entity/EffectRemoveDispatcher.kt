package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Removes (despawns) the dispatcher entity. Has no effect if the dispatcher is a player.
 */
object EffectRemoveDispatcher : Effect<NoCompileData>("remove_dispatcher") {
    override val description = "Removes (despawns) the dispatcher entity. Has no effect if the dispatcher is a player."
    override val categories = setOf("combat", "entity")

    override val isPermanent: Boolean
        get() = false

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val dispatcher = data.dispatcher.get<LivingEntity>() ?: return false

        if (dispatcher is Player) {
            return false
        }

        dispatcher.remove()

        return true
    }
}
