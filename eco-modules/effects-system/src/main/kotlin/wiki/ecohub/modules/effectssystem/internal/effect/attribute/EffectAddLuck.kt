package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Permanently increases the player's luck attribute while the holder is active.
 *
 * Reads `amount`.
 */
object EffectAddLuck : AttributeEffect(
    "add_luck",
    "minecraft:luck",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Permanently increases the player's luck attribute while the holder is active."
    override val categories = setOf("player", "attribute")

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of luck to add!",
            description = "The amount of luck to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity): Double =
        config.getDoubleFromExpression("amount", entity as? Player)
}
