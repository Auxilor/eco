package wiki.ecohub.modules.lookupsystems.item

import com.nexomc.nexo.api.NexoItems
import com.nexomc.nexo.api.events.NexoItemsLoadedEvent
import com.nexomc.nexo.items.UpdateCallback
import net.kyori.adventure.key.Key
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.hasPersistentData
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider

/**
 * Custom item provider for Nexo, under the `nexo` prefix.
 *
 * The item provider is registered once Nexo has loaded its items.
 *
 * @param plugin The plugin used to register the load listener.
 */
class CustomItemsNexo(
    private val plugin: EcoPlugin
) : CustomItemsProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the Nexo item provider once Nexo has loaded its items.
     *
     * Also adds a Nexo update callback that stops Nexo updating items carrying EcoArmor or EcoItems data.
     *
     * @param event The items loaded event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onItemRegister(event: NexoItemsLoadedEvent) {
        Items.registerProvider(NexoProvider())

        NexoItems.registerUpdateCallback(
            Key.key("eco:nexo_update"),
            object : UpdateCallback {
                override fun preUpdate(itemStack: ItemStack?): ItemStack? {
                    val ecoArmorNamespacedKey = namespacedKeyOf(namespace = "ecoarmor", key = "set")
                    val ecoItemsNamespacedKey = namespacedKeyOf(namespace = "ecoitems", key = "item")
                    val item = itemStack ?: return super.preUpdate(itemStack)

                    if (
                        item.hasPersistentData(ecoArmorNamespacedKey.toString())
                        || item.hasPersistentData(ecoItemsNamespacedKey.toString())
                    ) {
                        return null
                    }

                    return super.preUpdate(itemStack)
                }
            }
        )
    }

    @LookupKey("nexo:<id>", name = "Nexo")
    private class NexoProvider : ItemProvider("nexo") {
        override fun provideForKey(key: String): TestableItem? {
            val item = NexoItems.itemFromId(key) ?: return null
            val id = NexoItems.idFromItem(item) ?: return null
            val namespacedKey = namespacedKeyOf(namespace = "nexo", key = id)
            return CustomItem(
                namespacedKey,
                { id.equals(NexoItems.idFromItem(it), ignoreCase = true) },
                item.build()
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            NexoItems.idFromItem(itemStack)
    }
}
