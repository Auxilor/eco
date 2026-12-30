package wiki.ecohub.ui.placeholder.type

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import java.util.Objects
import java.util.function.BiFunction
import java.util.regex.Pattern

/**
 * A placeholder that requires a player, matched against a regex pattern.
 *
 * The text matched by the pattern is passed to the function as the arguments. If the context has no player, the
 * placeholder resolves to null.
 *
 * Create a new player dynamic placeholder.
 *
 * @param plugin   The plugin.
 * @param pattern  The pattern.
 * @param function The function to retrieve the value.
 */
class PlayerDynamicPlaceholder(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    /**
     * The placeholder pattern.
     */
    private val pattern: Pattern,
    /**
     * The function to retrieve the value of the placeholder from its arguments and a player.
     */
    private val function: BiFunction<String, Player, String?>
) : RegistrablePlaceholder {
    override fun getValue(
        args: String,
        context: PlaceholderContext
    ): String? {
        val player = context.player ?: return null

        return function.apply(args, player)
    }

    /**
     * Get the value of the placeholder for a given player.
     *
     * @param args   The args.
     * @param player The player.
     * @return The value, or an empty string if the function returned null.
     */
    @Deprecated("Use getValue(String, PlaceholderContext) instead.")
    fun getValue(
        args: String,
        player: Player
    ): String = function.apply(args, player).orEmpty()

    override fun getPlugin(): EcoPlugin = this.plugin

    override fun getPattern(): Pattern = this.pattern

    override fun register(): PlayerDynamicPlaceholder = super.register() as PlayerDynamicPlaceholder

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is PlayerDynamicPlaceholder) {
            return false
        }

        return this.getPattern() == other.getPattern()
                && this.getPlugin() == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(this.getPattern(), this.getPlugin())
}
