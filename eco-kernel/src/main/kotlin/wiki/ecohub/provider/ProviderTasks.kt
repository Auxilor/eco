package wiki.ecohub.provider

import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.core.scheduler.Scheduler
import java.util.logging.Level
import java.util.logging.Logger

/**
 * A task an [ExternalProvider] runs once, on the global scheduler of the plugin that loaded it.
 *
 * @property delay    The delay before it runs, in ticks. Zero or less means the next tick.
 * @property runnable The task.
 */
class ProviderTask(
    val delay: Long = 0,
    val runnable: Runnable
)

/**
 * A task an [ExternalProvider] runs repeatedly, on the global scheduler of the plugin that
 * loaded it.
 *
 * @property delay    The delay before the first run, in ticks.
 * @property interval The period between runs, in ticks. Below one is treated as one.
 * @property runnable The task.
 */
class RepeatableProviderTask(
    val delay: Long,
    val interval: Long,
    val runnable: Runnable
)

/**
 * Schedule a provider's [ExternalProvider.getTasks] and [ExternalProvider.getRepeatableTasks].
 *
 * The tasks belong to the plugin's scheduler, so its `cancelAll` stops them; the plugin
 * schedules them again each time it creates tasks.
 *
 * @return The handles of the tasks scheduled, so they can be cancelled when the provider
 *         unloads on its own.
 *
 * Implementation notes:
 * - Catches like provider loading does, so a provider whose plugin's API is broken can't stop
 *   the others from scheduling.
 */
internal fun ExternalProvider.scheduleTasks(scheduler: Scheduler, logger: Logger): List<EcoTask> {
    val handles = mutableListOf<EcoTask>()

    runCatching {
        for (task in getTasks()) {
            handles += scheduler.global().runLater(task.delay, task.runnable)
        }

        for (task in getRepeatableTasks()) {
            handles += scheduler.global().runTimer(task.delay, repeat = task.interval, runnable = task.runnable)
        }
    }.onFailure { failure ->
        if (failure !is Exception && failure !is LinkageError) {
            throw failure
        }

        logger.log(Level.WARNING, "Failed to schedule tasks for external provider ${getID()}", failure)
    }

    return handles
}
