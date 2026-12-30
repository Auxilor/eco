package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.Location
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val BLOCK_CENTRE = 0.5

/**
 * Teleports the player down to the lowest safe standing position at their coordinates.
 */
object EffectTeleportToLowestBlock : Effect<NoCompileData>("teleport_to_lowest_block") {
    override val description = "Teleports the player down to the lowest safe standing position at their coordinates."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = player.location
        val world = location.world ?: return false

        for (y in world.minHeight until location.blockY) {
            val floor = world.getBlockAt(location.blockX, y, location.blockZ)
            val feet = world.getBlockAt(location.blockX, y + 1, location.blockZ)
            val head = world.getBlockAt(location.blockX, y + 2, location.blockZ)

            if (!floor.type.isSolid || !feet.isPassable || !head.isPassable) {
                continue
            }

            player.teleportRegionAware(
                Location(
                    world,
                    location.blockX + BLOCK_CENTRE,
                    (y + 1).toDouble(),
                    location.blockZ + BLOCK_CENTRE,
                    location.yaw,
                    location.pitch
                )
            )

            return true
        }

        return false
    }
}
