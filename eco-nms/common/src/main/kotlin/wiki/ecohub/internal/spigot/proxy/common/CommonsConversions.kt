package wiki.ecohub.internal.spigot.proxy.common

import net.kyori.adventure.text.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.item.Item
import org.bukkit.Material
import org.bukkit.entity.Mob
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import net.minecraft.network.chat.Component as NMSComponent
import net.minecraft.world.item.ItemStack as NMSItemStack
import org.bukkit.entity.LivingEntity as BukkitLivingEntity

/**
 * Converts between Bukkit and NMS objects.
 */
interface CommonsConversions {
    /**
     * Get the NMS pathfinder mob behind a mob.
     *
     * @param mob The mob.
     * @return The pathfinder mob, or null if the mob is not a pathfinder mob.
     */
    fun toPathfinderMob(mob: Mob): PathfinderMob?

    /**
     * Convert a Bukkit item to an NMS item.
     *
     * @param itemStack The Bukkit item.
     * @return The NMS item.
     */
    fun asNMSStack(itemStack: ItemStack): NMSItemStack

    /**
     * Convert an NMS item to a Bukkit item.
     *
     * @param itemStack The NMS item.
     * @return The Bukkit item.
     */
    fun asBukkitStack(itemStack: NMSItemStack): ItemStack

    /**
     * Get the Bukkit entity for an NMS entity.
     *
     * @param entity The NMS entity.
     * @return The Bukkit entity, or null if there is none.
     */
    fun asBukkitEntity(entity: LivingEntity): BukkitLivingEntity?

    /**
     * Get the NMS item for a material.
     *
     * @param material The material.
     * @return The NMS item.
     */
    fun materialToItem(material: Material): Item

    /**
     * Get the Bukkit material for an NMS item.
     *
     * @param item The NMS item.
     * @return The material.
     */
    fun itemToMaterial(item: Item): Material

    /**
     * Get the NMS server player for a player.
     *
     * @param player The player.
     * @return The server player.
     */
    fun toNMS(player: Player): ServerPlayer

    /**
     * Convert an Adventure component to an NMS component.
     *
     * @param component The component.
     * @return The NMS component.
     */
    fun toNMS(component: Component): NMSComponent
}
