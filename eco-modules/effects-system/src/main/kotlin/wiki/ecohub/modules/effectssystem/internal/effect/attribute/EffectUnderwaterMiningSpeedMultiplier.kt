package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the player's mining speed while submerged underwater.
 *
 * Reads `multiplier`.
 */
object EffectUnderwaterMiningSpeedMultiplier : AttributeEffect(
    "underwater_mining_speed_multiplier",
    "minecraft:submerged_mining_speed",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the player's mining speed while submerged underwater."
    override val categories = setOf("world", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the mining speed multiplier!",
            description = "The multiplier to apply to underwater mining speed. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.02"
        )
    }

    override fun canApplyTo(entity: LivingEntity): Boolean = entity is Player

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
