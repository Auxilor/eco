package wiki.ecohub.game.entity.lookup

import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.game.lookup.LookupTag

/**
 * A group of entities that share a common trait.
 */
interface EntityTag : LookupTag<TestableEntity> {
    /**
     * Check if an entity matches the tag.
     *
     * @param entity The entity to check.
     * @return If the entity matches the tag.
     */
    fun matches(entity: Entity): Boolean

    /**
     * Convert this tag to a testable entity.
     *
     * @return The testable entity.
     */
    override fun toTestable(): TestableEntity {
        return object : TestableEntity {
            override fun matches(entity: Entity?): Boolean = entity != null && this@EntityTag.matches(entity)

            override fun spawn(location: Location): Entity {
                throw UnsupportedOperationException("Cannot spawn a tag-based entity")
            }

            override fun toString(): String {
                return "EntityTagTestableEntity{" +
                    "tag=" + this@EntityTag.getIdentifier() +
                    '}'
            }
        }
    }
}
