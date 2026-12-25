package com.willfp.eco.core.recipe;

import com.willfp.eco.core.cache.EcoCache;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.willfp.eco.core.Eco;
import com.willfp.eco.core.EcoPlugin;
import com.willfp.eco.core.items.Items;
import com.willfp.eco.core.items.TestableItem;
import com.willfp.eco.core.recipe.parts.EmptyTestableItem;
import com.willfp.eco.core.recipe.recipes.CraftingRecipe;
import com.willfp.eco.core.recipe.recipes.ShapedCraftingRecipe;
import com.willfp.eco.core.recipe.recipes.ShapelessCraftingRecipe;
import com.willfp.eco.util.NamespacedKeyUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Utility class to manage and register crafting recipes.
 * <p>
 * Recipes are identified by a {@link NamespacedKey} whose namespace is the ID of the
 * {@link EcoPlugin} that owns them, and whose key is the (lowercased) recipe key. Every
 * {@link CraftingRecipe} additionally owns a {@code <namespace>:<key>_displayed} key, used
 * for the recipe-book copy of the recipe that shows the real display items.
 */
public final class Recipes {

    /**
     * Registry of all recipes.
     */
    private static final BiMap<NamespacedKey, CraftingRecipe> RECIPES =
            Maps.synchronizedBiMap(HashBiMap.<NamespacedKey, CraftingRecipe>create());

    /**
     * Cached recipes from matrix.
     */
    private static final EcoCache<ItemStack[], Optional<CraftingRecipe>> RECIPES_FROM_MATRIX = EcoCache.<ItemStack[], Optional<CraftingRecipe>>builder()
            .maxSize(2048)
            .build(matrix -> RECIPES.values().stream().filter(recipe -> recipe.test(matrix)).findFirst());

    /**
     * Variable representing timestamp at which last recipe was scheduled for registration.
     * Used to batch multiple registrations together.
     */
    private static long lastScheduledRegistration = 0L;

    /**
     * The server's recipes, indexed by result.
     */
    private static final BukkitRecipeIndex BUKKIT_RECIPES = new BukkitRecipeIndex(Bukkit::recipeIterator);

    /**
     * Register a recipe in eco's own recipe registry, replacing any recipe already
     * registered under the same key.
     * <p>
     * This does not register anything with Bukkit; use {@link CraftingRecipe#register()}
     * to register a recipe both here and with the server.
     *
     * @param recipe The recipe.
     */
    public static void register(@NotNull final CraftingRecipe recipe) {
        RECIPES.forcePut(recipe.getKey(), recipe);
        RECIPES_FROM_MATRIX.invalidateAll();
    }

    /**
     * Unregister a recipe from eco's own recipe registry and from the server.
     * <p>
     * Removes the real, displayed and Crafter Bukkit recipes for the key. Use this when
     * a recipe's config is removed or renamed, so the old recipe stops being craftable.
     *
     * @param key The recipe key.
     */
    public static void unregister(@NotNull final NamespacedKey key) {
        RECIPES.remove(key);
        RECIPES_FROM_MATRIX.invalidateAll();

        scheduleBukkitRecipeRemoval(key);
        scheduleBukkitRecipeRemoval(NamespacedKeyUtils.create(key.getNamespace(), key.getKey() + "_displayed"));
        scheduleBukkitRecipeRemoval(NamespacedKeyUtils.create(key.getNamespace(), key.getKey() + "_crafter"));
    }

    /**
     * Unregister a recipe from eco's own recipe registry and from the server.
     *
     * @param recipe The recipe.
     * @see #unregister(NamespacedKey)
     */
    public static void unregister(@NotNull final CraftingRecipe recipe) {
        unregister(recipe.getKey());
    }

    /**
     * Get recipe matching matrix.
     *
     * @param matrix The matrix to test.
     * @return The match, or null if not found.
     */
    @Nullable
    public static CraftingRecipe getMatch(@Nullable final ItemStack[] matrix) {
        if (matrix == null) {
            return null;
        }

        return RECIPES_FROM_MATRIX.get(matrix).orElse(null);
    }

    /**
     * Get recipe by key.
     * <p>
     * If no recipe is registered under the key and the key ends with (or contains)
     * {@code _displayed}, the lookup is retried against the same key with
     * {@code _displayed} stripped, so a displayed recipe key resolves to its owner.
     *
     * @param key The key.
     * @return The recipe, or null if not found.
     */
    @Nullable
    public static CraftingRecipe getRecipe(@NotNull final NamespacedKey key) {
        CraftingRecipe recipe = RECIPES.get(key);
        if (recipe != null) {
            return recipe;
        }

        if (key.getKey().contains("_displayed")) {
            NamespacedKey otherKey = NamespacedKeyUtils.create(
                    key.getNamespace(),
                    key.getKey().replace("_displayed", "")
            );

            return RECIPES.get(otherKey);
        }

        return null;
    }

    /**
     * Create and register a shaped recipe.
     * <p>
     * Equivalent to calling
     * {@link #createAndRegisterRecipe(EcoPlugin, String, ItemStack, List, String, boolean)}
     * with no permission and {@code shapeless} set to false.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The nine {@link Items#lookup(String)} strings, one per matrix slot.
     * @return The registered recipe, or null if it was invalid and therefore not registered.
     */
    public static CraftingRecipe createAndRegisterRecipe(@NotNull final EcoPlugin plugin,
                                                         @NotNull final String key,
                                                         @NotNull final ItemStack output,
                                                         @NotNull final List<String> recipeStrings) {
        return createAndRegisterRecipe(plugin, key, output, recipeStrings, null, false);
    }

    /**
     * Create and register a recipe from {@link Items#lookup(String)} strings.
     * <p>
     * The recipe is built, {@link CraftingRecipe#register() registered}, and returned. It is
     * keyed as {@code <plugin id>:<key>}, with the key lowercased.
     * <p>
     * Nothing is registered and null is returned (with a warning logged to the plugin) if the
     * recipe is invalid: a shapeless recipe with no valid ingredients, a shaped recipe whose
     * list does not contain exactly nine entries, or a shaped recipe consisting only of air or
     * unrecognised items.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The recipe strings (shaped or shapeless depending on flag).
     * @param permission    Optional permission required to craft, or null for none. Blank strings are ignored.
     * @param shapeless     If true, treat as shapeless recipe (flat list). If false, treat as shaped (9 positions).
     * @return The registered recipe, or null if invalid.
     */
    @Nullable
    public static CraftingRecipe createAndRegisterRecipe(@NotNull final EcoPlugin plugin,
                                                         @NotNull final String key,
                                                         @NotNull final ItemStack output,
                                                         @NotNull final List<String> recipeStrings,
                                                         @Nullable final String permission,
                                                         final boolean shapeless) {

        NamespacedKey namespacedKey = plugin.getNamespacedKeyFactory().create(key);

        if (shapeless) {
            // Shapeless: flat list of ingredients
            ShapelessCraftingRecipe.Builder builder = ShapelessCraftingRecipe.builder(plugin, key)
                    .setOutput(output);

            if (permission != null && !permission.isBlank()) {
                builder.setPermission(permission);
            }

            boolean hasValid = false;

            for (String line : recipeStrings) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;

                TestableItem part = Items.lookup(trimmed);
                if (part != null && !(part instanceof EmptyTestableItem)) {
                    builder.addRecipePart(part);
                    hasValid = true;
                }
            }

            if (!hasValid) {
                plugin.getLogger().warning("Shapeless recipe " + plugin.getID() + ":" + key +
                        " has no valid ingredients - not registered.");
                return null;
            }

            ShapelessCraftingRecipe recipe = builder.build();
            recipe.register();
            return recipe;
        } else {
            // Shaped: exactly 9 positions
            if (recipeStrings.size() != 9) {
                plugin.getLogger().warning("Shaped recipe " + plugin.getID() + ":" + key +
                        " has " + recipeStrings.size() + " ingredients - expected exactly 9.");
                return null;
            }

            ShapedCraftingRecipe.Builder builder = ShapedCraftingRecipe.builder(plugin, key)
                    .setOutput(output);

            if (permission != null && !permission.isBlank()) {
                builder.setPermission(permission);
            }

            for (int i = 0; i < 9; i++) {
                builder.setRecipePart(i, Items.lookup(recipeStrings.get(i)));
            }

            if (builder.isAir()) {
                plugin.getLogger().warning("Shaped recipe " + plugin.getID() + ":" + key +
                        " consists only of air or invalid items - not registered.");
                return null;
            }

            ShapedCraftingRecipe recipe = builder.build();
            recipe.register();
            return recipe;
        }
    }

    /**
     * Create and register a recipe with no permission requirement.
     * <p>
     * Equivalent to calling
     * {@link #createAndRegisterRecipe(EcoPlugin, String, ItemStack, List, String, boolean)}
     * with a null permission.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The recipe strings (shaped or shapeless depending on flag).
     * @param shapeless     If true, treat as shapeless recipe (flat list). If false, treat as shaped (9 positions).
     * @return The registered recipe, or null if invalid.
     */
    @Nullable
    public static CraftingRecipe createAndRegisterRecipe(@NotNull final EcoPlugin plugin,
                                                         @NotNull final String key,
                                                         @NotNull final ItemStack output,
                                                         @NotNull final List<String> recipeStrings,
                                                         final boolean shapeless) {
        return createAndRegisterRecipe(plugin, key, output, recipeStrings, null, shapeless);
    }

    /**
     * Create and register a shaped recipe with a permission requirement.
     * <p>
     * Equivalent to calling
     * {@link #createAndRegisterRecipe(EcoPlugin, String, ItemStack, List, String, boolean)}
     * with {@code shapeless} set to false.
     *
     * @param plugin        The plugin.
     * @param key           The key.
     * @param output        The output.
     * @param recipeStrings The nine {@link Items#lookup(String)} strings, one per matrix slot.
     * @param permission    Optional permission required to craft, or null for none.
     * @return The registered recipe, or null if invalid.
     */
    @Nullable
    public static CraftingRecipe createAndRegisterRecipe(@NotNull final EcoPlugin plugin,
                                                         @NotNull final String key,
                                                         @NotNull final ItemStack output,
                                                         @NotNull final List<String> recipeStrings,
                                                         @Nullable final String permission) {
        return createAndRegisterRecipe(plugin, key, output, recipeStrings, permission, false);
    }

    /**
     * Schedule a Bukkit recipe for registration, batching it with others if within a short time frame.
     * <p>
     * The recipe is added to the server immediately, but the recipe update is not resent to
     * clients until {@link #checkBatching()} or {@link #forceResendRecipeUpdates()} runs.
     *
     * @param recipe The recipe.
     */
    public static void scheduleBukkitRecipeRegistration(@NotNull final Recipe recipe) {
        Eco.get().addBukkitRecipeNoResend(recipe);
        lastScheduledRegistration = System.currentTimeMillis();
    }

    /**
     * Schedule a Bukkit recipe for removal, batching it with others if within a short time frame.
     * <p>
     * The recipe is removed from the server immediately, but the recipe update is not resent to
     * clients until {@link #checkBatching()} or {@link #forceResendRecipeUpdates()} runs.
     *
     * @param key The recipe key.
     * @return True if the recipe was found and removed, false if not found.
     */
    public static boolean scheduleBukkitRecipeRemoval(@NotNull final NamespacedKey key) {
        var result = Eco.get().removeBukkitRecipeNoResend(key);
        if (result) {
            lastScheduledRegistration = System.currentTimeMillis();
        }
        return result;
    }

    /**
     * Get all recipes on the server, including vanilla ones, that make an item.
     * <p>
     * Returns the same recipes as {@link Bukkit#getRecipesFor(ItemStack)}, which reads every
     * recipe on the server on each call. This only reads them on the first lookup after they
     * change, so use it when looking up many items.
     * <p>
     * Recipes added or removed through eco show up immediately. If you change recipes directly
     * with Bukkit, call {@link #invalidateBukkitRecipes()} afterwards.
     *
     * @param result The item, matched by type and durability.
     * @return The recipes. They are shared between callers, so don't modify them.
     */
    @NotNull
    public static List<Recipe> getBukkitRecipesFor(@NotNull final ItemStack result) {
        return BUKKIT_RECIPES.getRecipesFor(result);
    }

    /**
     * Make the next {@link #getBukkitRecipesFor(ItemStack)} call read the server's recipes again.
     * <p>
     * Only needed after changing recipes without going through eco.
     */
    public static void invalidateBukkitRecipes() {
        BUKKIT_RECIPES.invalidate();
    }

    /**
     * Force resend recipe updates to clients.
     */
    public static void forceResendRecipeUpdates() {
        Eco.get().reloadBukkitRecipes();
    }

    /**
     * Check if it's been a while since the last recipe registration, and if so, force resend recipe updates to clients.
     * <p>
     * Does nothing if nothing is pending, or if the last scheduled registration or removal was
     * less than three seconds ago.
     */
    public static void checkBatching() {
        if (lastScheduledRegistration == 0L) {
            return;
        }

        if (System.currentTimeMillis() - lastScheduledRegistration > 3000L) {
            forceResendRecipeUpdates();
            Eco.get().getEcoPlugin().getLogger().info("Forced resend of recipe updates to clients after batching period.");
            lastScheduledRegistration = 0L;
        }
    }

    /**
     * Cancel a {@link CraftItemEvent} that matched a vanilla recipe and
     * manually deliver a custom output instead. Use when an eco recipe
     * shares its shape/material with a vanilla recipe and Bukkit picked the
     * vanilla one (e.g. a custom iron sword colliding with the vanilla iron
     * pickaxe shape): the event fires with {@code event.getRecipe()} pointing
     * at the vanilla recipe, so vanilla would deliver the wrong item.
     *
     * <p>This method:
     * <ol>
     *   <li>Cancels the event so vanilla does not deliver or consume.</li>
     *   <li>Decrements every non-empty crafting matrix slot by one.</li>
     *   <li>Places {@code item} on the player's cursor (or stacks onto the
     *       existing cursor item where possible), shift-click delivers via
     *       {@code player.getInventory().addItem(item)} with any overflow
     *       dropped at the player's feet.</li>
     * </ol>
     *
     * <p>Single-iteration: even for a shift-click this only consumes one grid
     * worth of ingredients and delivers the {@code item} stack as supplied.
     *
     * @param event The CraftItemEvent to take over.
     * @param item  The item stack to deliver to the player.
     */
    public static void takeOverCraftItem(@NotNull final CraftItemEvent event,
                                         @NotNull final ItemStack item) {
        event.setCancelled(true);

        ItemStack[] matrix = event.getInventory().getMatrix();
        for (int i = 0; i < matrix.length; i++) {
            ItemStack stack = matrix[i];
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            if (stack.getAmount() <= 1) {
                matrix[i] = null;
            } else {
                stack.setAmount(stack.getAmount() - 1);
            }
        }
        event.getInventory().setMatrix(matrix);

        HumanEntity player = event.getWhoClicked();

        if (event.isShiftClick()) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            overflow.values().forEach(drop ->
                    player.getWorld().dropItemNaturally(player.getLocation(), drop));
            return;
        }

        ItemStack cursor = event.getCursor();
        if (cursor == null || cursor.getType().isAir()) {
            player.setItemOnCursor(item);
        } else if (cursor.isSimilar(item) && cursor.getAmount() + item.getAmount() <= item.getMaxStackSize()) {
            cursor.setAmount(cursor.getAmount() + item.getAmount());
            player.setItemOnCursor(cursor);
        } else {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            overflow.values().forEach(drop ->
                    player.getWorld().dropItemNaturally(player.getLocation(), drop));
        }
    }

    /**
     * This class cannot be instantiated.
     *
     * @throws UnsupportedOperationException Always.
     */
    private Recipes() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
