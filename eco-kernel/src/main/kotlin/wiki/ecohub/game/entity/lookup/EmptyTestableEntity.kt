package wiki.ecohub.game.entity.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.core.Eco
import wiki.ecohub.game.entity.DummyEntity

/**
 * An empty entity: matches nothing, and spawns a [DummyEntity].
 *
 * Used as the failsafe result of a failed entity lookup.
 */
open class EmptyTestableEntity : TestableEntity {
    override fun matches(entity: Entity?): Boolean = false

    override fun spawn(location: Location): Entity {
        Preconditions.checkNotNull(location.world, "World must not be null!")

        return Eco.get().createDummyEntity(location)
    }
}
