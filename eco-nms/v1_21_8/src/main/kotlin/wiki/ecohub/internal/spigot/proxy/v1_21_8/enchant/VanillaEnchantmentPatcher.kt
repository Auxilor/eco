package wiki.ecohub.internal.spigot.proxy.v1_21_8.enchant

import it.unimi.dsi.fastutil.objects.Reference2IntMap
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.item.enchant.VanillaEnchantmentOverrides
import java.lang.reflect.Modifier
import java.lang.reflect.ParameterizedType
import java.lang.reflect.TypeVariable
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment

/**
 * Applies vanilla enchantment overrides to the registry values, so bukkit enchantments stay plain
 * [CraftEnchantment]s and keep equality with the [Enchantment] constants.
 */
class VanillaEnchantmentPatcher(
    private val enchantmentRegistry: Registry<NMSEnchantment>
) {
    // Spigot's server is obfuscated, so these members are found by shape instead of by name.
    private val bindValue = Holder.Reference::class.java
        .declaredMethods
        .first { method ->
            if (Platform.current.isPaper) {
                method.name == "bindValue"
            } else {
                method.parameterTypes.contentEquals(arrayOf(Any::class.java)) && method.returnType == Void.TYPE
            }
        }
        .apply { isAccessible = true }

    private val byValueField = MappedRegistry::class.java
        .declaredFields
        .first { field ->
            if (Platform.current.isPaper) {
                field.name == "byValue"
            } else {
                Modifier.isFinal(field.modifiers) &&
                    (field.genericType as? ParameterizedType)?.actualTypeArguments?.first() is TypeVariable<*>
            }
        }
        .apply { isAccessible = true }

    private val toIdField = MappedRegistry::class.java
        .declaredFields
        .first { if (Platform.current.isPaper) it.name == "toId" else it.type == Reference2IntMap::class.java }
        .apply { isAccessible = true }

    private val originals: MutableMap<NamespacedKey, NMSEnchantment> = ConcurrentHashMap()

    /**
     * Rebind vanilla enchantments to apply overrides, restoring the originals for any without one.
     *
     * @param overrides The overrides, or null to restore every original.
     * @param customKeys Keys of custom enchantments, which are skipped.
     */
    fun patch(overrides: VanillaEnchantmentOverrides?, customKeys: Set<NamespacedKey>) {
        val holders = enchantmentRegistry.enchantmentHolders()
            .associateBy { CraftEnchantment.minecraftHolderToBukkit(it).key }

        for ((key, holder) in holders.filterKeys { it !in customKeys }) {
            val original = originals.getOrPut(key) { holder.value() }
            val maxLevel = overrides?.getMaxLevel(key)
            val conflicts = overrides?.getConflicts(key)

            if (maxLevel == null && conflicts == null) {
                bind(holder, original)
                continue
            }

            val definition = original.definition()

            bind(
                holder,
                NMSEnchantment(
                    original.description(),
                    NMSEnchantment.EnchantmentDefinition(
                        definition.supportedItems(),
                        definition.primaryItems(),
                        definition.weight(),
                        maxLevel ?: definition.maxLevel(),
                        definition.minCost(),
                        definition.maxCost(),
                        definition.anvilCost(),
                        definition.slots()
                    ),
                    conflicts?.let { HolderSet.direct(it.mapNotNull { conflict -> holders[conflict] }) }
                        ?: original.exclusiveSet(),
                    original.effects()
                )
            )
        }
    }

    /**
     * Freezing rebinds every holder from byValue, and ids are looked up by value, so both maps follow the holder.
     */
    @Suppress("UNCHECKED_CAST")
    private fun bind(holder: Holder.Reference<NMSEnchantment>, value: NMSEnchantment) {
        val current = holder.value()

        if (current === value) {
            return
        }

        val byValue = byValueField.get(enchantmentRegistry) as MutableMap<NMSEnchantment, Holder.Reference<NMSEnchantment>>
        val toId = toIdField.get(enchantmentRegistry) as Reference2IntMap<NMSEnchantment>

        byValue.remove(current)
        byValue[value] = holder
        toId[value] = toId.removeInt(current)

        bindValue.invoke(holder, value)
    }
}
