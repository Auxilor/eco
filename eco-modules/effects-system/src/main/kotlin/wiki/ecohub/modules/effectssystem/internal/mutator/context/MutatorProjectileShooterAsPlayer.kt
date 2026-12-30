package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the player to whoever shot the projectile.
 *
 * Registered as the `projectile_shooter_as_player` mutator.
 */
object MutatorProjectileShooterAsPlayer : Mutator<NoCompileData>("projectile_shooter_as_player") {
    override val description = "Sets the player to whoever shot the projectile."

    override val categories = setOf("player", "entity")

    override val additionalInfo = listOf("Sets player to null if the projectile was not shot by a player.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PROJECTILE becomes TriggerParameter.PLAYER
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            player = data.projectile?.shooter as? Player
        )
    }
}
