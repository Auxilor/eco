package com.willfp.eco.core.items.args;

import com.willfp.eco.core.items.TestableItem;
import java.util.function.Predicate;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An argument parser should generate the predicate as well
 * as modify the ItemMeta for {@link TestableItem#getItem()}.
 */
public interface LookupArgParser {
    /**
     * Parse the arguments.
     *
     * @param args The arguments.
     * @param meta The ItemMeta to modify.
     * @return The predicate test to apply to the modified item, or null if none of the
     *         arguments applied to this parser.
     */
    @Nullable Predicate<ItemStack> parseArguments(@NotNull String[] args,
                                                  @NotNull ItemMeta meta);

    /**
     * Parse arguments that change the item itself rather than its meta, such as data
     * components with no ItemMeta API. This runs after the meta from
     * {@link #parseArguments(String[], ItemMeta)} has been applied to the item.
     *
     * @param args The arguments.
     * @param item The item to modify.
     * @return The predicate test to apply to the modified item, or null if none of the
     *         arguments applied to this parser.
     */
    default @Nullable Predicate<ItemStack> modifyItem(@NotNull final String[] args,
                                                      @NotNull final ItemStack item) {
        return null;
    }

    /**
     * Serialize the item back to a string.
     *
     * @param meta The ItemMeta.
     * @return The string, or null if not required.
     */
    default @Nullable String serializeBack(@NotNull final ItemMeta meta) {
        return null;
    }

    /**
     * Get if an item from a lookup string keeps what this parser sets on an ItemStack.
     * Used when exporting an exact lookup string, which falls back to SNBT when this
     * returns false.
     *
     * @param original The ItemStack being exported.
     * @param resolved The item from its lookup string.
     * @return If nothing this parser handles was lost.
     */
    default boolean isKeptBy(@NotNull final ItemStack original,
                             @NotNull final ItemStack resolved) {
        return true;
    }
}
