package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.Bukkit
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Tameable
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the victim to the tamed entity's owner.
 *
 * Registered as the `victim_to_owner` mutator.
 */
object MutatorVictimToOwner : Mutator<NoCompileData>("victim_to_owner") {
    override val description = "Sets the victim to the tamed entity's owner."

    override val categories = setOf("victim")

    override val additionalInfo = listOf("No-ops if the victim is not a Tameable or has no owner.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val victim = data.victim as? Tameable
        val ownerId = victim?.run { owner?.uniqueId }

        return data.copy(victim = ownerId?.let { Bukkit.getServer().getEntity(it) } as? LivingEntity)
    }
}
