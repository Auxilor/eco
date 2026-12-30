package wiki.ecohub.modules.effectssystem.internal.filter.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim is (or is not) at maximum health.
 *
 * Registered as the `on_max_health` filter; its value is read from the `on_max_health` key.
 */
object FilterOnMaxHealth : Filter<NoCompileData, Boolean>("on_max_health") {
    override val description = "Matches when the victim is (or is not) at maximum health."
    override val categories = setOf("entity")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val entity = data.victim ?: return true

        val maxHealth = entity.getAttributeValue("minecraft:max_health")
        val onMaxHealth = entity.health == maxHealth

        return onMaxHealth == value
    }
}
