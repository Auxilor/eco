package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the duration the player burns when on fire while the holder is active.
 *
 * Reads `multiplier`.
 */
object EffectBurningTimeMultiplier : AttributeEffect(
    "burning_time_multiplier",
    "minecraft:burning_time",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the duration the player burns when on fire while the holder is active."
    override val categories = setOf("combat", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the burning time multiplier!",
            description = "The burning time multiplier. Values below 1 reduce burn duration. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 - %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
