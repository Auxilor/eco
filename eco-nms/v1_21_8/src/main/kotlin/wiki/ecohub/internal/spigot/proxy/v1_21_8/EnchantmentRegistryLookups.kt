package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import org.bukkit.Bukkit
import org.bukkit.craftbukkit.CraftServer
import java.util.Optional
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment

/**
 * The server's enchantment registry.
 */
fun serverEnchantmentRegistry(): Registry<NMSEnchantment> =
    (Bukkit.getServer() as CraftServer).server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)

/**
 * The holder registered at [location], if any.
 */
fun Registry<NMSEnchantment>.enchantmentHolder(location: ResourceLocation): Optional<Holder.Reference<NMSEnchantment>> =
    get(location)

/**
 * If the registry keeps its tags in a tag set, which is swapped for an unbound one before registering.
 */
const val REGISTRY_HAS_TAG_SET = true
