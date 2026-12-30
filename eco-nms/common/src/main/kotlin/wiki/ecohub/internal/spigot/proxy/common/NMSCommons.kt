package wiki.ecohub.internal.spigot.proxy.common

import com.mojang.serialization.JsonOps
import io.papermc.paper.adventure.PaperAdventure
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.item.Item
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.craftbukkit.CraftServer
import org.bukkit.entity.Mob
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.network.chat.Component as NMSComponent
import net.minecraft.world.item.ItemStack as NMSItemStack
import org.bukkit.entity.LivingEntity as BukkitLivingEntity

private lateinit var impl: CommonsProvider

/**
 * Get the NMS pathfinder mob behind this mob.
 *
 * @return The pathfinder mob, or null if this mob is not a pathfinder mob.
 */
fun Mob.toPathfinderMob(): PathfinderMob? =
    impl.toPathfinderMob(this)

/**
 * Convert this Bukkit item to an NMS item.
 *
 * @return The NMS item.
 */
fun ItemStack.asNMSStack(): NMSItemStack =
    impl.asNMSStack(this)

/**
 * Convert this NMS item to a Bukkit item.
 *
 * @return The Bukkit item.
 */
fun NMSItemStack.asBukkitStack(): ItemStack =
    impl.asBukkitStack(this)

/**
 * Copy an NMS item's data into this Bukkit item if it is not already backed by it.
 *
 * @param nmsStack The NMS item.
 */
fun ItemStack.mergeIfNeeded(nmsStack: NMSItemStack) {
    impl.mergeIfNeeded(this, nmsStack)
}

/**
 * Get the Bukkit entity for this NMS entity.
 *
 * @return The Bukkit entity, or null if there is none.
 */
fun LivingEntity.asBukkitEntity(): BukkitLivingEntity? =
    impl.asBukkitEntity(this)

/**
 * Get the version-specific factory for this entity goal.
 *
 * @return The factory, or null if the current version has no override.
 */
fun <T : EntityGoal<*>> T.getVersionedEntityGoalFactory(): EntityGoalFactory<T>? =
    impl.getVersionedEntityGoalFactory(this)

/**
 * Get the version-specific factory for this target goal.
 *
 * @return The factory, or null if the current version has no override.
 */
fun <T : TargetGoal<*>> T.getVersionedEntityGoalFactory(): TargetGoalFactory<T>? =
    impl.getVersionedTargetGoalFactory(this)

private val MATERIAL_TO_ITEM = ConcurrentHashMap<Material, Item>()

/**
 * Get the NMS item for this material.
 *
 * Results are cached.
 *
 * @return The NMS item.
 */
fun Material.toItem(): Item =
    MATERIAL_TO_ITEM.getOrPut(this) {
        impl.materialToItem(this)
    }

private val ITEM_TO_MATERIAL = ConcurrentHashMap<Item, Material>()

/**
 * Get the Bukkit material for this NMS item.
 *
 * Results are cached.
 *
 * @return The material.
 */
fun Item.toMaterial(): Material =
    ITEM_TO_MATERIAL.getOrPut(this) {
        impl.itemToMaterial(this)
    }

/**
 * Create a persistent data container backed by this tag.
 *
 * @param base If the whole tag is the container, rather than its `PublicBukkitValues` compound.
 * @return The container.
 */
fun CompoundTag.makePdc(base: Boolean = false): PersistentDataContainer =
    impl.makePdc(this, base)

/**
 * Write a persistent data container into this tag.
 *
 * @param pdc The container, or null to clear it.
 * @param item The item whose custom data this tag is; if set, the container replaces the whole tag.
 */
fun CompoundTag.setPdc(pdc: PersistentDataContainer?, item: NMSItemStack? = null) {
    impl.setPdc(this, pdc, item)
}

/**
 * Get the NMS server player for this player.
 *
 * @return The server player.
 */
fun Player.toNMS(): ServerPlayer =
    impl.toNMS(this)

/**
 * Convert this Adventure component to an NMS component.
 *
 * Uses `PaperAdventure` on Paper and the version provider on Spigot.
 *
 * @return The NMS component.
 */
fun Component.toNMS(): NMSComponent =
    if (Platform.current.isPaper) PaperAdventure.asVanilla(this) else impl.toNMS(this)

/**
 * Convert this NMS component to an Adventure component.
 *
 * Uses `PaperAdventure` on Paper and a JSON round trip on Spigot.
 *
 * @return The Adventure component.
 */
fun NMSComponent.toAdventure(): Component {
    if (Platform.current.isPaper) {
        return PaperAdventure.asAdventure(this)
    }

    val registryOps = (Bukkit.getServer() as CraftServer).server.registryAccess().createSerializationContext(JsonOps.INSTANCE)
    val json = ComponentSerialization.CODEC.encodeStart(registryOps, this).result().get()
    return GsonComponentSerializer.gson().deserialize(json.toString())
}

/**
 * Version-specific implementation of the shared NMS helpers in this file.
 *
 * Each version module registers one with [CommonsProvider.setIfNeeded].
 */
interface CommonsProvider : CommonsConversions {

    /**
     * Create a persistent data container backed by a tag.
     *
     * @param tag The tag.
     * @param base If the whole tag is the container, rather than its `PublicBukkitValues` compound.
     * @return The container.
     */
    fun makePdc(tag: CompoundTag, base: Boolean): PersistentDataContainer

    /**
     * Write a persistent data container into a tag.
     *
     * @param tag The tag.
     * @param pdc The container, or null to clear it.
     * @param item The item whose custom data this tag is; if set, the container replaces the whole tag.
     */
    fun setPdc(tag: CompoundTag, pdc: PersistentDataContainer?, item: NMSItemStack? = null)

    /**
     * Copy an NMS item's data into a Bukkit item if it is not already backed by it.
     *
     * @param itemStack The Bukkit item.
     * @param nmsStack The NMS item.
     */
    fun mergeIfNeeded(itemStack: ItemStack, nmsStack: NMSItemStack)

    /**
     * Get a version-specific factory for an entity goal.
     *
     * @param T The type of the goal.
     * @param goal The goal.
     * @return The factory, or null to use the common one.
     */
    fun <T : EntityGoal<*>> getVersionedEntityGoalFactory(goal: T): EntityGoalFactory<T>? = null

    /**
     * Get a version-specific factory for a target goal.
     *
     * @param T The type of the goal.
     * @param goal The goal.
     * @return The factory, or null to use the common one.
     */
    fun <T : TargetGoal<*>> getVersionedTargetGoalFactory(goal: T): TargetGoalFactory<T>? = null

    /**
     * Registration for the active provider.
     */
    companion object {
        /**
         * Set the active provider, unless one is already set.
         *
         * @param provider The provider.
         */
        fun setIfNeeded(provider: CommonsProvider) {
            if (::impl.isInitialized) {
                return
            }

            impl = provider
        }
    }
}
