package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.entity.Boss
import org.bukkit.entity.ElderGuardian
import org.bukkit.entity.Warden
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim is (or is not) a boss entity.
 *
 * Registered as the `is_boss` filter; its value is read from the `is_boss` key.
 */
object FilterIsBoss : Filter<NoCompileData, Boolean>("is_boss") {
    override val description = "Matches when the victim is (or is not) a boss entity."
    override val categories = setOf("entity")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val entity = data.victim ?: return true
        return (entity is Boss || entity is ElderGuardian || entity is Warden) == value
    }
}
