package wiki.ecohub.modules.effectssystem.internal.filter.combat

import org.bukkit.entity.Player
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityShootBowEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerMeleeAttack
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.charge
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the attack or bow shot is (or is not) fully charged.
 *
 * Registered as the `fully_charged` filter; its value is read from the `fully_charged` key.
 */
object FilterFullyCharged : Filter<NoCompileData, Boolean>("fully_charged") {
    override val description = "Matches when the attack or bow shot is (or is not) fully charged."
    override val categories = setOf("combat")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when the event is not an attack or bow shot event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        return when (val event = data.event) {
            is EntityDamageByEntityEvent -> {
                val player = event.damager as? Player ?: return true
                val cooldown = TriggerMeleeAttack.getAttackCooldown(player) ?: player.attackCooldown
                cooldown >= 1f == value
            }
            is EntityShootBowEvent -> {
                event.charge >= 1f == value
            }
            else -> {
                true
            }
        }
    }
}
