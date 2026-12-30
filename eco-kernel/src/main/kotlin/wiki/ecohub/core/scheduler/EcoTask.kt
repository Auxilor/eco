package wiki.ecohub.core.scheduler


/**
 * A task that has been submitted to a [Scheduler].
 */
interface EcoTask {
    /**
     * Cancel the task. Does nothing if it has already run or been cancelled.
     */
    fun cancel()

    /**
     * Get if the task has been cancelled.
     *
     * @return If cancelled.
     */
    val isCancelled: Boolean

    /**
     * Get if the task repeats.
     *
     * @return If repeating.
     */
    val isRepeating: Boolean
}
