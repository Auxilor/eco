package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.data.pdc.getPersistentData
import wiki.ecohub.game.entity.isBoss
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim is not a boss entity.
 *
 * Registered as the `only_non_bosses` filter; its value is read from the `only_non_bosses` key.
 */
@Deprecated("Use is_boss instead")
object FilterOnlyNonBosses : Filter<NoCompileData, Boolean>("only_non_bosses") {
    override val description = "Matches when the victim is not a boss entity."
    override val categories = setOf("entity")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Deprecated: use is_boss instead.", "Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val entity = data.victim ?: return true
        return (entity.isBoss || entity.typeKey == "minecraft:elder_guardian"
            || entity.getPersistentData("ecobosses:boss", String::class) != null) != value
    }
}
