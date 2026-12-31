package wiki.ecohub.core.price

import org.bukkit.entity.Player
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.data.profile.Profile
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerDynamicPlaceholder
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Pattern

/**
 * Creates prices paid in a type of points.
 *
 * @param type The point type, used as the price name.
 */
@LookupKey("<point>", name = "[Points](https://hub.auxilor.io/wiki/eco/points)", description = "such as `souls`.")
class PointPriceFactory(private val type: String) : PriceFactory {
    override fun getNames() = listOf(type)

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PricePoint(type, baseContext) { function.get(it) }

    private class PricePoint(
        private val type: String,
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = EcoCache.builder<UUID, Double>()
            .expireAfterAccess(Duration.ofMinutes(5))
            .build()

        override fun canAfford(player: Player, multiplier: Double): Boolean = player.points[type] >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            player.points.add(type, -getValue(player, multiplier))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            player.points.add(type, getValue(player, multiplier))
        }

        override fun getValue(player: Player, multiplier: Double): Double = function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers.put(player.uniqueId, multiplier)
        }

        override fun getIdentifier(): String = "libreforge:point_$type"
    }
}

private val initializedPoints = ConcurrentHashMap.newKeySet<String>()

/**
 * The points a profile holds, by type.
 *
 * A point type is registered as a price the first time it is read or changed.
 *
 * @param profile The profile holding the points.
 */
class PointsMap(
    private val profile: Profile
) {
    /**
     * Static members of [PointsMap].
     */
    companion object {
        private val keyCache = ConcurrentHashMap<String, PersistentDataKey<Double>>()

        private fun getKey(type: String): PersistentDataKey<Double> {
            return keyCache.computeIfAbsent(type) { element ->
                PersistentDataKey(
                    NamespacedKeyUtils.createEcoKey("points_${element.lowercase()}"),
                    PersistentDataKeyType.DOUBLE,
                    0.0
                )
            }
        }
    }

    private fun initializeIfNeeded(type: String) {
        if (!initializedPoints.add(type)) {
            return
        }

        Prices.registerPriceFactory(PointPriceFactory(type))
    }

    /**
     * Get the points of a type.
     *
     * @param key The point type.
     * @return The points.
     */
    operator fun get(key: String): Double {
        initializeIfNeeded(key)

        return profile.read(getKey(key))
    }

    /**
     * Add points of a type.
     *
     * @param key The point type.
     * @param amount The amount to add, negative to take.
     */
    fun add(key: String, amount: Double) {
        initializeIfNeeded(key)

        profile.add(getKey(key), amount)
    }

    /**
     * Set the points of a type.
     *
     * @param key The point type.
     * @param value The points.
     */
    operator fun set(key: String, value: Double) {
        initializeIfNeeded(key)

        profile.write(getKey(key), value)
    }

    override fun toString(): String {
        return initializedPoints.joinToString(", ") {
            "$it -> ${get(it)}"
        }
    }
}

private val pointsPattern = Pattern.compile("points_[a-zA-Z0-9_-]+")

private val globalPointsPattern = Pattern.compile("global_points_[a-zA-Z0-9_-]+")

/**
 * Create the `%points_<type>%` placeholder, showing a player's points of a type.
 *
 * @param plugin The plugin to register the placeholder for.
 * @return The placeholder.
 */
fun pointsPlaceholder(
    plugin: EcoPlugin
): PlayerDynamicPlaceholder {
    return PlayerDynamicPlaceholder(
        plugin,
        pointsPattern
    ) { args, player ->
        val type = args.removePrefix("points_")
        player.points[type].toNiceString()
    }
}

/**
 * Create the `%global_points_<type>%` placeholder, showing the server's points of a type.
 *
 * @param plugin The plugin to register the placeholder for.
 * @return The placeholder.
 */
fun globalPointsPlaceholder(
    plugin: EcoPlugin
): DynamicPlaceholder {
    return DynamicPlaceholder(
        plugin,
        globalPointsPattern
    ) { args ->
        val type = args.removePrefix("global_points_")
        globalPoints[type].toNiceString()
    }
}

/**
 * The points held by the server profile.
 */
val globalPoints: PointsMap
    get() = PointsMap(ServerProfile.load())
