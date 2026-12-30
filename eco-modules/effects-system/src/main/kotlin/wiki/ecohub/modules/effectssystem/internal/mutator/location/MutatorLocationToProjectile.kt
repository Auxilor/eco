package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to the projectile's current position.
 *
 * Registered as the `location_to_projectile` mutator.
 */
object MutatorLocationToProjectile : Mutator<NoCompileData>("location_to_projectile") {
    override val description = "Sets the location to the projectile's current position."

    override val categories = setOf("location", "entity")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PROJECTILE becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            location = data.projectile?.location
        )
    }
}
