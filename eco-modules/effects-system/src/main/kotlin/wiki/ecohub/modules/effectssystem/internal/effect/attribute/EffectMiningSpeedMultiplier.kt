package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Multiplies the player's overall block-break speed while the holder is active.
 *
 * Reads `multiplier`.
 */
object EffectMiningSpeedMultiplier : AttributeEffect(
    "mining_speed_multiplier",
    "minecraft:block_break_speed",
    AttributeModifier.Operation.MULTIPLY_SCALAR_1
) {
    override val description = "Multiplies the player's overall block-break speed while the holder is active."
    override val categories = setOf("world", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the mining speed multiplier!",
            description = "The mining speed multiplier to apply (e.g. 2 = double speed). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.02"
        )
    }

    override fun canApplyTo(entity: LivingEntity): Boolean = entity is Player

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("multiplier", entity as? Player) - 1
}
