package wiki.ecohub.core.platform

import net.kyori.adventure.audience.Audience
import org.bukkit.command.CommandSender
import wiki.ecohub.game.entity.player.PlayerUtils

/**
 * Get this command sender as an Adventure audience.
 *
 * @return The audience, or an empty audience if no audience is available for the sender.
 * @see PlayerUtils.getAudience
 */
fun CommandSender.asAudience(): Audience =
    PlayerUtils.getAudience(this)
