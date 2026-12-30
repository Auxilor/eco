package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.nbt.Tag
import org.bukkit.Material
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.nms.server.ExtendedPersistentDataContainerFactoryProxy
import wiki.ecohub.data.pdc.ExtendedPersistentDataContainer
import java.lang.reflect.Field

/**
 * This version's [ExtendedPersistentDataContainerFactoryProxy], wrapping CraftBukkit containers.
 */
class ExtendedPersistentDataContainerFactory : ExtendedPersistentDataContainerFactoryProxy {
    private val registry: CraftPersistentDataTypeRegistry

    /**
     * Implementation notes:
     * - `val item = ItemStack(Material.STONE)`: Can't grab actual instance since it's in CraftMetaItem (which is package-private)
     *   And getting it would mean more janky reflection
     * - `val registryField: Field = try`: Cross-version compatibility:
     */
    init {
        val item = ItemStack(Material.STONE)
        val pdc = item.itemMeta!!.persistentDataContainer

        val registryField: Field = try {
            CraftPersistentDataContainer::class.java.getDeclaredField("registry")
        } catch (_: NoSuchFieldException) {
            CraftPersistentDataContainer::class.java.superclass.getDeclaredField("registry")
        }

        this.registry = registryField.apply { isAccessible = true }.get(pdc) as CraftPersistentDataTypeRegistry
    }

    override fun adapt(pdc: PersistentDataContainer): ExtendedPersistentDataContainer {
        require(pdc is CraftPersistentDataContainer) { "Custom PDC instance ${pdc::class.java.name} is not supported!" }

        return EcoPersistentDataContainer(pdc)
    }

    override fun newPdc(): PersistentDataContainer = CraftPersistentDataContainer(registry)

    /**
     * [ExtendedPersistentDataContainer] that reads and writes the raw tags of a CraftBukkit container by string key.
     *
     * @param handle The container.
     */
    inner class EcoPersistentDataContainer(
        private val handle: CraftPersistentDataContainer
    ) : ExtendedPersistentDataContainer {
        @Suppress("UNCHECKED_CAST")
        private val customDataTags: MutableMap<String, Tag> =
            CraftPersistentDataContainer::class.java.getDeclaredField("customDataTags").apply { isAccessible = true }.get(handle) as MutableMap<String, Tag>

        override fun <T : Any, Z : Any> set(key: String, dataType: PersistentDataType<T, Z>, value: Z) {
            customDataTags[key] =
                registry.wrap(dataType, dataType.toPrimitive(value, handle.adapterContext))
        }

        override fun <T : Any, Z : Any> has(key: String, dataType: PersistentDataType<T, Z>): Boolean {
            val value = customDataTags[key] ?: return false
            return registry.isInstanceOf(dataType, value)
        }

        override fun <T : Any, Z : Any> get(key: String, dataType: PersistentDataType<T, Z>): Z? {
            val value = customDataTags[key] ?: return null
            return dataType.fromPrimitive(registry.extract<T, Tag>(dataType, value), handle.adapterContext)
        }

        override fun <T : Any, Z : Any> getOrDefault(
            key: String,
            dataType: PersistentDataType<T, Z>,
            defaultValue: Z
        ): Z = get(key, dataType) ?: defaultValue

        override fun remove(key: String) {
            customDataTags.remove(key)
        }

        override fun getAllKeys(): MutableSet<String> = customDataTags.keys

        override fun getBase(): PersistentDataContainer = handle
    }
}
