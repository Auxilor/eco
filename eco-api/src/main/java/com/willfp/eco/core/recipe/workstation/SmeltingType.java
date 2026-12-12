package com.willfp.eco.core.recipe.workstation;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The smelting workstation type for a {@link SmeltingRecipe}.
 */
public enum SmeltingType {
    /**
     * Standard furnace. Default cook time: 200 ticks.
     */
    FURNACE,

    /**
     * Blast furnace; smelts ores twice as fast. Default cook time: 100 ticks.
     */
    BLAST_FURNACE,

    /**
     * Smoker; cooks food twice as fast. Default cook time: 100 ticks.
     */
    SMOKER,

    /**
     * Campfire; slow outdoor cooking. Default cook time: 600 ticks.
     */
    CAMPFIRE;

    /**
     * Get the smelting type of a workstation block.
     *
     * @param block The block type.
     * @return The smelting type, or null if the block is not a smelting workstation.
     */
    @Nullable
    public static SmeltingType fromBlock(@NotNull final Material block) {
        return switch (block) {
            case FURNACE -> FURNACE;
            case BLAST_FURNACE -> BLAST_FURNACE;
            case SMOKER -> SMOKER;
            case CAMPFIRE, SOUL_CAMPFIRE -> CAMPFIRE;
            default -> null;
        };
    }
}
