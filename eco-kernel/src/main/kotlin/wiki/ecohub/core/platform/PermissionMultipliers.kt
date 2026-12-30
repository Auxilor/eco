package wiki.ecohub.core.platform

import org.bukkit.Bukkit
import org.bukkit.permissions.Permissible
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import wiki.ecohub.config.Config

/**
 * A multiplier a permission grants.
 *
 * @property permission The permission.
 * @property multiplier The multiplier.
 * @property priority Which multiplier wins when a player has several: the highest.
 */
data class PermissionMultiplier(
    val permission: String,
    val multiplier: Double,
    val priority: Int
)

/**
 * Multipliers granted by permissions, read from a list of config sections, each with a
 * `permission`, a `multiplier` and a `priority`.
 *
 * A player gets the multiplier of the highest priority permission they have, or 1 when they have
 * none or only ones with a negative priority. Each permission is registered when read, defaulting
 * to false, unless the server already knows it.
 *
 * @param sections Gives the config sections, read on each [reload].
 * @param description The description of a registered permission, given its multiplier.
 */
class PermissionMultipliers(
    private val sections: () -> List<Config>,
    private val description: (multiplier: Double) -> String
) {
    @Volatile
    private var multipliers = emptyList<PermissionMultiplier>()

    /**
     * Read the multipliers again and register their permissions.
     */
    fun reload() {
        multipliers = sections().map { config ->
            PermissionMultiplier(
                config.getString("permission"),
                config.getDouble("multiplier"),
                config.getInt("priority")
            )
        }

        val pluginManager = Bukkit.getServer().pluginManager

        for (multiplier in multipliers) {
            if (pluginManager.getPermission(multiplier.permission) == null) {
                pluginManager.registerPermission(
                    Permission(multiplier.permission, description(multiplier.multiplier), PermissionDefault.FALSE)
                )
            }
        }
    }

    /**
     * Get every multiplier.
     *
     * @return The multipliers.
     */
    fun values(): List<PermissionMultiplier> = multipliers

    /**
     * Get the multiplier [permissible] has.
     *
     * @param permissible The player.
     * @return The multiplier.
     */
    fun multiplierFor(permissible: Permissible): Double = pick(multipliers, permissible::hasPermission)

    /**
     * Static members of [PermissionMultipliers].
     */
    companion object {
        /**
         * The multiplier of the highest priority entry of [multipliers] that [hasPermission]
         * accepts, the later one on a tie, or 1 when there is none with a priority of 0 or more.
         *
         * @param multipliers The multipliers.
         * @param hasPermission If the player has a permission.
         * @return The multiplier.
         */
        fun pick(multipliers: List<PermissionMultiplier>, hasPermission: (String) -> Boolean): Double {
            var multiplier = 1.0
            var priority = 0

            for (entry in multipliers) {
                if (entry.priority >= priority && hasPermission(entry.permission)) {
                    multiplier = entry.multiplier
                    priority = entry.priority
                }
            }

            return multiplier
        }
    }
}
