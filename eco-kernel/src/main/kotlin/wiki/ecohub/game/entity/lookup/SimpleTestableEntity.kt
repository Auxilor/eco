package wiki.ecohub.game.entity.lookup

import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.game.world.spawnEntityByKey

/**
 * A vanilla entity, matched and spawned purely by its type.
 *
 * @param type The entity type's key, such as `minecraft:zombie`.
 */
open class SimpleTestableEntity(
    private val type: String
) : TestableEntity {
    override fun matches(entity: Entity?): Boolean = entity != null && entity.typeKey == type

    override fun spawn(location: Location): Entity = location.world.spawnEntityByKey(type, location)

    /**
     * Get the entity type.
     *
     * @return The entity type's key, such as `minecraft:zombie`.
     */
    open fun getType(): String = this.type
}
