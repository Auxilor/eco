package wiki.ecohub.core.scheduler.folia

import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import wiki.ecohub.core.scheduler.BoundEcoTask
import wiki.ecohub.core.scheduler.EcoTask
import java.util.function.Consumer

/**
 * An [EcoTask] backed by a Folia [ScheduledTask].
 *
 * Folia hands back the [ScheduledTask] only after the task has been submitted, but a
 * repeating task needs its own handle from its first run, so the handle is created first
 * and bound afterwards. Two orderings have to work: the task running before [BoundEcoTask.bind], and
 * [cancel] arriving before [BoundEcoTask.bind].
 *
 * Loaded only on Folia. Never referenced from a class Spigot can load.
 */
class FoliaEcoTask(
    repeating: Boolean,
    private val registry: MutableSet<FoliaEcoTask>
) : BoundEcoTask<ScheduledTask>(repeating) {
    override fun cancelHandle(handle: ScheduledTask) {
        handle.cancel()
    }

    override fun isHandleCancelled(handle: ScheduledTask): Boolean = handle.isCancelled

    override fun onFinished() {
        registry.remove(this)
    }

    /**
     * Wrap a task so that it deregisters itself once it can no longer run.
     */
    fun wrap(runnable: Runnable): Consumer<ScheduledTask> = wrapSelf { runnable.run() }

    /**
     * Wrap a task that wants its own handle, so it can cancel itself.
     */
    fun wrapSelf(consumer: Consumer<EcoTask>): Consumer<ScheduledTask> = Consumer {
        try {
            consumer.accept(this)
        } finally {
            if (!repeating) {
                registry.remove(this)
            }
        }
    }

    /**
     * Wrap a retirement action. Folia runs it in place of the task when the entity is
     * removed first, so the task has to deregister itself here too.
     *
     * @param retired The action to run once the entity is gone.
     */
    fun wrapRetired(retired: Runnable): Runnable = Runnable {
        cancel()
        retired.run()
    }
}
