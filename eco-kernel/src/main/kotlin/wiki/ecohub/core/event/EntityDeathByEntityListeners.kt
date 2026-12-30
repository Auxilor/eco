package wiki.ecohub.core.event

import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import java.time.Duration
import java.util.UUID

/**
 * Fires [EntityDeathByEntityEvent] when an entity dies after being damaged by another entity.
 *
 * Reads `kill-attribution.credit-indirect-kills` and `kill-attribution.window-ticks` from config.yml. Without indirect kills, only the damage that killed counts, within a 5 tick window.
 *
 * @param plugin The plugin.
 */
class EntityDeathByEntityListeners(
    plugin: EcoPlugin
) : Listener {
    private val creditIndirect = plugin.configYml.getBool("kill-attribution.credit-indirect-kills")

    private val windowTicks = if (creditIndirect) {
        plugin.configYml.getInt("kill-attribution.window-ticks").toLong()
    } else {
        LEGACY_WINDOW_TICKS
    }

    private val lastDamagers: EcoCache<UUID, UUID> = EcoCache.builder<UUID, UUID>()
        .expireAfterWrite(Duration.ofMillis(windowTicks.coerceAtLeast(1) * MILLIS_PER_TICK))
        .build()

    /**
     * Remember the last damager of an entity.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH)
    fun onEntityDamage(event: EntityDamageByEntityEvent) {
        val victim = event.entity as? LivingEntity ?: return

        if (!creditIndirect && victim.health > event.finalDamage) {
            return
        }

        lastDamagers.put(key = victim.uniqueId, value = event.damager.uniqueId)
    }

    /**
     * Implementation notes:
     * - `val liveDrops = object : AbstractMutableList<ItemStack>()`: A live view, so changes made by listeners reach the death event's drops.
     */
    @EventHandler(priority = EventPriority.HIGH)
    fun onEntityDeath(event: EntityDeathEvent) {
        val victim = event.entity
        val damagerId = lastDamagers[victim.uniqueId] ?: return

        lastDamagers.invalidate(victim.uniqueId)

        val damager = resolveDamager(victim, damagerId) ?: return

        val drops = event.drops
        val liveDrops = object : AbstractMutableList<ItemStack>() {
            override val size: Int
                get() = drops.size

            override fun get(index: Int): ItemStack = drops[index]

            override fun set(index: Int, element: ItemStack): ItemStack = drops.set(index, element)

            override fun add(index: Int, element: ItemStack) = drops.add(index, element)

            override fun removeAt(index: Int): ItemStack = drops.removeAt(index)
        }

        Bukkit.getPluginManager().callEvent(
            EntityDeathByEntityEvent(
                victim = victim,
                killer = damager,
                drops = liveDrops,
                xp = event.droppedExp,
                deathEvent = event
            )
        )
    }

    private fun resolveDamager(victim: LivingEntity, damagerId: UUID): Entity? {
        val damager = findEntity(victim.world, damagerId) ?: return null

        return if (Eco.get().isOwnedByCurrentRegion(damager)) damager else null
    }

    private companion object {
        const val LEGACY_WINDOW_TICKS = 5L

        const val MILLIS_PER_TICK = 50L
    }

    /**
     * The loaded entity with [uuid] in [world], or null if there is none. Works off Paper too.
     */
    private fun findEntity(world: World, uuid: UUID): Entity? = if (Platform.current.isPaper) {
        world.getEntity(uuid)
    } else {
        world.entities.firstOrNull { it.uniqueId == uuid }
    }
}
