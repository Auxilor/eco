package wiki.ecohub.config.section

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.InjectionScope
import wiki.ecohub.rules.holder.getProvider
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.placeholder.AdditionalPlayer
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder
import wiki.ecohub.ui.text.StringUtils
import java.util.concurrent.ConcurrentHashMap

private class SeparatorAmbivalentConfig(
    val config: Config,
    private val boundScope: InjectionScope? = null
) : Config {
    private val resolvedPaths = ConcurrentHashMap<String, String>()

    private val scope: InjectionScope?
        get() = boundScope ?: InjectionScope.current()

    private fun wrap(child: Config): Config {
        scope?.inherit(config, child)
        return SeparatorAmbivalentConfig(child, boundScope)
    }

    private inline fun <reified T> preprocess(path: String, getter: (String) -> T): T? = preprocess(path, getter, { it == null }, null)

    private inline fun <reified T> preprocess(
        path: String,
        getter: (String) -> T,
        invalidator: (T) -> Boolean,
        invalid: T?
    ): T? {
        resolvedPaths[path]?.let { resolved ->
            val result = getter(resolved)
            if (!invalidator(result)) return result
        }

        val lower = path.lowercase()
        val hyphen = lower.replace(oldChar = '_', newChar = '-')
        val underscore = lower.replace(oldChar = '-', newChar = '_')

        val unspaced = lower.replace(oldValue = "-", newValue = "").replace(oldValue = "_", newValue = "")

        for (candidate in listOf(hyphen, underscore, unspaced, toCamelCase(underscore))) {
            val value = getter(candidate)

            if (!invalidator(value)) {
                resolvedPaths[path] = candidate
                return value
            }
        }

        return invalid
    }

    override fun clone(): Config = config.clone().separatorAmbivalent()

    override fun toPlaintext(): String = config.toPlaintext()

    override fun has(path: String): Boolean = preprocess(path, { config.has(it) }, { !it }, false) == true

    override fun getKeys(deep: Boolean): List<String> = config.getKeys(deep)

    override fun get(path: String): Any? = preprocess(path) { config[it] }

    override fun set(path: String, obj: Any?) = config.set(path, obj)

    override fun getSubsectionOrNull(path: String): Config? = preprocess(path) {
        config.getSubsectionOrNull(it)?.let { child -> wrap(child) }
    }

    override fun getIntOrNull(path: String): Int? = preprocess(path) { config.getIntOrNull(it) }

    override fun getIntsOrNull(path: String): List<Int>? = preprocess(path) { config.getIntsOrNull(it) }

    override fun getBoolOrNull(path: String): Boolean? = preprocess(path) { config.getBoolOrNull(it) }

    override fun getBoolsOrNull(path: String): List<Boolean>? = preprocess(path) { config.getBoolsOrNull(it) }

    override fun getStringOrNull(path: String, format: Boolean, option: StringUtils.FormatOption): String? =
        preprocess(path) { config.getStringOrNull(it, format, option) }

    override fun getStringsOrNull(
        path: String, format: Boolean, option: StringUtils.FormatOption
    ): List<String>? = preprocess(path) { config.getStringsOrNull(it, format, option) }

    override fun getDoubleOrNull(path: String): Double? = preprocess(path) { config.getDoubleOrNull(it) }

    override fun getDoublesOrNull(path: String): List<Double>? = preprocess(path) { config.getDoublesOrNull(it) }

    override fun getSubsectionsOrNull(path: String): List<Config>? =
        preprocess(path) { config.getSubsectionsOrNull(it)?.map { cfg -> wrap(cfg) } }

    override fun getType(): ConfigType = config.getType()

    // Adding them all, because I'm lazy
    override fun injectPlaceholders(vararg placeholders: InjectablePlaceholder) =
        addInjectablePlaceholder(placeholders.toMutableList())

    override fun injectPlaceholders(vararg placeholders: StaticPlaceholder) =
        addInjectablePlaceholder(placeholders.toMutableList<InjectablePlaceholder>())

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) {
        val scope = scope

        if (scope != null) {
            scope.inject(config, placeholders)
        } else {
            config.addInjectablePlaceholder(placeholders)
        }
    }

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> {
        val base = config.getPlaceholderInjections()
        return scope?.merge(config, base) ?: base
    }

    override fun clearInjectedPlaceholders() =
        config.clearInjectedPlaceholders()

    override fun equals(other: Any?) =
        config == other

    override fun hashCode() =
        config.hashCode()

    private fun toCamelCase(string: String): String {
        return buildString(string.length) {
            var capitalizeNext = false
            for (char in string) {
                if (char == '_') {
                    capitalizeNext = true
                } else if (capitalizeNext) {
                    append(char.uppercaseChar())
                    capitalizeNext = false
                } else {
                    append(char)
                }
            }
        }
    }
}

/**
 * Wrap this config so that keys match whatever the separator.
 *
 * A read of `some-key` also tries `some_key`, `somekey` and `someKey`, and remembers the spelling that matched.
 *
 * @return The wrapped config, or this config if it is already wrapped.
 */
fun Config.separatorAmbivalent(): Config =
    this as? SeparatorAmbivalentConfig ?: SeparatorAmbivalentConfig(this)

/**
 * [config] as seen by [scope], whichever thread reads it, for configs that outlive the call
 * that injected into them (such as one captured by a delayed task).
 */
private fun boundTo(config: Config, scope: InjectionScope): Config =
    SeparatorAmbivalentConfig((config as? SeparatorAmbivalentConfig)?.config ?: config, scope)

/**
 * This config bound to the call running on this thread, or itself outside of one.
 */
internal fun Config.inCurrentScope(): Config =
    InjectionScope.current()?.let { boundTo(this, it) } ?: this

/**
 * Build a placeholder context from this config and trigger data.
 *
 * The victim is added as the `victim` additional player if it is a player.
 *
 * @param data The trigger data, or null for none.
 * @return The placeholder context.
 */
fun Config.toPlaceholderContext(data: TriggerData? = null): PlaceholderContext {
    val additionalPlayers = if (data?.victim is Player) {
        listOf(AdditionalPlayer(data.victim, "victim"))
    } else {
        emptyList()
    }

    return PlaceholderContext(
        data?.originalPlayer,
        data?.run { holder.getProvider() } ?: data?.item,
        this,
        additionalPlayers
    )
}

/**
 * Get the strings at a plural key, followed by the value at a singular key.
 *
 * @param pluralPath The key holding a list.
 * @param singularPath The key holding a single string or a list.
 * @return The combined strings.
 */
fun Config.getStrings(pluralPath: String, singularPath: String): List<String> =
    this.getStrings(pluralPath) + (this.getStringsOrNull(singularPath) ?: listOf(this.getString(singularPath)))

/**
 * Get the formatted strings at a plural key, followed by the value at a singular key.
 *
 * @param pluralPath The key holding a list.
 * @param singularPath The key holding a single string or a list.
 * @param data The trigger data for placeholders, or null for none.
 * @return The combined formatted strings.
 */
fun Config.getFormattedStrings(
    pluralPath: String,
    singularPath: String,
    data: TriggerData? = null
) = this.getFormattedStrings(pluralPath, data) + if (this.getStringsOrNull(singularPath) != null) {
    this.getFormattedStrings(singularPath, data)
} else {
    listOf(this.getFormattedString(singularPath, data))
}

/**
 * Evaluate the expression at a key as an int, with trigger placeholders.
 *
 * @param path The key.
 * @param data The trigger data, or null for none.
 * @return The result, truncated to an int.
 */
fun Config.getIntFromExpression(path: String, data: TriggerData?) = NumberUtils.evaluateExpression(
    this.getString(path), this.toPlaceholderContext(data)
).toInt()

/**
 * Evaluate the expression at a key as a double, with trigger placeholders.
 *
 * @param path The key.
 * @param data The trigger data, or null for none.
 * @return The result.
 */
fun Config.getDoubleFromExpression(path: String, data: TriggerData?) = NumberUtils.evaluateExpression(
    this.getString(path), this.toPlaceholderContext(data)
)

/**
 * Get a formatted string, with trigger placeholders.
 *
 * @param path The key.
 * @param data The trigger data, or null for none.
 * @return The formatted string.
 */
fun Config.getFormattedString(path: String, data: TriggerData?) =
    this.getFormattedString(path, this.toPlaceholderContext(data))

/**
 * Get formatted strings, with trigger placeholders.
 *
 * @param path The key.
 * @param data The trigger data, or null for none.
 * @return The formatted strings.
 */
fun Config.getFormattedStrings(path: String, data: TriggerData?) =
    this.getFormattedStrings(path, this.toPlaceholderContext(data))

/**
 * Read a value only if the key is present.
 *
 * @param T The type of the value.
 * @param path The key.
 * @param getter Reads the value.
 * @return The value, or null if the key is absent.
 */
inline fun <reified T : Any> Config.getOrNull(path: String, getter: Config.(String) -> T) =
    this.getOrElse(path, null, getter)

/**
 * Read a value, or a default if the key is absent.
 *
 * @param T The type of the value.
 * @param path The key.
 * @param default The value to use if the key is absent.
 * @param getter Reads the value.
 * @return The value, or [default].
 */
inline fun <reified T> Config.getOrElse(path: String, default: T, getter: Config.(String) -> T) =
    if (this.has(path)) this.getter(path) else default
