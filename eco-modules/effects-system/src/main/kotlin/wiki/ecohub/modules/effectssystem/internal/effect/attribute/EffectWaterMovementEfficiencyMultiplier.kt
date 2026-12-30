package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the player's movement efficiency while in water.
 *
 * Reads `multiplier`.
 */
object EffectWaterMovementEfficiencyMultiplier : AttributeEffect(
    "water_movement_efficiency_multiplier",
    "minecraft:water_movement_efficiency",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the player's movement efficiency while in water."
    override val categories = setOf("movement", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the movement efficiency multiplier!",
            description = "The multiplier to apply to water movement efficiency. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
