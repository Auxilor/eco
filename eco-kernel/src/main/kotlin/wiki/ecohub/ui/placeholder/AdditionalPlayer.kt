package wiki.ecohub.ui.placeholder

import org.bukkit.entity.Player

/**
 * An additional player with an identifier to parse placeholders for the player.
 *
 * Create a new additional player.
 *
 * @property player     The player.
 * @property identifier The identifier.
 */
open class AdditionalPlayer(
    /**
     * The player.
     */
    val player: Player,

    /**
     * The identifier.
     */
    val identifier: String
)
