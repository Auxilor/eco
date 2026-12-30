package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Permanently increases or decreases the player's armor attribute while the holder is active.
 *
 * Reads `points`.
 */
object EffectArmor : AttributeEffect(
    "armor",
    "minecraft:armor",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Permanently increases or decreases the player's armor attribute while the holder is active."
    override val categories = setOf("combat", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "points",
            message = "You must specify the amount of points to add/remove!",
            description = "The number of armor points to add (or subtract if negative). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity): Double =
        config.getDoubleFromExpression("points", entity as? Player)
}
