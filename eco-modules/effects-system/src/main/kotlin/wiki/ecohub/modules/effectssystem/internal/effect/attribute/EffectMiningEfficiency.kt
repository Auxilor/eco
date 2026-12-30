package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Increases the player's mining efficiency attribute while the holder is active.
 *
 * Reads `amount`.
 */
object EffectMiningEfficiency : AttributeEffect(
    "mining_efficiency",
    "minecraft:mining_efficiency",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Increases the player's mining efficiency attribute while the holder is active."
    override val categories = setOf("world", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of efficiency to add!",
            description = "The flat amount of mining efficiency to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.1"
        )
    }

    override fun canApplyTo(entity: LivingEntity): Boolean = entity is Player

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("amount", entity as? Player)
}
