package wiki.ecohub.ui.placeholder

import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.ExternalPlaceholderService
import wiki.ecohub.provider.PlaceholderProvider
import wiki.ecohub.ui.placeholder.PlaceholderManager.registerPlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderManager.translatePlaceholders
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Pattern

/**
 * Class to handle placeholders and placeholder providers.
 *
 * Holds every [Placeholder] registered by an [EcoPlugin], along with the
 * [PlaceholderProvider]s used to bridge eco's placeholders to external providers
 * such as PlaceholderAPI.
 */
object PlaceholderManager {
    /**
     * All registered placeholders.
     */
    private val REGISTERED_PLACEHOLDERS: MutableMap<EcoPlugin, MutableMap<String, Placeholder>> = ConcurrentHashMap()

    /**
     * Cached immutable snapshots of registered placeholders per plugin.
     */
    private val PLACEHOLDER_SNAPSHOT_CACHE = ConcurrentHashMap<EcoPlugin, Collection<Placeholder>>()

    /**
     * The default PlaceholderAPI pattern; brought in for compatibility.
     */
    private val PATTERN = Pattern.compile("%([^% ]+)%")

    /**
     * An empty [PlaceholderInjectable] that discards all injections and never
     * returns any of its own.
     */
    @JvmField
    val EMPTY_INJECTABLE: PlaceholderInjectable = object : PlaceholderInjectable {
        override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) = Unit

        override fun clearInjectedPlaceholders() = Unit

        override fun getPlaceholderInjections(): List<InjectablePlaceholder> = Collections.emptyList()
    }

    /**
     * Register a placeholder.
     *
     * @param placeholder The placeholder to register. Must be a [RegistrablePlaceholder].
     * @throws IllegalArgumentException If the placeholder is not a [RegistrablePlaceholder].
     */
    @Deprecated("Use registerPlaceholder(RegistrablePlaceholder) instead.")
    @JvmStatic
    fun registerPlaceholder(placeholder: Placeholder) {
        require(placeholder is RegistrablePlaceholder) { "Placeholder must be RegistrablePlaceholder!" }

        registerPlaceholder(placeholder)
    }

    /**
     * Register a placeholder.
     *
     * The placeholder is stored against [RegistrablePlaceholder.getPlugin], keyed by its
     * pattern, so registering a second placeholder with the same pattern replaces the first.
     *
     * @param placeholder The placeholder to register.
     */
    @JvmStatic
    fun registerPlaceholder(placeholder: RegistrablePlaceholder) {
        val pluginPlaceholders = REGISTERED_PLACEHOLDERS.computeIfAbsent(placeholder.getPlugin()) {
            Collections.synchronizedMap(LinkedHashMap())
        }
        pluginPlaceholders[placeholder.getPattern().pattern()] = placeholder
        PLACEHOLDER_SNAPSHOT_CACHE.remove(placeholder.getPlugin())
    }

    /**
     * Unregister a placeholder.
     *
     * Does nothing if a different placeholder has since been registered with the same pattern.
     *
     * @param placeholder The placeholder to unregister.
     */
    @JvmStatic
    fun unregisterPlaceholder(placeholder: RegistrablePlaceholder) {
        val pluginPlaceholders = REGISTERED_PLACEHOLDERS[placeholder.getPlugin()] ?: return

        val key = placeholder.getPattern().pattern()
        synchronized(pluginPlaceholders) {
            if (pluginPlaceholders[key] !== placeholder) {
                return
            }
            pluginPlaceholders.remove(key)
        }
        PLACEHOLDER_SNAPSHOT_CACHE.remove(placeholder.getPlugin())
    }

    /**
     * Get the result of a placeholder with respect to a player.
     *
     * @param player     The player to get the result from.
     * @param identifier The placeholder args.
     * @param plugin     The plugin that owns the placeholder.
     * @return The value of the placeholder, or an empty string if it could not be resolved.
     */
    @JvmStatic
    fun getResult(
        player: Player?,
        identifier: String,
        plugin: EcoPlugin?
    ): String {
        return getResult(
            plugin,
            identifier,
            PlaceholderContext(player)
        ).orEmpty()
    }

    /**
     * Get the result of a placeholder given a plugin and arguments.
     *
     * @param plugin  The plugin for the placeholder, or null if the placeholder is not owned
     *                by a specific plugin.
     * @param args    The arguments.
     * @param context The context.
     * @return The value of the placeholder, or null if it could not be resolved.
     */
    @JvmStatic
    fun getResult(
        plugin: EcoPlugin?,
        args: String,
        context: PlaceholderContext
    ): String? = Eco.get().getPlaceholderValue(plugin, args, context)

    /**
     * Translate all placeholders with respect to a player.
     *
     * @param text   The text that may contain placeholders to translate.
     * @param player The player to translate the placeholders with respect to.
     * @return The text, translated.
     */
    @Deprecated("Use translatePlaceholders(String, PlaceholderContext) instead.")
    @JvmStatic
    @Suppress("DEPRECATION")
    fun translatePlaceholders(
        text: String,
        player: Player?
    ): String = translatePlaceholders(text, player, EMPTY_INJECTABLE)

    /**
     * Translate all placeholders with respect to a player.
     *
     * @param text    The text that may contain placeholders to translate.
     * @param player  The player to translate the placeholders with respect to.
     * @param context The injectable context to take additional placeholders from.
     * @return The text, translated.
     */
    @Deprecated("Use translatePlaceholders(String, PlaceholderContext) instead.")
    @JvmStatic
    fun translatePlaceholders(
        text: String,
        player: Player?,
        context: PlaceholderInjectable
    ): String {
        return translatePlaceholders(
            text,
            PlaceholderContext(
                player,
                null,
                context,
                ArrayList()
            )
        )
    }

    /**
     * Translate all placeholders with respect to a player.
     *
     * @param text              The text that may contain placeholders to translate.
     * @param player            The player to translate the placeholders with respect to.
     * @param context           The injectable context to take additional placeholders from.
     * @param additionalPlayers Additional players to translate placeholders for.
     * @return The text, translated.
     */
    @Deprecated("Use translatePlaceholders(String, PlaceholderContext) instead.")
    @JvmStatic
    fun translatePlaceholders(
        text: String,
        player: Player?,
        context: PlaceholderInjectable,
        additionalPlayers: Collection<AdditionalPlayer>
    ): String {
        return translatePlaceholders(
            text,
            PlaceholderContext(
                player,
                null,
                context,
                additionalPlayers
            )
        )
    }

    /**
     * Translate all placeholders without a placeholder context.
     *
     * @param text The text that may contain placeholders to translate.
     * @return The text, translated.
     */
    @JvmStatic
    fun translatePlaceholders(text: String): String = Eco.get().translatePlaceholders(text, PlaceholderContext.EMPTY)

    /**
     * Translate all placeholders in a translation context.
     *
     * @param text    The text that may contain placeholders to translate.
     * @param context The translation context.
     * @return The text, translated.
     */
    @JvmStatic
    fun translatePlaceholders(
        text: String,
        context: PlaceholderContext
    ): String = Eco.get().translatePlaceholders(text, context)

    /**
     * Find all placeholders in a given text.
     *
     * Matches the standard PlaceholderAPI `%placeholder%` pattern, and additionally asks
     * every registered [PlaceholderProvider] for the placeholders it recognises.
     *
     * @param text The text.
     * @return The distinct placeholders found, including their surrounding delimiters,
     *         in no particular order.
     */
    @JvmStatic
    fun findPlaceholdersIn(text: String): List<String> {
        val found = HashSet<String>()

        val matcher = PATTERN.matcher(text)
        while (matcher.find()) {
            found.add(matcher.group())
        }

        found.addAll(ExternalPlaceholderService.findPlaceholdersIn(text))

        return ArrayList(found)
    }

    /**
     * Get all registered placeholders for a plugin.
     *
     * @param plugin The plugin.
     * @return An immutable collection of the plugin's placeholders, empty if it has none.
     */
    @JvmStatic
    fun getRegisteredPlaceholders(plugin: EcoPlugin): Collection<Placeholder> {
        return PLACEHOLDER_SNAPSHOT_CACHE.computeIfAbsent(plugin) { p ->
            val pluginPlaceholders = REGISTERED_PLACEHOLDERS[p]

            if (pluginPlaceholders == null) {
                Collections.emptyList()
            } else {
                synchronized(pluginPlaceholders) { Collections.unmodifiableList(ArrayList(pluginPlaceholders.values)) }
            }
        }
    }

    /**
     * Look up a registered placeholder by direct map key, then fall back to regex scan.
     *
     * The fallback scan only considers placeholders whose pattern was not compiled with
     * [Pattern.LITERAL], since a literal pattern can only ever be matched by the
     * direct key lookup.
     *
     * @param plugin The plugin.
     * @param args   The placeholder args to match.
     * @return The matching placeholder, or null if the plugin has no placeholder matching the args.
     */
    @JvmStatic
    fun getRegisteredPlaceholder(
        plugin: EcoPlugin,
        args: String
    ): Placeholder? {
        val pluginPlaceholders = REGISTERED_PLACEHOLDERS[plugin] ?: return null

        val direct = pluginPlaceholders[args]
        if (direct != null) {
            return direct
        }

        synchronized(pluginPlaceholders) {
            for (placeholder in pluginPlaceholders.values) {
                val pattern = placeholder.getPattern()
                if (pattern.flags() and Pattern.LITERAL == 0 && pattern.matcher(args).matches()) {
                    return placeholder
                }
            }
        }

        return null
    }
}
