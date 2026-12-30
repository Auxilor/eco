package wiki.ecohub.internal.spigot.proxy.v1_21_8

import io.papermc.paper.registry.entry.RegistryTypeMapper
import io.papermc.paper.registry.legacy.DelayedRegistry
import net.minecraft.core.Registry
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
import org.bukkit.craftbukkit.util.CraftNamespacedKey
import org.bukkit.enchantments.Enchantment
import java.lang.reflect.Field
import java.util.function.BiFunction
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment
import org.bukkit.Registry as BukkitRegistry

// Typed Any so Spigot never has to load RegistryTypeMapper.
/** The mapper Paper's registry uses to turn an NMS enchantment into a Bukkit one, returning [customEnchantments] for their keys. */
internal fun paperEnchantmentMapper(
    customEnchantments: Map<NamespacedKey, Enchantment>,
    enchantmentRegistry: Registry<NMSEnchantment>
): Any {
    val minecraftToBukkit = BiFunction<NamespacedKey, NMSEnchantment, Enchantment?> { key, _ ->
        customEnchantments[key] ?: enchantmentRegistry.get(CraftNamespacedKey.toMinecraft(key))
            .map { CraftEnchantment(it) }
            .orElse(null)
    }

    @Suppress("UNCHECKED_CAST")
    return RegistryTypeMapper(minecraftToBukkit as BiFunction<NamespacedKey, NMSEnchantment, Enchantment>)
}

/**
 * Paper's enchantment registry, unwrapped from the registry that delays creating it.
 */
@Suppress("DEPRECATION")
internal fun paperBukkitEnchantmentRegistry(): BukkitRegistry<Enchantment> =
    (BukkitRegistry.ENCHANTMENT as DelayedRegistry<Enchantment, *>).delegate()

/**
 * The field for the mapper Paper's registry keeps besides CraftRegistry's own, or null if it keeps none.
 */
internal val paperRegistryMapperField: Field? = null
