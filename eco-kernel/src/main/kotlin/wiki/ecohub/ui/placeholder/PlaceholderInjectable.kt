package wiki.ecohub.ui.placeholder

import wiki.ecohub.ui.placeholder.type.StaticPlaceholder

/**
 * Represents a class that can have placeholders injected into it.
 */
interface PlaceholderInjectable {
    /**
     * Inject static placeholders.
     *
     * @param placeholders The placeholders.
     */
    fun injectPlaceholders(vararg placeholders: StaticPlaceholder) {
        this.addInjectablePlaceholder(listOf(*placeholders))
    }

    /**
     * Inject placeholders.
     *
     * @param placeholders The placeholders.
     */
    fun injectPlaceholders(vararg placeholders: InjectablePlaceholder) {
        this.addInjectablePlaceholder(listOf(*placeholders))
    }

    /**
     * Inject placeholders.
     *
     * If a placeholder already has the same pattern, it should be replaced.
     *
     * @param placeholders The placeholders.
     */
    fun addInjectablePlaceholder(placeholders: Iterable<@JvmSuppressWildcards InjectablePlaceholder>)

    /**
     * Clear injected placeholders.
     */
    fun clearInjectedPlaceholders()

    /**
     * Get injected placeholders.
     *
     * This method should always return an immutable list.
     *
     * @return Injected placeholders.
     */
    fun getPlaceholderInjections(): List<InjectablePlaceholder>
}
