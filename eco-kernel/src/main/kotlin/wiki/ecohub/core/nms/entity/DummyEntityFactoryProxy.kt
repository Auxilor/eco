package wiki.ecohub.core.nms.entity

import org.bukkit.Location
import org.bukkit.entity.Entity

/**
 * Proxy for creating dummy entities.
 */
interface DummyEntityFactoryProxy {
    /**
     * Create a dummy entity that is never added to the world.
     *
     * @param location The location of the entity.
     * @return The entity.
     */
    fun createDummyEntity(
        location: Location
    ): Entity
}
