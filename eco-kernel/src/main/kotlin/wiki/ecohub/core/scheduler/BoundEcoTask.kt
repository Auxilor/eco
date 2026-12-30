package wiki.ecohub.core.scheduler


/**
 * An [EcoTask] backed by a platform task handle.
 *
 * The handle is created before the task is submitted, so that a repeating task can be
 * handed its own handle, and is bound afterwards. Cancelling an unbound handle is
 * remembered and applied on [bind].
 */
abstract class BoundEcoTask<H : Any>(
    /**
     * If the task repeats.
     */
    protected val repeating: Boolean
) : EcoTask {
    /**
     * The bound platform handle, or null before [bind] or if the platform refused the task.
     */
    @Volatile
    protected var handle: H? = null
        private set

    @Volatile
    private var cancelRequested = false

    /**
     * Cancel the platform handle.
     *
     * @param handle The handle.
     */
    protected abstract fun cancelHandle(handle: H)

    /**
     * Get if the platform handle is cancelled.
     *
     * @param handle The handle.
     * @return If it is cancelled.
     */
    protected abstract fun isHandleCancelled(handle: H): Boolean

    /**
     * Called once the task will not run again.
     */
    protected open fun onFinished() { }

    /**
     * Bind the submitted task. A null task means the platform refused to schedule it, which
     * happens on Folia when the target entity has already been removed.
     */
    fun bind(task: H?) {
        if (task == null) {
            cancelRequested = true
            onFinished()
            return
        }

        handle = task

        if (cancelRequested) {
            cancelHandle(task)
            onFinished()
        }
    }

    override fun cancel() {
        cancelRequested = true
        handle?.let { cancelHandle(it) }
        onFinished()
    }

    override val isCancelled: Boolean
        get() = cancelRequested || handle?.let { isHandleCancelled(it) } == true

    override val isRepeating: Boolean
        get() = repeating
}
