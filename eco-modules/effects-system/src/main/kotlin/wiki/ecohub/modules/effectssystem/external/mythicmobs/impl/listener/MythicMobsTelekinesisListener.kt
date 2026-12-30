package wiki.ecohub.modules.effectssystem.external.mythicmobs.impl.listener

import io.lumine.mythic.bukkit.BukkitAdapter
import io.lumine.mythic.bukkit.events.MythicMobDeathEvent
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.entity.Tameable
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.modules.effectssystem.internal.effect.drop.EffectTelekinesis

/**
 * MythicMobs drops never reach the death event's drop list, so the telekinesis
 * effect can't see them - this hands them to the killer instead.
 *
 * This used to be an Effect registered under the "telekinesis" id, which
 * overwrote the generic telekinesis effect in the registry whenever MythicMobs
 * was installed, silently disabling it for blocks, vanilla mobs and fishing.
 * The behaviour is unchanged, it's just no longer an effect: drops are only
 * taken over when the killer actually has telekinesis, so MythicMobs keeps
 * handling them in every other case.
 */
object MythicMobsTelekinesisListener : Listener {
    /**
     * Sends a MythicMobs mob's drops to the killer when the killer has telekinesis.
     *
     * Resolves the killer through projectiles and tamed mobs. Reads `effects.telekinesis.on-players` for player
     * victims.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH)
    fun handle(event: MythicMobDeathEvent) {
        val victim = event.entity

        if (victim is Player && !plugin.configYml.getBool("effects.telekinesis.on-players")) {
            return
        }

        val player = when (val killer = event.killer) {
            is Player -> killer
            is Projectile -> killer.shooter as? Player
            is Tameable -> ownerOf(killer)?.takeIf { killer.isTamed && EffectTelekinesis.takesTamedMobKills(it) }
            else -> null
        } ?: return

        if (!TelekinesisUtils.testPlayer(player)) {
            return
        }

        val drops = event.drops.filterNotNull()

        DropQueue(player)
            .addItems(drops)
            .setLocation(BukkitAdapter.adapt(event.mob.location))
            .forceTelekinesis()
            .push()

        event.drops.clear()
    }

    private fun ownerOf(pet: Tameable): Player? = pet.owner?.let { Bukkit.getServer().getPlayer(it.uniqueId) }
}
