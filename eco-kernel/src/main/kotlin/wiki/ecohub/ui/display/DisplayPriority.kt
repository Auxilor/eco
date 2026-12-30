package wiki.ecohub.ui.display

import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The priority (order) of display modules.
 *
 * Each priority maps onto a weight, and modules are run in ascending weight order, so a
 * lower weight runs first. Modules that need finer control can pass a raw weight into
 * [DisplayModule] (the `DisplayModule(EcoPlugin, Int)` constructor) instead.
 *
 * @property weight The weight.
 * @see EcoPlugin
 */
enum class DisplayPriority(
    /**
     * The display priority weight.
     */
    val weight: Int
) {
    /**
     * Custom weight.
     */
    @Deprecated("Will never be used.")
    CUSTOM(weight = 250),

    /**
     * Ran first.
     */
    LOWEST(weight = 100),

    /**
     * Ran second.
     */
    LOW(weight = 200),

    /**
     * Ran third.
     */
    HIGH(weight = 300),

    /**
     * Ran last.
     */
    HIGHEST(weight = 400)
}
