package wiki.ecohub.game.entity.lookup

import com.google.common.base.Preconditions
import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.game.entity.CustomEntity
import wiki.ecohub.math.NumberUtils

/**
 * A group of testable entities, matching if any child matches, and spawning a random child.
 *
 * @param children The children, which must not be empty.
 * @throws IllegalArgumentException If the children are empty.
 * @see CustomEntity
 */
open class GroupedTestableEntities(
    children: Collection<TestableEntity>
) : TestableEntity {
    init {
        Preconditions.checkArgument(!children.isEmpty(), "Group must have at least one child!")
    }

    /**
     * The children.
     */
    private val children: Collection<TestableEntity> = children

    /**
     * If the entity matches any children.
     *
     * @param entity The entity to test, which may be null.
     * @return If the entity matches the test of any children.
     */
    override fun matches(entity: Entity?): Boolean {
        for (child in children) {
            if (child.matches(entity)) {
                return true
            }
        }

        return false
    }

    override fun spawn(location: Location): Entity {
        return ArrayList(children)[NumberUtils.randInt(min = 0, max = children.size - 1)]
            .spawn(location)
    }

    /**
     * Get the children.
     *
     * @return A copy of the children.
     */
    open fun getChildren(): Collection<TestableEntity> = ArrayList(children)
}
