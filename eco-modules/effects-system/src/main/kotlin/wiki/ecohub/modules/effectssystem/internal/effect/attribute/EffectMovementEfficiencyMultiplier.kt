package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the player's movement efficiency, reducing the speed penalty from blocks like soul sand.
 *
 * Reads `multiplier`.
 */
object EffectMovementEfficiencyMultiplier : AttributeEffect(
    "movement_efficiency_multiplier",
    "minecraft:movement_efficiency",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the player's movement efficiency, reducing the speed penalty from blocks like soul sand."
    override val categories = setOf("movement", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the movement efficiency multiplier!",
            description = "The movement efficiency multiplier to apply (e.g. 2 = double efficiency). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
