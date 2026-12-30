package wiki.ecohub.core.stdlib

import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.type.SimpleInjectablePlaceholder
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder

/**
 * A value injected as static placeholders under one or more identifiers.
 */
open class NamedValue private constructor(
    /**
     * The placeholder identifiers.
     */
    val identifiers: Collection<String>,
    private val rawValue: RawValue
) {
    /**
     * Create a named value from a string.
     *
     * @param identifiers The placeholder identifiers.
     * @param value The value.
     */
    constructor(
        identifiers: Collection<String>,
        value: String
    ) : this(identifiers, RawValue(value))

    /**
     * Create a named value with one identifier.
     *
     * @param identifier The placeholder identifier.
     * @param value The value.
     */
    constructor(
        identifier: String,
        value: Any
    ) : this(listOf(identifier), value)

    // Immutable numbers are formatted when first read; anything else could change, so is formatted now.
    /**
     * Create a named value.
     *
     * Numbers are formatted when first read; anything else is converted to a string now.
     *
     * @param identifiers The placeholder identifiers.
     * @param value The value.
     */
    constructor(
        identifiers: Collection<String>,
        value: Any
    ) : this(identifiers, RawValue(if (value.isImmutableNumber()) value else value.toString()))

    private class RawValue(val value: Any)

    private val formattedValue: String by lazy(LazyThreadSafetyMode.PUBLICATION) { rawValue.value.toString() }

    /**
     * The placeholders, one per identifier.
     */
    open val placeholders: List<InjectablePlaceholder> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        identifiers.map { entry ->
            StaticPlaceholder(
                entry
            ) { formattedValue }
        }
    }
}

private fun Any.isImmutableNumber(): Boolean = when (this) {
    is Double, is Int, is Long, is Float -> true
    else -> false
}

/*

Ideally, this would be merged into NamedValue, but that would break backwards compatibility,
because the () -> Any constructor would be ambiguous with the Any constructor, and casting
doesn't seem to fix the problem either.

This is internal because one: it's a hack, and two: there isn't really a case where this
would be needed outside of repeats, which is a purely internal feature anyway.

Because of how expression caching works, DynamicNamedValue also needs to provide placeholders
that give different hashes each time, to force a re-calculation of the expression.

 */

/** A numeric [NamedValue] whose placeholders change their hash with the value, so cached expressions using them are worked out again. */
internal class DynamicNumericValue(
    identifiers: Collection<String>,
    value: Number
) : NamedValue(identifiers, value) {
    /** A value with one [identifier]. */
    constructor(
        identifier: String,
        value: Number
    ) : this(listOf(identifier), value)

    override val placeholders: List<InjectablePlaceholder> = identifiers.map { entry ->
        ValueHashPlaceholder(
            entry,
            value
        )
    }

    private class ValueHashPlaceholder(
        private val identifier: String,
        private val value: Number
    ) : SimpleInjectablePlaceholder(identifier) {
        override fun getValue(p0: String, p1: PlaceholderContext) = value.toString()

        // Use the value of the function to force a re-calculation of the expression
        override fun hashCode(): Int = value.hashCode() * 31 + identifier.hashCode()

        override fun equals(other: Any?): Boolean {
            if (this === other) {
                return true
            }

            if (other !is ValueHashPlaceholder) {
                return false
            }

            return other.identifier == this.identifier
                    && other.value == this.value
        }
    }
}

/**
 * Get the placeholders of every named value.
 *
 * @return The placeholders.
 */
fun Collection<NamedValue>.mapToPlaceholders(): List<InjectablePlaceholder> = this.flatMap { it.placeholders }
