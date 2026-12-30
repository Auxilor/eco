package wiki.ecohub.game.world

import org.bukkit.entity.LivingEntity

/**
 * Utilities / API methods for lightning.
 */
object LightningUtils {
    /**
     * Strike lightning on a victim without fire.
     *
     * @param victim The entity to smite.
     * @param damage The damage to deal, in half-hearts.
     * @param silent Ignored; the lightning sound is now always played client-side.
     */
    @JvmStatic
    @Deprecated(
        "Use strike(LivingEntity, Double) instead, sound is now client-side.",
        ReplaceWith("LightningUtils.strike(victim, damage)")
    )
    fun strike(
        victim: LivingEntity,
        damage: Double,
        @Suppress("UNUSED_PARAMETER") silent: Boolean
    ) {
        strike(victim, damage)
    }

    /**
     * Strike lightning on a victim without fire.
     *
     * Only the lightning effect is played, so no fire is started and no entities other than the
     * victim are damaged. The damage is applied to the victim directly.
     *
     * @param victim The entity to smite.
     * @param damage The damage to deal, in half-hearts.
     */
    @JvmStatic
    fun strike(
        victim: LivingEntity,
        damage: Double
    ) {
        victim.world.strikeLightningEffect(victim.location)

        victim.damage(damage)
    }
}
