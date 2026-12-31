package wiki.ecohub.modules.lookupsystems.item

import net.momirealms.customfishing.api.BukkitCustomFishingPlugin
import net.momirealms.customfishing.api.event.CustomFishingReloadEvent
import net.momirealms.customfishing.api.mechanic.context.Context
import net.momirealms.customfishing.api.mechanic.item.ItemManager
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider

/**
 * Custom item provider for CustomFishing, under the `customfishing` prefix.
 *
 * The item provider is registered each time CustomFishing loads or reloads.
 *
 * @param plugin The plugin used to register the reload listener.
 */
class CustomItemsCustomFishing(
    private val plugin: EcoPlugin
) : CustomItemsProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the item provider when CustomFishing loads or reloads.
     *
     * @param event The reload event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onReload(event: CustomFishingReloadEvent) {
        Items.registerProvider(CustomFishingProvider())
    }

    @LookupKey(
        "customfishing:<id>",
        name = "CustomFishing",
        description = "Items with `tag: false` can be given, but are not recognised in recipes or conditions."
    )
    private class CustomFishingProvider : ItemProvider("customfishing") {
        private val itemManager: ItemManager
            get() = BukkitCustomFishingPlugin.getInstance().itemManager

        override fun provideForKey(key: String): TestableItem? {
            val id = itemManager.itemIDs.firstOrNull { it.equals(key, ignoreCase = true) } ?: return null
            return buildSingle(id)?.let { item ->
                CustomItem(
                    namespacedKeyOf(namespace = "customfishing", key.lowercase().replace(oldValue = ":", newValue = "__")),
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
