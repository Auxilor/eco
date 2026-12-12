package com.willfp.eco.internal.spigot.integrations.customitems

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.integrations.customitems.CustomItemsIntegration
import com.willfp.eco.core.items.CustomItem
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.TestableItem
import com.willfp.eco.core.items.provider.ItemProvider
import com.willfp.eco.util.namespacedKeyOf
import net.momirealms.customfishing.api.BukkitCustomFishingPlugin
import net.momirealms.customfishing.api.event.CustomFishingReloadEvent
import net.momirealms.customfishing.api.mechanic.context.Context
import net.momirealms.customfishing.api.mechanic.item.ItemManager
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack

class CustomItemsCustomFishing(
    private val plugin: EcoPlugin
) : CustomItemsIntegration, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    override fun getPluginName(): String = "CustomFishing"

    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onReload(event: CustomFishingReloadEvent) {
        Items.registerItemProvider(CustomFishingProvider())
    }

    private class CustomFishingProvider : ItemProvider("customfishing") {
        private val itemManager: ItemManager
            get() = BukkitCustomFishingPlugin.getInstance().itemManager

        override fun provideForKey(key: String): TestableItem? {
            val id = itemManager.itemIDs.firstOrNull { it.equals(key, ignoreCase = true) } ?: return null
            return buildSingle(id)?.let { item ->
                CustomItem(
                    namespacedKeyOf("customfishing", key.lowercase().replace(oldValue = ":", newValue = "__")),
                    { id.equals(itemManager.getCustomFishingItemID(it), ignoreCase = true) },
                    item
                )
            }
        }

        private fun buildSingle(id: String): ItemStack? {
            val item = itemManager.buildInternal(Context.player(null), id) ?: return null
            item.amount = 1
            return item
        }

        override fun getKey(itemStack: ItemStack): String? =
            itemManager.getCustomFishingItemID(itemStack)
    }
}
