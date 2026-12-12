package com.willfp.eco.core.recipe.workstation;

import com.willfp.eco.core.items.TestableItem;
import com.willfp.eco.core.recipe.Recipes;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.CampfireRecipe;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.SmokingRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A custom smelting recipe for furnace-type workstations.
 * <p>
 * Supports all four cooking workstations via {@link SmeltingType}. When both an output
 * and an {@link #getInputDisplay() inputDisplay} item are provided, a matching
 * Bukkit cooking recipe is registered so the recipe appears in the recipe book.
 * The {@link com.willfp.eco.core.items.TestableItem} predicate is used at
 * runtime to validate the actual item in the input slot, allowing custom item
 * matching beyond what Bukkit's exact-choice supports.
 *
 * <p>Default cook times per type:
 * <ul>
 *   <li>{@link SmeltingType#FURNACE} - 200 ticks</li>
 *   <li>{@link SmeltingType#BLAST_FURNACE} / {@link SmeltingType#SMOKER} - 100 ticks</li>
 *   <li>{@link SmeltingType#CAMPFIRE} - 600 ticks</li>
 * </ul>
 * Pass a non-negative value to {@link Builder#cookTime(int)} to override the default.
 *
 * <p>Use {@link #builder(NamespacedKey, ItemStack, TestableItem, SmeltingType)} to construct instances.
 */
public final class SmeltingRecipe extends WorkstationRecipe {
    /**
     * Default cook time, in ticks, for {@link SmeltingType#FURNACE}.
     */
    private static final int DEFAULT_FURNACE = 200;

    /**
     * Default cook time, in ticks, for {@link SmeltingType#BLAST_FURNACE} and
     * {@link SmeltingType#SMOKER}.
     */
    private static final int DEFAULT_BLAST_SMOKER = 100;

    /**
     * Default cook time, in ticks, for {@link SmeltingType#CAMPFIRE}.
     */
    private static final int DEFAULT_CAMPFIRE = 600;

    /**
     * The input item predicate, evaluated at runtime.
     */
    private final TestableItem input;

    /**
     * The display item registered with Bukkit, or null if no Bukkit recipe is registered.
     */
    @Nullable private final ItemStack inputDisplay;

    /**
     * The smelting workstation this recipe targets.
     */
    private final SmeltingType smeltingType;

    /**
     * The configured cook time in ticks, or {@code -1} to use the type-specific default.
     */
    private final int cookTime;

    /**
     * The experience awarded when the recipe completes.
     */
    private final float experience;

    /**
     * The only fuel this recipe can be smelted with, or null.
     */
    @Nullable private final TestableItem requiredFuel;

    /**
     * Create a new smelting recipe.
     *
     * @param builder The builder.
     */
    private SmeltingRecipe(@NotNull final Builder builder) {
        super(builder.key, builder.output, builder.permission);
        this.input = builder.input;
        this.inputDisplay = builder.inputDisplay;
        this.smeltingType = builder.smeltingType;
        this.cookTime = builder.cookTime;
        this.experience = builder.experience;
        this.requiredFuel = builder.requiredFuel;
    }

    /**
     * Get the input item predicate used to match the ingredient at runtime.
     *
     * @return The input predicate.
     */
    @NotNull
    public TestableItem getInput() {
        return input;
    }

    /**
     * Get the display item registered with Bukkit's recipe system.
     * <p>
     * If null, or if the recipe has no output, no Bukkit recipe is registered and the
     * recipe will not appear in the recipe book.
     *
     * @return The display item, or null.
     */
    @Nullable
    public ItemStack getInputDisplay() {
        return inputDisplay;
    }

    /**
     * Get the smelting workstation type this recipe targets.
     *
     * @return The smelting type.
     */
    @NotNull
    public SmeltingType getSmeltingType() {
        return smeltingType;
    }

    /**
     * Get the cook time as configured, in ticks.
     * <p>
     * A value of {@code -1} (or any negative value) means the default for the
     * recipe's {@link SmeltingType} is used when registering with Bukkit.
     *
     * @return The configured cook time in ticks, or {@code -1} for the default.
     */
    public int getCookTime() {
        return cookTime;
    }

    /**
     * Get the experience awarded when the recipe completes.
     *
     * @return Experience points.
     */
    public float getExperience() {
        return experience;
    }

    /**
     * Get the only fuel this recipe can be smelted with. Campfires use no fuel and ignore this.
     *
     * @return The required fuel, or null if any fuel works.
     */
    @Nullable
    public TestableItem getRequiredFuel() {
        return requiredFuel;
    }

    /**
     * Get the effective cook time, falling back to the type-specific default when no
     * explicit cook time was configured.
     *
     * @return The cook time in ticks.
     */
    private int resolvedCookTime() {
        if (cookTime >= 0) {
            return cookTime;
        }
        return switch (smeltingType) {
            case FURNACE -> DEFAULT_FURNACE;
            case BLAST_FURNACE -> DEFAULT_BLAST_SMOKER;
            case SMOKER -> DEFAULT_BLAST_SMOKER;
            case CAMPFIRE -> DEFAULT_CAMPFIRE;
        };
    }

    @Override
    public void register() {
        WorkstationRecipes.register(this);

        if (getOutput() == null || inputDisplay == null) {
            return;
        }

        RecipeChoice ingredient = new RecipeChoice.ExactChoice(inputDisplay);
        int time = resolvedCookTime();
        NamespacedKey key = getKey();
        ItemStack output = getOutput();

        CookingRecipe<?> bukkitRecipe = switch (smeltingType) {
            case FURNACE -> new FurnaceRecipe(key, output, ingredient, experience, time);
            case BLAST_FURNACE -> new BlastingRecipe(key, output, ingredient, experience, time);
            case SMOKER -> new SmokingRecipe(key, output, ingredient, experience, time);
            case CAMPFIRE -> new CampfireRecipe(key, output, ingredient, experience, time);
        };

        Recipes.scheduleBukkitRecipeRegistration(bukkitRecipe);
        WorkstationRecipes.trackBukkitKey(key);
    }

    /**
     * Create a new builder for a {@link SmeltingRecipe}.
     *
     * @param key          Unique recipe identifier.
     * @param output       The item produced, or null.
     * @param input        The input item predicate.
     * @param smeltingType The workstation type.
     * @return A new builder.
     */
    @NotNull
    public static Builder builder(@NotNull final NamespacedKey key,
                                  @Nullable final ItemStack output,
                                  @NotNull final TestableItem input,
                                  @NotNull final SmeltingType smeltingType) {
        return new Builder(key, output, input, smeltingType);
    }

    /**
     * Builder for {@link SmeltingRecipe}.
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
         * The input item predicate.
         */
        private final TestableItem input;

        /**
         * The workstation type.
         */
        private final SmeltingType smeltingType;

        /**
         * The display item registered with Bukkit.
         */
        @Nullable private ItemStack inputDisplay;

        /**
         * The permission required to use the recipe.
         */
        @Nullable private String permission;

        /**
         * The cook time in ticks, or {@code -1} for the type-specific default.
         */
        private int cookTime = -1;

        /**
         * The experience awarded on completion.
         */
        private float experience = 0f;

        /**
         * The only fuel accepted, or null.
         */
        @Nullable private TestableItem requiredFuel;

        /**
         * Create a new builder.
         *
         * @param key          Unique recipe identifier.
         * @param output       The item produced, or null.
         * @param input        The input item predicate.
         * @param smeltingType The workstation type.
         */
        private Builder(@NotNull final NamespacedKey key,
                        @Nullable final ItemStack output,
                        @NotNull final TestableItem input,
                        @NotNull final SmeltingType smeltingType) {
            this.key = key;
            this.output = output;
            this.input = input;
            this.smeltingType = smeltingType;
        }

        /**
         * Set the cook time override.
         *
         * @param cookTime Duration in ticks. Pass {@code -1} (default) to use the
         *                 type-specific default.
         * @return This builder.
         */
        @NotNull
        public Builder cookTime(final int cookTime) {
            this.cookTime = cookTime;
            return this;
        }

        /**
         * Set the experience awarded on completion.
         *
         * @param experience Experience points. Defaults to {@code 0}.
         * @return This builder.
         */
        @NotNull
        public Builder experience(final float experience) {
            this.experience = experience;
            return this;
        }

        /**
         * Set the display item registered with Bukkit's recipe system.
         * <p>
         * Required for the recipe to appear in the recipe book. The display item
         * is matched via {@link RecipeChoice.ExactChoice}.
         *
         * @param inputDisplay The display item.
         * @return This builder.
         */
        @NotNull
        public Builder inputDisplay(@NotNull final ItemStack inputDisplay) {
            this.inputDisplay = inputDisplay;
            return this;
        }

        /**
         * Set the only fuel this recipe can be smelted with.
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
         * Build the {@link SmeltingRecipe}.
         *
         * @return The constructed recipe.
         */
        @NotNull
        public SmeltingRecipe build() {
            return new SmeltingRecipe(this);
        }
    }
}
