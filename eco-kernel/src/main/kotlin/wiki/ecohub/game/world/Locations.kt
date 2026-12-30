package wiki.ecohub.game.world

import dev.romainguy.kotlin.math.Float3
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.block.Block
import wiki.ecohub.core.platform.ownsGlobal
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.provider.gameplay.ExternalBiomeService
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.LocationDispatcher
import kotlin.math.ceil
import kotlin.math.floor
import wiki.ecohub.core.plugin as eco

/**
 * Get the blocks around this location within [radius], measured in whole blocks from the block at this location.
 *
 * @param radius The radius.
 * @return The blocks.
 */
fun Location.getNearbyBlocksInSphere(
    radius: Double
): Collection<Block> {
    val centre = world?.getBlockAt(this) ?: return emptyList()

    return sphereOffsets(radius).map { (x, y, z) -> centre.getRelative(x, y, z) }
}

/** The whole block offsets within [radius] of a block. */
internal fun sphereOffsets(radius: Double): List<Triple<Int, Int, Int>> {
    val reach = floor(radius).toInt()
    val range = -reach..reach

    return range.flatMap { x -> range.flatMap { y -> range.map { z -> Triple(first = x, second = y, third = z) } } }
        .filter { (x, y, z) -> x * x + y * y + z * z <= radius * radius }
}

/**
 * Convert a location to a dispatcher.
 */
fun Location.toDispatcher(): Dispatcher<Location> = LocationDispatcher(this)

/**
 * Convert this location to a vector, dropping the world and rotation.
 *
 * @return The vector.
 */
fun Location.toFloat3() =
    Float3(x = x.toFloat(), y = y.toFloat(), z = z.toFloat())

/**
 * The world's name, or an empty string if this location has no world.
 */
val Location.worldName: String
    get() = world?.name.orEmpty()

/**
 * The biome at this location, or null if the world isn't loaded. Custom biomes come from providers
 * such as Terra.
 */
val Location.biomeName: String?
    get() = ExternalBiomeService.getBiomeAtLocation(this)

/**
 * If the current thread may touch the blocks at this location.
 */
fun Location.isOwned(): Boolean =
    if (Platform.current.isFolia) {
        Bukkit.getServer().isOwnedByCurrentRegion(this)
    } else {
        Bukkit.getServer().ownsGlobal()
    }

/**
 * If the chunk this location is in is loaded, without loading it. Paper has this as
 * `Location.isChunkLoaded`; Spigot does not, so it is read from the world.
 */
val Location.isInLoadedChunk: Boolean
    get() = world?.isChunkLoaded(blockX shr 4, blockZ shr 4) == true

/**
 * If this location can be touched from here, for skipping blocks and entities in other regions
 * during area scans. Always `true` off Folia, so scans are unchanged there.
 */
fun Location.isReachable(): Boolean =
    !Platform.current.isFolia || Eco.get().isOwnedByCurrentRegion(this)

/**
 * If this location can be touched from here, logging once that [feature] is unsupported on
 * Folia if it cannot.
 */
fun Location.isReachableOrWarn(feature: String): Boolean =
    isReachable() || !FoliaSupport.isUnsupported("$feature from outside its region")

/**
 * If every chunk within [radius] blocks of this location can be touched from here, for area scans
 * such as `getNearbyEntities`, which Folia refuses when they reach into another region.
 * Always `true` off Folia.
 */
fun Location.isReachable(radius: Double): Boolean {
    if (!Platform.current.isFolia) {
        return true
    }

    if (world == null) {
        return false
    }

    val radiusChunks = ceil(radius / 16).toInt() + 1
    return Bukkit.getServer().isOwnedByCurrentRegion(this, radiusChunks)
}

/**
 * The longest distance up to [distance] that a ray or scan from this location can cover without
 * leaving this region. Always [distance] off Folia.
 */
fun Location.reachableDistance(distance: Double): Double {
    var reachable = distance

    while (!isReachable(reachable)) {
        reachable /= 2

        if (reachable < 1) {
            return 0.0
        }
    }

    return reachable
}

/**
 * Run [block] on the region owning this location, as a task of [plugin]. Always inline off Folia.
 */
inline fun Location.runOwned(plugin: EcoPlugin = eco, crossinline block: () -> Unit) {
    if (isReachable()) {
        block()
    } else {
        plugin.scheduler.atLocation(this).run { block() }
    }
}
