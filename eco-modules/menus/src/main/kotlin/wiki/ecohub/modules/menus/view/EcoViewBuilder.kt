package wiki.ecohub.modules.menus.view

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.Merchant
import org.bukkit.inventory.view.builder.InventoryViewBuilder
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder

// Thin wrappers over Bukkit's builders. The only behaviour here is routing the title through
// ViewTitles, which is the one call that differs between server software.
//
// V is the eco view handed out; BV is the Bukkit view the wrapped builder creates, which is
// wrapped into V on build.
/**
 * A [ViewBuilder] wrapping a Bukkit view builder, for 1.21.4 and later.
 *
 * The title is routed through the platform-specific title setter, since it is the one call that differs between Spigot and Paper.
 *
 * @param V The type of eco view handed out.
 * @param BV The type of Bukkit view the wrapped builder creates.
 * @param B The type of the wrapped Bukkit builder.
 * @property handle The wrapped Bukkit builder, replaced as it is configured.
 */
open class EcoViewBuilder<V : InventoryView, BV : InventoryView, B : InventoryViewBuilder<BV>>(
    protected var handle: B
) : ViewBuilder<V> {
    override fun title(title: String?): ViewBuilder<V> = apply {
        handle = ViewTitles.apply(handle, title)
    }

    @Suppress("UNCHECKED_CAST")
    override fun build(player: Player): V = handle.build(player) as V

    @Suppress("UNCHECKED_CAST")
    override fun copy(): ViewBuilder<V> = EcoViewBuilder<V, BV, B>(handle.copy() as B)
}

/**
 * A [LocationViewBuilder] wrapping a Bukkit location view builder.
 *
 * @param V The type of the view built.
 * @param BV The type of the Bukkit view the wrapped builder builds.
 * @param handle The wrapped Bukkit builder.
 */
class EcoLocationViewBuilder<V : InventoryView, BV : InventoryView>(
    handle: LocationInventoryViewBuilder<BV>
) : EcoViewBuilder<V, BV, LocationInventoryViewBuilder<BV>>(handle), LocationViewBuilder<V> {
    override fun title(title: String?): LocationViewBuilder<V> = apply {
        handle = ViewTitles.apply(handle, title)
    }

    override fun location(location: Location): LocationViewBuilder<V> = apply {
        handle = handle.location(location)
    }

    override fun checkReachable(checkReachable: Boolean): LocationViewBuilder<V> = apply {
        handle = handle.checkReachable(checkReachable)
    }

    override fun copy(): LocationViewBuilder<V> = EcoLocationViewBuilder<V, BV>(handle.copy())
}

/**
 * A [MerchantViewBuilder] wrapping a Bukkit merchant view builder.
 *
 * @param V The type of the view built.
 * @param BV The type of the Bukkit view the wrapped builder builds.
 * @param handle The wrapped Bukkit builder.
 */
class EcoMerchantViewBuilder<V : InventoryView, BV : InventoryView>(
    handle: MerchantInventoryViewBuilder<BV>
) : EcoViewBuilder<V, BV, MerchantInventoryViewBuilder<BV>>(handle), MerchantViewBuilder<V> {
    override fun title(title: String?): MerchantViewBuilder<V> = apply {
        handle = ViewTitles.apply(handle, title)
    }

    override fun merchant(merchant: Merchant): MerchantViewBuilder<V> = apply {
        handle = handle.merchant(merchant)
    }

    override fun checkReachable(checkReachable: Boolean): MerchantViewBuilder<V> = apply {
        handle = handle.checkReachable(checkReachable)
    }

    override fun copy(): MerchantViewBuilder<V> = EcoMerchantViewBuilder<V, BV>(handle.copy())
}
