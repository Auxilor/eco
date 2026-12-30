package wiki.ecohub.game.entity.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.game.entity.CustomEntity
import java.util.function.Function
import java.util.function.Predicate

/**
 * An existing [TestableEntity] with an extra test and a custom spawn provider.
 *
 * @param entity   The base entity.
 * @param test     The extra test, applied in addition to the base entity's test.
 * @param provider The provider to spawn the entity.
 * @see CustomEntity
 */
open class ModifiedTestableEntity(
    entity: TestableEntity,
    private val test: Predicate<Entity>,
    private val provider: Function<Location, Entity>
) : TestableEntity {
    /**
     * The base entity.
     */
    private val handle: TestableEntity = entity

    override fun matches(entity: Entity?): Boolean = entity != null && handle.matches(entity) && test.test(entity)

    override fun spawn(location: Location): Entity {
        Preconditions.checkNotNull(location.world, "World must not be null!")

        return provider.apply(location)
    }

    /**
     * Get the base entity that this entity modifies.
     *
     * @return The base entity.
     */
    open fun getHandle(): TestableEntity = this.handle
}
