package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Adds a flat value to the player's explosion knockback resistance attribute.
 *
 * Reads `multiplier`.
 */
object EffectExplosionKnockbackResistanceMultiplier : AttributeEffect("explosion_knockback_resistance_multiplier",
    "minecraft:explosion_knockback_resistance",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds a flat value to the player's explosion knockback resistance attribute."
    override val categories = setOf("combat", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the explosion knockback resistance multiplier!",
            description = "The value to add to the explosion knockback resistance attribute. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.1"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity): Double {
        val multiplier = config.getDoubleFromExpression("multiplier", entity as? Player)
        val value = multiplier - 1.0

        return value
    }
}
