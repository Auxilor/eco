package wiki.ecohub.game.entity

import org.bukkit.entity.Entity

/**
 * The eco implementation of [DummyEntity], delegating everything to a real entity.
 *
 * @param handle The entity to delegate to.
 */
class EcoDummyEntity(private val handle: Entity) : DummyEntity, Entity by handle {
    override fun toString(): String = "DummyEntity{uuid=${this.uniqueId}}"
}
