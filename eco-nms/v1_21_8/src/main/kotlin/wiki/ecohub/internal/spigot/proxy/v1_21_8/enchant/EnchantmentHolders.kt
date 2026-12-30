package wiki.ecohub.internal.spigot.proxy.v1_21_8.enchant

import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment

/**
 * Every registered enchantment holder.
 */
fun Registry<NMSEnchantment>.enchantmentHolders(): List<Holder.Reference<NMSEnchantment>> = listElements().use { it.toList() }
