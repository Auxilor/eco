package wiki.ecohub.config.section

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.text.StringUtils

/**
 * Configs from eco have an internal implementation,
 * which is the handle.
 *
 * This class handles them.
 *
 * Create a config wrapper.
 *
 * @param T The type of the handle.
 * @param handle The config that is being wrapped.
 */
open class ConfigWrapper<T : Config> protected constructor(
    /**
     * Configs from eco have an internal implementation,
     * which is the handle.
     *
     * The handle should only ever be used if you want to
     * do something *interesting* config-wise with some
     * internals.
     *
     * In general use, though, the handle isn't necessary.
     */
    private val handle: T
) : Config {
    override fun toPlaintext(): String = handle.toPlaintext()

    override fun has(path: String): Boolean = handle.has(path)

    override fun getKeys(deep: Boolean): List<String> = handle.getKeys(deep)

    override fun recurseKeys(
        found: MutableSet<String>,
        root: String
    ): List<String> = handle.recurseKeys(found, root)

    override fun get(path: String): Any? = handle[path]

    override fun set(
        path: String,
        obj: Any?
    ) {
        handle[path] = obj
    }

    override fun getSubsectionOrNull(path: String): Config? = handle.getSubsectionOrNull(path)

    override fun getIntOrNull(path: String): Int? = handle.getIntOrNull(path)

    override fun getIntsOrNull(path: String): List<Int>? = handle.getIntsOrNull(path)

    override fun getBoolOrNull(path: String): Boolean? = handle.getBoolOrNull(path)

    override fun getBoolsOrNull(path: String): List<Boolean>? = handle.getBoolsOrNull(path)

    override fun getStringOrNull(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): String? = handle.getStringOrNull(path, format, option)

    override fun getStringsOrNull(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): List<String>? = handle.getStringsOrNull(path, format, option)

    override fun getDoubleOrNull(path: String): Double? = handle.getDoubleOrNull(path)

    override fun getDoublesOrNull(path: String): List<Double>? = handle.getDoublesOrNull(path)

    override fun getSubsectionsOrNull(path: String): List<@JvmWildcard Config>? = handle.getSubsectionsOrNull(path)

    override fun clone(): Config = handle.clone()

    override fun getType(): ConfigType = handle.getType()

    override fun addInjectablePlaceholder(placeholders: Iterable<@JvmSuppressWildcards InjectablePlaceholder>) {
        handle.addInjectablePlaceholder(placeholders)
    }

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> = handle.getPlaceholderInjections()

    override fun clearInjectedPlaceholders() {
        handle.clearInjectedPlaceholders()
    }

    override fun toMap(): Map<String, Any?> = this.handle.toMap()

    /**
     * Get the handle.
     *
     * @return The handle.
     */
    open fun getHandle(): T = this.handle
}
