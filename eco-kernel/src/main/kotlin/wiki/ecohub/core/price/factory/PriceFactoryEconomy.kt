package wiki.ecohub.core.price.factory

import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier

/**
 * Creates economy prices, named `coins` or `$`.
 */
@LookupKey("coins", "$", name = "Standard economy")
object PriceFactoryEconomy : PriceFactory {
    override fun getNames() = listOf(
        "coins",
        "$"
    )

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceEconomy(baseContext, function)
}
