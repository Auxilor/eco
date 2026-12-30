package wiki.ecohub.core.plugin

import org.bukkit.event.Listener
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.event.EventManager
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.display.DisplayModule

/**
 * What a plugin does as it is loaded, enabled, reloaded and disabled: the hooks it overrides,
 * and the tasks added to each step.
 */
open class PluginLifecycle protected constructor() : BaseEcoPlugin() {
    /**
     * The tasks to run on enable.
     */
    internal val enableTasks = LifecycleTasks()

    /**
     * The tasks to run on disable.
     */
    internal val disableTasks = LifecycleTasks()

    /**
     * The tasks to run on load.
     */
    internal val loadTasks = LifecycleTasks()

    /**
     * The tasks to run after load.
     */
    internal val afterLoadTasks = LifecycleTasks()

    /**
     * The tasks to run on reload.
     */
    internal val reloadTasks = LifecycleTasks()

    /**
     * The tasks to run on task creation.
     */
    internal val creationTasks = LifecycleTasks()

    /**
     * Add new task to run on enable.
     *
     * @param task The task.
     */
    fun onEnable(task: Runnable) {
        this.onEnable(LifecyclePosition.END, task)
    }

    /**
     * Add new task to run on enable.
     *
     * @param position The position to run the task.
     * @param task     The task.
     */
    fun onEnable(
        position: LifecyclePosition,
        task: Runnable
    ) {
        enableTasks.add(position, task)
    }

    /**
     * Add new task to run on disable.
     *
     * @param task The task.
     */
    fun onDisable(task: Runnable) {
        this.onDisable(LifecyclePosition.END, task)
    }

    /**
     * Add new task to run on disable.
     *
     * @param position The position to run the task.
     * @param task     The task.
     */
    fun onDisable(
        position: LifecyclePosition,
        task: Runnable
    ) {
        disableTasks.add(position, task)
    }

    /**
     * Add new task to run on load.
     *
     * @param task The task.
     */
    fun onLoad(task: Runnable) {
        this.onLoad(LifecyclePosition.END, task)
    }

    /**
     * Add new task to run on load.
     *
     * @param position The position to run the task.
     * @param task     The task.
     */
    fun onLoad(
        position: LifecyclePosition,
        task: Runnable
    ) {
        loadTasks.add(position, task)
    }

    /**
     * Add new task to run after load.
     *
     * @param task The task.
     */
    fun afterLoad(task: Runnable) {
        this.afterLoad(LifecyclePosition.END, task)
    }

    /**
     * Add new task to run after load.
     *
     * @param position The position to run the task.
     * @param task     The task.
     */
    fun afterLoad(
        position: LifecyclePosition,
        task: Runnable
    ) {
        afterLoadTasks.add(position, task)
    }

    /**
     * Add new task to run on reload.
     *
     * @param task The task.
     */
    fun onReload(task: Runnable) {
        this.onReload(LifecyclePosition.END, task)
    }

    /**
     * Add new task to run on reload.
     *
     * @param position The position to run the task.
     * @param task     The task.
     */
    fun onReload(
        position: LifecyclePosition,
        task: Runnable
    ) {
        reloadTasks.add(position, task)
    }

    /**
     * Add new task to run on createTasks.
     *
     * @param task The task.
     */
    fun onCreateTasks(task: Runnable) {
        this.onCreateTasks(LifecyclePosition.END, task)
    }

    /**
     * Add new task to run on createTasks.
     *
     * @param position The position to run the task.
     * @param task     The task.
     */
    fun onCreateTasks(
        position: LifecyclePosition,
        task: Runnable
    ) {
        creationTasks.add(position, task)
    }

    /**
     * The plugin-specific code to be executed on enable.
     *
     * Override when needed.
     */
    protected open fun handleEnable() {

    }

    /**
     * The plugin-specific code to be executed on disable.
     *
     * Override when needed.
     */
    protected open fun handleDisable() {

    }

    /**
     * The plugin-specific code to be executed on load.
     *
     * This is executed before enabling.
     *
     * Override when needed.
     */
    protected open fun handleLoad() {

    }

    /**
     * The plugin-specific code to be executed on reload.
     *
     * Override when needed.
     */
    protected open fun handleReload() {

    }

    /**
     * The plugin-specific code to create tasks.
     *
     * Run after [handleReload], but only when the reload cancelled the existing
     * tasks - see [EcoPlugin.reload].
     *
     * Override when needed.
     */
    protected open fun createTasks() {

    }

    /**
     * The plugin-specific code to be executed after the server is up.
     *
     * Run two ticks after enabling, before the first full [EcoPlugin.reload].
     *
     * Override when needed.
     */
    protected open fun handleAfterLoad() {

    }

    /**
     * Mutate the plugin props.
     *
     * Useful for eco-based plugin libraries to enforce certain properties.
     *
     * Props are validated both before and after calling this method.
     *
     * @param props The props.
     * @return The mutated props.
     */
    protected open fun mutateProps(props: PluginProps): PluginProps = props

    /**
     * The commands to be registered.
     *
     * Called once on enable, and each command is registered automatically.
     *
     * Override when needed.
     *
     * @return A list of commands.
     */
    protected open fun loadPluginCommands(): List<EcoCommand> = ArrayList()

    /**
     * Packet Listeners to be registered.
     *
     * Called once on enable, and each listener is registered with the
     * [EventManager] automatically.
     *
     * Override when needed.
     *
     * @return A list of packet listeners.
     */
    protected open fun loadPacketListeners(): List<PacketListener> = ArrayList()

    /**
     * All listeners to be registered.
     *
     * Called once on enable, and each listener is registered with the
     * [EventManager] automatically.
     *
     * Override when needed.
     *
     * @return A list of all listeners.
     */
    protected open fun loadListeners(): List<Listener> = ArrayList()

    /**
     * Load display modules.
     *
     * Called once, from [EcoPlugin.afterLoad]. All returned modules are registered with
     * [Display].
     *
     * Override when needed.
     *
     * @return The display modules.
     */
    protected open fun loadDisplayModules(): List<DisplayModule> = ArrayList()
}
