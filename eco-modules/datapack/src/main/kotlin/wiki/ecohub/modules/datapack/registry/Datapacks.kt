package wiki.ecohub.modules.datapack.registry

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.datapack.handle.DatapackContributor
import wiki.ecohub.modules.datapack.handle.DatapackHandle
import wiki.ecohub.modules.datapack.handle.InstallResult

/**
 * Write, validate and install datapacks.
 *
 * Minecraft's plugin API cannot register a biome, a dimension, a structure, a
 * custom enchantment or a damage type: those live in data-driven registries
 * reachable only from a datapack. This is the shared mechanism for writing one.
 *
 * There are two entry points, because the two lifecycle classes are genuinely
 * different:
 * - **Bootstrap-only content** (worldgen, dimensions,
 *   enchantments, damage types, and everything else) resolves once at server
 *   start. Register a [DatapackContributor] and eco owns the timing.
 * - **Reloadable content** (recipes, advancements,
 *   functions, tags, loot tables, predicates, item modifiers) applies on
 *   `/reload`. Use [DatapackHandle.apply]
 *   directly.
 *
 * A recipe plugin should never have to think about world load order. A biome
 * plugin cannot avoid it.
 */
object Datapacks {
    /**
     * Owns every plugin's datapack, and all the timing decisions around them. Set by the
     * datapack module when it loads.
     */
    internal lateinit var registry: DatapackRegistry

    /**
     * Get the pack belonging to a plugin. Created on first use.
     *
     * @param plugin The plugin.
     * @return The handle.
     */
    @JvmStatic
    fun forPlugin(plugin: EcoPlugin): DatapackHandle = registry.handle(plugin)

    /**
     * Register a contributor for bootstrap-only content.
     *
     * The contributor is invoked immediately, and again on every reload of the
     * owning plugin, so that config changes are re-emitted for the next
     * restart. It must be idempotent, side-effect-free and cheap.
     *
     * Registering rebuilds the pack immediately, so the returned result says
     * whether the content this contributor emits is valid and installed. A
     * consumer migrating off its own pack should wait for
     * [InstallResult.succeeded] before deleting the old one.
     *
     * @param plugin      The plugin.
     * @param contributor The contributor.
     * @return The outcome of the rebuild this registration triggered.
     */
    @JvmStatic
    fun register(
        plugin: EcoPlugin,
        contributor: DatapackContributor
    ): InstallResult = registry.register(plugin, contributor)

    /**
     * If any plugin has written bootstrap-only content that is not yet live.
     *
     * Eco never restarts the server: it signals, and the admin or the consuming
     * plugin decides. Creating a world before the restart happens will silently
     * use the old, frozen registries.
     *
     * @return If a restart is pending.
     */
    @JvmStatic
    fun restartPending(): Boolean = registry.restartPending
}
