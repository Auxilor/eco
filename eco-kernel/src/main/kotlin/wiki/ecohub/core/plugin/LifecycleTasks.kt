package wiki.ecohub.core.plugin

import wiki.ecohub.util.attempt
import java.util.Collections
import java.util.logging.Level
import java.util.logging.Logger

/**
 * The tasks run before and after one step of a plugin's lifecycle.
 */
internal class LifecycleTasks {
    private val tasks: MutableMap<LifecyclePosition, MutableList<Runnable>> = Collections.synchronizedMap(mutableMapOf())

    /** Adds [task] at [position]. */
    fun add(position: LifecyclePosition, task: Runnable) {
        tasks.getOrPut(position) { mutableListOf() }.add(task)
    }

    /**
     * Runs the [LifecyclePosition.START] tasks, then [handler], then the [LifecyclePosition.END]
     * tasks. Exceptions thrown by any of them are logged to [logger] rather than propagated.
     */
    fun run(logger: Logger, handler: Runnable) {
        for (task in tasks[LifecyclePosition.START].orEmpty()) {
            runSafely(logger, task)
        }

        runSafely(logger, handler)

        for (task in tasks[LifecyclePosition.END].orEmpty()) {
            runSafely(logger, task)
        }
    }

    private fun runSafely(logger: Logger, task: Runnable) {
        attempt {
            task.run()
        }.onFailure { e ->
            logger.log(Level.SEVERE, "Error while running lifecycle task!")
            logger.log(Level.SEVERE, "The plugin may not function properly", e)
        }
    }
}
