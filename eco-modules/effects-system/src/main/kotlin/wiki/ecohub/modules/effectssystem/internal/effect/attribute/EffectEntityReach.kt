package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Increases the player's entity interaction range while the holder is active.
 *
 * Reads `reach`.
 */
object EffectEntityReach : AttributeEffect(
    "entity_reach",
    "minecraft:entity_interaction_range",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Increases the player's entity interaction range while the holder is active."
    override val categories = setOf("player", "attribute")

    override val arguments = arguments {
        require(
            name = "reach",
            message = "You must specify the amount of reach to add!",
            description = "The number of blocks to add to the entity interaction range. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
    }

    override fun canApplyTo(entity: LivingEntity): Boolean = entity is Player

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("reach", entity as? Player)
}
