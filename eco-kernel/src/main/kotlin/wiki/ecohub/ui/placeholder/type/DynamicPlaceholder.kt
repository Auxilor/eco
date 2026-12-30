package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import java.util.Objects
import java.util.function.Function
import java.util.regex.Pattern

/**
 * A placeholder that does not require a player, matched against a regex pattern.
 *
 * The text matched by the pattern is passed to the function as the arguments.
 *
 * Create a new dynamic placeholder that advertises itself as something other than its regex.
 *
 * @param plugin         The plugin.
 * @param pattern        The pattern.
 * @param displayPattern The pattern as shown to users, e.g. `mining_top_<N>_name`.
 * @param function       The function to retrieve the value.
 */
class DynamicPlaceholder(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    /**
     * The placeholder pattern.
     */
    private val pattern: Pattern,
    /**
     * The pattern in the form shown to users, or null to show the regex itself.
     */
    private val displayPattern: String?,
    /**
     * The function to retrieve the value of the placeholder from its arguments.
     */
    private val function: Function<String, String?>
) : RegistrablePlaceholder {
    /**
     * Create a new dynamic placeholder.
     *
     * @param plugin   The plugin.
     * @param pattern  The pattern.
     * @param function The function to retrieve the value.
     */
    constructor(
        plugin: EcoPlugin,
        pattern: Pattern,
        function: Function<String, String?>
    ) : this(plugin, pattern, null, function)

    override fun getValue(
        args: String,
        context: PlaceholderContext
    ): String? = function.apply(args)

    /**
     * Get the value of the placeholder.
     *
     * @param args The args.
     * @return The value, or an empty string if the function returned null.
     */
    @Deprecated("Use getValue(String, PlaceholderContext) instead.")
    fun getValue(args: String): String = function.apply(args).orEmpty()

    override fun getPlugin(): EcoPlugin = this.plugin

    override fun getPattern(): Pattern = this.pattern

    override fun getDisplayPattern(): String = this.displayPattern ?: super.getDisplayPattern()

    override fun register(): DynamicPlaceholder = super.register() as DynamicPlaceholder

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is DynamicPlaceholder) {
            return false
        }

        return this.getPattern() == other.getPattern()
                && this.getPlugin() == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(this.getPattern(), this.getPlugin())
}
