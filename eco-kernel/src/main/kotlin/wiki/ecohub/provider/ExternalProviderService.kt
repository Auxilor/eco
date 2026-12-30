package wiki.ecohub.provider

import java.util.Collections

/**
 * A service that holds the registered providers of one kind.
 *
 * @param PROVIDER The provider type.
 */
open class ExternalProviderService<PROVIDER: ExternalProvider> protected constructor() {

    /**
     * The registered providers.
     */
    protected val providers: ProviderRegistry<PROVIDER> = ProviderRegistry()

    /**
     * Register a provider.
     *
     * @param provider The provider.
     */
    fun registerProvider(provider: PROVIDER) = providers.register(provider)

    /**
     * Unregister a provider.
     *
     * @param provider The provider.
     */
    fun unregisterProvider(provider: PROVIDER) = providers.remove(provider)

    /**
     * Get every registered provider.
     *
     * @return An unmodifiable view of the providers.
     */
    fun getImmutableProviders(): Set<PROVIDER> = Collections.unmodifiableSet(providers.values())

}
