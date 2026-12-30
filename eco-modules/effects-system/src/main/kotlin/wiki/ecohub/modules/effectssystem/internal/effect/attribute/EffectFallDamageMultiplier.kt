package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the fall damage the entity takes.
 *
 * Reads `multiplier`.
 */
object EffectFallDamageMultiplier : AttributeEffect(
    "fall_damage_multiplier",
    "minecraft:fall_damage_multiplier",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the fall damage the entity takes."
    override val categories = setOf("movement", "combat", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the fall damage multiplier!",
            description = "The fall damage multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 - %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
