package wiki.ecohub.ui.display

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.jetbrains.annotations.ApiStatus
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Class for all plugin-specific client-side item display modules.
 *
 * Display modules are called in the netty thread, so make sure they are thread-safe.
 *
 * Register modules by returning them from
 * [EcoPlugin.loadDisplayModules], or directly with
 * [Display.registerDisplayModule].
 *
 * @param plugin The plugin that the display is for.
 * @param weight The weight/priority of the module.
 */
open class DisplayModule protected constructor(
    /**
     * The plugin.
     */
    private val plugin: EcoPlugin,

    /**
     * The weight of the module; modules with a lower weight are displayed first.
     */
    private val weight: Int
) {
    /**
     * Create a new display module.
     *
     * @param plugin   The plugin that the display is for.
     * @param priority The priority of the module.
     */
    protected constructor(
        plugin: EcoPlugin,
        priority: DisplayPriority
    ) : this(plugin, priority.weight)

    /**
     * Display an item.
     *
     * Runs before the other display methods. Add lore through [DisplayContext.getLore]
     * rather than setting it on the item, so that lore from other plugins is left exactly as it
     * was.
     *
     * @param context The display context.
     */
    open fun display(context: DisplayContext) {
    }

    /**
     * Display an item, with no player context.
     *
     * Does nothing by default; override when needed.
     *
     * @param itemStack The item.
     * @param args      The varargs from [generateVarArgs].
     */
    @Deprecated("Override display(DisplayContext) and add lore through DisplayContext.getLore(), which keeps other plugins' lore intact. Scheduled for removal in 2027.39.")
    @ApiStatus.ScheduledForRemoval(inVersion = "2027.39")
    open fun display(
        itemStack: ItemStack,
        args: Array<out Any>
    ) {
    }

    /**
     * Display an item for a player.
     *
     * Only called when a player was passed into [Display.render].
     *
     * Does nothing by default; override when needed.
     *
     * @param itemStack The item.
     * @param player    The player, or null if there is no player context.
     * @param args      The varargs from [generateVarArgs].
     */
    @Deprecated("Override display(DisplayContext) and add lore through DisplayContext.getLore(), which keeps other plugins' lore intact. Scheduled for removal in 2027.39.")
    @ApiStatus.ScheduledForRemoval(inVersion = "2027.39")
    open fun display(
        itemStack: ItemStack,
        player: Player?,
        args: Array<out Any>
    ) {
    }

    /**
     * Display an item for a player, with extra context.
     *
     * Only called when a player was passed into [Display.render].
     *
     * Does nothing by default; override when needed.
     *
     * @param itemStack  The item.
     * @param player     The player, or null if there is no player context.
     * @param properties The properties.
     * @param args       The varargs from [generateVarArgs].
     */
    @Deprecated("Override display(DisplayContext) and add lore through DisplayContext.getLore(), which keeps other plugins' lore intact. Scheduled for removal in 2027.39.")
    @ApiStatus.ScheduledForRemoval(inVersion = "2027.39")
    open fun display(
        itemStack: ItemStack,
        player: Player?,
        properties: DisplayProperties,
        args: Array<out Any>
    ) {
    }

    /**
     * Revert an item, undoing anything this module added during display.
     *
     * Does nothing by default; override when needed.
     *
     * @param itemStack The item.
     */
    @Deprecated("Display writes a record of everything it changed onto the item, and revert restores from it exactly, so modules no longer need to undo their own changes. Until removal, eco still calls this for items without a record. Scheduled for removal in 2027.39.")
    @ApiStatus.ScheduledForRemoval(inVersion = "2027.39")
    open fun revert(itemStack: ItemStack) {
    }

    /**
     * Create varargs to pass back to ItemStack after reverting, but before display.
     *
     * Called for every module before the item is reverted, and the result is then passed
     * into this module's display methods. This is how state can be carried across the
     * revert.
     *
     * Returns an empty array by default; override when needed.
     *
     * @param itemStack The itemStack.
     * @return The plugin-specific varargs.
     */
    open fun generateVarArgs(itemStack: ItemStack): Array<Any> = emptyArray()

    /**
     * Get name of plugin.
     *
     * @return The plugin name.
     */
    fun getPluginName(): String = this.getPlugin().name

    /**
     * Get the display weight.
     *
     * @return The weight; modules with a lower weight are displayed first.
     */
    open fun getWeight(): Int = this.weight

    /**
     * Get the plugin.
     *
     * @return The plugin.
     */
    open fun getPlugin(): EcoPlugin = plugin
}
