@file:Suppress("UnstableApiUsage")

package wiki.ecohub.game.item.component

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.components.UseCooldownComponent

/**
 * A use cooldown of [seconds], shared by every item in [group] (such as `minecraft:ender_pearl`),
 * or by items of the same type when [group] is null.
 */
fun useCooldown(seconds: Float, group: String? = null): UseCooldownComponent {
    val component = ItemStack(Material.STONE).itemMeta!!.useCooldown
    component.cooldownSeconds = seconds
    component.cooldownGroup = group?.let { NamespacedKey.fromString(it.lowercase()) }
    return component
}
