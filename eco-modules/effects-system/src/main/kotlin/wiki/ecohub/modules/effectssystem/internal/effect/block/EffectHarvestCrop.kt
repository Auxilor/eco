package wiki.ecohub.modules.effectssystem.internal.effect.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.age
import wiki.ecohub.game.block.isAgeable
import wiki.ecohub.game.block.maximumAge
import wiki.ecohub.game.block.setAge
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Harvests the triggered crop block and resets its growth to zero.
 *
 * Reads `only_fully_grown`.
 */
object EffectHarvestCrop : Effect<NoCompileData>("harvest_crop") {
    override val description = "Harvests the triggered crop block and resets its growth to zero."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        require(
            name = "only_fully_grown",
            message = "You must specify if only fully grown crops should be harvested!",
            description = "Whether the crop must be fully grown before it is harvested.",
            type = ArgType.BOOLEAN
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val block = data.block ?: return false
        val blockData = block.blockData
        if (!blockData.isAgeable) return false

        if (config.getBool("only_fully_grown") && blockData.age != blockData.maximumAge) return false

        block.getDrops().forEach { drop -> block.world.dropItemNaturally(block.location, drop) }

        plugin.scheduler.atLocation(block.location).run {
            blockData.setAge(0)
            block.setType(block.type)
            block.setBlockData(blockData)
        }

        return true
    }
}
