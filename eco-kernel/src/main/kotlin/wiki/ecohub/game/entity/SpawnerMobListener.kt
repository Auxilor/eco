package wiki.ecohub.game.entity

import org.bukkit.NamespacedKey
import org.bukkit.entity.Entity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.CreatureSpawnEvent
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.platform.namespacedKeyOf

/**
 * Marks mobs spawned by a mob spawner, since Spigot cannot tell afterwards.
 */
object SpawnerMobListener : Listener {
    private val key: NamespacedKey by lazy { namespacedKeyOf(namespace = "libreforge", key = "from_mob_spawner") }

    /**
     * Mark a mob spawned by a spawner.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onSpawn(event: CreatureSpawnEvent) {
        if (event.spawnReason != CreatureSpawnEvent.SpawnReason.SPAWNER) {
            return
        }

        event.entity.persistentDataContainer.set(key, PersistentDataType.BOOLEAN, true)
    }

    /**
     * Check whether an entity was spawned by a mob spawner.
     *
     * @param entity The entity.
     * @return If spawned by a spawner.
     */
    fun isFromMobSpawner(entity: Entity): Boolean =
        entity.persistentDataContainer.has(key, PersistentDataType.BOOLEAN)
}
