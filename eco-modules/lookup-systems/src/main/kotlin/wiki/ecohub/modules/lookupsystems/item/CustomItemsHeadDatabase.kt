package wiki.ecohub.modules.lookupsystems.item

import me.arcaniax.hdb.api.DatabaseLoadEvent
import me.arcaniax.hdb.api.HeadDatabaseAPI
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.ItemProvider
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomItemsProvider
import java.util.function.Predicate

/**
 * Custom item provider for HeadDatabase, under the `headdb` prefix.
 *
 * Lookups return nothing until HeadDatabase has finished loading its database.
 *
 * @param plugin The plugin used to register the database load listener.
 */
class CustomItemsHeadDatabase(
    plugin: EcoPlugin
) : CustomItemsProvider {
    private val provider = HeadDBProvider()

    init {
        plugin.eventManager.registerListener(provider)
    }

    override fun registerProvider() {
        Items.registerProvider(provider)
    }

    @LookupKey("headdb:<id>", name = "HeadDatabase")
    private class HeadDBProvider : ItemProvider("headdb"), Listener {
        private lateinit var api: HeadDatabaseAPI

        override fun provideForKey(key: String): TestableItem? {
            if (!this::api.isInitialized) {
                return null
            }

            val head = api.getItemHead(key) ?: return null
            val namespacedKey = NamespacedKeyUtils.create("headdb", key)
            return CustomItem(
                namespacedKey,
                Predicate { test: ItemStack ->
                    api.getItemID(test) == key
                },
                head
            )
        }
        @EventHandler
        fun onLoad(@Suppress("UNUSED_PARAMETER") event: DatabaseLoadEvent) {
            api = HeadDatabaseAPI()
        }
    }
}
