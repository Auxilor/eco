package wiki.ecohub.modules.effectssystem.internal.effect.entity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the custom name of the victim entity and makes it always visible.
 *
 * Reads `name`.
 */
object EffectNameEntity : Effect<NoCompileData>("name_entity") {
    override val description = "Sets the custom name of the victim entity and makes it always visible."
    override val categories = setOf("entity")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "name",
            message = "You must specify the name to set!",
            description = "The custom name to display above the entity. Supports placeholders.",
            type = ArgType.STRING,
            example = "%player_name%'s Wolf"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        victim.isCustomNameVisible = true
        @Suppress("DEPRECATION")
        victim.customName = config.getFormattedString("name", data)

        return true
    }
}
