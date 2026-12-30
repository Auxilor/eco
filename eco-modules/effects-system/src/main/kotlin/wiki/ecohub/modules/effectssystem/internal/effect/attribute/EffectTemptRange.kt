package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Adds to the range at which a mob is tempted by food held by a player.
 *
 * Reads `range`.
 */
object EffectTemptRange : AttributeEffect(
    "tempt_range",
    "minecraft:tempt_range",
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to the range at which a mob is tempted by food held by a player."
    override val categories = setOf("entity", "attribute")

    override val arguments = arguments {
        require(
            name = "range",
            message = "You must specify the amount of range to add!",
            description = "The number of blocks to add to the tempt range. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("range", entity as? Player)
}
