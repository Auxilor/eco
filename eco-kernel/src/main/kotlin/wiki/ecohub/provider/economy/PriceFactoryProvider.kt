package wiki.ecohub.provider.economy

import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.core.price.Prices
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.ExternalProvider

/**
 * An integration that adds price factories, such as the currencies of an economy plugin.
 */
fun interface PriceFactoryProvider : ExternalProvider {
    /**
     * Get the price factories to register.
     *
     * @return The price factories.
     */
    fun getPriceFactories(): Collection<PriceFactory>

    /**
     * Registers every factory, skipping any whose name is already taken by another factory, so
     * that one clashing currency doesn't stop the rest from loading.
     */
    override fun onLoad(plugin: BaseEcoPlugin) {
        for (factory in getPriceFactories()) {
            try {
                Prices.registerPriceFactory(factory)
            } catch (e: IllegalStateException) {
                plugin.logger.warning(e.message)
            }
        }
    }
}
