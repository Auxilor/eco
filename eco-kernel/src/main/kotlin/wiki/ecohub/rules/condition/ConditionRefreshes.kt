package wiki.ecohub.rules.condition

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderReads
import wiki.ecohub.rules.holder.ProvidedHolder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Checks conditions again that were read off the thread that owns the player, such as by item
 * display, and sends the player their items again if any was shown with an old result.
 *
 * Nothing else checks the conditions of an item that is neither worn nor held.
 */
internal object ConditionRefreshes {
    private class Shown(val holder: ProvidedHolder, val wasMet: Boolean)

    private val pending = ConcurrentHashMap<UUID, ConcurrentHashMap<ConditionBlock<*>, Shown>>()

    /**
     * Check [block] again for the player of [dispatcher] on the thread that owns them, after it was
     * read as [wasMet].
     *
     * Several reads before the check are checked together. A block read for several items is only
     * checked for the first one: only one result is kept per block, so two items that disagree would
     * resend the items without end.
     */
    fun request(dispatcher: Dispatcher<*>, block: ConditionBlock<*>, holder: ProvidedHolder, wasMet: Boolean) {
        val player = dispatcher.dispatcher as? Player ?: return
        var isFirst = false

        pending.compute(player.uniqueId) { _, blocks ->
            isFirst = blocks == null
            (blocks ?: ConcurrentHashMap()).apply { putIfAbsent(block, Shown(holder, wasMet)) }
        }

        if (isFirst) {
            schedule(player, dispatcher)
        }
    }

    private fun schedule(player: Player, dispatcher: Dispatcher<*>) {
        plugin.scheduler.onEntity(player).onRetired {
            pending.remove(player.uniqueId)
        }.run {
            val blocks = pending.remove(player.uniqueId).orEmpty()
            val isAnyOutdated = blocks.count { (block, shown) -> isOutdated(dispatcher, block, shown) } > 0

            if (player.isOnline && isAnyOutdated) {
                player.updateInventory()
            }
        }
    }

    private fun isOutdated(dispatcher: Dispatcher<*>, block: ConditionBlock<*>, shown: Shown): Boolean {
        block.isMet(dispatcher, shown.holder)
        val kept = HolderReads.conditionResult(dispatcher, block)
        return kept != null && kept != shown.wasMet
    }
}
