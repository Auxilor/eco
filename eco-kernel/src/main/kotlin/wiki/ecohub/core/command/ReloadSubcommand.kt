package wiki.ecohub.core.command

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.stdlib.toNiceString

/**
 * Add a `reload` subcommand that reloads the plugin and replies with the lang.yml message [key].
 *
 * Reloading rebuilds shared registries, so it runs on the global region. The reply's `%time%` is
 * how long the reload took, and each of [counts] fills its placeholder with a value read after
 * the reload, such as how many items are now loaded.
 *
 * @param permission The permission.
 * @param counts Placeholders, without percent signs, to the values read after reloading.
 * @param key The lang.yml key of the reply.
 * @param then Run after replying.
 */
fun CommandBuilder<CommandSender>.reloadSubcommand(
    permission: String,
    vararg counts: Pair<String, () -> Any>,
    key: String = "reloaded",
    then: CommandContext<CommandSender>.() -> Unit = {}
) {
    subcommand(name = "reload", permission = permission) {
        executes {
            Bukkit.getServer().runGlobal(plugin) {
                val time = plugin.reloadWithTime().toNiceString()
                val values = counts.map { (placeholder, value) -> placeholder to value().toNiceString() }

                sendWithoutPlaceholders(key, listOf("time" to time) + values)
                then()
            }
        }
    }
}
