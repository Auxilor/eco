package wiki.ecohub.core.scheduler.bukkit

import org.bukkit.scheduler.BukkitTask
import wiki.ecohub.core.scheduler.BoundEcoTask
import wiki.ecohub.core.scheduler.EcoTask

/**
 * An [EcoTask] backed by a [BukkitTask].
 */
class BukkitEcoTask(
    repeating: Boolean
) : BoundEcoTask<BukkitTask>(repeating) {
    override fun cancelHandle(handle: BukkitTask) {
        handle.cancel()
    }

    override fun isHandleCancelled(handle: BukkitTask): Boolean = handle.isCancelled

}
