package wiki.ecohub.modules.effectssystem.internal.effect.player.menu

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Opens the player's ender chest inventory.
 *
 * Reads `item`.
 */
object EffectOpenEnderChest : Effect<ItemStack>("open_ender_chest") {
    override val description = "Opens the player's ender chest inventory."
    override val categories = setOf("player", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: ItemStack): Boolean {
        val player = data.player ?: return false

        player.openInventory(player.enderChest)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): ItemStack = Items.lookup(config.getString("item")).getItem()
}
