package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim to whoever shot the projectile.
 *
 * Registered as the `projectile_shooter_as_victim` mutator.
 */
object MutatorProjectileShooterAsVictim : Mutator<NoCompileData>("projectile_shooter_as_victim") {
    override val description = "Sets the victim to whoever shot the projectile."

    override val categories = setOf("victim", "entity")

    override val additionalInfo = listOf("Sets victim to null if the projectile was not shot by a living entity.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PROJECTILE becomes TriggerParameter.VICTIM
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            victim = data.projectile?.shooter as? LivingEntity
        )
    }
}
