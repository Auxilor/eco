package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.Material
import org.bukkit.block.BlockState
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BlockStateMeta
import wiki.ecohub.config.Config
import wiki.ecohub.core.getEnchantment
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Replaces a broken block's drops with the block itself, as if mined with Silk Touch.
 */
object EffectSilkTouch : Effect<NoCompileData>("silk_touch") {
    override val description = "Replaces a broken block's drops with the block itself, as if mined with Silk Touch."
    override val categories = setOf("world", "inventory")
    override val additionalInfo = listOf("Requires the block_item_drop trigger")

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    /**
     * Implementation notes:
     * - `val item = ItemStack(blockState.type)`: The block state is Bukkit-only, so the item is built Bukkit-side
     * - `val block = blockState.block`: Spigot can only compute drops from a live block, which is gone once it has broken
     */
    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? EditableDropEvent ?: return false

        if (event.cause != DropCause.BLOCK) {
            return false
        }

        val blockState = event.context.blockState ?: return false

        val drops = if (blockState.type.isItem) listOf(itemOf(blockState)) else silkTouchDrops(event, blockState) ?: return false

        event.drops.clear()
        event.drops.addAll(drops)

        return true
    }

    private fun itemOf(blockState: BlockState): ItemStack {
        val item = ItemStack(blockState.type)
        val meta = item.itemMeta

        if (meta is BlockStateMeta) {
            meta.blockState = blockState
            item.itemMeta = meta
        }

        return item
    }

    private fun silkTouchDrops(event: EditableDropEvent, blockState: BlockState): List<ItemStack>? {
        val silkTouch = getEnchantment("silk_touch") ?: return null
        val tool = (event.tool ?: ItemStack(Material.AIR)).clone()

        if (tool.type.isAir) {
            tool.type = materialOf("minecraft:diamond_pickaxe")
        }

        tool.addUnsafeEnchantment(silkTouch, 1)

        val player = event.player

        if (!Platform.current.isPaper) {
            return blockState.block.takeIf { it.type == blockState.type }?.run { getDrops(tool, player).toList() }
        }

        return (if (player == null) blockState.getDrops(tool) else blockState.getDrops(tool, player)).toList()
    }
}
