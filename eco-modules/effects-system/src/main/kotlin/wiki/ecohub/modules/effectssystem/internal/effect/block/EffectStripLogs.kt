package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.block.Block
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.axis
import wiki.ecohub.game.block.setAxis
import wiki.ecohub.game.item.createBlockDataOrNull
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.game.item.materialOrNull
import wiki.ecohub.game.item.nonLegacyMaterials
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Strips an entire connected group of logs up to a configurable limit.
 *
 * Reads `limit`, `blocks`, `disable_on_sneak` and `filters`.
 */
object EffectStripLogs : Effect<FilterList>("strip_logs") {
    override val description = "Strips an entire connected group of logs up to a configurable limit."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "limit",
            message = "You must specify the most logs to strip!",
            description = "The maximum number of connected logs to strip at once. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        optional(
            "blocks",
            description = "A list of block types to consider part of the tree. " +
                    "Defaults to every strippable log type, so trees made of more than one type of log " +
                    "are stripped in one go.",
            type = ArgType.BLOCK_LIST,
            default = "[]"
        )
        optional(
            "disable_on_sneak",
            description = "Whether to disable stripping when the player is sneaking.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "filters",
            description = "A standard filters block restricting which logs are stripped. Each log in the " +
                    "tree is tested against these filters, and only the logs that pass are stripped.",
            type = ArgType.ANY
        )
    }

    private val strippedVariants = nonLegacyMaterials()
        .filter { it.isBlock }
        .mapNotNull { material ->
            materialOrNull("STRIPPED_${material.keyPath}")?.let { material to it }
        }
        .toMap()

    private val strippableBlocks = strippedVariants.keys
        .mapNotNull { Blocks.lookup(it.keyPath.lowercase()) }

    override fun onTrigger(config: Config, data: TriggerData, compileData: FilterList): Boolean {
        val block = data.block ?: data.location?.block ?: return false
        val player = data.player ?: return false

        if (player.isSneaking && config.getBool("disable_on_sneak")) {
            return false
        }

        val limit = config.getIntFromExpression("limit", data)

        val whitelist = config.getStringsOrNull("blocks").orEmpty()
            .asSequence()
            .mapNotNull { Blocks.lookup(it) }
            .toList()
            .ifEmpty { strippableBlocks }

        val logs = Blocks.getVein(block, whitelist, limit)
            .filter { ExternalAntigriefService.canBreakBlock(player, it) }
            .filter { compileData.isMet(data.copy(block = it)) }

        if (logs.isEmpty()) {
            return false
        }

        for (log in logs) {
            strip(log)
        }

        return true
    }

    private fun strip(block: Block) {
        val stripped = strippedVariants[block.type] ?: return

        val previousData = block.blockData
        val strippedData = stripped.createBlockDataOrNull() ?: return

        val axis = previousData.axis
        if (axis != null) {
            strippedData.setAxis(axis)
        }

        block.setBlockData(strippedData, false)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): FilterList {
        return Filters.compile(
            config.getSubsection("filters"),
            context.with("filters")
        )
    }
}
