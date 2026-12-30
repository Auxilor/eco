package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.entity.AbstractArrow
import org.bukkit.entity.Fireball
import org.bukkit.entity.FishHook
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.entity.EntityShootBowEvent
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.entity.launchProjectileByKey
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.trigger.TriggerData

private val canClearShooter = Prerequisite.hasVersion(major = 1, minor = 21, patch = 10)

/**
 * This projectile without a shooter. Old versions keep the owner of a launched projectile when its
 * shooter is set to null, so there a new projectile that never had one takes its place.
 */
internal fun Projectile.withoutShooter(): Projectile {
    if (canClearShooter.isMet || this is FishHook) {
        shooter = null
        return this
    }

    val launched = this
    val type = type.entityClass ?: return this
    val copy = world.spawn(location, type) { spawned ->
        if (spawned is Fireball && launched is Fireball) {
            spawned.direction = launched.direction
        }
        spawned.velocity = launched.velocity
    } as Projectile

    remove()
    return copy
}

/** The shared options of the effects that shoot a projectile, read before it is launched. */
internal class ProjectileSettings(
    private val config: Config,
    private val data: TriggerData
) {
    private val isOnFire = (data.event as? EntityShootBowEvent)?.run { projectile.fireTicks > 0 } == true
    private val damage = config.getOrNull("damage") { getDoubleFromExpression(it, data) }
    private val pierceLevel = config.getOrNull("pierce_level") { getIntFromExpression(it, data) }

    fun launch(player: Player, type: String): Projectile {
        val velocity = data.velocity

        val projectile = if (velocity == null || !config.getBool("inherit_velocity")) {
            player.launchProjectileByKey(type)
        } else {
            player.launchProjectileByKey(type, velocity)
        }

        return if (config.getBool("no_source")) projectile.withoutShooter() else projectile
    }

    fun applyTo(projectile: Projectile) {
        val launchLocation = data.location

        if (config.getBool("launch-at-location") && launchLocation != null) {
            projectile.teleportRegionAware(launchLocation)
        }

        if (projectile is AbstractArrow) {
            applyToArrow(projectile)
        }

        if (isOnFire) {
            projectile.fireTicks = Int.MAX_VALUE
        }
    }

    private fun applyToArrow(arrow: AbstractArrow) {
        arrow.pickupStatus = if (config.getBool("allow_pickup")) {
            AbstractArrow.PickupStatus.ALLOWED
        } else {
            AbstractArrow.PickupStatus.DISALLOWED
        }

        if (damage != null) {
            arrow.damage = damage
        }

        if (pierceLevel != null) {
            arrow.pierceLevel = pierceLevel
        }
    }
}
