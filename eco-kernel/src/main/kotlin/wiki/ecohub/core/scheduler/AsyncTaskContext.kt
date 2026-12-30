package wiki.ecohub.core.scheduler

import java.util.concurrent.TimeUnit

/**
 * Runs tasks off the server threads. Tasks submitted here must never touch world or
 * entity state.
 *
 * Note that tick-based delays behave differently across platforms: on Paper and Spigot
 * they are driven by the server tick and drift when the server lags, while on Folia they
 * are wall-clock, because Folia's async scheduler has no notion of ticks. Use the
 * [TimeUnit] overloads where that difference matters.
 */
interface AsyncTaskContext : TaskContext {
    /**
     * Run a task after a delay.
     *
     * @param runnable The task.
     * @param delay    The delay.
     * @param unit     The unit of the delay.
     * @return The task handle.
     */
    fun runLater(
        runnable: Runnable,
        delay: Long,
        unit: TimeUnit
    ): EcoTask

    /**
     * Run a task repeatedly.
     *
     * @param runnable The task.
     * @param delay    The delay before the first run.
     * @param period   The period between runs.
     * @param unit     The unit of the delay and period.
     * @return The task handle.
     */
    fun runTimer(
        runnable: Runnable,
        delay: Long,
        period: Long,
        unit: TimeUnit
    ): EcoTask
}
