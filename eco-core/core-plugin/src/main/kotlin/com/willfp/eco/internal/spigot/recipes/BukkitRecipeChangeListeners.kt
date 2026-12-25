package com.willfp.eco.internal.spigot.recipes

import com.willfp.eco.core.recipe.Recipes
import io.papermc.paper.event.server.ServerResourcesReloadedEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.event.server.PluginEnableEvent

/**
 * Plugins can add and remove recipes without going through eco, mostly as they enable and disable.
 */
object BukkitRecipeChangeListener : Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    fun handle(ignored: PluginEnableEvent) {
        Recipes.invalidateBukkitRecipes()
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun handle(ignored: PluginDisableEvent) {
        Recipes.invalidateBukkitRecipes()
    }
}

/**
 * Reloading datapacks (/minecraft:reload) replaces every recipe on the server.
 */
object BukkitRecipeChangeListenerPaper : Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    fun handle(ignored: ServerResourcesReloadedEvent) {
        Recipes.invalidateBukkitRecipes()
    }
}
