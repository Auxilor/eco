package wiki.ecohub.core.plugin

import org.jetbrains.annotations.ApiStatus
import wiki.ecohub.core.Version
import java.util.concurrent.ConcurrentHashMap

/**
 * Plugin props are the arguments related to the plugin that are required on start-up.
 *
 * This class is complex in how it works intentionally. This is done so that fields can be
 * added to the props without breaking API backwards compatibility. Thus, there is no public
 * constructor and no way to instantiate props without creating a parser.
 *
 * @constructor Create new blank props.
 *
 * All props other than the eco api version, which defaults to 6.0.0, are left unset
 * and must be populated before [validate] will pass.
 */
class PluginProps private constructor() {
    /**
     * The resource ID, which has no effect.
     */
    private var resourceIdValue: Int = 0

    /**
     * The bStats ID.
     */
    private var bStatsIdValue: Int? = null

    /**
     * The proxy package.
     */
    private var proxyPackageValue: String? = null

    /**
     * The color.
     */
    private var colorValue: String? = null

    /**
     * The environment variables.
     */
    private val environment: MutableMap<String, String> = ConcurrentHashMap()

    /**
     * If the plugin uses reflective reload.
     */
    @Deprecated("This option has no effect, reflective reload has been removed.")
    private var usesReflectiveReload = false

    /**
     * The slug of the plugin's EcoHub page (e.g. `ecoenchants`), or null to not check for updates.
     */
    var ecoHubId: String? = null

    /**
     * If every stored key in the plugin's namespace is carried over when the data handler changes,
     * rather than only the registered ones. For plugins with unregistered keys. Has no effect on a
     * migration out of data.yml, which does not record the type of a value.
     */
    var migratesAllKeys: Boolean = false

    /**
     * The resource ID, which has no effect.
     */
    @Deprecated("This has no effect, updates are checked on EcoHub. Use ecohub-id in eco.yml instead.")
    @get:ApiStatus.ScheduledForRemoval(inVersion = "2028.01")
    var resourceId: Int
        get() = resourceIdValue
        set(resourceId) {
            this.resourceIdValue = resourceId
        }

    /**
     * The bStats ID.
     */
    var bStatsId: Int
        get() = checkNotNull(bStatsIdValue)
        set(bStatsId) {
            this.bStatsIdValue = bStatsId
        }

    /**
     * The proxy package.
     */
    var proxyPackage: String
        get() = checkNotNull(proxyPackageValue)
        set(proxyPackage) {
            this.proxyPackageValue = proxyPackage
        }

    /**
     * The color.
     */
    var color: String
        get() = checkNotNull(colorValue)
        set(color) {
            this.colorValue = color
        }

    /**
     * The minimum eco api version required.
     */
    var ecoApiVersion: Version = Version("6.0.0")

    /**
     * Get an environment variable.
     *
     * @param name The name.
     * @return The value of the variable, or null if it has not been set.
     */
    fun getEnvironmentVariable(name: String): String? = environment[name]

    /**
     * Set an environment variable.
     *
     * @param name  The name.
     * @param value The value.
     */
    fun setEnvironmentVariable(
        name: String,
        value: String
    ) {
        environment[name] = value
    }

    /**
     * Get if the plugin uses reflective reload.
     *
     * @return If the plugin uses reflective reload.
     */
    @Deprecated("Reflective reload has been removed.")
    @Suppress("DEPRECATION")
    fun isUsingReflectiveReload(): Boolean = usesReflectiveReload

    /**
     * Set if the plugin uses reflective reload.
     *
     * @param usesReflectiveReload If the plugin uses reflective reload.
     */
    @Deprecated("Reflective reload has been removed.")
    @Suppress("DEPRECATION")
    fun setUsesReflectiveReload(usesReflectiveReload: Boolean) {
        this.usesReflectiveReload = usesReflectiveReload
    }

    /**
     * Ensure that all required props have been set.
     *
     * @throws IllegalStateException If any of the required props are missing.
     */
    fun validate() {
        check(listOf(proxyPackageValue, colorValue, bStatsIdValue).none { it == null }) {
            "Missing required props!"
        }
    }

    /**
     * Parse arguments into props for a plugin.
     *
     * @param T The type of source.
     */
    interface PropsParser<T> {
        /**
         * Parse props from a given source.
         *
         * @param source The source.
         * @return The props.
         */
        fun parseFrom(source: T): PluginProps

        /**
         * Get a new, blank props instance.
         *
         * @return Blank props.
         */
        fun getBlankProps(): PluginProps = PluginProps()
    }

    /**
     * Static members of [PluginProps].
     */
    companion object {
        /**
         * All registered parsers.
         */
        private val REGISTERED_PARSERS: MutableMap<Class<*>, PropsParser<*>> = ConcurrentHashMap()

        /**
         * Parse props from source.
         *
         * @param T           The source type.
         * @param source      The source.
         * @param sourceClass The source class.
         * @return The props.
         * @throws IllegalArgumentException If no parser has been registered for the source class.
         */
        @JvmStatic
        fun <T> parse(
            source: T,
            sourceClass: Class<out T>
        ): PluginProps {
            for ((clazz, value) in REGISTERED_PARSERS) {
                if (clazz == sourceClass) {
                    @Suppress("UNCHECKED_CAST")
                    val parser = value as PropsParser<T>
                    return parser.parseFrom(source)
                }
            }

            throw IllegalArgumentException("No parser exists for class $sourceClass")
        }

        /**
         * Register a parser for a type.
         *
         * @param T      The source type.
         * @param clazz  The class.
         * @param parser The parser.
         */
        @JvmStatic
        fun <T> registerParser(
            clazz: Class<T>,
            parser: PropsParser<T>
        ) {
            REGISTERED_PARSERS[clazz] = parser
        }

        /**
         * Get if there is a registered parser for a class.
         *
         * @param clazz The class.
         * @return If there is a parser registered.
         */
        @JvmStatic
        fun hasParserFor(clazz: Class<*>): Boolean {
            for (test in REGISTERED_PARSERS.keys) {
                if (test == clazz) {
                    return true
                }
            }

            return false
        }

        /**
         * Create new props from known values.
         *
         * Marked as internal as this method will break whenever the properties themselves
         * are updated (e.g. if a new property is added) - so to prevent any potential
         * backwards-compatibility bugs, this method cannot be invoked outside eco itself.
         *
         * @param resourceId   The resource ID, which has no effect.
         * @param bStatsId     The ID of the plugin on bStats.
         * @param proxyPackage The package where proxies can be found.
         * @param color        The primary color of the plugin.
         * @return The props.
         */
        @Deprecated("Moving to force the usage of eco.yml.")
        @Suppress("DEPRECATION")
        fun createSimple(
            resourceId: Int,
            bStatsId: Int,
            proxyPackage: String,
            color: String
        ): PluginProps {
            val props = PluginProps()
            props.resourceId = resourceId
            props.bStatsId = bStatsId
            props.proxyPackage = proxyPackage
            props.color = color
            return props
        }
    }
}
