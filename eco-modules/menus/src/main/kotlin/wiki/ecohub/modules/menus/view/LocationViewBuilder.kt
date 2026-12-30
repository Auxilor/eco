package wiki.ecohub.modules.menus.view

import org.bukkit.Location
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder

/**
 * Server-software-agnostic wrapper around [LocationInventoryViewBuilder].
 *
 * Used for views that are backed by a block in the world, such as anvils, furnaces,
 * and enchantment tables.
 *
 * @param V The type of view created by this builder.
 * @see ViewBuilders.location
 */
interface LocationViewBuilder<V : InventoryView> : ViewBuilder<V> {
    override fun title(title: String?): LocationViewBuilder<V>

    override fun copy(): LocationViewBuilder<V>

    /**
     * Set the location backing the view.
     *
     * The block at the location does not have to match the type of the view; if it doesn't,
     * the view still behaves as its own type. Leave this unset to create a virtual view -
     * there is no way to unset a location once given.
     *
     * @param location The location.
     * @return This builder.
     */
    fun location(location: Location): LocationViewBuilder<V>

    /**
     * Set whether the server should check that the player can reach the location.
     *
     * Has no effect on a virtual view (one with no location set).
     *
     * @param checkReachable Whether to check that the view is reachable.
     * @return This builder.
     */
    fun checkReachable(checkReachable: Boolean): LocationViewBuilder<V>
}
