package com.willfp.eco.internal.spigot.recipes

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.recipe.Recipes
import com.willfp.eco.util.namespacedKeyOf
import org.bukkit.Bukkit
import org.bukkit.Keyed
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.event.player.PlayerRecipeDiscoverEvent
import org.bukkit.inventory.CookingRecipe

class CraftingRecipeListener(val plugin: EcoPlugin) : Listener {
    @EventHandler
    fun handleDisplayedRecipeUnlocks(event: PlayerRecipeDiscoverEvent) {
        if (!EcoPlugin.getPluginNames().contains(event.recipe.namespace)) {
            return
        }

        if (Bukkit.getRecipe(event.recipe) is CookingRecipe<*>) {
            return
        }

        if (!event.recipe.key.contains("_displayed")) {
            event.isCancelled = true

            val player = event.player
            player.discoverRecipe(
                namespacedKeyOf(
                    event.recipe.namespace,
                    event.recipe.key + "_displayed"
                )
            )
        }
    }

    @EventHandler
    fun processListeners(event: PrepareItemCraftEvent) {
        handlePrepare(event)

        if (plugin.configYml.getBool("enforce-preparing-recipes")) {
            val player = event.viewers.getOrNull(0) as? Player ?: return
            plugin.scheduler.on(player).runLater(1) {
                handlePrepare(event)
            }
        }
    }

    private fun handlePrepare(event: PrepareItemCraftEvent) {
        var recipe = event.recipe as? Keyed

        if (recipe == null) {
            val ecoRecipe = Recipes.getMatch(event.inventory.matrix)
            if (ecoRecipe != null) {
                recipe = Keyed { ecoRecipe.key }
            }
        }

        if (recipe == null) {
            return
        }

        for (listener in listeners) {
            listener.handle(WrappedPrepareItemCraftEvent(event, recipe))
        }
    }

    @EventHandler
    fun processListeners(event: CraftItemEvent) {
        if (event.recipe !is Keyed) {
            return
        }

        for (listener in listeners) {
            listener.handle(WrappedCraftItemEvent(event))
        }
    }

    companion object {
        val validators = mutableListOf<RecipeValidator>()
        private val listeners = mutableListOf<RecipeListener>()

        fun registerValidator(validator: RecipeValidator) {
            validators.add(validator)
        }

        fun registerListener(listener: RecipeListener) {
            listeners.add(listener)
        }
    }
}
