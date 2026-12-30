package wiki.ecohub.core.scheduler

import java.util.function.Consumer

/**
 * Runs tasks in one execution context.
 *
 * On Paper and Spigot every context is the main thread. On Folia a context corresponds
 * to the thread owning a region, an entity, or the global region, so the context a task
 * is submitted to determines what data it is allowed to touch.
 */
interface TaskContext {
    /**
     * Run a task on the next tick.
     *
     * @param runnable The task.
     * @return The task handle.
     */
    fun run(runnable: Runnable): EcoTask

    /**
     * Run a task after a delay.
     *
     * @param runnable   The task.
     * @param ticksLater The delay, in ticks. A delay of zero or less means the next tick.
     * @return The task handle.
     */
    fun runLater(
        runnable: Runnable,
        ticksLater: Long
    ): EcoTask

    /**
     * Run a task after a delay.
     *
     * @param ticksLater The delay, in ticks. A delay of zero or less means the next tick.
     * @param runnable   The task.
     * @return The task handle.
     */
    fun runLater(
        ticksLater: Long,
        runnable: Runnable
    ): EcoTask = runLater(runnable, ticksLater)

    /**
     * Run a task repeatedly.
     *
     * @param runnable The task.
     * @param delay    The delay before the first run, in ticks.
     * @param repeat   The period between runs, in ticks. A period below one is treated as one.
     * @return The task handle.
     */
    fun runTimer(
        runnable: Runnable,
        delay: Long,
        repeat: Long
    ): EcoTask

    /**
     * Run a task repeatedly.
     *
     * @param delay    The delay before the first run, in ticks.
     * @param repeat   The period between runs, in ticks. A period below one is treated as one.
     * @param runnable The task.
     * @return The task handle.
     */
    fun runTimer(
        delay: Long,
        repeat: Long,
        runnable: Runnable
    ): EcoTask = runTimer(runnable, delay, repeat)

    /**
     * Run a task repeatedly, passing it its own handle so that it can cancel itself.
     *
     * @param runnable The task.
     * @param delay    The delay before the first run, in ticks.
     * @param repeat   The period between runs, in ticks. A period below one is treated as one.
     * @return The task handle.
     */
    fun runTimer(
        runnable: Consumer<EcoTask>,
        delay: Long,
        repeat: Long
    ): EcoTask
}
