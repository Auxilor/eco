package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.entity.Creature
import org.bukkit.entity.Monster
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim is (or is not) a passive creature.
 *
 * Registered as the `is_passive` filter; its value is read from the `is_passive` key.
 */
object FilterIsPassive : Filter<NoCompileData, Boolean>("is_passive") {
    override val description = "Matches when the victim is (or is not) a passive creature."
    override val categories = setOf("entity")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val entity = data.victim ?: return true

        return (entity is Creature && entity !is Monster) == value
    }
}
