package wiki.ecohub.game.entity.lookup

import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.game.lookup.Testable

/**
 * An entity with a test to see if any entity is that entity.
 */
interface TestableEntity : Testable<Entity> {
    /**
     * If an entity matches the test.
     *
     * @param entity The entity to test, which may be null.
     * @return If the entity matches.
     */
    override fun matches(entity: Entity?): Boolean

    /**
     * Spawn the entity.
     *
     * @param location The location to spawn the entity at.
     * @return The spawned entity.
     */
    fun spawn(location: Location): Entity
}
