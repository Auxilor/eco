package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Permanently adds bonus oxygen (air bubbles) to the player while the holder is active.
 *
 * Reads `amount`.
 */
object EffectOxygenBonus : AttributeEffect(
    "oxygen_bonus",
    "minecraft:oxygen_bonus",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Permanently adds bonus oxygen (air bubbles) to the player while the holder is active."
    override val categories = setOf("player", "attribute")

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the oxygen bonus to add!",
            description = "The flat amount of oxygen bonus to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.1"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity): Double =
        config.getDoubleFromExpression("amount", entity as? Player)
}
