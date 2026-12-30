package wiki.ecohub.modules.effectssystem.internal.effect.combat

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.setAttributeBaseValue
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Temporarily multiplies the victim's movement speed for a given duration.
 *
 * Reads `multiplier` and `duration`.
 */
object EffectVictimSpeedMultiplier : Effect<NoCompileData>("victim_speed_multiplier") {
    override val description = "Temporarily multiplies the victim's movement speed for a given duration."
    override val categories = setOf("movement", "combat", "attribute")

    private const val META_KEY = "libreforge-vms"

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the speed multiplier!",
            description = "The value to multiply the victim's movement speed by. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 - %level% * 0.02"
        )
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "How many ticks the speed change lasts. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false
        val attributeValue = victim.getAttributeValue("minecraft:movement_speed") ?: return false
        val duration = config.getIntFromExpression("duration", data)

        if (duration < 1) {
            return false
        }

        if (victim.hasMetadata(META_KEY)) {
            return false
        }

        victim.setAttributeBaseValue("minecraft:movement_speed", attributeValue * config.getDoubleFromExpression("multiplier", data))

        victim.setPluginMetadata(META_KEY, true)

        plugin.scheduler.onEntity(victim).runLater(duration.toLong()) {
            victim.setAttributeBaseValue("minecraft:movement_speed", attributeValue)
            victim.removePluginMetadata(META_KEY)
        }

        return true
    }
}
