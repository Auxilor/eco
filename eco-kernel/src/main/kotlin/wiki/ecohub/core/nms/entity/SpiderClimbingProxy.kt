package wiki.ecohub.core.nms.entity

import org.bukkit.entity.LivingEntity

/**
 * Proxy for controlling spider wall climbing.
 */
interface SpiderClimbingProxy {
    /**
     * Replace a spider's wall-climbing navigation with ground navigation.
     *
     * Does nothing if the entity is not a spider or does not climb.
     *
     * @param entity The entity.
     */
    fun disableWallPathing(entity: LivingEntity)

    /**
     * Stop a spider from climbing right now.
     *
     * @param entity The entity.
     */
    fun stopClimbing(entity: LivingEntity)
}
