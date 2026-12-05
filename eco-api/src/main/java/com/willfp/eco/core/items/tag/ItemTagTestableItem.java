package com.willfp.eco.core.items.tag;

import com.willfp.eco.core.items.TestableItem;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A testable item that matches every item in an {@link ItemTag}.
 */
public final class ItemTagTestableItem implements TestableItem {
    /**
     * The tag.
     */
    private final ItemTag tag;

    /**
     * Create a new testable item for a tag.
     *
     * @param tag The tag.
     */
    public ItemTagTestableItem(@NotNull final ItemTag tag) {
        this.tag = tag;
    }

    /**
     * Get the tag.
     *
     * @return The tag.
     */
    @NotNull
    public ItemTag getTag() {
        return tag;
    }

    /**
     * Get one item for every material in the tag, for display.
     * <p>
     * Tags that are not backed by a vanilla tag return only the example item.
     *
     * @return The items.
     */
    @NotNull
    public List<ItemStack> getDisplayItems() {
        if (tag instanceof VanillaItemTag vanillaItemTag) {
            List<ItemStack> items = vanillaItemTag.getTag().getValues().stream()
                    .filter(Material::isItem)
                    .map(ItemStack::new)
                    .toList();
            if (!items.isEmpty()) {
                return items;
            }
        }
        return List.of(getItem());
    }

    @Override
    public boolean matches(@Nullable final ItemStack itemStack) {
        return itemStack != null && tag.matches(itemStack);
    }

    @Override
    public @NotNull ItemStack getItem() {
        ItemStack example = tag.getExampleItem();
        return example == null ? new ItemStack(Material.STONE) : example;
    }

    @Override
    public String toString() {
        return "ItemTagTestableItem{" +
                "tag=" + tag.getIdentifier() +
                '}';
    }
}
