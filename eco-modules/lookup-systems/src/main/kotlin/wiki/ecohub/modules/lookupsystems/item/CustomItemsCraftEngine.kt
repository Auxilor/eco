package wiki.ecohub.modules.lookupsystems.item

import net.momirealms.craftengine.bukkit.api.CraftEngineItems
import net.momirealms.craftengine.bukkit.api.event.CraftEngineReloadEvent
import net.momirealms.craftengine.core.util.Key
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
import java.util.function.Predicate

/**
 * Custom item provider for CraftEngine, under the `craftengine` prefix.
 *
 * The item provider is registered each time CraftEngine reloads.
 *
 * @param plugin The plugin used to register the reload listener.
 */
class CustomItemsCraftEngine(
    private val plugin: EcoPlugin
) : CustomItemsProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the CraftEngine item provider once CraftEngine has loaded or reloaded.
     *
     * @param event The reload event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onItemRegister(event: CraftEngineReloadEvent) {
        Items.registerProvider(CraftEngineProvider())
    }

    @LookupKey("craftengine:<namespace>__<key>", name = "CraftEngine", description = "The namespace and key are separated by a double underscore, `__`.")
    private class CraftEngineProvider : ItemProvider("craftengine") {
        override fun provideForKey(key: String): TestableItem? {
            val split = key.split(":").toMutableList()

            if (split.size < 2) {
                return null
            }

            val namespace = split[0]
            val value = split[1]

            val id = Key.of(namespace, value)
            val item = CraftEngineItems.byId(id) ?: return null
            val namespacedKey = namespacedKeyOf(namespace = "craftengine", key.lowercase().replace(oldValue = ":", newValue = "__"))
            val stack = item.buildBukkitItem()

            return CustomItem(
                namespacedKey,
                Predicate { test: ItemStack ->
                    CraftEngineItems.byItemStack(test)?.id() == id
                },
                stack
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            CraftEngineItems.byItemStack(itemStack)?.id()?.toString()
    }
}
