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
 * Adds to the distance at which the entity's below name text is visible.
 *
 * Reads `distance`.
 */
object EffectBelowNameDistance : AttributeEffect(
    "below_name_distance",
    Prerequisite.hasVersion(major = 26, minor = 2, patch = 0),
    { Attribute.BELOW_NAME_DISTANCE },
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to the distance at which the entity's below name text is visible."
    override val categories = setOf("visual", "entity", "attribute")

    override val additionalInfo = listOf("Requires Minecraft 26.2 or newer.")

    override val arguments = arguments {
        require(
            name = "distance",
            message = "You must specify the amount of distance to add!",
            description = "The number of blocks to add to the below name distance. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("distance", entity as? Player)
}
