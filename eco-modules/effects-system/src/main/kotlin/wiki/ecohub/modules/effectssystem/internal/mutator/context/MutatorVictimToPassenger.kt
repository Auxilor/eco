package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the victim to the entity that is riding the victim.
 *
 * Registered as the `victim_to_passenger` mutator.
 */
object MutatorVictimToPassenger : Mutator<NoCompileData>("victim_to_passenger") {
    override val description = "Sets the victim to the entity that is riding the victim."

    override val categories = setOf("victim", "entity")

    override val additionalInfo = listOf("No-ops if the victim has no living entity riding it.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            victim = data.victim?.run { passengers.filterIsInstance<LivingEntity>().firstOrNull() } ?: return data
        )
    }
}
