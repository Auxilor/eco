package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.Bukkit
import org.bukkit.Location
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player to a specific coordinate in a named world.
 *
 * Reads `world`, `x`, `y` and `z`.
 */
object EffectTeleportTo : Effect<NoCompileData>("teleport_to") {
    override val description = "Teleports the player to a specific coordinate in a named world."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "world",
            message = "You must specify the world to go to!",
            description = "The name of the world to teleport to.",
            type = ArgType.STRING,
            example = "world_nether"
        )
        require(
            name = "x",
            message = "You must specify the x coordinate!",
            description = "The X coordinate to teleport to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "100"
        )
        require(
            name = "y",
            message = "You must specify the y coordinate!",
            description = "The Y coordinate to teleport to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "64"
        )
        require(
            name = "z",
            message = "You must specify the z coordinate!",
            description = "The Z coordinate to teleport to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "-200"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val world = Bukkit.getServer().getWorld(config.getFormattedString("world", data)) ?: return false
        val loc = Location(
            world,
            config.getDoubleFromExpression("x", data),
            config.getDoubleFromExpression("y", data),
            config.getDoubleFromExpression("z", data)
        )

        player.teleportRegionAware(loc)

        return true
    }
}
