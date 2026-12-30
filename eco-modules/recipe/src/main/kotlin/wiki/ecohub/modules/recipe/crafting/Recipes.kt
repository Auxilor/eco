package wiki.ecohub.modules.recipe.crafting

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.google.common.collect.Maps
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.Recipe
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.modules.recipe.crafting.Recipes.checkBatching
import wiki.ecohub.modules.recipe.crafting.Recipes.createAndRegisterRecipe
import wiki.ecohub.modules.recipe.crafting.Recipes.forceResendRecipeUpdates
import wiki.ecohub.modules.recipe.crafting.Recipes.unregister
import java.util.Optional

private const val GRID_SIZE = 9
private const val REGISTRATION_WARNING_MILLIS = 3000L

/**
 * Utility class to manage and register crafting recipes.
 *
 * Recipes are identified by a [NamespacedKey] whose namespace is the ID of the
 * [EcoPlugin] that owns them, and whose key is the (lowercased) recipe key. Every
 * [CraftingRecipe] additionally owns a `<namespace>:<key>_displayed` key, used
 * for the recipe-book copy of the recipe that shows the real display items.
 */
object Recipes {
    /**
     * Registry of all recipes.
     */
    private val REGISTERED: BiMap<NamespacedKey, CraftingRecipe> =
        Maps.synchronizedBiMap(HashBiMap.create<NamespacedKey, CraftingRecipe>())

    /**
     * Cached recipes from matrix.
     */
    private val RECIPES_FROM_MATRIX = EcoCache.builder<Array<out ItemStack?>, Optional<CraftingRecipe>>()
        .maxSize(2048)
        .build { matrix -> REGISTERED.values.stream().filter { recipe -> recipe.test(matrix) }.findFirst() }

    /**
     * Variable representing timestamp at which last recipe was scheduled for registration.
     * Used to batch multiple registrations together.
     */
    @Volatile
    private var lastScheduledRegistration = 0L

    /**
     * The server's recipes, indexed by result.
     */
    private val BUKKIT_RECIPES = BukkitRecipeIndex { Bukkit.recipeIterator() }

    /**
     * Register a recipe in eco's own recipe registry, replacing any recipe already
     * registered under the same key.
     *
     * This does not register anything with Bukkit; use [CraftingRecipe.register]
     * to register a recipe both here and with the server.
     *
     * @param recipe The recipe.
     */
    @JvmStatic
    fun register(recipe: CraftingRecipe) {
        REGISTERED.forcePut(recipe.getKey(), recipe)
        RECIPES_FROM_MATRIX.invalidateAll()
    }

    /**
     * Every registered recipe, from every plugin.
     *
     * @return A snapshot of the recipes.
     */
    @JvmStatic
    fun getRecipes(): List<CraftingRecipe> = synchronized(REGISTERED) { REGISTERED.values.toList() }

    /**
     * The keys of every recipe registered by [plugin].
     *
     * @param plugin The plugin.
     * @return The keys.
     */
    @JvmStatic
    fun keysOf(plugin: EcoPlugin): List<NamespacedKey> {
        val namespace = plugin.namespacedKeyFactory.create("recipe").namespace
        return synchronized(REGISTERED) { REGISTERED.keys.filter { it.namespace == namespace } }
    }

    /**
     * Unregister a recipe from eco's own recipe registry and from the server.
     *
     * Removes the real, displayed and Crafter Bukkit recipes for the key. Use this when
     * a recipe's config is removed or renamed, so the old recipe stops being craftable.
     *
     * @param key The recipe key.
     */
    @JvmStatic
    fun unregister(key: NamespacedKey) {
        REGISTERED -= key
        RECIPES_FROM_MATRIX.invalidateAll()

        scheduleBukkitRecipeRemoval(key)
        scheduleBukkitRecipeRemoval(NamespacedKeyUtils.create(namespace = key.namespace, key = key.key + "_displayed"))
        scheduleBukkitRecipeRemoval(NamespacedKeyUtils.create(namespace = key.namespace, key = key.key + "_crafter"))
    }

    /**
     * Unregister a recipe from eco's own recipe registry and from the server.
     *
     * @param recipe The recipe.
     * @see unregister
     */
    @JvmStatic
    fun unregister(recipe: CraftingRecipe) {
        unregister(recipe.getKey())
    }

    /**
     * Get recipe matching matrix.
     *
     * @param matrix The matrix to test.
     * @return The match, or null if not found.
     */
    @JvmStatic
    fun getMatch(matrix: Array<out ItemStack?>?): CraftingRecipe? {
        if (matrix == null) {
            return null
        }

        return checkNotNull(RECIPES_FROM_MATRIX[matrix]).orElse(null)
    }

    /**
     * Get recipe by key.
     *
     * If no recipe is registered under the key and the key ends with (or contains)
     * `_displayed`, the lookup is retried against the same key with
     * `_displayed` stripped, so a displayed recipe key resolves to its owner.
     *
     * @param key The key.
     * @return The recipe, or null if not found.
     */
    @JvmStatic
    fun getRecipe(key: NamespacedKey): CraftingRecipe? {
        val recipe = REGISTERED[key]
        if (recipe != null) {
            return recipe
        }

        if (key.key.contains("_displayed")) {
            val otherKey = NamespacedKeyUtils.create(
                namespace = key.namespace,
                key.key.replace(oldValue = "_displayed", newValue = "")
            )

            return REGISTERED[otherKey]
        }

        return null
    }

    /**
     * Create and register a shaped recipe.
     *
     * Equivalent to calling
     * [createAndRegisterRecipe]
     * with no permission and `shapeless` set to false.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The nine [Items.lookup] strings, one per matrix slot.
     * @return The registered recipe, or null if it was invalid and therefore not registered.
     */
    @JvmStatic
    fun createAndRegisterRecipe(
        plugin: EcoPlugin,
        key: String,
        output: ItemStack,
        recipeStrings: List<String>
    ): CraftingRecipe? = createAndRegisterRecipe(plugin, key, output, recipeStrings, null, false)

    /**
     * Create and register a recipe from [Items.lookup] strings.
     *
     * The recipe is built, [registered][CraftingRecipe.register], and returned. It is
     * keyed as `<plugin id>:<key>`, with the key lowercased.
     *
     * Nothing is registered and null is returned (with a warning logged to the plugin) if the
     * recipe is invalid: a shapeless recipe with no valid ingredients, a shaped recipe whose
     * list does not contain exactly nine entries, or a shaped recipe consisting only of air or
     * unrecognised items.
     *
     * Implementation notes:
     * - `buildShapeless`: A flat list of ingredients
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The recipe strings (shaped or shapeless depending on flag).
     * @param permission    Optional permission required to craft, or null for none. Blank strings are ignored.
     * @param shapeless     If true, treat as shapeless recipe (flat list). If false, treat as shaped (9 positions).
     * @return The registered recipe, or null if invalid.
     */
    @JvmStatic
    fun createAndRegisterRecipe(
        plugin: EcoPlugin,
        key: String,
        output: ItemStack,
        recipeStrings: List<String>,
        permission: String?,
        shapeless: Boolean
    ): CraftingRecipe? {
        val usedPermission = permission?.takeIf { it.isNotBlank() }

        val recipe = if (shapeless) {
            buildShapeless(plugin, key, output, recipeStrings, usedPermission)
        } else {
            buildShaped(plugin, key, output, recipeStrings, usedPermission)
        }

        recipe?.register()
        return recipe
    }

    private fun buildShapeless(
        plugin: EcoPlugin,
        key: String,
        output: ItemStack,
        recipeStrings: List<String>,
        permission: String?
    ): CraftingRecipe? {
        val builder = ShapelessCraftingRecipe.builder(plugin, key)
            .setOutput(output)

        permission?.let { builder.setPermission(it) }

        val parts = recipeStrings.asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { Items.lookup(it) }
            .filterNot { it is EmptyTestableItem }
            .toList()

        if (parts.isEmpty()) {
            plugin.logger.warning(
                "Shapeless recipe ${plugin.getID()}:$key has no valid ingredients - not registered."
            )
            return null
        }

        parts.forEach { builder.addRecipePart(it) }

        return builder.build()
    }

    private fun buildShaped(
        plugin: EcoPlugin,
        key: String,
        output: ItemStack,
        recipeStrings: List<String>,
        permission: String?
    ): CraftingRecipe? {
        if (recipeStrings.size != GRID_SIZE) {
            plugin.logger.warning(
                "Shaped recipe ${plugin.getID()}:$key has ${recipeStrings.size} ingredients - expected exactly 9."
            )
            return null
        }

        val builder = ShapedCraftingRecipe.builder(plugin, key)
            .setOutput(output)

        permission?.let { builder.setPermission(it) }

        for (i in 0 until GRID_SIZE) {
            builder.setRecipePart(i, Items.lookup(recipeStrings[i]))
        }

        if (builder.isAir()) {
            plugin.logger.warning(
                "Shaped recipe ${plugin.getID()}:$key consists only of air or invalid items - not registered."
            )
            return null
        }

        return builder.build()
    }

    /**
     * Create and register a recipe with no permission requirement.
     *
     * Equivalent to calling
     * [createAndRegisterRecipe]
     * with a null permission.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The recipe strings (shaped or shapeless depending on flag).
     * @param shapeless     If true, treat as shapeless recipe (flat list). If false, treat as shaped (9 positions).
     * @return The registered recipe, or null if invalid.
     */
    @JvmStatic
    fun createAndRegisterRecipe(
        plugin: EcoPlugin,
        key: String,
        output: ItemStack,
        recipeStrings: List<String>,
        shapeless: Boolean
    ): CraftingRecipe? = createAndRegisterRecipe(plugin, key, output, recipeStrings, null, shapeless)

    /**
     * Create and register a shaped recipe with a permission requirement.
     *
     * Equivalent to calling
     * [createAndRegisterRecipe]
     * with `shapeless` set to false.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The nine [Items.lookup] strings, one per matrix slot.
     * @param permission    Optional permission required to craft, or null for none.
     * @return The registered recipe, or null if invalid.
     */
    @JvmStatic
    fun createAndRegisterRecipe(
        plugin: EcoPlugin,
        key: String,
        output: ItemStack,
        recipeStrings: List<String>,
        permission: String?
    ): CraftingRecipe? = createAndRegisterRecipe(plugin, key, output, recipeStrings, permission, false)

    /**
     * Schedule a Bukkit recipe for registration, batching it with others if within a short time frame.
     *
     * The recipe is added to the server immediately, but the recipe update is not resent to
     * clients until [checkBatching] or [forceResendRecipeUpdates] runs.
     *
     * @param recipe The recipe.
     */
    @JvmStatic
    fun queueBukkitRecipe(recipe: Recipe) {
        Bukkit.getServer().runGlobal {
            Eco.get().addBukkitRecipeNoResend(recipe)
            invalidateBukkitRecipes()
        }
        lastScheduledRegistration = System.currentTimeMillis()
    }

    /**
     * Schedule a Bukkit recipe for removal, batching it with others if within a short time frame.
     *
     * The recipe is removed from the server immediately, but the recipe update is not resent to
     * clients until [checkBatching] or [forceResendRecipeUpdates] runs.
     *
     * @param key The recipe key.
     * @return True if the recipe was found and removed, false if not found.
     */
    @JvmStatic
    fun scheduleBukkitRecipeRemoval(key: NamespacedKey): Boolean {
        val result = Eco.get().removeBukkitRecipeNoResend(key)
        if (result) {
            invalidateBukkitRecipes()
            lastScheduledRegistration = System.currentTimeMillis()
        }
        return result
    }

    /**
     * Get all recipes on the server, including vanilla ones, that make an item.
     *
     * Returns the same recipes as [Bukkit.getRecipesFor], which reads every recipe on the server
     * on each call. This only reads them on the first lookup after they change, so use it when
     * looking up many items.
     *
     * Recipes added or removed through eco show up as soon as the server has them. If you change
     * recipes directly with Bukkit, call [invalidateBukkitRecipes] afterwards.
     *
     * @param result The item, matched by type and durability.
     * @return The recipes. They are shared between callers, so don't modify them.
     */
    @JvmStatic
    fun getBukkitRecipesFor(result: ItemStack): List<Recipe> = BUKKIT_RECIPES.getRecipesFor(result)

    /**
     * Make the next [getBukkitRecipesFor] call read the server's recipes again.
     *
     * Only needed after changing recipes without going through eco.
     */
    @JvmStatic
    fun invalidateBukkitRecipes() {
        BUKKIT_RECIPES.invalidate()
    }

    /**
     * Force resend recipe updates to clients.
     */
    @JvmStatic
    fun forceResendRecipeUpdates() {
        Eco.get().reloadBukkitRecipes()
    }

    /**
     * Check if it's been a while since the last recipe registration, and if so, force resend recipe updates to clients.
     *
     * Does nothing if nothing is pending, or if the last scheduled registration or removal was
     * less than three seconds ago.
     */
    @JvmStatic
    fun checkBatching() {
        if (lastScheduledRegistration == 0L) {
            return
        }

        if (System.currentTimeMillis() - lastScheduledRegistration > REGISTRATION_WARNING_MILLIS) {
            forceResendRecipeUpdates()
            Eco.get().getEcoPlugin().logger.info("Forced resend of recipe updates to clients after batching period.")
            lastScheduledRegistration = 0L
        }
    }

    /**
     * Cancel a [CraftItemEvent] that matched a vanilla recipe and
     * manually deliver a custom output instead. Use when an eco recipe
     * shares its shape/material with a vanilla recipe and Bukkit picked the
     * vanilla one (e.g. a custom iron sword colliding with the vanilla iron
     * pickaxe shape): the event fires with `event.getRecipe()` pointing
     * at the vanilla recipe, so vanilla would deliver the wrong item.
     *
     * This method:
     * 1. Cancels the event so vanilla does not deliver or consume.
     * 2. Decrements every non-empty crafting matrix slot by one.
     * 3. Places `item` on the player's cursor (or stacks onto the
     *    existing cursor item where possible), shift-click delivers via
     *    `player.getInventory().addItem(item)` with any overflow
     *    dropped at the player's feet.
     *
     * Single-iteration: even for a shift-click this only consumes one grid
     * worth of ingredients and delivers the `item` stack as supplied.
     *
     * @param event The CraftItemEvent to take over.
     * @param item  The item stack to deliver to the player.
     */
    @JvmStatic
    fun takeOverCraftItem(
        event: CraftItemEvent,
        item: ItemStack
    ) {
        event.isCancelled = true

        val matrix = event.inventory.matrix
        for (i in matrix.indices) {
            val stack = matrix[i]
            if (stack == null || stack.type.isAir) {
                continue
            }
            if (stack.amount <= 1) {
                matrix[i] = null
            } else {
                stack.amount = stack.amount - 1
            }
        }
        event.inventory.matrix = matrix

        val player = event.whoClicked as Player

        if (event.isShiftClick) {
            val overflow = player.inventory.addItem(item)
            overflow.values.forEach { drop ->
                player.world.dropItemNaturally(player.location, drop)
            }
            return
        }

        val cursor = player.itemOnCursor
        if (cursor == null || cursor.type.isAir) {
            player.setItemOnCursor(item)
        } else if (cursor.isSimilar(item) && cursor.amount + item.amount <= item.maxStackSize) {
            cursor.amount = cursor.amount + item.amount
            player.setItemOnCursor(cursor)
        } else {
            val overflow = player.inventory.addItem(item)
            overflow.values.forEach { drop ->
                player.world.dropItemNaturally(player.location, drop)
            }
        }
    }
}
