package wiki.ecohub.modules.effectssystem.internal.effect.block.mine

import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.MineBlockEffect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Mines blocks in a radius around the triggered block, only one layer deep in the direction the player
 * is facing.
 *
 * Reads `radius`, `prevent_trigger`, `disable_on_sneak`, `no_corners`, `whitelist`,
 * `blacklisted_blocks`, `check_hardness` and `use_blockface`.
 */
@Deprecated("Use mine_radius with depth: 1 instead")
object EffectMineRadiusOneDeep : MineBlockEffect<NoCompileData>("mine_radius_one_deep") {
    override val description = "Mines blocks in a radius around the triggered block, only one layer deep in the direction the player is facing."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius to break!",
            description = "The radius of blocks to break in the flat layer. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "3 + %level% / 20"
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
            description = "Whether the effect should be disabled while the player is sneaking.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "no_corners",
            description = "Whether corner blocks at the edge of the radius should be excluded.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "whitelist",
            description = "A list of blocks that are allowed to be broken. If omitted, all blocks are eligible.",
            type = ArgType.BLOCK_LIST,
            default = "[]"
        )
        optional(
            "blacklisted_blocks",
            description = "A list of blocks that should never be broken by this effect.",
            type = ArgType.BLOCK_LIST,
            default = "[]"
        )
        optional(
            "check_hardness",
            description = "Whether blocks harder than the triggered block should be skipped.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "use_blockface",
            description = "Whether to orient the layer by the face of the block the player is " +
                    "looking at, rather than by their look direction. Falls back to the look " +
                    "direction if the player isn't looking at the triggered block.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val block = data.block ?: data.location?.block ?: return false
        val player = data.player ?: return false

        val radius = config.getIntFromExpression("radius", data)

        val preventTriggers = preventTriggerMode(config)

        if (player.isSneaking && config.getBool("disable_on_sneak")) {
            return false
        }

        val mineable = MineableBlocks(
            config,
            data,
            player,
            block,
            checkHardness = config.getBoolOrNull("check_hardness") != false
        )

        val noCorners = config.getBool("no_corners")
        val ignoreVector = resolveForwardAxis(config, player, block)
        val range = -radius..radius

        val candidates = range.asSequence()
            .flatMap { x -> range.flatMap { y -> range.map { z -> Triple(first = x, second = y, third = z) } } }
            .filter { (x, y, z) -> isInPlane(ignoreVector, x, y, z) && (x != 0 || y != 0 || z != 0) }
            .filterNot { (x, y, z) -> noCorners && isCubeEdge(radius, x, y, z) }
            .map { (x, y, z) -> block.getRelative(x, y, z) }

        data.breakBlocksSafely(candidates.filter { mineable.allowsSolid(it) }.toList(), preventTriggers)

        return true
    }

    private fun isInPlane(axis: Vector, x: Int, y: Int, z: Int): Boolean =
        (axis.x == 0.0 || x == 0) && (axis.y == 0.0 || y == 0) && (axis.z == 0.0 || z == 0)
}
