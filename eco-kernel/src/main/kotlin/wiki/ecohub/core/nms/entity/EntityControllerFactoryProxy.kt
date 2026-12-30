package wiki.ecohub.core.nms.entity

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EntityController

/**
 * Proxy for creating entity controllers.
 */
interface EntityControllerFactoryProxy {
    /**
     * Create a controller for a mob's AI goals.
     *
     * @param T The type of the mob.
     * @param entity The mob.
     * @return The controller.
     */
    fun <T: Mob> createEntityController(
        entity: T
    ): EntityController<T>
}
