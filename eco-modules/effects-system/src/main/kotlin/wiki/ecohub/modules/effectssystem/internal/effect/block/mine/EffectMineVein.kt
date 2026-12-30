package wiki.ecohub.modules.effectssystem.internal.effect.block.mine

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.MineBlockEffect
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Mines an entire connected vein of the same block type up to a configurable limit.
 *
 * Reads `limit`, `blocks`, `prevent_trigger`, `disable_on_sneak`, `include_origin` and `filters`.
 */
object EffectMineVein : MineBlockEffect<FilterList>("mine_vein") {
    override val description = "Mines an entire connected vein of the same block type up to a configurable limit."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "limit",
            message = "You must specify the most blocks to break!",
            description = "The maximum number of connected blocks to break in one vein. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        optional(
            "blocks",
            description = "A list of block types to consider part of the vein. Defaults to the same type as the mined block.",
            type = ArgType.BLOCK_LIST,
            default = "[]"
        )
        optional(
            "prevent_trigger",
            description = "Whether the vein blocks should fire further triggers. " +
                    "true breaks them silently, firing no events at all; keep_events breaks them normally, " +
                    "so drops and block events still happen, but stops the mine_block trigger from running again.",
            type = ArgType.STRING,
            default = "false",
            choices = listOf("false", "true", "keep_events")
        )
        optional(
            "disable_on_sneak",
            description = "Whether to disable vein mining when the player is sneaking.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "include_origin",
            description = "Whether this effect should break the block that started the vein. Set this to false to leave that block to the original break event, as mine_radius does. It still counts towards the limit.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "filters",
            description = "A standard filters block restricting which blocks in the vein are broken. Each block in the vein is tested against these filters, and only the blocks that pass are broken.",
            type = ArgType.ANY
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: FilterList): Boolean {
        val block = data.block ?: data.location?.block ?: return false
        val player = data.player ?: return false

        val limit = config.getIntFromExpression("limit", data)

        val preventTriggers = preventTriggerMode(config)

        if (player.isSneaking && config.getBool("disable_on_sneak")) {
            return false
        }

        val whitelist = config.getStringsOrNull("blocks")
            ?.mapNotNull { Blocks.lookup(it) }
            ?: listOf(Blocks.getBlock(block))

        val blocks = Blocks.getVein(
            block,
            whitelist,
            limit
        )
            .asSequence()
            .filter { it != block || config.getBoolOrNull("include_origin") != false }
            .filter { ExternalAntigriefService.canBreakBlock(player, it) }
            .filter { compileData.isMet(data.copy(block = it)) }
            .toList()

        data.breakBlocksSafely(blocks, preventTriggers)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): FilterList {
        return Filters.compile(
            config.getSubsection("filters"),
            context.with("filters")
        )
    }
}
