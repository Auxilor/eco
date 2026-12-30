package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentMap
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.CraftRegistry
import org.bukkit.craftbukkit.util.CraftNamespacedKey
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.core.nms.item.EnchantmentRegistryProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.item.enchant.CustomEnchantment
import wiki.ecohub.game.item.enchant.VanillaEnchantmentOverrides
import wiki.ecohub.internal.spigot.proxy.common.SpigotInternals
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import wiki.ecohub.internal.spigot.proxy.v1_21_8.enchant.EcoCraftEnchantment
import wiki.ecohub.internal.spigot.proxy.v1_21_8.enchant.VanillaEnchantmentPatcher
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap
import java.util.function.BiFunction
import net.minecraft.world.item.enchantment.Enchantment as NMSEnchantment
import org.bukkit.Registry as BukkitRegistry

/**
 * This version's [EnchantmentRegistryProxy], registering custom enchantments in the server's enchantment registry.
 */
class EnchantmentRegistry : EnchantmentRegistryProxy {
    private val serverRegistry = serverEnchantmentRegistry()

    @Suppress("DEPRECATION")
    private val bukkitRegistry: BukkitRegistry<Enchantment>
        get() = if (Platform.current.isPaper) paperBukkitEnchantmentRegistry() else BukkitRegistry.ENCHANTMENT

    // Spigot's server is obfuscated, so its registry fields are found by shape instead of by name.
    // The tag map that 1.21.1 keeps beside the intrusive holders is volatile.
    private val frozenField = registryField("frozen") { it.type.isPrimitive }

    private val allTagsField by lazy { registryField("allTags") { it.type.declaringClass == MappedRegistry::class.java } }

    private val unregisteredIntrusiveHoldersField = registryField("unregisteredIntrusiveHolders") {
        it.type == Map::class.java && !Modifier.isFinal(it.modifiers) && !Modifier.isVolatile(it.modifiers)
    }

    private val minecraftToBukkitField = CraftRegistry::class.java
        .getDeclaredField("minecraftToBukkit")
        .apply { isAccessible = true }

    private val cacheField = CraftRegistry::class.java
        .getDeclaredField("cache")
        .apply { isAccessible = true }

    private val customEnchantments = ConcurrentHashMap<NamespacedKey, Enchantment>()

    private val customDefinitions = ConcurrentHashMap<NamespacedKey, CustomEnchantment>()

    private val vanillaPatcher = VanillaEnchantmentPatcher(serverRegistry)

    @Volatile
    private var vanillaOverrides: VanillaEnchantmentOverrides? = null

    /**
     * Implementation notes:
     * - `minecraftToBukkitField.set`: The mapper is typed non-null in Paper but returns null for unknown keys.
     * - `val unboundTagSet = MappedRegistry::class.java`: The unbound tag set's class is package-private, so its factory is found by shape.
     * - `spigotMinecraftToBukkit`: Spigot's mapper is a plain function of the key and holder (the bare value before 1.21.4), with no Paper wrapper.
     */
    override fun unfreeze() {
        val mapper = if (Platform.current.isPaper) paperEnchantmentMapper(customEnchantments, serverRegistry) else spigotMinecraftToBukkit()

        minecraftToBukkitField.set(bukkitRegistry, mapper)

        if (Platform.current.isPaper) {
            paperRegistryMapperField?.set(bukkitRegistry, mapper)
        }

        clearBukkitCache()

        frozenField.set(serverRegistry, false)
        unregisteredIntrusiveHoldersField.set(
            serverRegistry,
            IdentityHashMap<NMSEnchantment, Holder.Reference<NMSEnchantment>>()
        )

        if (REGISTRY_HAS_TAG_SET) {
            val unboundTagSet = MappedRegistry::class.java
                .declaredClasses[0]
                .declaredMethods
                .filter { Modifier.isStatic(it.modifiers) }
                .filter { it.parameterCount == 0 }[0]
                .apply { isAccessible = true }
                .invoke(null)

            allTagsField.set(serverRegistry, unboundTagSet)
        }
    }

    private fun spigotMinecraftToBukkit(): BiFunction<NamespacedKey, Any, Enchantment> =
        BiFunction { key, value ->
            customEnchantments[key] ?: SpigotInternals.createEnchantment(
                key,
                if (value is Holder<*>) value.value() as NMSEnchantment else value as NMSEnchantment
            )
        }

    private fun registryField(paperName: String, spigotShape: (Field) -> Boolean): Field =
        MappedRegistry::class.java
            .declaredFields
            .first { if (Platform.current.isPaper) it.name == paperName else spigotShape(it) }
            .apply { isAccessible = true }

    override fun freeze() {
        vanillaPatcher.patch(vanillaOverrides, customEnchantments.keys)
        serverRegistry.freeze()
    }

    /**
     * On Spigot the Bukkit enchantment is a plain one, as its CraftEnchantment has no constructor
     * EcoCraftEnchantment can call.
     */
    override fun register(enchantment: CustomEnchantment): Enchantment {
        clearBukkitCache()

        val location = CraftNamespacedKey.toMinecraft(enchantment.enchantmentKey)

        if (!serverRegistry.containsKey(location)) {
            createVanillaEnchantment(enchantment).let { entry ->
                serverRegistry.createIntrusiveHolder(entry)
                Registry.register(serverRegistry, location, entry)
            }
        }

        val holder = serverRegistry.enchantmentHolder(location)
            .orElseThrow { IllegalStateException("Enchantment ${enchantment.enchantmentKey} wasn't registered") }

        val bukkit = if (Platform.current.isPaper) {
            EcoCraftEnchantment(enchantment, holder)
        } else {
            SpigotInternals.createEnchantment(enchantment.enchantmentKey, holder.value())
        }

        customDefinitions[enchantment.enchantmentKey] = enchantment
        customEnchantments[enchantment.enchantmentKey] = bukkit
        return bukkit
    }

    override fun unregister(enchantment: CustomEnchantment) {
        customEnchantments.remove(enchantment.enchantmentKey)
        customDefinitions.remove(enchantment.enchantmentKey)
    }

    override fun setVanillaOverrides(overrides: VanillaEnchantmentOverrides?) {
        vanillaOverrides = overrides
        vanillaPatcher.patch(overrides, customEnchantments.keys)
    }

    override fun getCustomEnchantment(enchantment: Enchantment): CustomEnchantment? = customDefinitions[enchantment.key]

    // Filled lazily from Registry#get, on many region threads under Folia, and holds nulls.
    private fun clearBukkitCache() {
        cacheField.set(
            bukkitRegistry,
            if (Platform.current.isFolia) {
                Collections.synchronizedMap(HashMap<NamespacedKey, Enchantment>())
            } else {
                HashMap<NamespacedKey, Enchantment>()
            }
        )
    }

    private fun createVanillaEnchantment(enchantment: CustomEnchantment): NMSEnchantment {
        val definition = NMSEnchantment.definition(
            HolderSet.empty(),
            1,
            enchantment.maximumLevel,
            NMSEnchantment.constantCost(1),
            NMSEnchantment.constantCost(1),
            0
        )

        return NMSEnchantment(
            enchantment.registryDescription.toNMS(),
            definition,
            HolderSet.empty(),
            DataComponentMap.EMPTY
        )
    }
}
