@file:JvmName("DurabilityUtilsExtensions")

package wiki.ecohub.game.item

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerItemBreakEvent
import org.bukkit.event.player.PlayerItemDamageEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.player.playSoundInCategory

/**
 * Utilities / API methods for item durability.
 */
object DurabilityUtils {
    /**
     * Damage an item in a player's inventory.
     *
     * Fires a [PlayerItemDamageEvent] first, and respects both cancellation and any change
     * the event makes to the damage amount. If the resulting damage reaches the item's maximum
     * durability then a [PlayerItemBreakEvent] is fired, the item is turned into
     * [Material.AIR] and the item break sound is played to the player.
     *
     * Does nothing if the item has no meta, is unbreakable, has no durability, or is a
     * carved pumpkin or player head.
     *
     * @param player The player.
     * @param item   The item to damage.
     * @param damage The amount of damage to deal, in durability points.
     */
    @JvmStatic
    fun damageItem(
        player: Player,
        item: ItemStack,
        damage: Int
    ) {
        val meta = item

        if (meta.unbreakable) {
            return
        }

        if (item.type.maxDurability <= 0) {
            return
        }

        if (item.type == materialOf("minecraft:carved_pumpkin") || item.type == materialOf("minecraft:player_head")) {
            return
        }

        val event = PlayerItemDamageEvent(player, item, damage)
        Bukkit.getPluginManager().callEvent(event)

        if (event.isCancelled) {
            return
        }

        val maxDamage = item.maxDamage
        item.addDurabilityDamage(event.damage, limit = maxDamage)

        if (item.durabilityDamage >= maxDamage) {
            Bukkit.getPluginManager().callEvent(PlayerItemBreakEvent(player, item))
            item.type = Material.AIR
            player.playSoundInCategory(location = player.location, sound = "minecraft:entity.item.break", category = "blocks", volume = 1f, pitch = 1f)
        }
    }

    /**
     * Damage an item.
     *
     * No events are fired. If the resulting damage reaches the item's maximum durability then the
     * item is turned into [Material.AIR].
     *
     * Does nothing if the item has no meta, is unbreakable, has no durability, or is a
     * carved pumpkin or player head.
     *
     * @param item   The item to damage.
     * @param damage The amount of damage to deal, in durability points.
     */
    @JvmStatic
    fun damageItem(
        item: ItemStack,
        damage: Int
    ) {
        val meta = item

        if (meta.unbreakable) {
            return
        }

        if (item.type.maxDurability <= 0) {
            return
        }

        if (item.type == materialOf("minecraft:carved_pumpkin") || item.type == materialOf("minecraft:player_head")) {
            return
        }

        val maxDamage = item.maxDamage
        item.addDurabilityDamage(damage, limit = maxDamage)

        if (item.durabilityDamage >= maxDamage) {
            item.type = Material.AIR
        }
    }

    /**
     * Damage an item in a player's inventory without breaking it.
     *
     * Fires a [PlayerItemDamageEvent] first, and respects both cancellation and any change
     * the event makes to the damage amount. The damage is clamped to one below the item's maximum
     * durability, so the item is never destroyed.
     *
     * Does nothing if the item has no meta, is unbreakable, or has no durability.
     *
     * @param item   The item to damage.
     * @param damage The amount of damage to deal, in durability points.
     * @param player The player.
     */
    @JvmStatic
    fun damageItemNoBreak(
        item: ItemStack,
        damage: Int,
        player: Player
    ) {
        val meta = item

        if (meta.unbreakable) {
            return
        }

        if (item.type.maxDurability <= 0) {
            return
        }

        val event = PlayerItemDamageEvent(player, item, damage)
        Bukkit.getPluginManager().callEvent(event)

        if (event.isCancelled) {
            return
        }

        item.addDurabilityDamage(event.damage, limit = item.maxDamage - 1)
    }

    /**
     * Repair an item.
     *
     * The item's damage is reduced by the given amount, never going below zero. No events are fired.
     *
     * Does nothing if the item has no meta, is unbreakable, or has no durability.
     *
     * @param item   The item to repair.
     * @param repair The amount of damage to heal, in durability points.
     */
    @JvmStatic
    fun repairItem(
        item: ItemStack,
        repair: Int
    ) {
        val meta = item

        if (meta.unbreakable) {
            return
        }

        if (item.type.maxDurability > 0) {
            meta.durabilityDamage = maxOf(a = 0, b = meta.durabilityDamage - repair)
        }
    }
}
