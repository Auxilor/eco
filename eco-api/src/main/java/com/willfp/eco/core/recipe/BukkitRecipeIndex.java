package com.willfp.eco.core.recipe;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The server's recipes grouped by result material, read in a single pass on first use.
 * <p>
 * {@link org.bukkit.Bukkit#getRecipesFor(ItemStack)} converts every recipe on the server on
 * every call, which freezes the server when looking up hundreds of items.
 */
final class BukkitRecipeIndex {
    /**
     * Supplies the server's recipes.
     */
    private final Supplier<Iterator<Recipe>> source;

    /**
     * Incremented on every invalidation, so that an index built from recipes that have since
     * changed is never reused.
     */
    private final AtomicLong version = new AtomicLong();

    /**
     * The current index, or null if it hasn't been built yet.
     */
    @Nullable
    private volatile Snapshot snapshot = null;

    BukkitRecipeIndex(@NotNull final Supplier<Iterator<Recipe>> source) {
        this.source = source;
    }

    /**
     * Get the recipes that make an item, using the same check as Bukkit: the type and durability
     * have to match, and a durability of -1 matches any.
     */
    @NotNull
    @SuppressWarnings("deprecation")
    List<Recipe> getRecipesFor(@NotNull final ItemStack result) {
        List<Recipe> matches = new ArrayList<>();
        short durability = result.getDurability();

        for (Recipe recipe : this.getRecipes().getOrDefault(result.getType(), List.of())) {
            if (durability == -1 || durability == recipe.getResult().getDurability()) {
                matches.add(recipe);
            }
        }

        return matches;
    }

    void invalidate() {
        this.version.incrementAndGet();
        this.snapshot = null;
    }

    @NotNull
    private Map<Material, List<Recipe>> getRecipes() {
        long currentVersion = this.version.get();
        Snapshot current = this.snapshot;

        if (current != null && current.version() == currentVersion) {
            return current.recipes();
        }

        Map<Material, List<Recipe>> recipes = new EnumMap<>(Material.class);
        this.source.get().forEachRemaining(recipe ->
                recipes.computeIfAbsent(recipe.getResult().getType(), material -> new ArrayList<>()).add(recipe)
        );

        this.snapshot = new Snapshot(currentVersion, recipes);
        return recipes;
    }

    private record Snapshot(long version, @NotNull Map<Material, List<Recipe>> recipes) {
    }
}
