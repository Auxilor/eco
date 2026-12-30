package wiki.ecohub.provider

import wiki.ecohub.core.plugin.BaseEcoPlugin

/**
 * An [ExternalProvider] that is registered into a service for as long as it is loaded.
 *
 * @param SELF The provider type held by the service, which must be the implementing interface.
 */
interface ServicedProvider<SELF : ServicedProvider<SELF>> : ExternalProvider {
    /**
     * The service this provider registers into.
     */
    val service: ExternalProviderService<SELF>

    /**
     * Registers this provider into [service].
     */
    override fun onLoad(plugin: BaseEcoPlugin) {
        service.registerProvider(self())
    }

    /**
     * Removes this provider from [service].
     */
    override fun onUnload(plugin: BaseEcoPlugin) {
        service.unregisterProvider(self())
    }

    @Suppress("UNCHECKED_CAST")
    private fun self(): SELF = this as SELF
}
