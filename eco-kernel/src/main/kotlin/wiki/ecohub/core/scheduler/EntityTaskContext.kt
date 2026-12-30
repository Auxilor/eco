package wiki.ecohub.core.scheduler

/**
 * Runs tasks in the context of an entity, following it between regions.
 */
interface EntityTaskContext : TaskContext {
    /**
     * Set the action to run if the entity is removed or unloaded before the task runs.
     *
     * Returns a new context; the receiver is left unchanged. Does nothing on Paper and
     * Spigot, where tasks are not bound to an entity.
     *
     * @param onRetired The action.
     * @return A context that will use the given action.
     */
    fun onRetired(onRetired: Runnable): EntityTaskContext
}
