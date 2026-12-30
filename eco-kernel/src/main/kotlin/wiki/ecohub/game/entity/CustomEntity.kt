package wiki.ecohub.game.entity

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.entity.Entity
import wiki.ecohub.game.entity.lookup.TestableEntity
import java.util.function.Function
import java.util.function.Predicate

/**
 * A custom entity has 3 components.
 *
 * - The key to identify it
 * - The test to check if any entity is this custom entity
 * - The provider to spawn the custom [Entity]
 *
 * @param key      The entity key.
 * @param test     The test.
 * @param provider The provider to spawn the entity.
 */
open class CustomEntity(
    private val key: NamespacedKey,
    private val test: Predicate<Entity>,
    private val provider: Function<Location, Entity>
) : TestableEntity {
    override fun matches(entity: Entity?): Boolean {
        if (entity == null) {
            return false
        }

        return test.test(entity)
    }

    override fun spawn(location: Location): Entity {
        Preconditions.checkNotNull(location.world, "World must not be null!")

        return provider.apply(location)
    }

    /**
     * Register the entity in [Entities].
     */
    open fun register() {
        Entities.registerCustom(this.getKey(), this)
    }

    /**
     * Get the key.
     *
     * @return The key.
     */
    open fun getKey(): NamespacedKey = this.key
}
