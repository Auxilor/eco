package wiki.ecohub.ui.placeholder.type

import org.bukkit.OfflinePlayer
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.text.PatternUtils
import java.util.Objects
import java.util.function.Function
import java.util.regex.Pattern

/**
 * A placeholder that requires a player, who can be offline.
 *
 * If the context has no player at all, the placeholder resolves to null.
 *
 * The value for an online player is read on every request. The value for an offline player is kept
 * for a few seconds and then read again off the main thread, so reading saved data does not hold up
 * the server on every request. The function must therefore be safe to call from any thread, and must
 * not change player data.
 *
 * Create a new offline player placeholder.
 *
 * @param plugin     The plugin.
 * @param identifier The identifier.
 * @param function   The function to retrieve the value.
 */
class OfflinePlayerPlaceholder(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    identifier: String,
    /**
     * The function to retrieve the value of the placeholder for a player.
     */
    private val function: Function<OfflinePlayer, String?>
) : RegistrablePlaceholder {
    private val literalPattern: Pattern by lazy { PatternUtils.compileLiteral(identifier) }

    override fun getValue(
        args: String,
        context: PlaceholderContext
    ): String? {
        val online = context.player

        return if (online != null) function.apply(online) else context.offlinePlayer?.let { OfflineValues.get(plugin, it, function) }
    }

    override fun getPlugin(): EcoPlugin = this.plugin

    override fun getPattern(): Pattern = this.literalPattern

    override fun register(): OfflinePlayerPlaceholder = super.register() as OfflinePlayerPlaceholder

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is OfflinePlayerPlaceholder) {
            return false
        }
        return this.getPattern() == other.getPattern()
                && this.getPlugin() == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(this.getPattern(), this.getPlugin())
}
