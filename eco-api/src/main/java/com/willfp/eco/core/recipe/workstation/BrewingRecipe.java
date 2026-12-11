package com.willfp.eco.core.recipe.workstation;

import com.willfp.eco.core.items.TestableItem;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A custom brewing stand recipe.
 * <p>
 * Matches when a qualifying {@link #getIngredient() ingredient} is placed above
 * a qualifying {@link #getBase() base} potion in a brewing stand. Detection is
 * packet-based; the vanilla brewing stand is not used directly.
 *
 * <p>Use {@link #builder(NamespacedKey, ItemStack, TestableItem, TestableItem)} to construct instances.
 */
public final class BrewingRecipe extends WorkstationRecipe {
    /**
     * The brew time used when the builder is not given one.
     */
    private static final int DEFAULT_BREW_TIME = 400;

    /**
     * The fuel cost that defers to the server default.
     */
    public static final int DEFAULT_FUEL_COST = -1;

    /**
     * The required base item, placed in one of the three bottle slots.
     */
    private final TestableItem base;

    /**
     * The required ingredient, placed in the top ingredient slot.
     */
    private final TestableItem ingredient;

    /**
     * The brew duration in ticks.
     */
    private final int brewTime;

    /**
     * The fuel used per brew, or {@link #DEFAULT_FUEL_COST}.
     */
    private final int fuelCost;

    /**
     * The only fuel this recipe accepts, or null.
     */
    @Nullable private final TestableItem requiredFuel;

    /**
     * Create a new brewing recipe.
     *
     * @param builder The builder.
     */
    private BrewingRecipe(@NotNull final Builder builder) {
        super(builder.key, builder.output, builder.permission);
        this.base = builder.base;
        this.ingredient = builder.ingredient;
        this.brewTime = builder.brewTime;
        this.fuelCost = builder.fuelCost;
        this.requiredFuel = builder.requiredFuel;
    }

    /**
     * Get the required base item placed in one of the three bottle slots.
     *
     * @return The base item predicate.
     */
    @NotNull
    public TestableItem getBase() {
        return base;
    }

    /**
     * Get the required ingredient placed in the top ingredient slot.
     *
     * @return The ingredient item predicate.
     */
    @NotNull
    public TestableItem getIngredient() {
        return ingredient;
    }

    /**
     * Get the brew duration in ticks.
     *
     * @return Brew time in ticks.
     */
    public int getBrewTime() {
        return brewTime;
    }

    /**
     * Get the fuel used per brew.
     * <p>
     * Without a required fuel, this is taken from the brewing stand's fuel level, as with
     * vanilla brewing. With a required fuel, this many of that item are taken from the fuel slot.
     *
     * @return The fuel cost, or {@link #DEFAULT_FUEL_COST} to use the server default.
     */
    public int getFuelCost() {
        return fuelCost;
    }

    /**
     * Get the only fuel this recipe accepts.
     *
     * @return The required fuel, or null if the brewing stand's normal fuel is used.
     */
    @Nullable
    public TestableItem getRequiredFuel() {
        return requiredFuel;
    }

    @Override
    public void register() {
        WorkstationRecipes.register(this);
    }

    /**
     * Create a new builder for a {@link BrewingRecipe}.
     *
     * @param key        Unique recipe identifier.
     * @param output     The item produced, or null.
     * @param base       The required base item predicate.
     * @param ingredient The required ingredient item predicate.
     * @return A new builder.
     */
    @NotNull
    public static Builder builder(@NotNull final NamespacedKey key,
                                  @Nullable final ItemStack output,
                                  @NotNull final TestableItem base,
                                  @NotNull final TestableItem ingredient) {
        return new Builder(key, output, base, ingredient);
    }

    /**
     * Builder for {@link BrewingRecipe}.
     */
    public static final class Builder {
        /**
         * The unique recipe identifier.
         */
        private final NamespacedKey key;

        /**
         * The item produced, or null.
         */
        private final ItemStack output;

        /**
         * The required base item.
         */
        private final TestableItem base;

        /**
         * The required ingredient item.
         */
        private final TestableItem ingredient;

        /**
         * The permission required to use the recipe.
         */
        @Nullable private String permission;

        /**
         * The brew duration in ticks.
         */
        private int brewTime = DEFAULT_BREW_TIME;

        /**
         * The fuel used per brew.
         */
        private int fuelCost = DEFAULT_FUEL_COST;

        /**
         * The only fuel accepted, or null.
         */
        @Nullable private TestableItem requiredFuel;

        /**
         * Create a new builder.
         *
         * @param key        Unique recipe identifier.
         * @param output     The item produced, or null.
         * @param base       The required base item.
         * @param ingredient The required ingredient item.
         */
        private Builder(@NotNull final NamespacedKey key,
                        @Nullable final ItemStack output,
                        @NotNull final TestableItem base,
                        @NotNull final TestableItem ingredient) {
            this.key = key;
            this.output = output;
            this.base = base;
            this.ingredient = ingredient;
        }

        /**
         * Set the brew duration.
         *
         * @param brewTime Duration in ticks. Defaults to {@code 400}.
         * @return This builder.
         */
        @NotNull
        public Builder brewTime(final int brewTime) {
            this.brewTime = brewTime;
            return this;
        }

        /**
         * Set the fuel used per brew.
         *
         * @param fuelCost The fuel cost. Defaults to {@link #DEFAULT_FUEL_COST}.
         * @return This builder.
         */
        @NotNull
        public Builder fuelCost(final int fuelCost) {
            this.fuelCost = fuelCost;
            return this;
        }

        /**
         * Set the only fuel this recipe accepts.
         *
         * @param requiredFuel The required fuel.
         * @return This builder.
         */
        @NotNull
        public Builder requiredFuel(@NotNull final TestableItem requiredFuel) {
            this.requiredFuel = requiredFuel;
            return this;
        }

        /**
         * Set the permission required to use this recipe.
         *
         * @param permission The permission node.
         * @return This builder.
         */
        @NotNull
        public Builder permission(@NotNull final String permission) {
            this.permission = permission;
            return this;
        }

        /**
         * Build the {@link BrewingRecipe}.
         *
         * @return The constructed recipe.
         */
        @NotNull
        public BrewingRecipe build() {
            return new BrewingRecipe(this);
        }
    }
}
