package wiki.ecohub.core.registry

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigArguments
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments

/*
Sometimes you don't need any compile data,
so you use this as the type parameter instead.
 */

/**
 * Compile data for a [Compilable] that needs none.
 */
object NoCompileData

/**
 * Thrown when compile data cannot be made from a config.
 *
 * @property message The reason.
 */
class InvalidCompileDataException(
    override val message: String
) : Exception(message)

/**
 * A config compiled by a [Compilable].
 *
 * @param T The compile data type.
 */
interface Compiled<T> {
    /**
     * The config.
     */
    val config: Config
    /**
     * The data compiled from the config.
     */
    val compileData: T
}

/**
 * Something configured from a config section, such as an effect or condition, with arguments that the section is checked against.
 *
 * @param T The compile data type.
 */
abstract class Compilable<T> : Aliased {
    /**
     * The ID.
     */
    abstract override val id: String

    /**
     * Alternative IDs that resolve to this, such as IDs it was previously known by.
     */
    override val aliases: Set<String> = emptySet()

    /**
     * Human-readable description of what this does, shown on the wiki.
     */
    open val description: String = ""

    /**
     * Category tags for grouping and filtering on the wiki, e.g. "combat", "economy".
     */
    open val categories: Set<String> = emptySet()

    /**
     * Additional notes, warnings, or constraints shown on the wiki,
     * e.g. required trigger types, integration dependencies, known limitations.
     */
    open val additionalInfo: List<String> = emptyList()

    /**
     * The arguments that will be checked.
     */
    open val arguments: ConfigArguments = arguments { }

    /**
     * Implementation notes:
     * - `return NoCompileData as? T`: Dodgy 'solution' to things that don't have any compile data,
     *   which is to force them to use the NoCompileData type parameter.
     *
     *   If there's no compile data, and you're not using NoCompileData as
     *   the type parameter, then you'll get an exception.
     *
     *   It's done this way so compilable objects aren't littered with random
     *   makeCompileData overrides that return null.
     *
     *   @param config The config.
     *   @param context The context to log violations for.
     *   @return The compile data.
     */
    open fun makeCompileData(config: Config, context: ViolationContext): T {
        @Suppress("UNCHECKED_CAST")
        return NoCompileData as? T
            ?: throw InvalidCompileDataException(
                "You must override makeCompileData or use NoCompileData as the type!"
            )
    }

    /**
     * Check if the config for this is valid.
     *
     * Will send messages to console if invalid.
     *
     * @param config The config.
     * @param context The context.
     * @return If the config is valid.
     */
    fun checkConfig(config: Config, context: ViolationContext): Boolean {
        val violations = arguments.test(config)

        for (violation in violations) {
            context.log(this, violation)
        }

        return violations.isEmpty()
    }
}
