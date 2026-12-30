package wiki.ecohub.modules.recipe.workstation

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.google.common.collect.Maps
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Keyed
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.Recipe
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipes.clear
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipes.registerBrewCancelHook
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipes.registerBrewCompletedHook
import wiki.ecohub.util.attempt
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Consumer

/**
 * Registry and utility class for all [WorkstationRecipe]s.
 *
 * Recipes are stored by [NamespacedKey]. Bukkit-backed recipes (e.g.
 * [SmeltingRecipe], [SmithingRecipe]) additionally track their
 * Bukkit keys so they can be removed cleanly on [clear].
 */
object WorkstationRecipes {
    /**
     * All registered workstation recipes, keyed by their [NamespacedKey].
     */
    private val recipes: BiMap<NamespacedKey, WorkstationRecipe> = Maps.synchronizedBiMap(HashBiMap.create())

    /**
     * Bukkit recipe keys registered by workstation recipes that delegate to the
     * Bukkit recipe system. Tracked so they can be removed on [clear].
     */
    private val trackedBukkitKeys: MutableSet<NamespacedKey> = ConcurrentHashMap.newKeySet()

    /**
     * Recipes pending confirmation for a specific player, keyed by player UUID.
     * Used by packet-level handlers (e.g. brewing, grindstone) that must
     * associate a detected inventory interaction with a recipe before it completes.
     */
    private val pendingRecipes: MutableMap<UUID, WorkstationRecipe> = ConcurrentHashMap()

    /**
     * Optional hook invoked when a pending brew at a given location must be
     * cancelled. Set via [registerBrewCancelHook].
     */
    private var brewCancelHook: Consumer<Location>? = null

    /**
     * Callback fired when a custom brew completes (ingredient consumed, result set).
     * Allows plugins to handle ghost mode and effects for packet-intercepted brews.
     */
    fun interface BrewCompletedCallback {
        /**
         * Called when a custom brew completes.
         *
         * @param location     The brewing stand location.
         * @param recipe       The recipe that completed.
         * @param matchedSlots The base slots (0-2) that received the result.
         */
        fun onBrewCompleted(location: Location, recipe: BrewingRecipe, matchedSlots: List<Int>)
    }

    /**
     * Callback fired before a custom brew takes its ingredient and gives its result.
     * Allows plugins to refuse a brew, such as one of a locked recipe.
     */
    fun interface BrewCheckCallback {
        /**
         * Called when a custom brew is about to complete.
         *
         * @param location     The brewing stand location.
         * @param recipe       The recipe that is about to complete.
         * @param matchedSlots The base slots (0-2) that would receive the result.
         * @return If the brew may complete.
         */
        fun isAllowed(location: Location, recipe: BrewingRecipe, matchedSlots: List<Int>): Boolean
    }

    /**
     * Optional hook asked before a custom brew completes.
     * Set via [registerBrewCheckHook].
     */
    private var brewCheckCallback: BrewCheckCallback? = null

    /**
     * Optional hook invoked when a custom brew completes.
     * Set via [registerBrewCompletedHook].
     */
    private var brewCompletedCallback: BrewCompletedCallback? = null

    /**
     * Register a workstation recipe, replacing any recipe already registered under the
     * same key.
     *
     * @param recipe The recipe to register.
     */
    @JvmStatic
    fun register(recipe: WorkstationRecipe) {
        recipes[recipe.key] = recipe
    }

    /**
     * Track a Bukkit recipe key so it is removed when [clear] is called.
     *
     * @param key The Bukkit recipe key to track.
     */
    @JvmStatic
    fun trackBukkitKey(key: NamespacedKey) {
        trackedBukkitKeys.add(key)
    }

    /**
     * If [recipe] is a Bukkit recipe registered for a workstation recipe.
     *
     * @param recipe The Bukkit recipe.
     * @return If it is tracked.
     */
    internal fun isTracked(recipe: Recipe?): Boolean = recipe is Keyed && recipe.key in trackedBukkitKeys

    /**
     * The Bukkit recipe keys registered by [plugin]'s workstation recipes.
     *
     * @param plugin The plugin.
     * @return The keys.
     */
    @JvmStatic
    fun bukkitKeysOf(plugin: EcoPlugin): List<NamespacedKey> {
        val namespace = plugin.namespacedKeyFactory.create("recipe").namespace
        return trackedBukkitKeys.filter { it.namespace == namespace }
    }

    /**
     * Get a recipe by its key.
     *
     * @param key The key.
     * @return The recipe, or null if not found.
     */
    @JvmStatic
    fun getByKey(key: NamespacedKey): WorkstationRecipe? = recipes[key]

    /**
     * Get all registered workstation recipes.
     *
     * @return Unmodifiable collection of all recipes.
     */
    @JvmStatic
    fun getAll(): Collection<WorkstationRecipe> = Collections.unmodifiableCollection(recipes.values)

    /**
     * Get all registered recipes of a specific type.
     *
     * @param T    The recipe type.
     * @param type The recipe class to filter by.
     * @return A new collection containing the matching recipes.
     */
    @JvmStatic
    @Suppress("UNCHECKED_CAST")
    fun <T : WorkstationRecipe> getAll(type: Class<T>): Collection<T> {
        return recipes.values
            .filter { type.isInstance(it) }
            .map { it as T }
    }

    /**
     * Get the smelting recipe that cooks an input in a workstation.
     *
     * A recipe for the workstation's own [SmeltingType] wins. Otherwise a furnace, blast furnace
     * or smoker falls back to the first matching recipe of another non-campfire type that has no
     * required fuel.
     *
     * @param input The input item.
     * @param workstation The workstation block type.
     * @return The recipe, or null if none matches.
     */
    @JvmStatic
    fun getSmeltingRecipe(input: ItemStack?, workstation: Material): SmeltingRecipe? {
        val type = SmeltingType.fromBlock(workstation) ?: return null
        val matching = getAll(SmeltingRecipe::class.java).filter { it.input.matches(input) }

        return matching.firstOrNull { it.smeltingType == type }
            ?: matching
                .firstOrNull { it.smeltingType != SmeltingType.CAMPFIRE && it.requiredFuel == null }
                .takeIf { type != SmeltingType.CAMPFIRE }
    }

    /**
     * Store a pending recipe for a player.
     *
     * Used by packet handlers to associate an in-progress workstation interaction
     * with a recipe before the result is confirmed.
     *
     * @param playerId The player's UUID.
     * @param recipe   The recipe to store as pending.
     */
    @JvmStatic
    fun setPendingRecipe(playerId: UUID, recipe: WorkstationRecipe) {
        pendingRecipes[playerId] = recipe
    }

    /**
     * Get the pending recipe for a player.
     *
     * @param playerId The player's UUID.
     * @return The pending recipe, or null if none is stored.
     */
    @JvmStatic
    fun getPendingRecipe(playerId: UUID): WorkstationRecipe? = pendingRecipes[playerId]

    /**
     * Clear the pending recipe for a player.
     *
     * @param playerId The player's UUID.
     */
    @JvmStatic
    fun clearPendingRecipe(playerId: UUID) {
        pendingRecipes.remove(playerId)
    }

    /**
     * Register a hook to cancel pending brews at a given location.
     *
     * Called by the internal packet handler to wire up brewing-stand cancellation
     * logic when a custom brewing recipe is interrupted.
     *
     * @param hook Consumer that accepts the brewing-stand [Location] to cancel.
     */
    @JvmStatic
    fun registerBrewCancelHook(hook: Consumer<Location>) {
        brewCancelHook = hook
    }

    /**
     * Cancel any pending brew at the given location using the registered hook.
     *
     * Does nothing if no hook has been registered.
     *
     * @param location The location of the brewing stand to cancel.
     */
    @JvmStatic
    fun cancelPendingBrew(location: Location) {
        brewCancelHook?.accept(location)
    }

    /**
     * Register a hook asked before a custom brew completes. A refused brew leaves the stand as it is.
     *
     * @param callback The callback.
     */
    @JvmStatic
    fun registerBrewCheckHook(callback: BrewCheckCallback) {
        brewCheckCallback = callback
    }

    /**
     * Ask the brew check hook if a brew may complete.
     *
     * @param location     The brewing stand location.
     * @param recipe       The recipe that is about to complete.
     * @param matchedSlots The base slots (0-2) that would receive the result.
     * @return If the brew may complete, which is the case without a hook.
     */
    internal fun isBrewAllowed(location: Location, recipe: BrewingRecipe, matchedSlots: List<Int>): Boolean =
        brewCheckCallback?.isAllowed(location, recipe, matchedSlots) != false

    /**
     * Register a hook called when a custom brew completes (items placed, ingredient consumed).
     * Called on the main server thread, before client receives inventory updates.
     *
     * @param callback The callback.
     */
    @JvmStatic
    fun registerBrewCompletedHook(callback: BrewCompletedCallback) {
        brewCompletedCallback = callback
    }

    /**
     * Fire the brew-completed hook. Called by the internal brewing packet handler after placing result items.
     *
     * @param location     The brewing stand location.
     * @param recipe       The recipe that completed.
     * @param matchedSlots The base slots (0-2) that received the result.
     */
    @JvmStatic
    fun fireBrewCompleted(
        location: Location,
        recipe: BrewingRecipe,
        matchedSlots: List<Int>
    ) {
        brewCompletedCallback?.onBrewCompleted(location, recipe, matchedSlots)
    }

    /**
     * Remove every recipe registered under a namespace, along with the tracked Bukkit
     * recipes and pending recipes in that namespace.
     *
     * Use this rather than [clear] when reloading a single plugin: this
     * registry is shared by every plugin using it, so clearing all of it would
     * drop other plugins' recipes until they happened to reload as well.
     *
     * @param namespace The namespace to clear, which is the owning plugin's id.
     */
    @JvmStatic
    fun clear(namespace: String) {
        trackedBukkitKeys.removeIf { key ->
            val isRemoved = key.namespace == namespace

            if (isRemoved) {
                attempt { Recipes.scheduleBukkitRecipeRemoval(key) }
            }

            isRemoved
        }

        recipes.keys.removeIf { key -> key.namespace == namespace }
        pendingRecipes.values.removeIf { recipe -> recipe.key.namespace == namespace }
    }

    /**
     * Remove all tracked Bukkit recipes from the server and clear the registry, the tracked
     * Bukkit keys, and all pending recipes.
     *
     * The registered brew hooks are left in place.
     *
     * Should be called on plugin disable or full recipe reload to avoid stale registrations.
     *
     * This clears recipes belonging to *every* plugin, so prefer
     * [clear] when reloading one plugin.
     */
    @JvmStatic
    fun clear() {
        trackedBukkitKeys.forEach { key ->
            try {
                Recipes.scheduleBukkitRecipeRemoval(key)
            } catch (ignored: Exception) {
            }
        }
        trackedBukkitKeys.clear()
        recipes.clear()
        pendingRecipes.clear()
    }
}
