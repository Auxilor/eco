package wiki.ecohub.core.command

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.PlayerToggle

/**
 * Add a players-only subcommand that flips [toggle] for the player running it, replying with the
 * lang.yml message [enabledKey] or [disabledKey] for its new state.
 *
 * @param name The subcommand's name.
 * @param permission The permission.
 * @param toggle The setting.
 * @param enabledKey The lang.yml key sent once it is on.
 * @param disabledKey The lang.yml key sent once it is off.
 * @param available If the setting can be changed at all; the lang.yml message [unavailableKey] is
 * sent when it cannot.
 * @param unavailableKey The lang.yml key sent when it is not [available].
 * @param then Run after replying, with the new state.
 */
fun CommandBuilder<CommandSender>.toggleSubcommand(
    name: String,
    permission: String,
    toggle: PlayerToggle,
    enabledKey: String,
    disabledKey: String,
    available: () -> Boolean = { true },
    unavailableKey: String = "invalid-command",
    then: CommandContext<Player>.(enabled: Boolean) -> Unit = {}
) {
    playerSubcommand(name = name, permission = permission) {
        executes {
            if (!available()) {
                fail(unavailableKey)
            }

            val enabled = toggle.toggle(sender)
            reply(if (enabled) enabledKey else disabledKey)
            then(enabled)
        }
    }
}
