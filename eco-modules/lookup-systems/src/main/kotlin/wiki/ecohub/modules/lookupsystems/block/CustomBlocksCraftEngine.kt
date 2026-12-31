package wiki.ecohub.modules.lookupsystems.block

import net.momirealms.craftengine.bukkit.api.CraftEngineBlocks
import net.momirealms.craftengine.bukkit.api.event.CraftEngineReloadEvent
import net.momirealms.craftengine.core.util.Key
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.BlockProvider
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.CustomBlock
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomBlocksProvider
import java.util.function.Predicate

/**
 * Custom block provider for CraftEngine, under the `craftengine` prefix.
 *
 * The block provider is registered each time CraftEngine reloads.
 *
 * @param plugin The plugin used to register the reload listener.
 */
class CustomBlocksCraftEngine(
    private val plugin: EcoPlugin
) : CustomBlocksProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the CraftEngine block provider once CraftEngine has loaded or reloaded.
     *
     * @param event The reload event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onBlockRegister(event: CraftEngineReloadEvent) {
        Blocks.registerProvider(CraftEngineProvider())
    }

    @LookupKey(
        "craftengine:<namespace>__<key>",
        name = "CraftEngine",
        description = "The namespace and key are separated by a double underscore, `__`."
    )
    private class CraftEngineProvider : BlockProvider("craftengine") {
        override fun provideForKey(key: String): TestableBlock? {
            val split = key.split(":").toMutableList()

            if (split.size < 2) {
                return null
            }

            val namespace = split[0]
            val value = split[1]

            val id = Key.of(namespace, value)
            val blockId = CraftEngineBlocks.byId(id) ?: return null
            val namespacedKey = namespacedKeyOf(namespace = "craftengine", key.lowercase().replace(oldValue = ":", newValue = "__"))
            val hardness = blockId.defaultState().settings().hardness()

            return CustomBlock(
                namespacedKey,
                Predicate { test: Block ->
                    CraftEngineBlocks.isCustomBlock(test) &&
                        CraftEngineBlocks.getCustomBlockState(test)?.run { owner().value().id() } == blockId.id()
                },
                { location ->
                    CraftEngineBlocks.place(location, id, true)
                    location.block
                },
                hardness
            )
        }
    }
}
