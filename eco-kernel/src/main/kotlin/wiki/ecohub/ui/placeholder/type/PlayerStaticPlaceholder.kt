package wiki.ecohub.ui.placeholder.type

import org.bukkit.entity.Player
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.PatternUtils
import wiki.ecohub.ui.text.StringUtils
import java.util.Objects
import java.util.function.Function
import java.util.regex.Pattern

/**
 * A placeholder that requires a player, which cannot be registered and exists purely in injection.
 *
 * If the context has no player, the placeholder resolves to null.
 *
 * Create a new player static placeholder.
 *
 * @param identifier The identifier.
 * @param function   The function to retrieve the value.
 */
class PlayerStaticPlaceholder(
    identifier: String,
    /**
     * The function to retrieve the value of the placeholder for a player.
     */
    private val function: Function<Player, String?>
) : InjectablePlaceholder {
    /**
     * The identifier, wrapped in percent signs, e.g. "%identifier%".
     */
    private val identifier: String = "%$identifier%"

    /**
     * The raw identifier, used to lazily compile the pattern.
     */
    private val rawIdentifier: String = identifier

    /**
     * The placeholder pattern, lazily initialized from the raw identifier.
     */
    @Volatile
    private var pattern: Pattern? = null

    @Suppress("DEPRECATION")
    override fun getValue(
        args: String,
        context: PlaceholderContext
    ): String? {
        val player = context.player ?: return null

        return this.getValue(player)
    }

    /**
     * Get the value of the placeholder for a given player.
     *
     * @param player The player.
     * @return The value, or an empty string if the function returned null.
     */
    @Deprecated("Use getValue(String, PlaceholderContext) instead.")
    fun getValue(player: Player): String = function.apply(player).orEmpty()

    override fun tryTranslateQuickly(
        text: String,
        context: PlaceholderContext
    ): String {
        return StringUtils.replaceQuickly(
            input = text,
            target = this.identifier,
            replacement = this.getValue(identifier, context).orEmpty()
        )
    }

    override fun getPattern(): Pattern {
        this.pattern?.let { return it }

        return synchronized(this) {
            this.pattern ?: PatternUtils.compileLiteral(this.rawIdentifier).also { this.pattern = it }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is PlayerStaticPlaceholder) {
            return false
        }
        return this.getPattern() == other.getPattern()
    }

    override fun hashCode(): Int = Objects.hash(this.getPattern())
}
