package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Adds to the fraction of attack damage dealt by sweeping attacks.
 *
 * Reads `ratio`.
 */
object EffectSweepingDamageRatio : AttributeEffect(
    "sweeping_damage_ratio",
    "minecraft:sweeping_damage_ratio",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to the fraction of attack damage dealt by sweeping attacks."
    override val categories = setOf("combat", "attribute")

    override val arguments = arguments {
        require(
            name = "ratio",
            message = "You must specify the amount of ratio to add!",
            description = "The ratio to add, as a fraction between 0 and 1. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.1"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("ratio", entity as? Player)
}
