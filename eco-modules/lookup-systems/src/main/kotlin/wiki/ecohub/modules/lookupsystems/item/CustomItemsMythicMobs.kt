package wiki.ecohub.modules.lookupsystems.item

import io.lumine.mythic.api.adapters.AbstractItemStack
import io.lumine.mythic.api.config.MythicLineConfig
import io.lumine.mythic.api.drops.DropMetadata
import io.lumine.mythic.api.drops.IItemDrop
import io.lumine.mythic.bukkit.BukkitAdapter
import io.lumine.mythic.bukkit.MythicBukkit
import io.lumine.mythic.bukkit.events.MythicDropLoadEvent
import io.lumine.mythic.bukkit.events.MythicReloadedEvent
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider

/**
 * Custom item provider for MythicMobs items, under the `mythicmobs` prefix.
 *
 * Also registers the `eco` MythicMobs drop type, so mob drop tables can drop eco items.
 *
 * @param plugin The plugin used to register the drop listener.
 */
class CustomItemsMythicMobs(
    private val plugin: EcoPlugin
) : CustomItemsProvider, Listener {
    init {
        plugin.eventManager.registerListener(this)
    }

    override fun registerProvider() {
        Items.registerProvider(MythicMobsItemProvider())
    }

    /**
     * Register the item provider again when MythicMobs reloads.
     *
     * @param event The reload event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onReload(event: MythicReloadedEvent) {
        registerProvider()
    }

    /**
     * Register the `eco` drop type when MythicMobs loads a drop named `eco`.
     *
     * @param event The drop load event.
     */
    @EventHandler
    fun onLoad(event: MythicDropLoadEvent) {
        val name = event.dropName
        if (name.equals("eco", ignoreCase = true)) {
            event.register(
                MythicMobsDrop(plugin, event.config)
            )
        }
    }

    @LookupKey("mythicmobs:<id>", name = "MythicMobs")
    private class MythicMobsItemProvider : ItemProvider("mythicmobs") {
        /**
         * Implementation notes:
         * - `val id = if (itemManager.getItem(key).isPresent)`: Item lookup strings are lowercased, but MythicMobs stores its items in a
         *   case-sensitive map keyed by the raw ID from the config, so resolve the
         *   actual ID before looking the item up.
         */
        override fun provideForKey(key: String): TestableItem? {
            val itemManager = MythicBukkit.inst().getItemManager()

            val id = if (itemManager.getItem(key).isPresent) {
                key
            } else {
                itemManager.itemNames.firstOrNull { it.equals(key, ignoreCase = true) } ?: return null
            }

            val mythicItem = itemManager.getItem(id).orElse(null) ?: return null
            val itemStack = BukkitAdapter.adapt(mythicItem.generateItemStack(1)) ?: return null
            val namespacedKey = NamespacedKeyUtils.create(namespace = "mythicmobs", key = key.lowercase())
            return CustomItem(
                namespacedKey,
                { testStack: ItemStack ->
                    val type = MythicBukkit.inst().getItemManager().getMythicTypeFromItem(testStack)
                    !type.isNullOrBlank() && type.equals(id, ignoreCase = true)
                },
                itemStack
            )
        }

        override fun getKey(itemStack: ItemStack): String? =
            MythicBukkit.inst().getItemManager().getMythicTypeFromItem(itemStack)?.takeIf { it.isNotBlank() }
    }

    private class MythicMobsDrop(
        private val plugin: EcoPlugin,
        itemConfig: MythicLineConfig
    ) : IItemDrop {
        private val id = itemConfig.getString(arrayOf("type", "t", "item", "i"), "eco")

        override fun getDrop(data: DropMetadata, v: Double): AbstractItemStack {
            val item = Items.lookup(id)
            if (item is EmptyTestableItem) {
                plugin.logger.warning("Item with ID $id is invalid, check your configs!")
                return BukkitAdapter.adapt(ItemStack(Material.AIR))
            }
            return BukkitAdapter.adapt(item.getItem().apply { amount = v.toInt() })
        }
    }
}

