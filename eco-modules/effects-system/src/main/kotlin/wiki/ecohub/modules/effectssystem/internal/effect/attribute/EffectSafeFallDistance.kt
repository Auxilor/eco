package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Increases the player's safe fall distance, reducing fall damage taken.
 *
 * Reads `distance`.
 */
object EffectSafeFallDistance : AttributeEffect(
    "safe_fall_distance",
    "minecraft:safe_fall_distance",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Increases the player's safe fall distance, reducing fall damage taken."
    override val categories = setOf("movement", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "distance",
            message = "You must specify the increase in safe fall distance!",
            description = "The number of extra blocks the player can fall safely. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("distance", entity as? Player)
}
