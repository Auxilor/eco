package wiki.ecohub.internal.spigot.proxy.v26_3

import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.mojang.serialization.JsonOps
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.item.Item
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.craftbukkit.entity.CraftEntity
import org.bukkit.craftbukkit.entity.CraftMob
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.craftbukkit.inventory.CraftMetaArmor
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry
import org.bukkit.craftbukkit.util.CraftNamespacedKey
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Mob
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.Recipe
import org.bukkit.persistence.PersistentDataContainer
import wiki.ecohub.core.nms.server.CommonsInitializerProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.internal.spigot.proxy.v26_2.common.CommonsProvider
import wiki.ecohub.internal.spigot.proxy.v26_2.common.SpigotInternals
import wiki.ecohub.internal.spigot.proxy.v26_2.common.packet.PacketInjectorListener
import wiki.ecohub.internal.spigot.proxy.v26_2.common.recipes.RecipeManager
import java.lang.reflect.Field
import net.minecraft.network.chat.Component as NMSComponent
import net.minecraft.world.entity.LivingEntity as NMSLivingEntity
import net.minecraft.world.item.ItemStack as NMSItemStack

/**
 * Same as the 26.1.2 implementation, except Paper 26.3 removed `CraftItemStack.asCraftMirror` in
 * favour of `asBukkitMirror`, which Spigot does not have.
 */
class CommonsInitializer : CommonsInitializerProxy {
    override fun init(plugin: EcoPlugin) {
        CommonsProvider.setIfNeeded(CommonsProviderImpl)
        plugin.onEnable {
            plugin.eventManager.registerListener(PacketInjectorListener)
        }
    }

    override fun addBukkitRecipeNoResend(recipe: Recipe) {
        CommonsProviderImpl.addBukkitRecipeNoResend(recipe)
    }

    override fun removeBukkitRecipeNoResend(key: NamespacedKey): Boolean = CommonsProviderImpl.removeBukkitRecipeNoResend(key)

    override fun reloadBukkitRecipes() {
        CommonsProviderImpl.resendBukkitRecipes()
    }

    /**
     * This version's [CommonsProvider], backed by CraftBukkit internals.
     */
    object CommonsProviderImpl : CommonsProvider {
        private val cisHandle: Field = CraftItemStack::class.java.getDeclaredField("handle").apply {
            isAccessible = true
        }

        fun addBukkitRecipeNoResend(recipe: Recipe) {
            RecipeManager.addRecipeNoResend(recipe)
        }

        fun removeBukkitRecipeNoResend(key: NamespacedKey): Boolean = RecipeManager.removeRecipeNoResend(key)

        fun resendBukkitRecipes() {
            RecipeManager.reloadRecipes()
        }

        // Access CraftMetaItem.
        private val pdcRegsitry = CraftMetaArmor::class.java
            .superclass
            .getDeclaredField("DATA_TYPE_REGISTRY")
            .apply { isAccessible = true }
            .get(null) as CraftPersistentDataTypeRegistry

        override fun toPathfinderMob(mob: Mob): PathfinderMob? {
            val craft = mob as? CraftMob ?: return null
            return craft.handle as? PathfinderMob
        }

        override fun asNMSStack(itemStack: ItemStack): NMSItemStack {
            return if (itemStack !is CraftItemStack) {
                CraftItemStack.asNMSCopy(itemStack)
            } else {
                cisHandle[itemStack] as? NMSItemStack ?: CraftItemStack.asNMSCopy(itemStack)
            }
        }

        override fun asBukkitStack(itemStack: NMSItemStack): ItemStack = itemStack.asBukkitMirror()

        override fun mergeIfNeeded(itemStack: ItemStack, nmsStack: NMSItemStack) {
            if (itemStack !is CraftItemStack) {
                itemStack.itemMeta = nmsStack.asBukkitMirror().itemMeta
            }
        }

        override fun asBukkitEntity(entity: NMSLivingEntity): LivingEntity? =
            CraftEntity.getEntity(Bukkit.getServer() as CraftServer, entity) as? LivingEntity

        override fun makePdc(tag: CompoundTag, base: Boolean): PersistentDataContainer {
            fun emptyPdc(): CraftPersistentDataContainer = CraftPersistentDataContainer(pdcRegsitry)

            fun CompoundTag?.toPdc(): PersistentDataContainer {
                val pdc = emptyPdc()
                this ?: return pdc
                val keys = this.keySet()
                for (key in keys) {
                    pdc.put(key, this[key])
                }

                return pdc
            }

            return if (base) {
                tag.toPdc()
            } else {
                if (tag.contains("PublicBukkitValues")) {
                    tag.getCompound("PublicBukkitValues").get().toPdc()
                } else {
                    emptyPdc()
                }
            }
        }

        override fun setPdc(
            tag: CompoundTag,
            pdc: PersistentDataContainer?,
            item: NMSItemStack?
        ) {
            fun CraftPersistentDataContainer.toTag(): CompoundTag {
                val compound = CompoundTag()
                val rawPublicMap: Map<String, Tag> = this.raw
                for ((key, value) in rawPublicMap) {
                    compound.put(key, value)
                }

                return compound
            }

            val container = pdc as? CraftPersistentDataContainer

            if (item != null) {
                if (container != null && !container.isEmpty) {
                    for (key in tag.keySet()) {
                        tag.remove(key)
                    }

                    tag.merge(container.toTag())
                } else {
                    item.remove(DataComponents.CUSTOM_DATA)
                }
            } else {
                if (container != null && !container.isEmpty) {
                    tag.put("PublicBukkitValues", container.toTag())
                } else {
                    tag.remove("PublicBukkitValues")
                }
            }
        }

        override fun materialToItem(material: Material): Item =
            BuiltInRegistries.ITEM.getOptional(CraftNamespacedKey.toMinecraft(material.key))
                .orElseThrow { IllegalArgumentException("Material is not item!") }

        override fun itemToMaterial(item: Item) =
            Material.getMaterial(BuiltInRegistries.ITEM.getKey(item).path.uppercase())
                ?: throw IllegalArgumentException("Invalid material!")

        override fun toNMS(player: Player): ServerPlayer = (player as CraftPlayer).handle

        /**
         * Gson instance used to parse component JSON.
         */
        val gson = GsonBuilder().create()!!

        override fun toNMS(component: Component): NMSComponent {
            val json = JSONComponentSerializer.json().serialize(component)
            val holderLookupProvider = (Bukkit.getServer() as CraftServer).server.registryAccess()

            val registryOps = holderLookupProvider.createSerializationContext(JsonOps.INSTANCE)

            return ComponentSerialization.CODEC.parse(registryOps, gson.fromJson(json, JsonElement::class.java)).result().get()
        }
    }
}

/**
 * A Bukkit stack backed by this one, so changes to either show in the other.
 */
internal fun NMSItemStack.asBukkitMirror(): ItemStack =
    if (Platform.current.isPaper) CraftItemStack.asBukkitMirror(this) else SpigotInternals.mirror(this)
