package wiki.ecohub.game.lookup

/**
 * Providers are call-site registrations for a namespace. In other words,
 * they only register their testables when a request is made. This is marginally
 * slower, however it is required for certain plugins, and fixes bugs related to
 * loading orders.
 *
 * @constructor Create a new provider for a specific namespace.
 * @param T The testable provided.
 * @param namespace The namespace.
 */
abstract class LookupProvider<T : Testable<*>> protected constructor(
    /**
     * The namespace.
     */
    private val namespace: String
) {
    /**
     * Provide a testable for a given key.
     *
     * @param key The ID within the namespace.
     * @return The testable, or null if not found.
     */
    abstract fun provideForKey(key: String): T?

    /**
     * Get the namespace.
     *
     * @return The namespace.
     */
    open fun getNamespace(): String = this.namespace
}
