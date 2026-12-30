package wiki.ecohub.modules.effectssystem.internal.effect.block.mine

import org.bukkit.block.Block
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.MineBlockEffect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Breaks blocks in a custom 2D grid shape relative to the block the player mines.
 *
 * Reads `shape`, `depth`, `whitelist`, `blacklisted_blocks`, `prevent_trigger`, `disable_on_sneak`,
 * `check_hardness` and `use_blockface`.
 */
object EffectMineShape : MineBlockEffect<NoCompileData>("mine_shape") {
    override val description = "Breaks blocks in a custom 2D grid shape relative to the block the player mines."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "shape",
            message = "You must specify the shape to break!",
            description = "A list of strings forming a grid where 'T' is the trigger block and 'X' marks blocks to break.",
            type = ArgType.STRING_LIST,
            example = listOf("XXX", "XTX", "XXX")
        )
        optional(
            "depth",
            description = "How many layers deep to mine behind the trigger block. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1"
        )
        optional(
            "whitelist",
            description = "A list of blocks that are allowed to be broken. Defaults to all blocks.",
            type = ArgType.BLOCK_LIST,
            default = "[]"
        )
        optional(
            "blacklisted_blocks",
            description = "A list of blocks that will never be broken by this effect.",
            type = ArgType.BLOCK_LIST,
            default = "[]"
        )
        optional(
            "prevent_trigger",
            description = "Whether the broken blocks should fire further triggers. " +
                    "true breaks them silently, firing no events at all; keep_events breaks them normally, " +
                    "so drops and block events still happen, but stops the mine_block trigger from running again.",
            type = ArgType.STRING,
            default = "false",
            choices = listOf("false", "true", "keep_events")
        )
        optional(
            "disable_on_sneak",
            description = "Whether to disable the shape mining when the player is sneaking.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "check_hardness",
            description = "Whether to skip blocks harder than the trigger block. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "use_blockface",
            description = "Whether to orient the shape by the face of the block the player is " +
                    "looking at, rather than by their look direction. Falls back to the look " +
                    "direction if the player isn't looking at the trigger block.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val triggerBlock = data.block ?: data.location?.block ?: return false
        val player = data.player ?: return false

        if (player.isSneaking && config.getBool("disable_on_sneak")) {
            return false
        }

        val shape = config.getFormattedStrings("shape", data)
        if (shape.isEmpty()) {
            return false
        }

        val triggerRow = shape.indexOfFirst { it.contains('T', ignoreCase = true) }

        if (triggerRow == -1) {
            return false
        }

        val axes = resolveMiningAxes(config, player, triggerBlock)

        val preventTriggers = preventTriggerMode(config)
        val mineable = MineableBlocks(
            config,
            data,
            player,
            triggerBlock,
            checkHardness = config.getBoolOrNull("check_hardness") != false
        )

        val depthLayers = (if (config.has("depth")) config.getIntFromExpression("depth", data) else 1)
            .coerceAtLeast(1)

        val blocksToBreak = markedBlocks(shape, triggerRow, triggerBlock, axes, depthLayers)
            .filter { mineable.allowsSolid(it) }
            .toSet()

        data.breakBlocksSafely(blocksToBreak, preventTriggers)

        return true
    }

    private data class Mark(val row: Int, val column: Int, val character: Char)

    private fun markedBlocks(
        shape: List<String>,
        triggerRow: Int,
        triggerBlock: Block,
        axes: MiningAxes,
        depthLayers: Int
    ): List<Block> {
        val triggerColumn = shape[triggerRow].indexOf('T', ignoreCase = true)
        val marks = shape.flatMapIndexed { row, line -> line.mapIndexed { column, character -> Mark(row, column, character) } }

        return (0 until depthLayers).flatMap { layer ->
            marks
                .filter { mark ->
                    val isTriggerBlock = mark.row == triggerRow && mark.column == triggerColumn

                    mark.character.equals('X', ignoreCase = true) || isTriggerBlock && layer > 0
                }
                .map { mark ->
                    val offset = axes.offset(right = mark.column - triggerColumn, up = triggerRow - mark.row, forward = layer)

                    triggerBlock.world.getBlockAt(triggerBlock.location.clone().add(offset))
                }
        }
    }
}
