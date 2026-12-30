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
 *
 * 1.21.1 copy: registries are looked up as registries, not holder lookups, on this version.
 */
fun serverEnchantmentRegistry(): Registry<NMSEnchantment> =
    (Bukkit.getServer() as CraftServer).server.registryAccess().registryOrThrow(Registries.ENCHANTMENT)

/**
 * The holder registered at [location], if any.
 */
fun Registry<NMSEnchantment>.enchantmentHolder(location: ResourceLocation): Optional<Holder.Reference<NMSEnchantment>> =
    getHolder(location)

/**
 * If the registry keeps its tags in a tag set.
 *
 * 1.21.1 copy: tags are a plain map on this version, so there is no tag set to unbind.
 */
const val REGISTRY_HAS_TAG_SET = false
