package wiki.ecohub.modules.effectssystem.internal.filter.combat

import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the attack is (or is not) a sweep attack.
 *
 * Registered as the `swept` filter; its value is read from the `swept` key.
 */
object FilterSwept : Filter<NoCompileData, Boolean>("swept") {
    override val description = "Matches when the attack is (or is not) a sweep attack."
    override val categories = setOf("combat")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when the event is not a damage event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val cause = (data.event as? EntityDamageEvent)?.cause ?: return true
        return cause == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK == value
    }
}
