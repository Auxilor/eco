package com.willfp.eco.internal.spigot.integrations.customitems

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.integrations.customitems.CustomItemsIntegration
import com.willfp.eco.core.items.CustomItem
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.TestableItem
import com.willfp.eco.core.items.provider.ItemProvider
import com.willfp.eco.util.namespacedKeyOf
import dev.lone.itemsadder.api.CustomStack
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent
import java.util.function.Predicate
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack

class CustomItemsItemsAdder(
    plugin: EcoPlugin
) : CustomItemsIntegration, Listener {
    init {
        plugin.eventManager.registerListener(this)
    }

    override fun registerProvider() {
        Items.registerItemProvider(ItemsAdderProvider())
    }

    override fun getPluginName(): String {
        return "ItemsAdder"
    }

    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onReload(event: ItemsAdderLoadDataEvent) {
        registerProvider()
    }

    private class ItemsAdderProvider : ItemProvider("itemsadder") {
        override fun provideForKey(key: String): TestableItem? {
            val internalId = if (key.contains(":")) key else "itemsadder:$key"

            val item = CustomStack.getInstance(internalId) ?: return null
            val id = item.id
            val namespacedKey = namespacedKeyOf("itemsadder", key.lowercase().replace(":", "__"))
            val stack = item.itemStack
            return CustomItem(
                namespacedKey,
                Predicate { test: ItemStack ->
                    val customStack = CustomStack.byItemStack(test) ?: return@Predicate false
                    customStack.id.equals(id, ignoreCase = true)
                },
                stack
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            CustomStack.byItemStack(itemStack)?.namespacedID
    }
}
