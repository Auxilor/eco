package wiki.ecohub.ui.placeholder.type

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.text.PatternUtils
import java.util.Objects
import java.util.function.Function
import java.util.regex.Pattern

/**
 * A placeholder that requires a player.
 *
 * If the context has no player, the placeholder resolves to null.
 *
 * Create a new player placeholder.
 *
 * @param plugin     The plugin.
 * @param identifier The identifier.
 * @param function   The function to retrieve the value.
 */
class PlayerPlaceholder(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    identifier: String,
    /**
     * The function to retrieve the value of the placeholder for a player.
     */
    private val function: Function<Player, String?>
) : RegistrablePlaceholder {
    /**
     * The raw identifier, used to lazily compile the pattern.
     */
    private val rawIdentifier: String = identifier

    /**
     * The placeholder pattern, lazily initialized from the raw identifier.
     */
    @Volatile
    private var pattern: Pattern? = null

    override fun getValue(
        args: String,
        context: PlaceholderContext
    ): String? {
        val player = context.player ?: return null

        return function.apply(player)
    }

    /**
     * Get the value of the placeholder for a given player.
     *
     * @param player The player.
     * @return The value, or an empty string if the function returned null.
     */
    @Deprecated("Use getValue(String, PlaceholderContext) instead.")
    fun getValue(player: Player): String = function.apply(player).orEmpty()

    override fun getPlugin(): EcoPlugin = this.plugin

    override fun getPattern(): Pattern {
        this.pattern?.let { return it }

        return synchronized(this) {
            this.pattern ?: PatternUtils.compileLiteral(this.rawIdentifier).also { this.pattern = it }
        }
    }

    override fun register(): PlayerPlaceholder = super.register() as PlayerPlaceholder

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is PlayerPlaceholder) {
            return false
        }
        return this.getPattern() == other.getPattern()
                && this.getPlugin() == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(this.getPattern(), this.getPlugin())
}
