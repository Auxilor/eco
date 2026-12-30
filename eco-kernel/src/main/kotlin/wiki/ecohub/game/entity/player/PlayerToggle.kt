package wiki.ecohub.game.entity.player

import org.bukkit.OfflinePlayer
import wiki.ecohub.data.PersistentDataKey

/**
 * A per-player on/off setting saved in the player's profile, such as seeing a boss bar or hearing
 * a sound.
 *
 * @param read If the setting is on for a player.
 * @param write Turns the setting on or off for a player.
 */
class PlayerToggle(
    private val read: (OfflinePlayer) -> Boolean,
    private val write: (OfflinePlayer, Boolean) -> Unit
) {
    /**
     * A setting saved under a boolean [key].
     *
     * @param key The key.
     */
    constructor(key: PersistentDataKey<Boolean>) : this(
        read = { it.profile.read(key) },
        write = { player, enabled -> player.profile.write(key, enabled) }
    )

    /**
     * If the setting is on for [player].
     *
     * @param player The player.
     * @return If it is on.
     */
    fun isEnabled(player: OfflinePlayer): Boolean = read(player)

    /**
     * Turn the setting on or off for [player].
     *
     * @param player The player.
     * @param enabled If it is on.
     */
    fun set(player: OfflinePlayer, enabled: Boolean) {
        write(player, enabled)
    }

    /**
     * Flip the setting for [player].
     *
     * @param player The player.
     * @return If it is now on.
     */
    fun toggle(player: OfflinePlayer): Boolean {
        val enabled = !isEnabled(player)
        set(player, enabled)
        return enabled
    }
}
