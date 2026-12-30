package wiki.ecohub.rules.holder

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.Entity
import wiki.ecohub.game.item.keyPath
import java.util.UUID

/**
 * A dispatcher represents an object that can execute effects, hold holders,
 * and be used in conditions, for example a player, entity, block, or server.
 */
interface Dispatcher<T> {
    /**
     * The UUID of the dispatcher.
     */
    val uuid: UUID

    /**
     * The dispatcher itself.
     */
    val dispatcher: T

    /**
     * The location of the dispatcher.
     */
    val location: Location?
}

/**
 * Get the dispatcher as a specific type.
 */
inline fun <reified T> Dispatcher<*>.get(): T? = this.dispatcher as? T

/**
 * Check if the dispatcher is a specific type.
 */
inline fun <reified T> Dispatcher<*>.isType(): Boolean = this.dispatcher is T

/**
 * Run a block if the dispatcher is a specific type.
 */
inline fun <reified T> Dispatcher<*>.ifType(block: (T) -> Unit) {
    val dispatcher = this.dispatcher as? T ?: return
    return block(dispatcher)
}

/**
 * A dispatcher for an entity.
 */
@JvmInline
value class EntityDispatcher(
    override val dispatcher: Entity
) : Dispatcher<Entity> {
    override val uuid
        get() = dispatcher.uniqueId

    override val location
        get() = dispatcher.location
}

/**
 * A dispatcher for a block.
 *
 * Its UUID is made from the world, coordinates and block type, so it changes if the block does.
 */
@JvmInline
value class BlockDispatcher(
    override val dispatcher: Block
) : Dispatcher<Block> {
    override val uuid: UUID
        get() {
            return UUID.nameUUIDFromBytes(
                "${dispatcher.world.name}:${dispatcher.x}:${dispatcher.y}:${dispatcher.z}:${dispatcher.type.keyPath}"
                    .toByteArray()
            )
        }

    override val location
        get() = dispatcher.location
}

/**
 * A dispatcher for a location.
 */
@JvmInline
value class LocationDispatcher(
    override val dispatcher: Location
) : Dispatcher<Location> {
    override val uuid: UUID
        get() {
            return UUID.nameUUIDFromBytes(
                "${dispatcher.world?.name ?: "null"}:${dispatcher.blockX}:${dispatcher.blockY}:${dispatcher.blockZ}"
                    .toByteArray()
            )
        }

    override val location
        get() = dispatcher
}

/**
 * A dispatcher for the global scope.
 */
object GlobalDispatcher : Dispatcher<Unit> {
    override val uuid = UUID(0, 0)
    override val dispatcher = Unit
    override val location = null
}
