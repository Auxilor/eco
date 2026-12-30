package wiki.ecohub.modules.effectssystem.internal.effect.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets every block within a cubic radius of the trigger location to a specified block type.
 *
 * Reads `block` and `radius`.
 */
object EffectSetNearbyBlocks : Effect<TestableBlock>("set_nearby_blocks") {
    override val description = "Sets every block within a cubic radius of the trigger location to a specified block type."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the block type!",
            description = "The block type to fill the area with.",
            type = ArgType.BLOCK
        )
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius of the cube around the trigger location.",
            type = ArgType.EXPRESSION,
            example = "3 + %level% * 0.3"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableBlock): Boolean {
        val location = data.location ?: return false
        val radius = config.getIntFromExpression("radius", data)

        for (x in -radius..radius) {
            for (y in -radius..radius) {
                for (z in -radius..radius) {
                    val blockLocation = location.clone().add(x.toDouble(), y.toDouble(), z.toDouble())

                    if (!blockLocation.isReachable()) {
                        continue
                    }

                    compileData.place(blockLocation)
                }
            }
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableBlock = Blocks.lookup(config.getString("block"))
}
