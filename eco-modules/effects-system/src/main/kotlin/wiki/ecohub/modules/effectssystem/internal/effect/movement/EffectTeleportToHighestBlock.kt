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
 * Teleports the player straight up to the highest block at their coordinates.
 */
object EffectTeleportToHighestBlock : Effect<NoCompileData>("teleport_to_highest_block") {
    override val description = "Teleports the player straight up to the highest block at their coordinates."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = player.location
        val world = location.world ?: return false

        val y = world.getHighestBlockYAt(location)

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
}
