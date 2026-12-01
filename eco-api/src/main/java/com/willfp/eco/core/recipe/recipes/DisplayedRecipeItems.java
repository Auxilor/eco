package com.willfp.eco.core.recipe.recipes;

import com.willfp.eco.core.Eco;
import com.willfp.eco.core.items.TestableItem;
import com.willfp.eco.core.items.tag.ItemTagTestableItem;
import com.willfp.eco.core.recipe.parts.GroupedTestableItems;
import com.willfp.eco.core.recipe.parts.TestableStack;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

/**
 * Builds the items shown for one recipe part in a displayed recipe.
 */
final class DisplayedRecipeItems {
    private DisplayedRecipeItems() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Get the items to show for a recipe part.
     *
     * @param part The part.
     * @return The items.
     */
    @NotNull
    static List<ItemStack> of(@NotNull final TestableItem part) {
        List<TestableItem> items = new ArrayList<>();
        if (part instanceof GroupedTestableItems group) {
            items.addAll(group.getChildren());
        } else {
            items.add(part);
        }

        List<ItemStack> displayedItems = new ArrayList<>();

        for (TestableItem testableItem : items) {
            if (testableItem instanceof TestableStack) {
                ItemStack item = testableItem.getItem().clone();
                ItemMeta meta = item.getItemMeta();
                assert meta != null;

                List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
                assert lore != null;
                lore.add("");
                String add = Eco.get().getEcoPlugin().getLangYml().getFormattedString("multiple-in-craft");
                add = add.replace("%amount%", String.valueOf(item.getAmount()));
                lore.add(add);
                meta.setLore(lore);
                item.setItemMeta(meta);

                displayedItems.add(item);
            } else if (testableItem instanceof ItemTagTestableItem tagItem) {
                displayedItems.addAll(tagItem.getDisplayItems());
            } else {
                displayedItems.add(testableItem.getItem());
            }
        }

        return displayedItems;
    }
}
