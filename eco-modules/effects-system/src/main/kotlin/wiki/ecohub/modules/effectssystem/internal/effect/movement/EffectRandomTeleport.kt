package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player to a random location within a radius, landing on the highest safe block.
 *
 * Reads `radius` and `min_radius`.
 */
object EffectRandomTeleport : Effect<NoCompileData>("random_teleport") {
    private const val MAX_ATTEMPTS = 1000

    override val description = "Teleports the player to a random location within a radius, landing on the highest safe block."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The maximum distance from the player's current position to teleport. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        optional(
            "min_radius",
            description = "The minimum distance from the player's current position to teleport. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "%level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val radius = config.getIntFromExpression("radius", data)
        if (radius < 0) return false
        val minRadius = (config.getOrNull("min_radius") { getIntFromExpression(it, data) } ?: 0).coerceAtLeast(0)

        val loc = player.location.clone()
        val world = loc.world ?: return false

        var offsetX: Int
        var offsetZ: Int
        var attempts = 0
        do {
            if (attempts++ >= MAX_ATTEMPTS) return false
            offsetX = NumberUtils.randInt(min = -radius, max = radius)
            offsetZ = NumberUtils.randInt(min = -radius, max = radius)
        } while (offsetX * offsetX + offsetZ * offsetZ < minRadius * minRadius)

        loc.x += offsetX
        loc.z += offsetZ

        if (!loc.isReachable()) {
            plugin.scheduler.atLocation(loc).run { teleportToSurface(player, world, loc) }
            return true
        }

        return teleportToSurface(player, world, loc)
    }

    private fun teleportToSurface(player: Player, world: World, loc: Location): Boolean {
        loc.y = world.getHighestBlockYAt(loc).toDouble() + 1

        if (loc.y < world.minHeight || loc.y > world.maxHeight) return false

        player.teleportRegionAware(loc)

        return true
    }
}
