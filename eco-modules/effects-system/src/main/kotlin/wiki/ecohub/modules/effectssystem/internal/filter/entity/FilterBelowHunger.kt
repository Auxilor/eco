package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim's hunger level is at or below the given value.
 *
 * Registered as the `below_hunger` filter; its value is read from the `below_hunger` key.
 */
object FilterBelowHunger : Filter<NoCompileData, Double>("below_hunger") {
    override val description = "Matches when the victim's hunger level is at or below the given value."
    override val categories = setOf("entity", "player")
    override val valueType = ArgType.DOUBLE
    override val additionalInfo = listOf("Passes automatically when the victim is missing or is not a player.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Double = config.getDoubleFromExpression(key, data)

    override fun isMet(data: TriggerData, value: Double, compileData: NoCompileData): Boolean {
        val player = data.victim as? Player ?: return true

        return player.foodLevel <= value
    }
}
