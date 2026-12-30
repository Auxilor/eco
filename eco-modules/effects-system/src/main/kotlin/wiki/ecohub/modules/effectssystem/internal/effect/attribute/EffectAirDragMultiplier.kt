package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the drag the entity experiences while moving through air.
 *
 * Reads `multiplier`.
 */
object EffectAirDragMultiplier : AttributeEffect(
    "air_drag_multiplier",
    Prerequisite.hasVersion(major = 26, minor = 2, patch = 0),
    { Attribute.AIR_DRAG_MODIFIER },
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the drag the entity experiences while moving through air."
    override val categories = setOf("movement", "attribute")

    override val additionalInfo = listOf("Requires Minecraft 26.2 or newer.")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the air drag multiplier!",
            description = "The air drag multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 - %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
