package wiki.ecohub.modules.lookupsystems.block

import com.nexomc.nexo.api.NexoBlocks
import com.nexomc.nexo.api.NexoItems
import com.nexomc.nexo.api.events.NexoItemsLoadedEvent
import com.nexomc.nexo.utils.drops.Drop
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.BlockProvider
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.CustomBlock
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.provider.content.CustomBlocksProvider
import kotlin.random.Random

/**
 * Custom block provider for Nexo, under the `nexo` prefix.
 *
 * The block provider is registered once Nexo has loaded its items. Drops are rolled from the Nexo block mechanic.
 *
 * @param plugin The plugin used to register the load listener.
 */
class CustomBlocksNexo(
    private val plugin: EcoPlugin
) : CustomBlocksProvider, Listener {
    override fun registerProvider() {
        plugin.eventManager.registerListener(this)
    }

    /**
     * Register the Nexo block provider once Nexo has loaded its items.
     *
     * @param event The items loaded event.
     */
    @EventHandler
    @Suppress("UNUSED_PARAMETER")
    fun onBlockRegister(event: NexoItemsLoadedEvent) {
        Blocks.registerProvider(NexoProvider())
    }

    @LookupKey("nexo:<id>", name = "Nexo")
    private class NexoProvider : BlockProvider("nexo") {
        override fun provideForKey(key: String): TestableBlock? {
            if (!NexoBlocks.isCustomBlock(key)) {
                return null
            }

            val item = NexoItems.itemFromId(key) ?: return null
            val id = NexoItems.idFromItem(item) ?: return null
            val namespacedKey = namespacedKeyOf(namespace = "nexo", key = id)

            val hardness = NexoBlocks.customBlockMechanic(id)?.run { breakable.hardness.toFloat() } ?: -1f

            return CustomBlock(
                namespacedKey,
                { testBlock ->
                    NexoBlocks.isCustomBlock(testBlock) &&
                            id.equals(NexoBlocks.customBlockMechanic(testBlock.location)?.itemID, ignoreCase = true)
                },
                { location ->
                    NexoBlocks.place(id, location)
                    location.block
                },
                hardness
            ) { worldBlock, tool ->
                NexoBlocks.customBlockMechanic(worldBlock.location)?.run {
                    rollDropsWithoutSpawning(breakable.drop, tool ?: ItemStack(Material.AIR))
                }
            }
        }

        private fun rollDropsWithoutSpawning(drop: Drop, tool: ItemStack): List<ItemStack> = when {
            !drop.canDrop(tool) -> emptyList()
            drop.isSilktouch && tool.containsEnchantment(Enchantment.SILK_TOUCH) ->
                listOfNotNull(NexoItems.itemFromId(drop.sourceID)?.build())
            else -> drop.loots
                .filter { Random.nextDouble() <= it.probability }
                .map { it.getItem(drop.fortuneMultiplier(tool)) }
        }
    }
}
