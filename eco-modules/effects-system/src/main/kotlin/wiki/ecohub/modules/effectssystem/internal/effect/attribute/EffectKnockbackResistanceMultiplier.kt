package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the player's knockback resistance, reducing how far they are pushed when hit.
 *
 * Reads `multiplier`.
 */
object EffectKnockbackResistanceMultiplier : AttributeEffect("knockback_resistance_multiplier",
    "minecraft:knockback_resistance",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Multiplies the player's knockback resistance, reducing how far they are pushed when hit."
    override val categories = setOf("combat", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the knockback resistance multiplier!",
            description = "The knockback resistance multiplier to apply. Supports expressions.",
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
