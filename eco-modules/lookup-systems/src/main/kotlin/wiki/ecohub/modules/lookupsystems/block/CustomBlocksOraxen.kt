package wiki.ecohub.modules.lookupsystems.block

import io.th0rgal.oraxen.api.OraxenBlocks
import io.th0rgal.oraxen.api.OraxenItems
import io.th0rgal.oraxen.api.events.OraxenItemsLoadedEvent
import io.th0rgal.oraxen.mechanics.provided.gameplay.noteblock.NoteBlockMechanic
import io.th0rgal.oraxen.mechanics.provided.gameplay.stringblock.StringBlockMechanic
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginEnableEvent
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.BlockProvider
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.CustomBlock
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomBlocksProvider

/**
 * Custom block provider for Oraxen, under the `oraxen` prefix.
 *
 * The block provider is registered once Oraxen has loaded its items. Oraxen loads them when it is enabled, but
 * only fires its event a tick later, when configs have been read already.
 *
 * @param plugin The plugin used to register the load listener.
 */
class CustomBlocksOraxen(
    private val plugin: EcoPlugin
) : CustomBlocksProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the Oraxen block provider as soon as Oraxen is enabled.
     *
     * @param event The plugin enable event.
     */
    @EventHandler
    fun onEnable(event: PluginEnableEvent) {
        if (event.plugin.name == "Oraxen") {
            Blocks.registerProvider(OraxenProvider())
        }
    }

    /**
     * Register the Oraxen block provider once Oraxen has loaded its items.
     *
     * @param event The items loaded event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onBlockRegister(event: OraxenItemsLoadedEvent) {
        Blocks.registerProvider(OraxenProvider())
    }

    @LookupKey("oraxen:<id>", name = "Oraxen")
    private class OraxenProvider : BlockProvider("oraxen") {
        override fun provideForKey(key: String): TestableBlock? {
            if (!OraxenBlocks.isOraxenBlock(key)) {
                return null
            }

            val item = OraxenItems.getItemById(key) ?: return null
            val id = OraxenItems.getIdByItem(item)
            val namespacedKey = namespacedKeyOf(namespace = "oraxen", key = id)

            val blockData = OraxenBlocks.getOraxenBlockData(id)
            val hardness: Float = if (blockData != null) {
                when (val mechanic = OraxenBlocks.getOraxenBlock(blockData)) {
                    is NoteBlockMechanic -> if (mechanic.hasHardness()) hardnessOf(mechanic) else -1f
                    is StringBlockMechanic -> if (mechanic.hasHardness()) hardnessOf(mechanic) else -1f
                    else -> -1f
                }
            } else {
                -1f
            }

            return CustomBlock(
                namespacedKey,
                { element ->
                    OraxenBlocks.isOraxenBlock(element) &&
                            id.equals(OraxenBlocks.getOraxenBlock(element.location).itemID, ignoreCase = true)
                },
                { location ->
                    OraxenBlocks.place(id, location)
                    location.block
                },
                hardness
            )
        }

        // Looked up by name, as Oraxen changed the return type from int to double.
        private fun hardnessOf(mechanic: Any): Float =
            (mechanic.javaClass.getMethod("getHardness").invoke(mechanic) as Number).toFloat()
    }
}
