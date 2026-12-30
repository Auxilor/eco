package wiki.ecohub.ui.placeholder

import java.util.Collections
import java.util.Objects

/**
 * A [PlaceholderInjectable] that merges the injections of two other contexts.
 *
 * Placeholders added to this context are stored separately, and are returned after the injections of the base and
 * additional contexts. Clearing this context also clears both underlying contexts.
 *
 * Create a new merged injectable context.
 *
 * @param baseContext       The base context.
 * @param additionalContext The additional context.
 */
open class MergedInjectableContext(
    /**
     * The base context.
     */
    private val baseContext: PlaceholderInjectable,
    /**
     * The additional context.
     */
    private val additionalContext: PlaceholderInjectable
) : PlaceholderInjectable {
    /**
     * Extra injections added directly to this context.
     */
    private val extraInjections: MutableSet<InjectablePlaceholder> = Collections.synchronizedSet(HashSet())

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) {
        for (placeholder in placeholders) {
            extraInjections.add(placeholder)
        }
    }

    override fun clearInjectedPlaceholders() {
        baseContext.clearInjectedPlaceholders()
        additionalContext.clearInjectedPlaceholders()
        extraInjections.clear()
    }

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> {
        val base = baseContext.getPlaceholderInjections()
        val additional = additionalContext.getPlaceholderInjections()

        val injections = ArrayList<InjectablePlaceholder>(base.size + additional.size + extraInjections.size)

        injections.addAll(base)
        injections.addAll(additional)
        injections.addAll(extraInjections)

        return injections
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is MergedInjectableContext) {
            return false
        }

        return baseContext == other.baseContext
                && additionalContext == other.additionalContext
                && extraInjections == other.extraInjections
    }

    override fun hashCode(): Int = Objects.hash(baseContext, additionalContext, extraInjections)
}
