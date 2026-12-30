package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockBreakEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.level
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.block.matches
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Replaces blocks of one type with another within a specified radius around the trigger location.
 *
 * Reads `radius`, `radius_y`, `replace_to`, `whitelist`, `blacklist`, `duration`, `disable_on_sneak`,
 * `exposed_only` and `source_only`.
 */
object EffectReplaceNear : Effect<NoCompileData>("replace_near") {
    override val description = "Replaces blocks of one type with another within a specified radius around the trigger location."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The horizontal radius to search for blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "3 + %level% * 0.3"
        )
        require(
            name = "radius_y",
            message = "You must specify the y radius!",
            description = "The vertical radius to search for blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "2 + %level% * 0.2"
        )
        require(
            name = "replace_to",
            message = "You must specify the block to replace to!",
            description = "The block type to replace matching blocks with.",
            type = ArgType.BLOCK
        )
        optional(
            "whitelist",
            description = "A list of block types that are allowed to be replaced. If omitted, all non-air blocks are eligible.",
            type = ArgType.BLOCK_LIST
        )
        optional(
            "blacklist",
            description = "A list of block types that should never be replaced.",
            type = ArgType.BLOCK_LIST
        )
        optional(
            "duration",
            description = "How long (in ticks) before the replaced blocks revert to their original type. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        optional(
            "disable_on_sneak",
            description = "Whether to skip replacement when the player is sneaking.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "exposed_only",
            description = "Whether to only replace blocks that have air directly above them.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "source_only",
            description = "Whether to only replace source liquid blocks (level 0).",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val block = data.block ?: data.location?.block ?: return false
        val player = data.player ?: return false

        val radius = config.getIntFromExpression("radius", data)
        val radiusY = config.getIntFromExpression("radius_y", data)

        if (player.isSneaking && config.getBool("disable_on_sneak")) {
            return false
        }

        val replaceTo = Items.lookup(config.getFormattedString("replace_to", data)).getItem().type

        val rules = ReplaceRules(
            whitelist = config.getStringsOrNull("whitelist")?.map { Blocks.lookup(it) },
            blacklist = config.getFormattedStrings("blacklist", data).map { Blocks.lookup(it) },
            isExposedOnly = config.getBool("exposed_only"),
            isSourceOnly = config.getBool("source_only")
        )

        val duration = config.getOrNull("duration") { getIntFromExpression(it, data) }

        for (x in -radius..radius) {
            for (y in -radiusY..radiusY) {
                for (z in -radius..radius) {
                    val toReplace = block.world.getBlockAt(
                        block.location.clone().add(x.toDouble(), y.toDouble(), z.toDouble())
                    )
                    val isCenter = x == 0 && y == 0 && z == 0

                    if (!isCenter && rules.allows(toReplace) && canReplace(player, toReplace)) {
                        replace(toReplace, replaceTo, duration)
                    }
                }
            }
        }

        return true
    }

    private fun canReplace(player: Player, block: Block): Boolean =
        ExternalAntigriefService.canBreakBlock(player, block) && ExternalAntigriefService.canPlaceBlock(player, block)

    private fun replace(block: Block, replaceTo: Material, duration: Int?) {
        if (duration != null && duration > 0) {
            val oldBlock = block.type
            val oldBlockData = block.blockData
            block.setPluginMetadata("rn-block", true)

            plugin.scheduler.atLocation(block.location).runLater(duration.toLong()) {
                if (block.hasMetadata("rn-block")) {
                    block.setType(oldBlock)
                    block.setBlockData(oldBlockData)
                    block.removePluginMetadata("rn-block")
                }
            }
        }

        block.setType(replaceTo)
    }

    private class ReplaceRules(
        private val whitelist: List<TestableBlock>?,
        private val blacklist: List<TestableBlock>,
        private val isExposedOnly: Boolean,
        private val isSourceOnly: Boolean
    ) {
        fun allows(block: Block): Boolean =
            block.location.isReachable() && isListed(block) && isExposed(block) && isSource(block)

        private fun isListed(block: Block): Boolean =
            !blacklist.matches(block) && isWhitelisted(block)

        private fun isWhitelisted(block: Block): Boolean = whitelist?.matches(block) ?: !block.type.isAir

        private fun isExposed(block: Block): Boolean =
            !isExposedOnly || block.getRelative(BlockFace.UP, 1).isEmpty

        private fun isSource(block: Block): Boolean =
            !isSourceOnly || !block.isLiquid || block.blockData.level.let { it == null || it == 0 }
    }

    /**
     * Turns a block placed by this effect into air when broken, with no drops.
     *
     * @param event The break event.
     */
    @EventHandler
    fun onBreak(event: BlockBreakEvent) {
        val block = event.block

        if (!block.hasMetadata("rn-block")) {
            return
        }

        block.removePluginMetadata("rn-block")
        block.setType(Material.AIR)
        event.isCancelled = true
    }
}
