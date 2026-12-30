package wiki.ecohub.internal.spigot.proxy.v1_21_8

import io.papermc.paper.registry.WritableCraftRegistry
import net.minecraft.core.Registry
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
import org.bukkit.enchantments.Enchantment
import java.lang.reflect.Field
import java.util.function.BiFunction
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment
import org.bukkit.Registry as BukkitRegistry

/** The mapper Paper's registry uses to turn an NMS enchantment into a Bukkit one, returning [customEnchantments] for their keys. */
@Suppress("UNUSED_PARAMETER")
internal fun paperEnchantmentMapper(
    customEnchantments: Map<NamespacedKey, Enchantment>,
    enchantmentRegistry: Registry<NMSEnchantment>
): Any = BiFunction<NamespacedKey, NMSEnchantment, Enchantment> { key, enchantment ->
    customEnchantments[key] ?: CraftEnchantment(key, enchantment)
}

/**
 * Paper's enchantment registry.
 *
 * 1.21.3 copy: the registry is not wrapped in a DelayedRegistry on this version.
 */
@Suppress("DEPRECATION")
internal fun paperBukkitEnchantmentRegistry(): BukkitRegistry<Enchantment> = BukkitRegistry.ENCHANTMENT

/**
 * The field for the mapper Paper's registry keeps besides CraftRegistry's own.
 *
 * 1.21.3 copy: WritableCraftRegistry reads its own copy of the mapper on this version.
 */
internal val paperRegistryMapperField: Field? = WritableCraftRegistry::class.java
    .getDeclaredField("minecraftToBukkit")
    .apply { isAccessible = true }
