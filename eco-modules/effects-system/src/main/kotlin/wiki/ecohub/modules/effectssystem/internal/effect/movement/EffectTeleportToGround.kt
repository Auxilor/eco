package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.block.BlockFace
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player straight down to the first solid ground beneath them. Does nothing if that
 * ground is lava, fire or another harmful block.
 */
object EffectTeleportToGround : Effect<NoCompileData>("teleport_to_ground") {
    override val description = "Teleports the player straight down to the first solid ground beneath them. Does nothing if that ground is lava, fire or another harmful block."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    private val harmfulBlocks = setOf(
        materialOf("minecraft:lava"),
        materialOf("minecraft:fire"),
        materialOf("minecraft:soul_fire"),
        materialOf("minecraft:magma_block"),
        materialOf("minecraft:cactus"),
        materialOf("minecraft:campfire"),
        materialOf("minecraft:soul_campfire"),
        materialOf("minecraft:powder_snow"),
        materialOf("minecraft:sweet_berry_bush"),
        materialOf("minecraft:wither_rose")
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = player.location
        val world = location.world ?: return false

        var block = world.getBlockAt(
            location.blockX,
            location.blockY.coerceAtMost(world.maxHeight - 1),
            location.blockZ
        )

        while (block.isPassable && block.type !in harmfulBlocks) {
            if (block.y <= world.minHeight) {
                return false
            }
            block = block.getRelative(BlockFace.DOWN)
        }

        if (block.type in harmfulBlocks) {
            return false
        }

        val collisionTop = block.boundingBox.maxY

        player.teleportRegionAware(location.clone().apply {
            y = if (collisionTop > block.y) collisionTop else block.y + 1.0
        })

        return true
    }
}
