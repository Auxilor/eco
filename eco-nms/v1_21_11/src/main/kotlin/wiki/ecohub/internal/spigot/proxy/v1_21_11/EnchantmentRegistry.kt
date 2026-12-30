package wiki.ecohub.internal.spigot.proxy.v1_21_11

import io.papermc.paper.registry.entry.RegistryTypeMapper
import io.papermc.paper.registry.legacy.DelayedRegistry
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.registries.Registries
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.CraftRegistry
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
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
    private val serverRegistry =
        (Bukkit.getServer() as CraftServer).server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)

    // Paper wraps the registry until it is first used; Spigot hands out the registry itself.
    @Suppress("DEPRECATION")
    private val bukkitRegistry: BukkitRegistry<Enchantment>
        get() = if (Platform.current.isPaper) {
            (BukkitRegistry.ENCHANTMENT as DelayedRegistry<Enchantment, *>).delegate()
        } else {
            BukkitRegistry.ENCHANTMENT
        }

    // Spigot's server is obfuscated, so its registry fields are found by shape instead of by name.
    private val frozenField = registryField("frozen") { it.type.isPrimitive }

    private val allTagsField = registryField("allTags") { it.type.declaringClass == MappedRegistry::class.java }

    private val unregisteredIntrusiveHoldersField = registryField("unregisteredIntrusiveHolders") {
        it.type == Map::class.java && !Modifier.isFinal(it.modifiers)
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
     * - `spigotMinecraftToBukkit`: Spigot's mapper is a plain function of the key and holder, with no Paper wrapper.
     */
    override fun unfreeze() {
        minecraftToBukkitField.set(
            bukkitRegistry,
            if (Platform.current.isPaper) paperMinecraftToBukkit() else spigotMinecraftToBukkit()
        )

        clearBukkitCache()

        frozenField.set(serverRegistry, false)
        unregisteredIntrusiveHoldersField.set(
            serverRegistry,
            IdentityHashMap<NMSEnchantment, Holder.Reference<NMSEnchantment>>()
        )

        val unboundTagSet = MappedRegistry::class.java
            .declaredClasses[0]
            .declaredMethods
            .filter { Modifier.isStatic(it.modifiers) }
            .filter { it.parameterCount == 0 }[0]
            .apply { isAccessible = true }
            .invoke(null)

        allTagsField.set(serverRegistry, unboundTagSet)
    }

    // Typed Any so Spigot never has to load RegistryTypeMapper.
    private fun paperMinecraftToBukkit(): Any {
        val minecraftToBukkit = BiFunction<NamespacedKey, NMSEnchantment, Enchantment?> { key, _ ->
            customEnchantments[key] ?: serverRegistry.get(CraftNamespacedKey.toMinecraft(key))
                .map { CraftEnchantment(it) }
                .orElse(null)
        }

        @Suppress("UNCHECKED_CAST")
        return RegistryTypeMapper(minecraftToBukkit as BiFunction<NamespacedKey, NMSEnchantment, Enchantment>)
    }

    private fun spigotMinecraftToBukkit(): BiFunction<NamespacedKey, Holder<NMSEnchantment>, Enchantment> =
        BiFunction { key, holder ->
            customEnchantments[key] ?: SpigotInternals.createEnchantment(key, holder.value())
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

        val holder = serverRegistry.get(location)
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
