package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.text.PatternUtils
import java.util.Objects
import java.util.function.Supplier
import java.util.regex.Pattern

/**
 * A placeholder that does not require a player.
 *
 * Create a new playerless placeholder.
 *
 * @param plugin     The plugin.
 * @param identifier The identifier.
 * @param function   The function to retrieve the value.
 */
class PlayerlessPlaceholder(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    identifier: String,
    /**
     * The function to retrieve the value of the placeholder.
     */
    private val function: Supplier<String?>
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
    ): String? = function.get()

    /**
     * Get the value of the placeholder.
     *
     * @return The value, or an empty string if the supplier returned null.
     */
    @Deprecated("Use getValue(String, PlaceholderContext) instead.")
    fun getValue(): String = this.function.get().orEmpty()

    override fun getPlugin(): EcoPlugin = this.plugin

    override fun getPattern(): Pattern {
        this.pattern?.let { return it }

        return synchronized(this) {
            this.pattern ?: PatternUtils.compileLiteral(this.rawIdentifier).also { this.pattern = it }
        }
    }

    override fun register(): PlayerlessPlaceholder = super.register() as PlayerlessPlaceholder

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is PlayerlessPlaceholder) {
            return false
        }
        return this.getPattern() == other.getPattern()
                && this.getPlugin() == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(this.getPattern(), this.getPlugin())
}
