package wiki.ecohub.config.section

import org.bukkit.configuration.file.YamlConfiguration
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.toString
import wiki.ecohub.core.stdlib.ListViewOfCollection
import wiki.ecohub.core.stdlib.constrainConfigTypes
import wiki.ecohub.core.stdlib.normalizeToConfig
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.StringUtils
import java.util.concurrent.ConcurrentHashMap

/**
 * The base in-memory [Config], backed by a thread-safe map of values.
 *
 * @param configType The config type.
 */
@Suppress("UNCHECKED_CAST")
open class EcoConfig(
    private val configType: ConfigType
) : Config {
    private val values = ConcurrentHashMap<String, Any?>()

    // Read and injected into from any region thread; getSubsection injects on read.
    @Transient
    private val injections = ConcurrentHashMap<String, InjectablePlaceholder>()

    @Transient
    @Volatile
    private var injectionHash = 0

    // Swapped whole from plugin lifecycle and reload; read from any region thread.
    @Transient
    @Volatile
    private var overrides: Config? = null

    /**
     * Replace every value and set the injected placeholders.
     *
     * @param values The new values, normalized to this config type.
     * @param injections The placeholders to inject.
     */
    fun init(values: Map<String, Any?>, injections: Map<String, InjectablePlaceholder>) {
        this.values.clear()
        this.values.putAll(values.normalizeToConfig(this.getType()))
        pushOverrides()

        this.addInjectablePlaceholder(injections.values)
    }

    /**
     * Set values read in place of this config's own, by path, such as the selected language's
     * text for this config. A value that is itself a section is not read as a value: the
     * sections below take the matching part of [overrides]. Overrides are only read, never
     * saved or written out, and they stay in place when the config is read again from its file.
     *
     * @param overrides The values to read first, or null for none.
     */
    fun setOverrides(overrides: Config?) {
        this.overrides = overrides
        pushOverrides()
    }

    private fun pushOverrides() {
        val overrides = this.overrides

        for ((key, value) in values) {
            if (value is EcoConfig) {
                value.setOverrides(overrides?.getSubsectionOrNull(key))
            }
        }
    }

    override fun toPlaintext(): String = configType.toString(this.values)

    override fun has(path: String): Boolean = get(path) != null

    override fun getKeys(deep: Boolean): List<String> {
        return if (deep) {
            recurseKeys(mutableSetOf(), "")
        } else {
            values.keys.toList()
        }
    }

    override fun recurseKeys(current: MutableSet<String>, root: String): List<String> {
        val list = mutableSetOf<String>()
        for (key in getKeys(false)) {
            list.add("$root$key")
            val found = get(key)
            if (found is Config) {
                list.addAll(found.recurseKeys(current, "$root$key."))
            }
        }

        return list.toList()
    }

    override fun get(path: String): Any? {
        val nearestPath = path.split(".")[0]

        if (path.contains(".")) {
            val remainingPath = path.removePrefix("${nearestPath}.")

            if (remainingPath.isEmpty()) {
                return null
            }

            val first = get(nearestPath)

            return if (first is Config) {
                first[remainingPath]
            } else {
                null
            }
        }

        val override = overrides?.get(nearestPath)
        if (override != null && override !is Config) {
            return override
        }

        return values[nearestPath]
    }

    /**
     * Creates a section if null, therefore it can be set.
     */
    override fun set(
        path: String,
        obj: Any?
    ) {
        val nearestPath = path.split(".")[0]

        if (path.contains(".")) {
            val remainingPath = path.removePrefix("${nearestPath}.")

            if (remainingPath.isEmpty()) {
                return
            }

            val section = getSubsection(nearestPath)
            section[remainingPath] = obj
            values[nearestPath] = section
            if (section is EcoConfig) {
                section.setOverrides(overrides?.getSubsectionOrNull(nearestPath))
            }
            return
        }

        if (obj == null) {
            values.remove(nearestPath)
        } else {
            val value = obj.constrainConfigTypes(getType())
            values[nearestPath] = value
            if (value is EcoConfig) {
                value.setOverrides(overrides?.getSubsectionOrNull(nearestPath))
            }
        }
    }

    override fun getSubsection(path: String): Config = getSubsectionOrNull(path) ?: EcoConfigSection(getType(), injections = injections)

    override fun getSubsectionOrNull(path: String): Config? = (get(path) as? Config)?.apply { this.addInjectablePlaceholder(injections.values) }

    override fun getSubsectionsOrNull(path: String): List<Config>? {
        return getList<Config>(path)
            ?.map { it.apply { this.addInjectablePlaceholder(injections.values) } }
    }

    override fun getType(): ConfigType = configType

    override fun getIntOrNull(path: String): Int? = (get(path) as? Number)?.toInt()

    override fun getIntsOrNull(path: String): List<Int>? = getList<Number>(path)?.map { it.toInt() }

    override fun getBoolOrNull(path: String): Boolean? = get(path) as? Boolean

    override fun getBoolsOrNull(path: String): List<Boolean>? = getList<Boolean>(path)?.toList()

    override fun getStringOrNull(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): String? {
        var string = when (val value = get(path)) {
            null -> return null
            is List<*> -> if (value.isEmpty()) "" else value.toString()
            else -> value.toString()
        }
        if (format && option == StringUtils.FormatOption.WITH_PLACEHOLDERS) {
            for (injection in getPlaceholderInjections()) {
                string = injection.tryTranslateQuickly(string, PlaceholderContext.EMPTY)
            }
        }
        return if (format) StringUtils.format(string, option) else string
    }

    override fun getStringsOrNull(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): List<String>? {
        val strings = getList<Any?>(path)?.mapTo(mutableListOf()) { it?.toString().orEmpty() } ?: return null
        if (getPlaceholderInjections().isNotEmpty() && format && option == StringUtils.FormatOption.WITH_PLACEHOLDERS) {
            strings.replaceAll { text ->
                var string = text
                for (injection in getPlaceholderInjections()) {
                    string = injection.tryTranslateQuickly(string, PlaceholderContext.EMPTY)
                }
                string
            }
        }
        return if (format) StringUtils.formatList(strings, option) else strings
    }

    override fun getDoubleOrNull(path: String): Double? = (get(path) as? Number)?.toDouble()

    override fun getDoublesOrNull(path: String): List<Double>? = getList<Number>(path)?.map { it.toDouble() }

    /**
     * Implementation notes:
     * - `if (previous != placeholder)`: Re-injecting the same placeholder (as every subsection read does) leaves the hash alone.
     */
    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) {
        synchronized(injections) {
            for (placeholder in placeholders) {
                val previous = injections.put(placeholder.getPatternString(), placeholder)

                if (previous != placeholder) {
                    injectionHash = injectionHash xor (previous?.hashCode() ?: 0) xor placeholder.hashCode()
                }
            }
        }
    }

    // Faster than .toList()
    override fun getPlaceholderInjections(): List<InjectablePlaceholder> = ListViewOfCollection(injections.values)

    override fun clearInjectedPlaceholders() {
        synchronized(injections) {
            injections.clear()
            injectionHash = 0
        }
    }

    override fun toMap(): MutableMap<String, Any?> = values.toMutableMap()

    override fun toBukkit(): YamlConfiguration {
        val bukkit = YamlConfiguration()

        for ((key, value) in plainMap(this.values)) {
            if (value is Map<*, *>) {
                bukkit.createSection(key, value)
            } else {
                bukkit[key] = value
            }
        }

        return bukkit
    }

    private inline fun <reified T> getList(path: String): List<T>? {
        val asIterable = get(path) as? Iterable<*> ?: return null
        val asList = asIterable.toList()

        if (asList.firstOrNull() !is T?) {
            return emptyList()
        }

        return asList as List<T>
    }

    override fun clone(): Config = EcoConfigSection(getType(), this.values.toMutableMap(), injections)

    override fun toString(): String = this.toPlaintext()

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is EcoConfig) {
            return false
        }

        return this.hashCode() == other.hashCode()
    }

    /**
     * Implementation notes:
     * - `val identityHash = System.identityHashCode(this)`: hashCode() has to compute extremely quickly, so we're using bitwise, because why not?
     *   Fucking filthy to use identityHashCode here, but it should be extremely fast
     */
    override fun hashCode(): Int {
        val identityHash = System.identityHashCode(this)
        return (identityHash shl 5) - (identityHash xor configType.hashCode()) + injectionHash
    }
}

private fun plainMap(values: Map<String, Any?>): Map<String, Any?> = values.mapValues { (_, value) -> plainValue(value) }

private fun plainValue(value: Any?): Any? = when (value) {
    is Config -> plainMap(value.toMap())
    is Iterable<*> -> value.map { plainValue(it) }
    else -> value
}
