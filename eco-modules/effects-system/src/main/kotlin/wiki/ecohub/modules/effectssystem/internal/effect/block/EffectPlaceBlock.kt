package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.Tag
import org.bukkit.block.Block
import org.bukkit.entity.HumanEntity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.util.BoundingBox
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Places a block at the trigger location, optionally reverting it after a duration.
 *
 * Reads `block`, `duration` and `use_blockface`.
 */
object EffectPlaceBlock : Effect<NoCompileData>("place_block") {
    override val description = "Places a block at the trigger location, optionally reverting it after a duration."
    override val categories = setOf("world")

    override val additionalInfo = listOf(
        "With use_blockface, nothing is placed (and no price is paid) if no block was clicked, the space is occupied, or the player can't build there."
    )

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the block to place!",
            description = "The block to place at the trigger location.",
            type = ArgType.BLOCK
        )
        optional(
            "duration",
            description = "How many ticks before the block reverts to its original state. Omit to place permanently. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        optional(
            "use_blockface",
            description = "Whether to place the block against the face of the block the player clicked, like normal block placement. Requires a click trigger, such as click_block or alt_click.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = resolveLocation(config, data) ?: return false
        val block = location.block
        val toPlace = Blocks.lookup(config.getFormattedString("block", data))
        val duration = config.getOrNull("duration") { getIntFromExpression(it, data) }

        if (duration != null && duration > 0) {
            val oldCustomBlock = if (Blocks.isCustomBlock(block)) Blocks.getBlock(block) else null
            val oldData = block.blockData.clone()
            toPlace.place(location)
            val placedType = location.block.type
            plugin.scheduler.atLocation(location).runLater(duration.toLong()) {
                if (location.block.type == placedType) {
                    if (oldCustomBlock != null) {
                        oldCustomBlock.place(location)
                    } else {
                        location.block.setBlockData(oldData, false)
                    }
                }
            }
        } else {
            toPlace.place(location)
        }

        return true
    }

    private fun resolveLocation(config: Config, data: TriggerData): Location? =
        if (config.getBool("use_blockface")) {
            resolveClickedFace(data)?.location
        } else {
            data.location
        }

    private fun resolveClickedFace(data: TriggerData): Block? {
        val event = data.event as? PlayerInteractEvent
        val clicked = event?.clickedBlock ?: return null

        val target = if (Tag.REPLACEABLE.isTagged(clicked.type)) {
            clicked
        } else {
            clicked.getRelative(event.blockFace)
        }

        return target.takeIf { canPlaceAt(event.player, it) }
    }

    private fun canPlaceAt(player: Player, target: Block): Boolean =
        target.y in target.world.minHeight until target.world.maxHeight &&
            target.location.isReachable() &&
            Tag.REPLACEABLE.isTagged(target.type) &&
            !isObstructed(target) &&
            ExternalAntigriefService.canPlaceBlock(player, target)

    private fun isObstructed(target: Block): Boolean =
        target.world.getNearbyEntities(BoundingBox.of(target)) {
            it is LivingEntity && (it as? HumanEntity)?.gameMode != GameMode.SPECTATOR
        }.isNotEmpty()
}
