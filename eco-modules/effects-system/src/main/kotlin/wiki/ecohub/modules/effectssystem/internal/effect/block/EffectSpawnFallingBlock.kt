package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.FallingBlock
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.keyString
import wiki.ecohub.game.item.materialOrNull
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Spawns a falling block entity above the trigger location.
 *
 * Reads `block` and `height`.
 */
object EffectSpawnFallingBlock : Effect<NoCompileData>("spawn_falling_block") {
    override val description = "Spawns a falling block entity above the trigger location."
    override val categories = setOf("world", "visual")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the block material!",
            description = "The block material to spawn as a falling block.",
            type = ArgType.BLOCK
        )
        optional(
            "height",
            description = "The number of blocks above the trigger location to spawn the falling block.",
            type = ArgType.EXPRESSION,
            default = "0"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val material = materialOrNull(config.getFormattedString("block", data).uppercase()) ?: return false

        if (!material.isBlock) return false

        val height = config.getIntFromExpression("height", data).coerceAtLeast(0)
        val spawnLocation = location.clone().add(0.0, height.toDouble(), 0.0)

        spawnFallingBlockByData(spawnLocation.world, spawnLocation, material.keyString)

        return true
    }

    private fun spawnFallingBlockByData(world: World, location: Location, blockData: String): FallingBlock =
        world.spawnFallingBlock(location, Bukkit.createBlockData(blockData))
}
