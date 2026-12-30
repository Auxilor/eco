package wiki.ecohub.rules.holder.slot

import org.bukkit.Material
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.HolderProvider
import wiki.ecohub.rules.holder.HolderReads
import wiki.ecohub.rules.holder.ProvideContext
import wiki.ecohub.rules.holder.ScanningHolderProvider
import wiki.ecohub.rules.holder.ScopedHolderProvider
import wiki.ecohub.rules.holder.TypedHolderProvider
import wiki.ecohub.rules.holder.TypedProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.ifType
import java.util.concurrent.ConcurrentHashMap

/**
 * Finds holders on items for entities, allows for easy implementation of [HolderProvider].
 */
abstract class ItemHolderFinder<T : Holder> {
    /**
     * The [HolderProvider] for this finder.
     */
    private val provider: TypedHolderProvider<T> = ItemHolderFinderProvider()

    /**
     * Find holders on an [item].
     */
    abstract fun find(item: ItemStack): List<T>

    /**
     * Check if a given [holder] is valid for a given [slot].
     */
    abstract fun isValidInSlot(holder: T, slot: SlotType): Boolean

    /**
     * Find holders on an [entity] for a given [slot].
     */
    fun findHolders(entity: LivingEntity, slot: SlotType): List<TypedProvidedHolder<T>> {
        val items = slot.getItems(entity)

        return items.filterNot { it.isEcoEmpty }.flatMap { item ->
            this.find(item)
                .filter { holder -> isValidInSlot(holder, slot) }
                .map { holder -> SlotItemProvidedHolder(holder, item, slot) }
        }
    }

    /**
     * The scan of [slot] from [read], re-finding only the items that [scopes] match or whose stack
     * changed since [scan]. Null [scopes] re-find every item. Keeps the provided holders of [scan]
     * when the stacks and the holders found are the same.
     */
    private fun rescan(slot: SlotType, read: ReadSlot, scan: SlotScan<T>?, scopes: List<ItemScope>?): SlotScan<T> {
        val size = read.items.size
        val previous = scan?.takeIf { it.types.size == size }
        val reusable = previous?.takeIf { scopes != null }
        val holders = Array<List<T>>(size) { emptyList() }
        var isSame = previous != null

        for (index in 0 until size) {
            val type = read.types[index]
            val isSameStack = previous != null &&
                previous.types[index] == type &&
                previous.handles[index] === read.handles[index]

            holders[index] = if (type == null) {
                emptyList()
            } else if (reusable != null && isSameStack && scopes.orEmpty().none { it.matches(slot, type) }) {
                reusable.holders[index]
            } else {
                this.find(read.items[index]).filter { holder -> isValidInSlot(holder, slot) }
            }

            isSame = isSame && isSameStack && isSameHolders(old = previous.holders[index], new = holders[index])
        }

        val provided = if (previous != null && isSame) {
            previous.provided
        } else {
            val list = ArrayList<TypedProvidedHolder<T>>()
            holders.forEachIndexed { index, found ->
                found.mapTo(list) { holder -> SlotItemProvidedHolder(holder, read.items[index], slot) }
            }
            list
        }

        return SlotScan(read.types.copyOf(), read.handles.copyOf(), holders, provided)
    }

    private fun isSameHolders(old: List<T>, new: List<T>): Boolean {
        if (old.size != new.size) {
            return false
        }

        return old.indices.all { old[it] === new[it] }
    }

    /**
     * What one slot held when last scanned: per item, its type and stack handle (null if empty)
     * and holders, and the holders as provided.
     */
    private class SlotScan<T : Holder>(
        val types: Array<Material?>,
        val handles: Array<Any?>,
        val holders: Array<List<T>>,
        val provided: List<TypedProvidedHolder<T>>
    )

    private class ScanMemory<T : Holder> {
        val slots: MutableMap<SlotType, SlotScan<T>> = ConcurrentHashMap()
        var order: List<SlotType> = emptyList()
        var answer: List<TypedProvidedHolder<T>>? = null
    }

    /**
     * Convert this finder to a [HolderProvider].
     */
    fun toHolderProvider(): TypedHolderProvider<T> = provider

    /** The [HolderProvider] this finder is registered as, scanning the slots of each dispatcher. */
    internal inner class ItemHolderFinderProvider : TypedHolderProvider<T>, ScanningHolderProvider, ScopedHolderProvider {
        /** The class of the finder: it names the provider and finds the plugin that registered it. */
        val finderClass: Class<*>
            get() = this@ItemHolderFinder.javaClass

        override val id: String
            get() = finderClass.name

        /**
         * Implementation notes:
         * - `return HolderReads.storedAnswer(dispatcher, this) as? Collection<Type...`: Served from the dispatcher's state when it is tracked.
         */
        override fun provide(dispatcher: Dispatcher<*>): Collection<TypedProvidedHolder<T>> {
            @Suppress("UNCHECKED_CAST")
            return HolderReads.storedAnswer(dispatcher, this) as? Collection<TypedProvidedHolder<T>>
                ?: scan(dispatcher)
        }

        override fun scan(dispatcher: Dispatcher<*>): List<TypedProvidedHolder<T>> {
            val entity = dispatcher.get<LivingEntity>() ?: return emptyList()
            return slotsToScan(dispatcher).flatMap { slot -> findHolders(entity, slot) }
        }

        /**
         * Implementation notes:
         * - `isTouched`: Only a type scope can match an item in any slot; slot scopes name every slot they touch.
         */
        override fun provide(context: ProvideContext): List<TypedProvidedHolder<T>> {
            val entity = context.dispatcher.get<LivingEntity>() ?: return emptyList()
            val memory = context.memory.getOrPut { ScanMemory<T>() }
            val reads = context.pass.getOrPut(SlotReads::class.java) { SlotReads(entity) }
            val scopes = context.scopes.allOf<ItemScope>()
            val previous = memory.answer
            val order = slotsToScan(context.dispatcher).toList()

            val staleSlots = order.filter { previous == null || memory.slots[it] == null || isTouched(it, scopes) }
            var isChanged = previous == null || order != memory.order

            for (slot in staleSlots) {
                val scan = memory.slots[slot]
                val rescanned = rescan(slot, reads.read(slot), scan, scopes)
                memory.slots[slot] = rescanned

                if (rescanned.provided !== scan?.provided) {
                    isChanged = true
                }
            }

            if (!isChanged && previous != null) {
                return previous
            }

            return ArrayList<TypedProvidedHolder<T>>().also { list ->
                order.forEach { slot -> list.addAll(memory.slots[slot]?.provided.orEmpty()) }
                memory.answer = list
                memory.order = order
            }
        }

        private fun isTouched(slot: SlotType, scopes: List<ItemScope>?): Boolean =
            scopes == null || scopes.any { it.types.isNotEmpty() || slot in it.slots }

        // Implementation notes:
        // - `val slots = LinkedHashSet(SlotTypes.baseTypes)`: Ordered, so duplicate holders keep their occurrence between scans.
        // - `dispatcher.ifType<Player>`: Prevents double scanning of held item slot
        // - `return slots`: Only check for non-combined slot types
        private fun slotsToScan(dispatcher: Dispatcher<*>): Set<SlotType> {
            val slots = LinkedHashSet(SlotTypes.baseTypes)

            dispatcher.ifType<Player> {
                slots.remove(NumericSlotType(it.inventory.heldItemSlot))
            }

            return slots
        }
    }
}
