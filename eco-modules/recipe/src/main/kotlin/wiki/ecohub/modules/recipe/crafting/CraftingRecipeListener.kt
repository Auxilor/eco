package wiki.ecohub.modules.recipe.crafting

import org.bukkit.Bukkit
import org.bukkit.Keyed
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.event.player.PlayerRecipeDiscoverEvent
import org.bukkit.inventory.CookingRecipe
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Runs the registered [RecipeListener]s on crafts and swaps eco recipe unlocks for their displayed copies.
 *
 * When `enforce-preparing-recipes` is set in config.yml, crafts are prepared a second time a tick later.
 *
 * @property plugin The plugin.
 */
class CraftingRecipeListener(val plugin: EcoPlugin) : Listener {
    /**
     * Replace the discovery of an eco recipe with the discovery of its `_displayed` copy.
     *
     * @param event The discovery event.
     */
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
                    namespace = event.recipe.namespace,
                    key = event.recipe.key + "_displayed"
                )
            )
        }
    }

    /**
     * Run the recipe listeners on a craft being prepared.
     *
     * @param event The prepare event.
     */
    @EventHandler
    fun processListeners(event: PrepareItemCraftEvent) {
        handlePrepare(event)

        if (plugin.configYml.getBool("enforce-preparing-recipes")) {
            val player = event.viewers.getOrNull(0) as? Player ?: return
            plugin.scheduler.onEntity(player).runLater(1) {
                handlePrepare(event)
            }
        }
    }

    private fun handlePrepare(event: PrepareItemCraftEvent) {
        var recipe = event.recipe as? Keyed

        if (recipe == null) {
            val ecoRecipe = Recipes.getMatch(event.inventory.matrix)
            if (ecoRecipe != null) {
                recipe = Keyed { ecoRecipe.getKey() }
            }
        }

        if (recipe == null) {
            return
        }

        for (listener in listeners) {
            listener.handle(WrappedPrepareItemCraftEvent(event, recipe))
        }
    }

    /**
     * Run the recipe listeners on a completed craft.
     *
     * @param event The craft event.
     */
    @EventHandler
    fun processListeners(event: CraftItemEvent) {
        if (event.recipe !is Keyed) {
            return
        }

        for (listener in listeners) {
            listener.handle(WrappedCraftItemEvent(event))
        }
    }

    /**
     * The registered validators and listeners.
     */
    companion object {
        /**
         * The registered validators. A craft any of them validates skips eco's checks.
         */
        val validators = CopyOnWriteArrayList<RecipeValidator>()
        private val listeners = CopyOnWriteArrayList<RecipeListener>()

        /**
         * Register a validator.
         *
         * @param validator The validator.
         */
        fun registerValidator(validator: RecipeValidator) {
            validators.add(validator)
        }

        /**
         * Register a listener, run on every keyed craft.
         *
         * @param listener The listener.
         */
        fun registerListener(listener: RecipeListener) {
            listeners.add(listener)
        }
    }
}
