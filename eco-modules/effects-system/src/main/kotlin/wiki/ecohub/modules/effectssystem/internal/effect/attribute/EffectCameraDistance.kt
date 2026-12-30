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
 * Adds to the distance the third person camera sits behind the player.
 *
 * Reads `distance`.
 */
object EffectCameraDistance : AttributeEffect(
    "camera_distance",
    Prerequisite.hasVersion(major = 1, minor = 21, patch = 6),
    { Attribute.CAMERA_DISTANCE },
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to the distance the third person camera sits behind the player."
    override val categories = setOf("visual", "player", "attribute")

    override val arguments = arguments {
        require(
            name = "distance",
            message = "You must specify the amount of distance to add!",
            description = "The number of blocks to add to the camera distance. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("distance", entity as? Player)
}
