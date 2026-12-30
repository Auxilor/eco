package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the victim to the entity that the victim is riding.
 *
 * Registered as the `victim_to_vehicle` mutator.
 */
object MutatorVictimToVehicle : Mutator<NoCompileData>("victim_to_vehicle") {
    override val description = "Sets the victim to the entity that the victim is riding."

    override val categories = setOf("victim", "entity")

    override val additionalInfo = listOf("No-ops if the victim is not riding a living entity.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            victim = data.victim?.vehicle as? LivingEntity ?: return data
        )
    }
}
