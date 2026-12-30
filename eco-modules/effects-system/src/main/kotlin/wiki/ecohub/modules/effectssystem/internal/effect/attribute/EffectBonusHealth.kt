package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Permanently increases the player's max health while the holder is active.
 *
 * Reads `health`.
 */
object EffectBonusHealth : AttributeEffect(
    "bonus_health",
    "minecraft:max_health",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Permanently increases the player's max health while the holder is active."
    override val categories = setOf("player", "attribute")

    override val arguments = arguments {
        require(
            name = "health",
            message = "You must specify the bonus health to give!",
            description = "The amount of bonus max health to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
    }

    override val shouldReload = false

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("health", entity as? Player)

    override fun constrainAttribute(entity: LivingEntity, value: Double) {
        if (entity.health > value) {
            entity.health = value
        }
    }
}
