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
 * Adds to the range at which the entity transmits its waypoint to others.
 *
 * Reads `range`.
 */
object EffectWaypointTransmitRange : AttributeEffect(
    "waypoint_transmit_range",
    Prerequisite.hasVersion(major = 1, minor = 21, patch = 6),
    { Attribute.WAYPOINT_TRANSMIT_RANGE },
    AttributeModifier.Operation.ADD_NUMBER
) {
    override val description = "Adds to the range at which the entity transmits its waypoint to others."
    override val categories = setOf("player", "attribute")

    override val arguments = arguments {
        require(
            name = "range",
            message = "You must specify the amount of range to add!",
            description = "The number of blocks to add to the waypoint transmit range. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 100"
        )
    }

    override fun getValue(config: Config, entity: LivingEntity) =
        config.getDoubleFromExpression("range", entity as? Player)
}
