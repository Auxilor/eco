package wiki.ecohub.game.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.ConcurrentHashMap

/**
 * Models shown for thrown tridents in place of the vanilla trident.
 *
 * A plugin registers a provider that maps a trident item to the item model to show while it is in
 * flight. Thrown models only render on Paper.
 */
object ThrownTridents {
    private val providers = ConcurrentHashMap<EcoPlugin, (ItemStack) -> NamespacedKey?>()

    /**
     * Register the thrown model provider of a plugin, replacing any it already has.
     *
     * @param plugin The plugin.
     * @param provider Maps a trident item to its thrown model, or to null to keep the vanilla model.
     */
    @JvmStatic
    fun registerModelProvider(plugin: EcoPlugin, provider: (ItemStack) -> NamespacedKey?) {
        providers[plugin] = provider
    }

    /**
     * Remove the thrown model provider of a plugin.
     *
     * @param plugin The plugin.
     */
    @JvmStatic
    fun unregisterModelProvider(plugin: EcoPlugin) {
        providers -= plugin
    }

    /**
     * Get the thrown model of a trident item.
     *
     * @param itemStack The trident item.
     * @return The model, or null to keep the vanilla model.
     */
    @JvmStatic
    fun getThrownModel(itemStack: ItemStack): NamespacedKey? = providers.values.firstNotNullOfOrNull { it(itemStack) }
}
