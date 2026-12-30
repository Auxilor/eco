package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Scales the entity's size by a given multiplier.
 *
 * Reads `multiplier`.
 */
object EffectScale : AttributeEffect(
    "scale",
    "minecraft:scale",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Scales the entity's size by a given multiplier."
    override val categories = setOf("entity", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the scale multiplier!",
            description = "The scale multiplier to apply to the entity's size. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.05"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
