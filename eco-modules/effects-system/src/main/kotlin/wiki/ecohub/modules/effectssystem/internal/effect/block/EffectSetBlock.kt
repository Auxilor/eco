package wiki.ecohub.modules.effectssystem.internal.effect.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the block at the trigger location to a specified block type.
 *
 * Reads `block`.
 */
object EffectSetBlock : Effect<TestableBlock>("set_block") {
    override val description = "Sets the block at the trigger location to a specified block type."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the block!",
            description = "The block type to place at the trigger location.",
            type = ArgType.BLOCK
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableBlock): Boolean {
        val block = data.block ?: data.location?.block ?: return false

        compileData.place(block.location)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableBlock = Blocks.lookup(config.getString("block"))
}
