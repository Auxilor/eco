package wiki.ecohub.core.plugin


/**
 * Marks a position in a lifecycle (e.g. enable, reload, etc).
 *
 * Used by the task registration methods on [EcoPlugin], such as
 * [EcoPlugin.onEnable], to control whether a task runs
 * before or after the plugin's own handler for that lifecycle stage.
 */
enum class LifecyclePosition {
    /**
     * Run at the start of the lifecycle, before the plugin's own handler.
     */
    START,

    /**
     * Run at the end of the lifecycle, after the plugin's own handler.
     */
    END
}
