package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.entity.Tameable
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the player is (or is not) the owner of the tamed victim entity.
 *
 * Registered as the `is_tamed_entity_owner` filter; its value is read from the `is_tamed_entity_owner` key.
 */
object FilterIsTamedEntityOwner : Filter<NoCompileData, Boolean>("is_tamed_entity_owner") {
    override val description = "Matches when the player is (or is not) the owner of the tamed victim entity."
    override val categories = setOf("entity")
    override val valueType = ArgType.BOOLEAN

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val victim = data.victim
        val damager = data.player

        if (victim !is Tameable || damager == null) return !value

        return victim.owner?.uniqueId == damager.uniqueId == value
    }
}
