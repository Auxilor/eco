package wiki.ecohub.modules.effectssystem.internal.mutator.velocity

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the velocity to the projectile's current velocity.
 *
 * Registered as the `velocity_to_projectile` mutator.
 */
object MutatorVelocityToProjectile : Mutator<NoCompileData>("velocity_to_projectile") {
    override val description = "Sets the velocity to the projectile's current velocity."

    override val categories = setOf("movement", "entity")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PROJECTILE becomes TriggerParameter.VELOCITY
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            velocity = data.projectile?.velocity
        )
    }
}
