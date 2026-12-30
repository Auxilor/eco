package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the flying speed of a flying entity.
 *
 * Reads `multiplier`.
 */
object EffectFlyingSpeedMultiplier : AttributeEffect(
    "flying_speed_multiplier",
    "minecraft:flying_speed",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the flying speed of a flying entity."
    override val categories = setOf("movement", "entity", "attribute")

    override val additionalInfo = listOf("Only affects entities that fly naturally, such as bees. It does not change player creative flight speed.")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the flying speed multiplier!",
            description = "The flying speed multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
