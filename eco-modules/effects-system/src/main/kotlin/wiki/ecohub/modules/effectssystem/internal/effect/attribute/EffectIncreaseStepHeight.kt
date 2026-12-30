package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Increases the player's step height, allowing them to walk up taller blocks without jumping.
 *
 * Reads `height`.
 */
object EffectIncreaseStepHeight : AttributeEffect(
    "increase_step_height",
    "minecraft:step_height",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Increases the player's step height, allowing them to walk up taller blocks without jumping."
    override val categories = setOf("movement", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "height",
            message = "You must specify the increase in step height!",
            description = "The number of extra blocks the player can step up automatically. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0.5 + %level% * 0.1"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("height", entity as? Player)
}
