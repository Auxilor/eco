package wiki.ecohub.modules.effectssystem.external.customblocks.itemsadder

import dev.lone.itemsadder.api.CustomBlock
import org.bukkit.Bukkit
import org.bukkit.Effect
import org.bukkit.GameMode
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.game.block.CustomBlockBreaker
import wiki.ecohub.game.drop.LibreforgeDrops
import wiki.ecohub.game.item.DurabilityUtils
import wiki.ecohub.game.item.enchant.enchantmentOf
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import kotlin.random.Random

/**
 * Breaks ItemsAdder blocks.
 *
 * ItemsAdder cancels every event that is exactly a [BlockBreakEvent] for its blocks, and leaves subclasses alone.
 */
object ItemsAdderBlockBreaker : CustomBlockBreaker {
    private class ItemsAdderBlockBreakEvent(block: Block, player: Player) : BlockBreakEvent(block, player)

    override fun handles(player: Player, block: Block): Boolean =
        player.gameMode != GameMode.CREATIVE && CustomBlock.byAlreadyPlaced(block) != null

    override fun breakBlock(player: Player, block: Block, silent: Boolean) {
        val event = ItemsAdderBlockBreakEvent(block, player)

        if (!silent) {
            Bukkit.getPluginManager().callEvent(event)
        }

        val customBlock = CustomBlock.byAlreadyPlaced(block)

        if (event.isCancelled || customBlock == null) {
            return
        }

        val tool = player.inventory.getItem(EquipmentSlot.HAND)
        val location = block.location
        val context = DropContext(player = player, block = block, blockState = block.state, tool = tool.clone())
        val loot = if (event.isDropItems) customBlock.getLoot(tool, true).filterNotEmpty() else emptyList()
        val contribution = LibreforgeDrops.contributions(DropCause.BLOCK, context, location)

        block.world.playEffect(location, Effect.STEP_SOUND, block.type)
        CustomBlock.remove(location)

        if (silent) {
            loot.forEach { block.world.dropItemNaturally(location, it) }
            return
        }

        if (Random.nextInt(tool.getEnchantmentLevel(enchantmentOf("minecraft:unbreaking")) + 1) == 0) {
            DurabilityUtils.damageItem(player, tool, damage = 1)
        }

        LibreforgeDrops.dropAll(loot, DropCause.BLOCK, context, location, contribution, event.expToDrop)
    }
}
