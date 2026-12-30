package wiki.ecohub.rules.effect

import org.bukkit.FluidCollisionMode
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector
import wiki.ecohub.config.Config
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.game.block.BlockBreaker
import wiki.ecohub.game.block.BonemealedBlocks
import wiki.ecohub.game.block.CustomBlockBreakers
import wiki.ecohub.game.entity.player.runExempted
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.simplify
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * How the extra blocks broken by a mine effect interact with triggers.
 */
enum class PreventTriggerMode {
    /**
     * Break the blocks as the player, firing all events and triggers.
     *
     * Other mine effects are still stopped from re-triggering, to prevent infinite recursion.
     */
    NONE,

    /**
     * Break the blocks without firing any events at all.
     */
    ALL,

    /**
     * Break the blocks as the player, firing all events, but stop the mine_block trigger from
     * dispatching for them.
     *
     * Drops, block break events, and the triggers derived from them (eg block_item_drop) still
     * fire, so block regeneration plugins and effect chains bound to those triggers keep working.
     */
    KEEP_EVENTS
}

/**
 * An effect that breaks extra blocks for a player, such as a vein or area miner.
 *
 * Never triggers on a block that is being broken by another mine effect.
 *
 * @param T The compile data type.
 * @param id The effect ID.
 */
open class MineBlockEffect<T : Any> protected constructor(id: String) : Effect<T>(id) {
    // Slightly beyond the furthest a player can reach a block from, so that the block face
    // raytrace can't miss but also doesn't scan needlessly far.
    private val reachDistance = 7.0

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun shouldTrigger(config: Config, data: TriggerData, compileData: T): Boolean {
        val block = data.block ?: data.location?.block ?: return false
        val broken = (data.event as? BlockEvent)?.block ?: block

        return !block.hasMetadata(ignoreKey) && !broken.hasMetadata(ignoreKey)
    }

    /**
     * The axes used to orient a directional mining effect, in block space.
     *
     * [forward] points into the block the player is mining, [up] and [right] span the plane
     * perpendicular to it. All three are unit vectors along a single axis.
     */
    protected class MiningAxes(
        /**
         * The axis pointing into the mined block.
         */
        val forward: Vector,
        /**
         * The up axis of the plane perpendicular to [forward].
         */
        val up: Vector,
        /**
         * The right axis of the plane perpendicular to [forward].
         */
        val right: Vector
    ) {
        /**
         * Get the offset of a block from the triggered block.
         *
         * @param right   Blocks along the right axis.
         * @param up      Blocks along the up axis.
         * @param forward Blocks along the forward axis.
         * @return The offset.
         */
        fun offset(right: Int, up: Int, forward: Int): Vector =
            this.right.clone().multiply(right)
                .add(this.up.clone().multiply(up))
                .add(this.forward.clone().multiply(forward))
    }

    /**
     * Get the axis pointing into [triggerBlock] for a [player].
     *
     * If the use_blockface argument is enabled, this is taken from the face of the block the
     * player is looking at, otherwise it's taken from the player's look direction. The look
     * direction is also used as a fallback if the player isn't looking at the trigger block,
     * which happens when the effect is run from a trigger other than mine_block.
     *
     * Implementation notes:
     * - `return Vector(face.modX, face.modY, face.modZ).multiply(-1.0)`: The face points out of the block, towards the player, so it has to be flipped.
     */
    protected fun resolveForwardAxis(config: Config, player: Player, triggerBlock: Block): Vector {
        if (config.getBool("use_blockface")) {
            val ray = player.rayTraceBlocks(reachDistance, FluidCollisionMode.NEVER)
            val face = ray?.hitBlockFace

            if (ray?.hitBlock == triggerBlock && face != null && face != BlockFace.SELF) {
                return Vector(face.modX, face.modY, face.modZ).multiply(-1.0)
            }
        }

        return player.location.direction.simplify()
    }

    /**
     * Get the full set of [MiningAxes] for a [player] mining [triggerBlock].
     *
     * Implementation notes:
     * - `return if (forward.y != 0.0)`: When mining vertically there's no meaningful world up, so the player's horizontal
     *   look direction is used to orient the plane instead.
     */
    protected fun resolveMiningAxes(config: Config, player: Player, triggerBlock: Block): MiningAxes {
        val forward = resolveForwardAxis(config, player, triggerBlock)
        val worldUp = Vector(0.0, 1.0, 0.0)

        return if (forward.y != 0.0) {
            val direction = player.location.direction
            val up = Vector(direction.x, 0.0, direction.z).simplify()

            MiningAxes(forward, up, up.clone().crossProduct(worldUp).simplify())
        } else {
            MiningAxes(forward, up = worldUp.clone(), right = forward.clone().crossProduct(worldUp).simplify())
        }
    }

    /**
     * Break [blocks] the way the dispatcher of this trigger wants them broken.
     *
     * A dispatcher that owns the blocks it mines - a minion, a machine - implements
     * [BlockBreaker] to take the drops and the removal itself. Anything else falls
     * through to the player, which is every dispatcher that exists today.
     *
     * A custom block that is already being broken is left to the plugin that owns it, which
     * finishes that break itself. Breaking it here too would drop its loot twice.
     */
    protected fun TriggerData.breakBlocksSafely(blocks: Collection<Block>, mode: PreventTriggerMode) {
        val breaker = this.dispatcher as? BlockBreaker

        if (breaker != null) {
            breaker.breakBlocks(blocks.filter { it.location.isReachable() }, this)
            return
        }

        val player = this.player ?: return
        val breaking = (this.event as? BlockBreakEvent)?.block

        player.breakBlocksSafely(
            blocks.filterNot { it == breaking && CustomBlockBreakers.handles(player, it) },
            mode
        )
    }

    /**
     * Break [blocks] as the player, in the way [mode] sets.
     *
     * Only blocks this thread can reach are broken. If `effects.use-setblock-break` is on, they are set
     * to air with no events. Otherwise each block is marked so other mine effects skip it while it
     * breaks.
     *
     * @param blocks The blocks.
     * @param mode How the breaks interact with triggers.
     */
    protected fun Player.breakBlocksSafely(blocks: Collection<Block>, mode: PreventTriggerMode) {
        val reachable = blocks.filter { it.location.isReachable() }

        if (plugin.configYml.getBool("effects.use-setblock-break")) {
            reachable.forEach { block ->
                block.setType(Material.AIR)
                BonemealedBlocks.clear(block)
            }
            return
        }

        if (mode == PreventTriggerMode.ALL) {
            val tool = this.inventory.getItem(EquipmentSlot.HAND)
            reachable.forEach { block ->
                this.breakSilently(block, tool)
                BonemealedBlocks.clear(block)
            }
            return
        }

        this.runExempted {
            for (block in reachable) {
                if (block.world != this.world) {
                    continue
                }

                block.setPluginMetadata(ignoreKey, true)

                if (mode == PreventTriggerMode.KEEP_EVENTS) {
                    block.setPluginMetadata(preventTriggerKey, true)
                }

                this.breakWithEvents(block)

                block.removePluginMetadata(ignoreKey)
                block.removePluginMetadata(preventTriggerKey)
            }
        }
    }

    private fun Player.breakSilently(block: Block, tool: ItemStack) {
        if (!CustomBlockBreakers.breakBlock(this, block, silent = true)) {
            block.breakNaturally(tool)
        }
    }

    private fun Player.breakWithEvents(block: Block) {
        if (!CustomBlockBreakers.breakBlock(this, block, silent = false) && !block.type.isAir) {
            this.breakBlock(block)
        }
    }

    /**
     * Break [blocks] as the player.
     *
     * @param blocks The blocks.
     * @param preventTriggers If true, break with no events; otherwise fire all events.
     */
    @Deprecated("Use the PreventTriggerMode overload instead.")
    protected fun Player.breakBlocksSafely(blocks: Collection<Block>, preventTriggers: Boolean = false) {
        breakBlocksSafely(
            blocks,
            if (preventTriggers) PreventTriggerMode.ALL else PreventTriggerMode.NONE
        )
    }

    /**
     * Metadata keys and config helpers for mine effects.
     */
    companion object {
        /**
         * Block metadata key set while a mine effect breaks a block, so other mine effects skip it.
         */
        const val ignoreKey = "blockbreakevent-ignore"
        /**
         * Block metadata key set in [PreventTriggerMode.KEEP_EVENTS] mode, so the mine_block trigger is
         * not dispatched.
         */
        const val preventTriggerKey = "blockbreakevent-prevent-trigger"

        /**
         * Read the prevent_trigger mode from a [config].
         *
         * Anything other than the literal string keep_events is read with getBool, exactly as
         * before, so existing configs keep the behaviour they already had.
         */
        @JvmStatic
        fun preventTriggerMode(config: Config) = when {
            config["prevent_trigger"]?.run { toString().lowercase() } == "keep_events" ->
                PreventTriggerMode.KEEP_EVENTS

            config.getBool("prevent_trigger") -> PreventTriggerMode.ALL

            else -> PreventTriggerMode.NONE
        }
    }
}
