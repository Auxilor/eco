package wiki.ecohub.config

import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.Compilable

/**
 * An invalid configuration will flag up a violation.
 */
data class ConfigViolation(
    /** The config key at fault. */
    val param: String,

    /** What is wrong with it. */
    val message: String
)

/**
 * A non-fatal config warning.
 */
data class ConfigWarning(
    /** The config key the warning is about. */
    val param: String,

    /** The warning. */
    val message: String
)

/**
 * A logger for violations.
 */
interface ViolationLogger {
    /**
     * Log a violation.
     */
    fun log(context: ViolationContext, property: Compilable<*>, violation: ConfigViolation)

    /**
     * Log a violation.
     */
    fun log(context: ViolationContext, violation: ConfigViolation)

    /**
     * Log a warning.
     */
    fun log(context: ViolationContext, property: Compilable<*>, warning: ConfigWarning)

    /**
     * Log a warning.
     */
    fun log(context: ViolationContext, warning: ConfigWarning)
}

/**
 * A violation logger that logs to the plugin logger.
 */
class PluginViolationLogger(
    private val plugin: EcoPlugin
) : ViolationLogger {
    override fun log(context: ViolationContext, property: Compilable<*>, violation: ConfigViolation) {
        plugin.logger.severe("")
        plugin.logger.severe("Invalid configuration for ${property.id} found at $context:")
        plugin.logger.severe("(Cause) Argument '${violation.param}'")
        plugin.logger.severe("(Reason) ${violation.message}")
        plugin.logger.severe("")
    }

    override fun log(context: ViolationContext, violation: ConfigViolation) {
        plugin.logger.severe("")
        plugin.logger.severe("Invalid configuration found at $context:")
        plugin.logger.severe("(Cause) Argument '${violation.param}'")
        plugin.logger.severe("(Reason) ${violation.message}")
        plugin.logger.severe("")
    }

    override fun log(context: ViolationContext, property: Compilable<*>, warning: ConfigWarning) {
        plugin.logger.warning("")
        plugin.logger.warning("Warning for ${property.id} at $context:")
        plugin.logger.warning("(Cause) Argument '${warning.param}'")
        plugin.logger.warning("(Reason) ${warning.message}")
        plugin.logger.warning("")
    }

    override fun log(context: ViolationContext, warning: ConfigWarning) {
        plugin.logger.warning("")
        plugin.logger.warning("Warning at $context:")
        plugin.logger.warning("(Cause) Argument '${warning.param}'")
        plugin.logger.warning("(Reason) ${warning.message}")
        plugin.logger.warning("")
    }
}


/**
 * A context in which a violation occurred.
 */
open class ViolationContext internal constructor(
    private val plugin: EcoPlugin,
    private val parents: List<String>,
    /**
     * The logger that violations are written to.
     */
    protected open val logger: ViolationLogger = PluginViolationLogger(plugin)
) {
    /**
     * Create a root violation context.
     *
     * @param plugin The plugin.
     */
    constructor(plugin: EcoPlugin) : this(plugin, emptyList())
    /**
     * Create a violation context with one context.
     *
     * @param plugin The plugin.
     * @param context The context name.
     */
    constructor(plugin: EcoPlugin, context: String) : this(plugin, listOf(context))

    /**
     * Copy the violation context with an extra added context.
     */
    fun with(context: String) = ViolationContext(plugin, parents + context, logger)

    /**
     * Log a violation.
     */
    fun log(property: Compilable<*>, violation: ConfigViolation) {
        logger.log(this, property, violation)
    }

    /**
     * Log a violation.
     */
    fun log(violation: ConfigViolation) {
        logger.log(this, violation)
    }

    /**
     * Log a warning.
     */
    fun log(property: Compilable<*>, warning: ConfigWarning) {
        logger.log(this, property, warning)
    }

    /**
     * Log a warning.
     */
    fun log(warning: ConfigWarning) {
        logger.log(this, warning)
    }

    override fun toString(): String = parents.joinToString(" -> ")
}

/**
 * A violation logger that does not log.
 */
object SilentViolationLogger : ViolationLogger {
    override fun log(context: ViolationContext, property: Compilable<*>, violation: ConfigViolation) = Unit

    override fun log(context: ViolationContext, violation: ConfigViolation) = Unit

    override fun log(context: ViolationContext, warning: ConfigWarning) = Unit

    override fun log(context: ViolationContext, property: Compilable<*>, warning: ConfigWarning) = Unit
}

/**
 * A violation context that does not log.
 */
object SilentViolationContext : ViolationContext(
    plugin,
    emptyList(),
    SilentViolationLogger
)
