package wiki.ecohub.modules.effectssystem.internal.effect.attribute

import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.rules.effect.AttributeEffect

/**
 * Adds to how much the entity bounces when it lands.
 *
 * Reads `bounciness`.
 */
object EffectBounciness : AttributeEffect(
    "bounciness",
    Prerequisite.hasVersion(major = 26, minor = 2, patch = 0),
    { Attribute.BOUNCINESS },
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to how much the entity bounces when it lands."
    override val categories = setOf("movement", "attribute")

    override val additionalInfo = listOf("Requires Minecraft 26.2 or newer.")

    override val arguments = arguments {
        require(
            name = "bounciness",
            message = "You must specify the amount of bounciness to add!",
            description = "The amount of bounciness to add, as a fraction between 0 and 1. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.1"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("bounciness", entity as? Player)
}
