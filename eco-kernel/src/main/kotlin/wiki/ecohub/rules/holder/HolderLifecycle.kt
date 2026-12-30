package wiki.ecohub.rules.holder

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent
import org.bukkit.Bukkit
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityRemoveEvent
import org.bukkit.event.entity.EntitySpawnEvent
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.event.world.EntitiesLoadEvent
import org.bukkit.event.world.EntitiesUnloadEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.entity.isRealPlayer
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.durabilityDamage
import java.lang.reflect.Method

/**
 * Which dispatchers have a [HolderState], and when they are created and removed.
 */
object HolderLifecycle {
    /**
     * True while the shutdown sweep runs.
     */
    @Volatile
    var isSweeping = false

    /**
     * If the platform fires an add event for every entity, including NPC players.
     */
    val hasEntityAddEvent: Boolean
        get() = Platform.current.isPaper

    /**
     * The listeners to register: the shared one and exactly one platform listener.
     */
    fun listeners(): List<Listener> = buildList {
        add(HolderLifecycleListener)
        add(if (Platform.current.isPaper) PaperHolderLifecycleListener else SpigotHolderLifecycleListener)
        if (Platform.current.isPaper && Prerequisite.hasVersion(major = 1, minor = 21, patch = 4).isMet) {
            add(PaperEquipmentListener)
        }
    }

    /**
     * If the server is stopping, so work deferred to a later tick would never run.
     */
    fun isStopping(): Boolean {
        if (isSweeping) {
            return true
        }

        return if (Platform.current.isPaper) {
            PaperHolderLifecycleListener.isServerStopping()
        } else {
            SpigotHolderLifecycleListener.isServerStopping()
        }
    }
}

/**
 * The lifecycle listener used on every platform.
 */
object HolderLifecycleListener : Listener {
    /**
     * Signal a world change for the player.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onWorldChange(event: PlayerChangedWorldEvent) {
        HolderStates.signal(event.player.toDispatcher(), HolderChange.WorldChange)
    }

    /**
     * Implementation notes:
     * - `if (event.plugin === plugin)`: Every plugin is still enabled at this point, and players are not yet saved.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onPluginDisable(event: PluginDisableEvent) {
        if (event.plugin === plugin) {
            HolderStates.shutdownSweep()
        }
    }
}

/** Tracks and untracks living entities on Spigot, and tells when the server is stopping. */
internal object SpigotHolderLifecycleListener : Listener {
    private var minecraftServer: Any? = null
    private var hasStoppedMethod: Method? = null
    @Volatile
    private var hasLookedUp = false

    /** Tracks the living entities in loaded chunks. */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onEntitiesLoad(event: EntitiesLoadEvent) {
        for (entity in event.entities) {
            if (entity is LivingEntity) {
                HolderStates.trackEntity(entity)
            }
        }
    }

    /** Tracks a spawned living entity. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onSpawn(event: EntitySpawnEvent) {
        val entity = event.entity as? LivingEntity ?: return
        HolderStates.trackEntity(entity)
    }

    /**
     * Untracks a removed living entity, and tracks it again when it only changed dimension.
     *
     * Implementation notes:
     * - `if (event.cause.name == "CHANGED_DIMENSION")`: Looked up by name, as the cause does not exist in every API version.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onRemove(event: EntityRemoveEvent) {
        val entity = event.entity as? LivingEntity ?: return
        HolderStates.untrackEntity(entity)

        if (event.cause.name == "CHANGED_DIMENSION") {
            HolderStates.retrack(entity.uniqueId)
        }
    }

    /** Untracks the living entities in unloaded chunks. */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onEntitiesUnload(event: EntitiesUnloadEvent) {
        for (entity in event.entities) {
            if (entity is LivingEntity) {
                HolderStates.untrackEntity(entity)
            }
        }
    }

    /**
     * Spigot has no Bukkit API for this, so read CraftBukkit's MinecraftServer#hasStopped.
     */
    fun isServerStopping(): Boolean {
        if (!hasLookedUp) {
            hasLookedUp = true
            runCatching {
                val server = Bukkit.getServer().javaClass.getMethod("getServer").invoke(Bukkit.getServer())
                hasStoppedMethod = generateSequence<Class<*>>(server.javaClass) { it.superclass }
                    .firstNotNullOfOrNull { clazz ->
                        clazz.declaredMethods.firstOrNull { it.name == "hasStopped" && it.parameterCount == 0 }
                    }
                    ?.apply { isAccessible = true }
                minecraftServer = server
            }
        }

        val method = hasStoppedMethod ?: return false
        val server = minecraftServer ?: return false

        return runCatching { method.invoke(server) as? Boolean }.getOrNull() == true
    }
}

/** Tracks and untracks living entities on Paper, and tells when the server is stopping. */
internal object PaperHolderLifecycleListener : Listener {
    /** Tracks a living entity added to a world. */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onAdd(event: EntityAddToWorldEvent) {
        val entity = event.entity as? LivingEntity ?: return
        HolderStates.trackEntity(entity)
    }

    /** Untracks a living entity removed from a world. */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onRemove(event: EntityRemoveFromWorldEvent) {
        val entity = event.entity as? LivingEntity ?: return
        HolderStates.untrackEntity(entity)
    }

    /** If the server is shutting down. */
    fun isServerStopping(): Boolean = Platform.current.isPaper && Bukkit.getServer().isStopping
}

/** Signals an item change when a non-player entity's equipment changes, on Paper. */
internal object PaperEquipmentListener : Listener {
    /** Signals [HolderChange.Items], unless only durability changed. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onEquipmentChange(event: EntityEquipmentChangedEvent) {
        val entity = event.entity
        if (entity.isRealPlayer) {
            return
        }

        if (event.equipmentChanges.values.all { isDamageOnly(oldItem = it.oldItem(), newItem = it.newItem()) }) {
            return
        }

        HolderStates.signal(entity.toDispatcher(), HolderChange.Items)
    }

    // Durability loss on every hit of an armoured mob must not re-ask its providers.
    private fun isDamageOnly(oldItem: ItemStack, newItem: ItemStack): Boolean {
        if (oldItem.type != newItem.type || oldItem.amount != newItem.amount) {
            return false
        }

        val oldCopy = oldItem.clone()
        val newCopy = newItem.clone()

        oldCopy.durabilityDamage = 0
        newCopy.durabilityDamage = 0
        return oldCopy.isSimilar(newCopy)
    }
}
