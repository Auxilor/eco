package wiki.ecohub.rules.trigger

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.block.BlockState
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import org.bukkit.inventory.ItemStack
import java.util.Collections
import java.util.IdentityHashMap

/*
 * An ItemStack paired with accumulated XP from drop modifiers.
 */
/**
 * An item and the XP added to it by drop modifiers.
 *
 * @property item The item.
 * @property xp The XP.
 */
data class DropResult(
    val item: ItemStack,
    val xp: Int
)

/**
 * Transforms a drop: the returned XP is accumulated; item mutations should
 * be done in-place since the item reference is shared with the event's drop list.
 */
typealias DropModifier = (ItemStack) -> DropResult

/**
 * Apply all modifiers to [item], accumulating XP.  Item mutations happen
 * in-place; only the XP from each modifier's result is used.
 */
fun Collection<DropModifier>.modify(item: ItemStack): DropResult {
    var xp = 0
    for (modifier in this) {
        xp += modifier(item).xp
    }
    return DropResult(item, xp)
}

/**
 * What caused this drop event to be fired.
 */
enum class DropCause {
    /** A block was broken and dropped items. */
    BLOCK,

    /** An entity died and dropped items. */
    ENTITY,

    /** An entity was sheared. */
    SHEAR,

    /** A player caught a fish. */
    FISHING,

    /** Any other / custom source. */
    CUSTOM
}

/**
 * Contextual information attached to an [EditableDropEvent].
 * All fields are nullable; populate only what is relevant for the cause.
 */
data class DropContext(
    /** The player responsible for this drop (miner, killer, fisherman…). */
    val player: Player? = null,

    /** The block that was broken (only relevant for [DropCause.BLOCK]). */
    val block: Block? = null,

    /** A snapshot of the broken block's state before it was removed (only relevant for [DropCause.BLOCK]). */
    val blockState: BlockState? = null,

    /** The entity that dropped/was sheared (only relevant for [DropCause.ENTITY] / [DropCause.SHEAR]). */
    val entity: Entity? = null,

    /** The tool used to produce this drop. */
    val tool: ItemStack? = null
)

/**
 * A unified, cause-agnostic drop event.
 *
 * All drops are stored as a [MutableList] so effects can add, remove, or
 * reorder items directly.  [DropModifier]s are layered on top and are applied
 * lazily when [items] is read (they accumulate XP and mutate item stacks
 * in-place).
 *
 * @param initialDrops  The items that will be dropped before any modification.
 * @property cause         Why this drop is happening.
 * @property context       Extra contextual data (player, block, entity, tool).
 * @property dropLocation  Where the items land.
 * @param cancellable   Optional delegate used to implement [isCancelled] /
 *                      [setCancelled].  Pass the originating Bukkit event when
 *                      available.
 */
class EditableDropEvent(
    initialDrops: List<ItemStack>,
    val cause: DropCause,
    val context: DropContext,
    val dropLocation: Location,
    private val cancellable: Cancellable? = null
) : Event(), Cancellable {

    /** Live, mutable drop list.  Modify directly or via [removeItem]. */
    val drops: MutableList<ItemStack> = initialDrops.toMutableList()

    /**
     * Snapshot of the drops as they were when this event was constructed,
     * before any effect/modifier ran.
     */
    @Suppress("unused")
    val originalItems: List<ItemStack> = initialDrops.toList()

    /**
     * Whether these drops cannot be placed and broken again to farm them, such as
     * drops that go straight into a minion's storage. Drop multipliers skip their
     * anti-duplication check when this is true.
     */
    var duplicationSafe: Boolean = false

    private val modifiers: MutableList<DropModifier> = Collections.synchronizedList(ArrayList())

    private val appliedModifiers = IdentityHashMap<ItemStack, Pair<Int, Int>>()

    // ── Convenience accessors forwarded from context (backwards compat) ──────

    /** Shorthand for [DropContext.player]. */
    val player: Player? get() = context.player

    /** Shorthand for [DropContext.block]. */
    val block: Block? get() = context.block

    /** Shorthand for [DropContext.entity]. */
    val entity: Entity? get() = context.entity

    /** Shorthand for [DropContext.tool]. */
    @Suppress("unused")
    val tool: ItemStack? get() = context.tool

    /**
     * Register a modifier that will be applied to every item in [drops] when
     * [items] is read.  Modifiers accumulate XP; item mutations should be
     * done in-place on the passed [ItemStack].
     */
    fun addModifier(modifier: DropModifier) {
        modifiers += modifier
    }

    /**
     * The current [drops] with all registered modifiers applied.
     * XP values from every modifier are summed per item.
     *
     * Each modifier runs on a drop only once, however many times this is read, so reading it
     * early (to sell drops, for example) does not multiply or convert them again.
     */
    val items: List<DropResult>
        get() {
            var modifierCount: Int
            var results: List<DropResult>
            do {
                modifierCount = modifiers.size
                results = drops.map { item -> DropResult(item, applyPendingModifiers(item)) }
            } while (modifiers.size != modifierCount)
            return results
        }

    private fun applyPendingModifiers(item: ItemStack): Int {
        val (applied, xp) = appliedModifiers[item] ?: 0 to 0
        val pending = modifiers.drop(applied)
        val total = xp + pending.modify(item).xp
        appliedModifiers[item] = applied + pending.size to total
        return total
    }

    /**
     * Remove [item] from [drops] by equality.
     * For identity-safe removal iterate [drops] directly.
     */
    fun removeItem(item: ItemStack) {
        drops.remove(item)
    }

    override fun isCancelled(): Boolean = cancellable?.isCancelled == true

    override fun setCancelled(cancel: Boolean) {
        cancellable?.isCancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /**
     * The handler list holder.
     */
    companion object {
        @JvmStatic
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        @Suppress("unused")
        fun getHandlerList(): HandlerList = handlerList
    }
}

