package wiki.ecohub.modules.recipe.crafting

import io.papermc.paper.event.server.ServerResourcesReloadedEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.event.server.PluginEnableEvent

/**
 * Plugins can add and remove recipes without going through eco, mostly as they enable and disable.
 */
internal object BukkitRecipeChangeListener : Listener {
    /**
     * Read the server's recipes again after a plugin enables.
     *
     * @param ignored The enable event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onEnable(ignored: PluginEnableEvent) {
        Recipes.invalidateBukkitRecipes()
    }

    /**
     * Read the server's recipes again after a plugin disables.
     *
     * @param ignored The disable event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onDisable(ignored: PluginDisableEvent) {
        Recipes.invalidateBukkitRecipes()
    }
}

/**
 * Reloading datapacks (/minecraft:reload) replaces every recipe on the server. Paper only: Spigot
 * has no event for it, so this must not be loaded there.
 */
internal object PaperBukkitRecipeChangeListener : Listener {
    /**
     * Read the server's recipes again after a datapack reload.
     *
     * @param ignored The reload event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onReload(ignored: ServerResourcesReloadedEvent) {
        Recipes.invalidateBukkitRecipes()
    }
}
