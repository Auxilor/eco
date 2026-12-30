package wiki.ecohub.internal.spigot.proxy.common

import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.MinecraftServer
import net.minecraft.world.item.Item
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import java.lang.reflect.Constructor
import java.lang.reflect.Field
import java.lang.reflect.Method
import net.minecraft.world.item.ItemStack as NMSItemStack
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment

/**
 * CraftBukkit and server members that only Spigot has, or that Spigot shapes differently to Paper.
 *
 * eco compiles against Paper, so these are found by reflection the first time they are used. Only
 * call them after checking the server is not Paper.
 */
object SpigotInternals {
    private val craftMirror: Method by lazy {
        CraftItemStack::class.java.getMethod("asCraftMirror", NMSItemStack::class.java)
    }

    private val setItem: Method by lazy {
        NMSItemStack::class.java.methods.first { method ->
            method.name == "setItem" && method.parameterCount == 1 &&
                method.parameterTypes[0] in setOf(Holder::class.java, Item::class.java)
        }
    }

    private val recentTps: Field by lazy {
        MinecraftServer::class.java.getField("recentTps")
    }

    private val craftEnchantment: Constructor<CraftEnchantment> by lazy {
        CraftEnchantment::class.java.getConstructor(NamespacedKey::class.java, NMSEnchantment::class.java)
    }

    /**
     * A Bukkit stack backed by [itemStack], so changes to either show in the other.
     */
    fun mirror(itemStack: NMSItemStack): ItemStack = craftMirror.invoke(null, itemStack) as ItemStack

    /**
     * Change the item type of [itemStack] in place, keeping its components.
     */
    fun setItem(itemStack: NMSItemStack, item: Item) {
        val argument = if (setItem.parameterTypes[0] == Holder::class.java) {
            BuiltInRegistries.ITEM.wrapAsHolder(item)
        } else {
            item
        }
        setItem.invoke(itemStack, argument)
    }

    /**
     * The server's TPS over the last minute.
     */
    fun tps(): Double = (recentTps.get((Bukkit.getServer() as CraftServer).server) as DoubleArray)[0]

    /**
     * A Bukkit enchantment for [enchantment], registered under [key].
     */
    fun createEnchantment(key: NamespacedKey, enchantment: NMSEnchantment): Enchantment =
        craftEnchantment.newInstance(key, enchantment)
}
